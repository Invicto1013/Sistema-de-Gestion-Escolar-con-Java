package com.unev.sige.model;

import java.util.List;
import java.util.Random;

/**
 * Generador de citas bíblicas para los mensajes emergentes (web y escritorio).
 * Texto de la Reina-Valera 1909, que es de dominio público, con su ortografía original (por eso «á» y «guiaráme»).
 * Cada cita se contrastó con el texto de esa versión; para añadir más, usa solo versículos completos y esa misma versión.
 */
public final class CitasBiblicas {

    /** Segundos que un mensaje emergente permanece visible antes de desaparecer solo. */
    public static final int SEGUNDOS_VISIBLE = 10;
    public static final String VERSION = "Reina-Valera 1909";

    /** Una cita: el versículo y su referencia (por ejemplo «Salmos 23:1»). */
    public record Cita(String texto, String referencia) {
        /** Texto listo para mostrar: «versículo» — referencia (versión). */
        public String enUnaLinea() {
            return "«" + texto + "» — " + referencia + " (" + VERSION + ")";
        }
    }

    private static final List<Cita> TODAS = List.of(
            new Cita("Jehová es mi pastor; nada me faltará.", "Salmos 23:1"),
            new Cita("En lugares de delicados pastos me hará yacer: junto á aguas de reposo me pastoreará.", "Salmos 23:2"),
            new Cita("Confortará mi alma; guiaráme por sendas de justicia por amor de su nombre.", "Salmos 23:3"),
            new Cita("Porque de tal manera amó Dios al mundo, que ha dado á su Hijo unigénito, para que todo aquel que en él cree, no se pierda, mas tenga vida eterna.", "Juan 3:16"),
            new Cita("Porque no envió Dios á su Hijo al mundo para que condene al mundo, mas para que el mundo sea salvo por él.", "Juan 3:17"),
            new Cita("Fíate de Jehová de todo tu corazón, y no estribes en tu prudencia.", "Proverbios 3:5"),
            new Cita("Reconócelo en todos tus caminos, y él enderezará tus veredas.", "Proverbios 3:6"),
            new Cita("Todo lo puedo en Cristo que me fortalece.", "Filipenses 4:13"),
            new Cita("El libro de aquesta ley nunca se apartará de tu boca: antes de día y de noche meditarás en él, para que guardes y hagas conforme á todo lo que en él está escrito: porque entonces harás prosperar tu camino, y todo te saldrá bien.", "Josué 1:8"),
            new Cita("Mira que te mando que te esfuerces y seas valiente: no temas ni desmayes, porque Jehová tu Dios será contigo en donde quiera que fueres.", "Josué 1:9"),
            new Cita("No temas, que yo soy contigo; no desmayes, que yo soy tu Dios que te esfuerzo: siempre te ayudaré, siempre te sustentaré con la diestra de mi justicia.", "Isaías 41:10"),
            new Cita("Porque yo Jehová soy tu Dios, que te ase de tu mano derecha, y te dice: No temas, yo te ayudé.", "Isaías 41:13"),
            new Cita("Porque yo sé los pensamientos que tengo acerca de vosotros, dice Jehová, pensamientos de paz, y no de mal, para daros el fin que esperáis.", "Jeremías 29:11"),
            new Cita("Venid á mí todos los que estáis trabajados y cargados, que yo os haré descansar.", "Mateo 11:28"),
            new Cita("Llevad mi yugo sobre vosotros, y aprended de mí, que soy manso y humilde de corazón; y hallaréis descanso para vuestras almas.", "Mateo 11:29"),
            new Cita("Porque mi yugo es fácil, y ligera mi carga.", "Mateo 11:30"));

    private CitasBiblicas() { }

    /** Todas las citas disponibles (lista inmutable). */
    public static List<Cita> todas() {
        return TODAS;
    }

    /** Una cita al azar. */
    public static Cita aleatoria(Random azar) {
        return TODAS.get(azar.nextInt(TODAS.size()));
    }

    /** Una cita al azar distinta de la anterior (si {@code anterior} es {@code null}, cualquiera). */
    public static Cita aleatoriaDistinta(Random azar, Cita anterior) {
        if (anterior == null || TODAS.size() < 2) return aleatoria(azar);
        Cita c;
        do {
            c = aleatoria(azar);
        } while (c.equals(anterior));
        return c;
    }
}
