package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DiagnosticoTest {

    @Test
    void formateaTamanos() {
        assertEquals("512 B", Diagnostico.formatoBytes(512));
        assertTrue(Diagnostico.formatoBytes(1536).contains("KB"));
        assertTrue(Diagnostico.formatoBytes(5L * 1024 * 1024).contains("MB"));
    }
}
