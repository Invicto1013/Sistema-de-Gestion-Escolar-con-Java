package com.unev.sige.web;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import org.junit.jupiter.api.Test;

class CompresionWebTest {

    @Test
    void detectaGzipEnAcceptEncoding() {
        assertTrue(CompresionWeb.aceptaGzip("gzip, deflate, br"));
        assertTrue(CompresionWeb.aceptaGzip("GZIP"));
        assertFalse(CompresionWeb.aceptaGzip("gzip;q=0"));
        assertFalse(CompresionWeb.aceptaGzip("identity"));
        assertFalse(CompresionWeb.aceptaGzip(null));
    }

    @Test
    void soloComprimeTextoGrande() {
        assertTrue(CompresionWeb.conviene("gzip", "text/html; charset=utf-8", 5000));
        assertTrue(CompresionWeb.conviene("gzip", "application/json", 5000));
        assertFalse(CompresionWeb.conviene("gzip", "text/html", 100));
        assertFalse(CompresionWeb.conviene("gzip", "image/png", 50000));
        assertFalse(CompresionWeb.conviene(null, "text/html", 50000));
    }

    @Test
    void comprimirEsReversible() throws Exception {
        byte[] original = "SIGE ".repeat(2000).getBytes(StandardCharsets.UTF_8);
        byte[] zip = CompresionWeb.comprimir(original);
        assertTrue(zip.length < original.length / 4);
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(zip))) {
            assertArrayEquals(original, in.readAllBytes());
        }
        assertEquals(1024, CompresionWeb.MINIMO_BYTES);
    }
}
