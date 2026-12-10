package com.unev.sige.data;

import com.unev.sige.model.CentroEducativo;
import com.unev.sige.model.ResumenCentro;
import com.unev.sige.model.TipoCentro;
import com.unev.sige.model.UsuarioCentro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de centros educativos y asignación de personas. No filtra las demás consultas del sistema:
 * quien no tiene fila en usuario_centro cuenta como del Centro principal.
 */
public class CentroDAO {

    private static final String PRINCIPAL = "(SELECT id_centro FROM centros_educativos WHERE codigo = 'PRINCIPAL')";
    private static final String COLUMNAS = "c.id_centro, c.codigo, c.nombre, c.tipo, c.provincia, c.direccion, c.telefono, c.activo";

    static CentroEducativo leer(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        TipoCentro t;
        try {
            t = TipoCentro.desde(tipo);
        } catch (IllegalArgumentException e) {
            t = TipoCentro.ESCUELA;
        }
        return new CentroEducativo(rs.getInt("id_centro"), rs.getString("codigo"), rs.getString("nombre"), t,
                rs.getString("provincia"), rs.getString("direccion"), rs.getString("telefono"), rs.getBoolean("activo"));
    }

    /** Todos los centros con el conteo de personas por grupo (personal, docentes, estudiantes y padres). */
    public List<ResumenCentro> listarResumen() throws SQLException {
        String sql = "SELECT " + COLUMNAS + ", COALESCE(t.personal,0) AS personal, COALESCE(t.docentes,0) AS docentes, "
                + "COALESCE(t.estudiantes,0) AS estudiantes, COALESCE(t.padres,0) AS padres "
                + "FROM centros_educativos c LEFT JOIN ("
                + "SELECT id_centro, SUM(rol IN ('ADMIN','DIRECTOR','SECRETARIA')) AS personal, SUM(rol = 'PROFESOR') AS docentes, "
                + "SUM(rol = 'ESTUDIANTE') AS estudiantes, SUM(rol = 'PADRE') AS padres FROM ("
                + "SELECT COALESCE(uc.id_centro, " + PRINCIPAL + ") AS id_centro, u.rol AS rol FROM usuarios u "
                + "LEFT JOIN usuario_centro uc ON uc.id_usuario = u.id_usuario) x GROUP BY id_centro) t ON t.id_centro = c.id_centro "
                + "ORDER BY c.id_centro";
        List<ResumenCentro> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ResumenCentro(leer(rs), rs.getInt("personal"), rs.getInt("docentes"),
                        rs.getInt("estudiantes"), rs.getInt("padres")));
            }
        }
        return lista;
    }

    /** Personas con su centro actual, ordenadas por nombre (máximo {@code limite}). */
    public List<UsuarioCentro> listarUsuarios(int limite) throws SQLException {
        String sql = "SELECT u.id_usuario, CONCAT(u.nombre, ' ', u.apellido) AS persona, u.rol, c.id_centro, c.nombre AS centro "
                + "FROM usuarios u LEFT JOIN usuario_centro uc ON uc.id_usuario = u.id_usuario "
                + "JOIN centros_educativos c ON c.id_centro = COALESCE(uc.id_centro, " + PRINCIPAL + ") "
                + "ORDER BY u.nombre, u.apellido LIMIT ?";
        List<UsuarioCentro> lista = new ArrayList<>();
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limite));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new UsuarioCentro(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getString(5)));
                }
            }
        }
        return lista;
    }

    /** Centro de una persona; el principal si no tiene asignación. */
    public CentroEducativo centroDe(int idUsuario) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM centros_educativos c WHERE c.id_centro = COALESCE("
                + "(SELECT id_centro FROM usuario_centro WHERE id_usuario = ?), " + PRINCIPAL + ")";
        try (Connection c = ConexionBD.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    /** Crea un centro. @throws IllegalArgumentException si el código ya existe. */
    public int crear(CentroEducativo nuevo, int idActor) throws SQLException {
        String sql = "INSERT INTO centros_educativos (codigo, nombre, tipo, provincia, direccion, telefono, creado_por) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nuevo.codigo());
                ps.setString(2, nuevo.nombre());
                ps.setString(3, nuevo.tipo().name());
                ps.setString(4, nuevo.provincia());
                ps.setString(5, nuevo.direccion());
                ps.setString(6, nuevo.telefono());
                ps.setInt(7, idActor);
                ps.executeUpdate();
                int id = 0;
                try (ResultSet k = ps.getGeneratedKeys()) {
                    if (k.next()) id = k.getInt(1);
                }
                AuditoriaDAO.registrar(c, idActor, "CENTRO_CREADO", "centro", String.valueOf(id),
                        nuevo.tipo().etiqueta() + " «" + nuevo.nombre() + "» (" + nuevo.codigo() + ").", null, "OK");
                c.commit();
                return id;
            } catch (SQLException e) {
                c.rollback();
                if ("23000".equals(e.getSQLState()) || e.getErrorCode() == 1062) {
                    throw new IllegalArgumentException("Ya existe un centro con el código " + nuevo.codigo() + ".");
                }
                throw e;
            }
        }
    }

    /** Activa o desactiva un centro. El principal no se puede desactivar. */
    public void cambiarEstado(int idCentro, boolean activo, int idActor) throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                String codigo = null;
                try (PreparedStatement ps = c.prepareStatement("SELECT codigo FROM centros_educativos WHERE id_centro = ?")) {
                    ps.setInt(1, idCentro);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) codigo = rs.getString(1);
                    }
                }
                if (codigo == null) throw new IllegalArgumentException("El centro no existe.");
                if (!activo && CentroEducativo.CODIGO_PRINCIPAL.equals(codigo)) {
                    throw new IllegalArgumentException("El Centro principal no se puede desactivar.");
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE centros_educativos SET activo = ? WHERE id_centro = ?")) {
                    ps.setBoolean(1, activo);
                    ps.setInt(2, idCentro);
                    ps.executeUpdate();
                }
                AuditoriaDAO.registrar(c, idActor, activo ? "CENTRO_ACTIVADO" : "CENTRO_DESACTIVADO", "centro",
                        String.valueOf(idCentro), "Centro " + codigo + (activo ? " activado." : " desactivado."), null, "OK");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Asigna una persona a un centro activo. @throws IllegalArgumentException si la persona o el centro no son válidos. */
    public void asignar(int idUsuario, int idCentro, int idActor) throws SQLException {
        try (Connection c = ConexionBD.obtener()) {
            c.setAutoCommit(false);
            try {
                if (!existe(c, "SELECT 1 FROM usuarios WHERE id_usuario = ?", idUsuario)) {
                    throw new IllegalArgumentException("La persona seleccionada no existe.");
                }
                if (!existe(c, "SELECT 1 FROM centros_educativos WHERE id_centro = ? AND activo = 1", idCentro)) {
                    throw new IllegalArgumentException("Elige un centro activo.");
                }
                int filas;
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE usuario_centro SET id_centro = ?, asignado_por = ?, asignado_en = CURRENT_TIMESTAMP WHERE id_usuario = ?")) {
                    ps.setInt(1, idCentro);
                    ps.setInt(2, idActor);
                    ps.setInt(3, idUsuario);
                    filas = ps.executeUpdate();
                }
                if (filas == 0) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO usuario_centro (id_usuario, id_centro, asignado_por) VALUES (?,?,?)")) {
                        ps.setInt(1, idUsuario);
                        ps.setInt(2, idCentro);
                        ps.setInt(3, idActor);
                        ps.executeUpdate();
                    }
                }
                AuditoriaDAO.registrar(c, idActor, "USUARIO_CENTRO", "usuario", String.valueOf(idUsuario),
                        "Asignado al centro " + idCentro + ".", null, "OK");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static boolean existe(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean tablaFaltante(SQLException e) {
        return SuscripcionDAO.tablaFaltante(e);
    }
}
