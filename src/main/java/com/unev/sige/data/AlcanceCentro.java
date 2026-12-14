package com.unev.sige.data;

import com.unev.sige.model.Rol;
import com.unev.sige.model.Usuario;
import java.sql.SQLException;

/**
 * Alcance de centro: a qué centro educativo pertenecen los datos que la persona con sesión puede ver.
 * ADMIN ve todos los centros (alcance {@code null}); los demás roles, solo el suyo. Quien no tiene fila en
 * {@code usuario_centro} cuenta como del «Centro principal», así que con un solo centro nada cambia.
 *
 * <p>Las consultas que listan personas añaden {@link #filtro(String)}. En la web el alcance se fija por petición
 * (hilo); en el escritorio, una vez al iniciar sesión. Si las tablas de centros no existen, no hay alcance.
 */
public final class AlcanceCentro {

    private static final ThreadLocal<Integer> HILO = new ThreadLocal<>();
    private static volatile Integer global;

    private AlcanceCentro() { }

    /** Centro al que se limita la persona, o null si ve todos (ADMIN) o no hay catálogo de centros. */
    public static Integer paraUsuario(Usuario u) {
        if (u == null || u.getRol() == Rol.ADMIN) {
            return null;
        }
        try {
            var centro = new CentroDAO().centroDe(u.getId());
            return centro == null ? null : centro.id();
        } catch (SQLException e) {
            if (CentroDAO.tablaFaltante(e)) {
                return null;
            }
            throw new IllegalStateException("No se pudo determinar el centro de la sesión.", e);
        }
    }

    public static void fijarParaHilo(Integer idCentro) {
        if (idCentro == null) {
            HILO.remove();
        } else {
            HILO.set(idCentro);
        }
    }

    public static void limpiarHilo() {
        HILO.remove();
    }

    /** Escritorio: una sola persona con sesión a la vez. */
    public static void fijarGlobal(Integer idCentro) {
        global = idCentro;
    }

    public static Integer actual() {
        Integer h = HILO.get();
        return h != null ? h : global;
    }

    /**
     * Fragmento SQL para añadir al WHERE: limita a las personas del centro del alcance. Vacío si no hay alcance.
     * {@code columnaIdUsuario} es la columna (con alias) que contiene un id de usuario, por ejemplo {@code u.id_usuario}.
     */
    public static String filtro(String columnaIdUsuario) {
        Integer centro = actual();
        if (centro == null) {
            return "";
        }
        return " AND COALESCE((SELECT uc.id_centro FROM usuario_centro uc WHERE uc.id_usuario = " + columnaIdUsuario
                + "), (SELECT pc.id_centro FROM centros_educativos pc WHERE pc.codigo = 'PRINCIPAL')) = " + centro.intValue() + " ";
    }

    /** True si la persona (id de usuario) cae dentro del alcance actual; siempre true sin alcance. */
    public static boolean permite(java.sql.Connection conn, int idUsuario) throws SQLException {
        Integer centro = actual();
        if (centro == null) {
            return true;
        }
        String sql = "SELECT 1 FROM usuarios WHERE id_usuario = ? " + filtro("usuarios.id_usuario");
        try (var ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (var rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Lanza si la persona pertenece a otro centro: protege las escrituras por id. */
    public static void exigir(java.sql.Connection conn, int idUsuario) throws SQLException, PermisoDenegadoException {
        if (!permite(conn, idUsuario)) {
            throw new PermisoDenegadoException("Esa persona pertenece a otro centro educativo.");
        }
    }

    /** Como {@link #exigir} para una sección: pertenece al centro de su profesor (sin profesor, no se restringe). */
    public static void exigirSeccion(java.sql.Connection conn, int idSeccion) throws SQLException, PermisoDenegadoException {
        if (actual() == null) {
            return;
        }
        try (var ps = conn.prepareStatement("SELECT id_profesor FROM secciones WHERE id_seccion = ?")) {
            ps.setInt(1, idSeccion);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    int p = rs.getInt(1);
                    if (!rs.wasNull()) {
                        exigir(conn, p);
                    }
                }
            }
        }
    }
}
