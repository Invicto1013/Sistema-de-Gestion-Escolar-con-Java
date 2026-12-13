package com.unev.sige.data;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class AdaptadorSqlLocalTest {

    @Test
    void quitaOpcionesDeMotorYSesion() {
        assertTrue(AdaptadorSqlLocal.adaptar("SET NAMES utf8mb4").isEmpty());
        assertTrue(AdaptadorSqlLocal.adaptar("USE sige_db").isEmpty());
        assertTrue(AdaptadorSqlLocal.adaptar("LOCK TABLES x WRITE").isEmpty());
        assertTrue(AdaptadorSqlLocal.adaptar("ALTER TABLE x DISABLE KEYS").isEmpty());
        String r = AdaptadorSqlLocal.adaptar("CREATE TABLE t (id INT UNSIGNED NOT NULL AUTO_INCREMENT, PRIMARY KEY (id)) "
                + "ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci").orElseThrow();
        assertEquals("CREATE TABLE t (id INT NOT NULL AUTO_INCREMENT, PRIMARY KEY (id))", r);
    }

    @Test
    void conviertePreparadasEnElAlterDirecto() {
        String set = "SET @ddl = IF(@e=0,\n 'ALTER TABLE secciones ADD COLUMN id_grado INT NULL', 'SELECT 1')";
        assertEquals("ALTER TABLE secciones ADD COLUMN id_grado INT NULL", AdaptadorSqlLocal.adaptar(set).orElseThrow());
        assertTrue(AdaptadorSqlLocal.adaptar("PREPARE s FROM @ddl").isEmpty());
        assertTrue(AdaptadorSqlLocal.adaptar("EXECUTE s").isEmpty());
        assertTrue(AdaptadorSqlLocal.adaptar("DEALLOCATE PREPARE s").isEmpty());
    }

    @Test
    void prefijaLosIndicesConLaTabla() {
        String r = AdaptadorSqlLocal.adaptar("CREATE TABLE padres (id INT, PRIMARY KEY (id), KEY `id_usuario` (id), "
                + "UNIQUE KEY uk_x (id), CONSTRAINT c FOREIGN KEY (id) REFERENCES u (id))").orElseThrow();
        assertTrue(r.contains("KEY `padres_id_usuario` (id)"));
        assertTrue(r.contains("UNIQUE KEY `padres_uk_x` (id)"));
        assertTrue(r.contains("PRIMARY KEY (id)"));
        assertTrue(r.contains("FOREIGN KEY (id)"));
    }

    @Test
    void noTocaLosDatos() {
        String ins = "INSERT INTO t VALUES (1,'ENGINE=InnoDB UNSIGNED')";
        assertEquals(ins, AdaptadorSqlLocal.adaptar(ins).orElseThrow());
    }

    @Test
    void elEsquemaCompletoSeAdaptaSinSentenciasDeSesion() throws Exception {
        List<String> l = AdaptadorSqlLocal.adaptarScript(MigracionesBD.leerScript(ModoLocal.SCRIPT));
        assertTrue(l.size() > 30);
        assertTrue(l.stream().noneMatch(s -> s.toUpperCase().contains("ENGINE=")));
        assertTrue(l.stream().noneMatch(s -> s.regionMatches(true, 0, "SET ", 0, 4)));
    }
}
