package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class UrlJdbcTest {

    @Test
    void agregaLosTiemposSiFaltan() {
        assertEquals("jdbc:mysql://h/db?connectTimeout=10000&socketTimeout=60000",
                UrlJdbc.conTiempos("jdbc:mysql://h/db"));
        assertEquals("jdbc:mysql://h/db?ssl=true&connectTimeout=10000&socketTimeout=60000",
                UrlJdbc.conTiempos("jdbc:mysql://h/db?ssl=true"));
    }

    @Test
    void respetaLosTiemposDelUsuario() {
        String url = "jdbc:mysql://h/db?connectTimeout=500&SOCKETTIMEOUT=900";
        assertEquals(url, UrlJdbc.conTiempos(url));
    }

    @Test
    void noTocaOtrasUrls() {
        assertEquals("jdbc:h2:mem:x", UrlJdbc.conTiempos("jdbc:h2:mem:x"));
        assertNull(UrlJdbc.conTiempos(null));
    }
}
