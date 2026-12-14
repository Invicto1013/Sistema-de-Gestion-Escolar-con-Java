package com.unev.sige.data;

import com.unev.sige.model.CatalogoPlanes;
import com.unev.sige.model.SuscripcionCentro;
import com.unev.sige.model.ZonaVisual;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Plan contratado por el centro (tabla suscripcion_centro, una fila por cambio; vale la más reciente). */
public class SuscripcionDAO {

    /** El plan casi nunca cambia: se recuerda 30 s y se olvida al cambiarlo. */
    private static final CacheTTL<String, SuscripcionCentro> CACHE = new CacheTTL<>(30_000, 4);

    public Optional<SuscripcionCentro> actual() throws SQLException {
        SuscripcionCentro guardada = CACHE.leer("actual");
        if (guardada != null) {
            return Optional.of(guardada);
        }
        Optional<SuscripcionCentro> leida = consultarActual();
        leida.ifPresent(v -> CACHE.guardar("actual", v));
        return leida;
    }

    private Optional<SuscripcionCentro> consultarActual() throws SQLException {
        String sql = "SELECT s.codigo_plan, " + ZonaVisual.sql("s.cambiado_en") + " AS desde, "
                + "COALESCE(CONCAT(u.nombre, ' ', u.apellido), 'Sistema') AS quien "
                + "FROM suscripcion_centro s LEFT JOIN usuarios u ON u.id_usuario = s.cambiado_por "
                + "ORDER BY s.id_suscripcion DESC LIMIT 1";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Optional.of(new SuscripcionCentro(rs.getString(1), rs.getString(2), rs.getString(3))) : Optional.empty();
        }
    }

    /** Registra el cambio de plan. Lanza IllegalArgumentException si el código no existe. */
    public void cambiar(String codigoPlan, int idUsuario) throws SQLException {
        String codigo = CatalogoPlanes.buscar(codigoPlan).orElseThrow(() -> new IllegalArgumentException("Plan no válido.")).codigo();
        try (Connection c = ConexionBD.obtener()) {
            cambiarEn(c, codigo, idUsuario);
        }
        CACHE.vaciar();
    }

    /** Inserta el cambio dentro de la transacción de quien llama (no hace commit ni vacía la caché). */
    static void cambiarEn(Connection c, String codigo, int idUsuario) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO suscripcion_centro (codigo_plan, cambiado_por) VALUES (?, ?)")) {
            ps.setString(1, codigo);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    static void olvidarCache() {
        CACHE.vaciar();
    }

    public int usuariosActivos() throws SQLException {
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM usuarios WHERE activo = 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public static boolean tablaFaltante(SQLException e) {
        return "42S02".equals(e.getSQLState()) || e.getErrorCode() == 1146;
    }
}
