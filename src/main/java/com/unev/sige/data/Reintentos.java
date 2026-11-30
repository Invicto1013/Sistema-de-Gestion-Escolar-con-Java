package com.unev.sige.data;

import java.sql.SQLException;
import java.sql.SQLRecoverableException;
import java.sql.SQLTransientException;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

/**
 * Repite una operación unas pocas veces con espera creciente. Sirve cuando la base está "despertando"
 * (Aiven o TiDB Cloud pueden apagarse por inactividad) y el primer intento falla solo por tiempo.
 */
public final class Reintentos {

    /** Pausa entre intentos; se reemplaza en las pruebas para no esperar de verdad. */
    @FunctionalInterface
    public interface Pausa {
        void dormir(long milisegundos) throws InterruptedException;
    }

    private Reintentos() { }

    public static <T> T ejecutar(Callable<T> operacion, int intentos, long esperaInicialMs,
                                 Predicate<Exception> reintentable, Pausa pausa) throws Exception {
        if (intentos < 1) {
            throw new IllegalArgumentException("intentos debe ser al menos 1");
        }
        long espera = Math.max(0, esperaInicialMs);
        Exception ultimo = null;
        for (int i = 1; i <= intentos; i++) {
            try {
                return operacion.call();
            } catch (Exception e) {
                ultimo = e;
                if (i == intentos || !reintentable.test(e)) {
                    throw e;
                }
                try {
                    pausa.dormir(espera);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
                espera = Math.min(espera * 2, 10_000);
            }
        }
        throw ultimo;
    }

    /** Falla pasajera de conexión: vale la pena intentar otra vez. Credenciales o sintaxis incorrectas, no. */
    public static boolean esFallaTransitoria(Exception e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SQLTransientException || t instanceof SQLRecoverableException) {
                return true;
            }
            if (t instanceof SQLException sql) {
                String estado = sql.getSQLState();
                if (estado != null && estado.startsWith("08")) {
                    return true;
                }
            }
            String m = t.getMessage();
            if (m != null && (m.contains("Communications link failure") || m.contains("Connection is not available"))) {
                return true;
            }
        }
        return false;
    }
}
