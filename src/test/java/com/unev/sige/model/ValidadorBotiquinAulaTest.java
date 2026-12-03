package com.unev.sige.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ValidadorBotiquinAulaTest {

    @Test
    void apruebaBotiquinCompletoYVigente() {
        var bot = new ValidadorBotiquinAula.InspeccionBotiquin(
                "BOT-2026-0001", "Aula 102", LocalDate.of(2026, 11, 1),
                LocalDate.of(2027, 6, 1), true, true);
        assertTrue(ValidadorBotiquinAula.evaluar(bot, LocalDate.of(2026, 12, 2)).apto());
    }

    @Test
    void rechazaBotiquinConInsumosVencidos() {
        var bot = new ValidadorBotiquinAula.InspeccionBotiquin(
                "BOT-2026-0002", "Aula 102", LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 10, 1), true, true);
        assertFalse(ValidadorBotiquinAula.evaluar(bot, LocalDate.of(2026, 12, 2)).apto());
    }
}
