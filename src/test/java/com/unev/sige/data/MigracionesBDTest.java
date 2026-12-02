package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Conexión simulada: sin base real. Registra las sentencias y recuerda las huellas guardadas. */
class MigracionesBDTest {

    private static final class Falsa {
        final List<String> sentencias = new ArrayList<>();
        final Map<String, String> huellas = new HashMap<>();
        boolean hayUsuarios = true;
        String fallaSiContiene;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> tipo, InvocationHandler h) {
        return (T) Proxy.newProxyInstance(MigracionesBDTest.class.getClassLoader(), new Class<?>[] {tipo}, h);
    }

    private static ResultSet resultado(boolean hay, String valor) {
        boolean[] avanzo = {false};
        return proxy(ResultSet.class, (p, m, a) -> switch (m.getName()) {
            case "next" -> hay && !avanzo[0] && (avanzo[0] = true);
            case "getString" -> valor;
            case "close" -> null;
            default -> null;
        });
    }

    private static Connection conexion(Falsa f) {
        DatabaseMetaData meta = proxy(DatabaseMetaData.class, (p, m, a) -> switch (m.getName()) {
            case "getTables" -> resultado(f.hayUsuarios, "usuarios");
            case "storesLowerCaseIdentifiers", "storesUpperCaseIdentifiers" -> false;
            default -> null;
        });
        return proxy(Connection.class, (p, m, a) -> switch (m.getName()) {
            case "getMetaData" -> meta;
            case "createStatement" -> proxy(Statement.class, (p2, m2, a2) -> {
                if (m2.getName().equals("execute")) {
                    String sql = (String) a2[0];
                    if (f.fallaSiContiene != null && sql.contains(f.fallaSiContiene)) {
                        throw new java.sql.SQLException("falla simulada");
                    }
                    f.sentencias.add(sql);
                }
                return m2.getReturnType() == boolean.class ? Boolean.FALSE : null;
            });
            case "prepareStatement" -> {
                String sql = (String) a[0];
                List<Object> params = new ArrayList<>();
                yield proxy(java.sql.PreparedStatement.class, (p2, m2, a2) -> {
                    switch (m2.getName()) {
                        case "setString" -> { while (params.size() < (int) a2[0]) params.add(null); params.set((int) a2[0] - 1, a2[1]); }
                        case "executeQuery" -> {
                            String h = f.huellas.get((String) params.get(0));
                            return resultado(h != null, h);
                        }
                        case "executeUpdate" -> {
                            f.huellas.put((String) params.get(0), (String) params.get(1));
                            return 1;
                        }
                        default -> { }
                    }
                    return m2.getReturnType() == boolean.class ? Boolean.FALSE : (m2.getReturnType() == int.class ? (Object) 0 : null);
                });
            }
            case "close" -> null;
            default -> m.getReturnType() == boolean.class ? Boolean.FALSE : null;
        });
    }

    @Test
    void elIndiceEmpaquetadoExisteYSusScriptsSeLeen() throws Exception {
        List<String> nombres = MigracionesBD.scriptsEmpaquetados();
        assertFalse(nombres.isEmpty());
        for (String n : nombres) {
            assertFalse(MigracionesBD.leerScript(n).isBlank(), n);
        }
    }

    @Test
    void laHuellaEsEstableYSensibleAlTexto() {
        assertEquals(64, MigracionesBD.huella("a").length());
        assertEquals(MigracionesBD.huella("a"), MigracionesBD.huella("a"));
        assertFalse(MigracionesBD.huella("a").equals(MigracionesBD.huella("b")));
    }

    @Test
    void sinTablaUsuariosNoAplicaNada() throws Exception {
        Falsa f = new Falsa();
        f.hayUsuarios = false;
        MigracionesBD.Resultado r = MigracionesBD.aplicarPendientes(conexion(f));
        assertFalse(r.baseInicialPresente());
        assertTrue(r.aplicadas().isEmpty());
        assertTrue(f.sentencias.isEmpty());
    }

    @Test
    void aplicaTodoUnaVezYLaSegundaVezSeSalta() throws Exception {
        Falsa f = new Falsa();
        int total = MigracionesBD.scriptsEmpaquetados().size();
        MigracionesBD.Resultado r1 = MigracionesBD.aplicarPendientes(conexion(f));
        assertTrue(r1.baseInicialPresente());
        assertEquals(total, r1.aplicadas().size(), r1.errores().toString());
        assertTrue(f.sentencias.stream().anyMatch(s -> s.contains("schema_migraciones")));
        MigracionesBD.Resultado r2 = MigracionesBD.aplicarPendientes(conexion(f));
        assertTrue(r2.aplicadas().isEmpty());
        assertEquals(total, r2.yaAplicadas().size());
    }

    @Test
    void unaFallaSeRegistraYLasDemasContinuan() throws Exception {
        Falsa f = new Falsa();
        f.fallaSiContiene = "suscripcion_centro";
        MigracionesBD.Resultado r = MigracionesBD.aplicarPendientes(conexion(f));
        int total = MigracionesBD.scriptsEmpaquetados().size();
        assertEquals(1, r.errores().size(), r.errores().toString());
        assertTrue(r.errores().get(0).startsWith("fase_planes_servicio.sql"));
        assertEquals(total - 1, r.aplicadas().size());
        assertFalse(f.huellas.containsKey("fase_planes_servicio.sql"), "una migración fallida no se marca como aplicada");
    }
}
