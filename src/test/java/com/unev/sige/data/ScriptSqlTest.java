package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ScriptSqlTest {

    @Test
    void separaPorPuntoYComa() {
        assertEquals(List.of("CREATE TABLE a (id INT)", "INSERT INTO a VALUES (1)"),
                ScriptSql.dividir("CREATE TABLE a (id INT);\nINSERT INTO a VALUES (1);"));
    }

    @Test
    void ignoraComentariosYUse() {
        String s = "-- hola\nUSE sige;\n# otro\n/* bloque ; con punto y coma */ SELECT 1;";
        assertEquals(List.of("SELECT 1"), ScriptSql.dividir(s));
    }

    @Test
    void respetaPuntoYComaDentroDeTextos() {
        List<String> r = ScriptSql.dividir("INSERT INTO t VALUES ('a;b', \"c;d\");SELECT 2");
        assertEquals(2, r.size());
        assertEquals("INSERT INTO t VALUES ('a;b', \"c;d\")", r.get(0));
        assertEquals("SELECT 2", r.get(1));
    }

    @Test
    void textoVacioNoDaSentencias() {
        assertEquals(List.of(), ScriptSql.dividir(" \n-- nada\n"));
    }
}
