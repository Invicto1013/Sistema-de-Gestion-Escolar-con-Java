package com.unev.sige.data;

import com.unev.sige.model.PagoPlan;
import com.unev.sige.model.PagoRegistro;
import com.unev.sige.model.ZonaVisual;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Pagos de la suscripción (tabla pagos_suscripcion). Un pago completado activa el plan en la misma transacción. */
public class PagoDAO {

    public enum Resultado { COMPLETADO, YA_PROCESADO, NO_COMPLETADO, MONTO_NO_COINCIDE, NO_ENCONTRADO }

    public void registrarOrden(String orden, PagoPlan pago, int idUsuario) throws SQLException {
        String sql = "INSERT INTO pagos_suscripcion (orden_paypal, codigo_plan, meses, monto, moneda, estado, creado_por) "
                + "VALUES (?, ?, ?, ?, 'USD', 'CREADO', ?)";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, orden);
            ps.setString(2, pago.plan().codigo());
            ps.setInt(3, pago.meses());
            ps.setBigDecimal(4, pago.monto());
            ps.setInt(5, idUsuario);
            ps.executeUpdate();
        }
    }

    /** true si esa orden ya figura como completada y es de esa persona. */
    public boolean yaCompletada(String orden, int idUsuario) throws SQLException {
        String sql = "SELECT 1 FROM pagos_suscripcion WHERE orden_paypal = ? AND creado_por = ? AND estado = 'COMPLETADO'";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, orden);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Cierra el pago con lo que PayPal confirmó. Comprueba que la orden exista, sea de esa persona, no esté ya
     * completada y que moneda y monto coincidan con lo guardado antes de redirigir. Todo en una transacción.
     */
    public Resultado completar(String orden, int idUsuario, PayPalJson.Captura cap) throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                String plan;
                int meses;
                BigDecimal monto;
                String estado;
                String sel = "SELECT codigo_plan, meses, monto, estado, creado_por FROM pagos_suscripcion WHERE orden_paypal = ? FOR UPDATE";
                try (PreparedStatement ps = c.prepareStatement(sel)) {
                    ps.setString(1, orden);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            c.rollback();
                            return Resultado.NO_ENCONTRADO;
                        }
                        plan = rs.getString(1);
                        meses = rs.getInt(2);
                        monto = rs.getBigDecimal(3);
                        estado = rs.getString(4);
                        int creador = rs.getInt(5);
                        if (rs.wasNull() || creador != idUsuario) {
                            c.rollback();
                            return Resultado.NO_ENCONTRADO;
                        }
                    }
                }
                if ("COMPLETADO".equals(estado)) {
                    c.rollback();
                    return Resultado.YA_PROCESADO;
                }
                if (cap == null || !cap.completada()) {
                    c.rollback();
                    return Resultado.NO_COMPLETADO;
                }
                if (!"USD".equals(cap.moneda()) || cap.valor().compareTo(monto) != 0) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE pagos_suscripcion SET estado = 'FALLIDO', id_captura = ? WHERE orden_paypal = ?")) {
                        ps.setString(1, cap.idCaptura());
                        ps.setString(2, orden);
                        ps.executeUpdate();
                    }
                    AuditoriaDAO.registrar(c, idUsuario, "PAGO_PLAN", "pago", orden,
                            "El monto o la moneda cobrados no coinciden con la orden.", null, "DENEGADO");
                    c.commit();
                    return Resultado.MONTO_NO_COINCIDE;
                }
                LocalDate vence = LocalDate.now().plusMonths(meses);
                try (PreparedStatement ps = c.prepareStatement("UPDATE pagos_suscripcion SET estado = 'COMPLETADO', id_captura = ?, "
                        + "completado_en = CURRENT_TIMESTAMP, vence_en = ? WHERE orden_paypal = ?")) {
                    ps.setString(1, cap.idCaptura());
                    ps.setDate(2, Date.valueOf(vence));
                    ps.setString(3, orden);
                    ps.executeUpdate();
                }
                SuscripcionDAO.cambiarEn(c, plan, idUsuario);
                AuditoriaDAO.registrar(c, idUsuario, "PAGO_PLAN", "pago", orden,
                        "Plan " + plan + " por " + meses + (meses == 1 ? " mes" : " meses") + ", US$ " + monto.toPlainString() + ".", null, "OK");
                c.commit();
                SuscripcionDAO.olvidarCache();
                return Resultado.COMPLETADO;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Fecha hasta la que está pagado el plan (el vencimiento más lejano de los pagos completados). */
    public Optional<LocalDate> pagadoHasta() throws SQLException {
        try (Connection c = ConexionBD.obtener();
             PreparedStatement ps = c.prepareStatement("SELECT MAX(vence_en) FROM pagos_suscripcion WHERE estado = 'COMPLETADO'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Date d = rs.getDate(1);
                return d == null ? Optional.empty() : Optional.of(d.toLocalDate());
            }
            return Optional.empty();
        }
    }

    public List<PagoRegistro> recientes(int limite) throws SQLException {
        String sql = "SELECT codigo_plan, meses, monto, estado, " + ZonaVisual.sql("creado_en")
                + " FROM pagos_suscripcion ORDER BY id_pago DESC LIMIT ?";
        List<PagoRegistro> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new PagoRegistro(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3).setScale(2).toPlainString(),
                            rs.getString(4), rs.getString(5)));
                }
            }
        }
        return lista;
    }

    public static String fecha(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
