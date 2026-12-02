package com.unev.sige.data;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.LongSupplier;

/** Caché pequeña con vencimiento y tope de tamaño, para no repetir consultas que casi nunca cambian. */
public final class CacheTTL<K, V> {

    private record Entrada<V>(V valor, long vence) { }

    private final Map<K, Entrada<V>> mapa = new ConcurrentHashMap<>();
    private final long ttlMs;
    private final int maximo;
    private final LongSupplier reloj;

    public CacheTTL(long ttlMs, int maximo) {
        this(ttlMs, maximo, System::currentTimeMillis);
    }

    CacheTTL(long ttlMs, int maximo, LongSupplier reloj) {
        if (ttlMs <= 0 || maximo <= 0) {
            throw new IllegalArgumentException("ttl y máximo deben ser positivos");
        }
        this.ttlMs = ttlMs;
        this.maximo = maximo;
        this.reloj = reloj;
    }

    /** Devuelve el valor guardado o lo calcula con {@code cargador}. Un valor null no se guarda. */
    public V obtener(K clave, Function<K, V> cargador) {
        long ahora = reloj.getAsLong();
        Entrada<V> e = mapa.get(clave);
        if (e != null && e.vence() > ahora) {
            return e.valor();
        }
        V nuevo = cargador.apply(clave);
        if (nuevo != null) {
            if (mapa.size() >= maximo) {
                mapa.entrySet().removeIf(x -> x.getValue().vence() <= ahora);
                if (mapa.size() >= maximo) {
                    mapa.clear();
                }
            }
            mapa.put(clave, new Entrada<>(nuevo, ahora + ttlMs));
        } else {
            mapa.remove(clave);
        }
        return nuevo;
    }

    /** Valor vigente o null si no hay o ya venció. No calcula nada. */
    public V leer(K clave) {
        Entrada<V> e = mapa.get(clave);
        return e != null && e.vence() > reloj.getAsLong() ? e.valor() : null;
    }

    public void guardar(K clave, V valor) {
        obtener(clave, k -> valor);
    }

    public void invalidar(K clave) {
        mapa.remove(clave);
    }

    public void vaciar() {
        mapa.clear();
    }

    public int tamano() {
        return mapa.size();
    }
}
