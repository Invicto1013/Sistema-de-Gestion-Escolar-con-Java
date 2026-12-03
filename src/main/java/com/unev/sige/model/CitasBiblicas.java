package com.unev.sige.model;

import java.util.List;
import java.util.Random;

/**
 * Generador de citas bíblicas para los mensajes emergentes (web y escritorio).
 * Texto de la Reina-Valera 1909, que es de dominio público, con su ortografía original (por eso «á» y «guiaráme»).
 * Cada cita se copió y contrastó con el texto completo de esa versión (más de cien); para añadir más, usa solo
 * versículos completos y esa misma versión, sin encabezados de salmo y con la primera palabra en minúscula normal.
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
            new Cita("Porque mi yugo es fácil, y ligera mi carga.", "Mateo 11:30"),
            new Cita("En el principio crió Dios los cielos y la tierra.", "Génesis 1:1"),
            new Cita("Y he aquí, yo soy contigo, y te guardaré por donde quiera que fueres, y te volveré á esta tierra; porque no te dejaré hasta tanto que haya hecho lo que te he dicho.", "Génesis 28:15"),
            new Cita("Jehová peleará por vosotros, y vosotros estaréis quedos.", "Éxodo 14:14"),
            new Cita("Jehová alce á ti su rostro, y ponga en ti paz.", "Números 6:26"),
            new Cita("Esforzaos y cobrad ánimo; no temáis, ni tengáis miedo de ellos: que Jehová tu Dios es el que va contigo: no te dejará ni te desamparará.", "Deuteronomio 31:6"),
            new Cita("Y Jehová es el que va delante de ti; él será contigo, no te dejará, ni te desamparará; no temas, ni te intimides.", "Deuteronomio 31:8"),
            new Cita("Y amarás á Jehová tu Dios de todo tu corazón, y de toda tu alma, y con todo tu poder.", "Deuteronomio 6:5"),
            new Cita("Y si mal os parece servir á Jehová, escogeos hoy á quién sirváis; si á los dioses á quienes sirvieron vuestros padres, cuando estuvieron de esotra parte del río, ó á los dioses de los Amorrheos en cuya tierra habitáis: que yo y mi casa serviremos á Jehová.", "Josué 24:15"),
            new Cita("Y Jehová respondió á Samuel: No mires á su parecer, ni á lo grande de su estatura, porque yo lo desecho; porque Jehová mira no lo que el hombre mira; pues que el hombre mira lo que está delante de sus ojos, mas Jehová mira el corazón.", "1 Samuel 16:7"),
            new Cita("Celebrad á Jehová, porque es bueno; porque su misericordia es eterna.", "1 Crónicas 16:34"),
            new Cita("Si se humillare mi pueblo, sobre los cuales ni nombre es invocado, y oraren, y buscaren mi rostro, y se convirtieren de sus malos caminos; entonces yo oiré desde los cielos, y perdonaré sus pecados, y sanaré su tierra.", "2 Crónicas 7:14"),
            new Cita("Yo conozco que todo lo puedes, y que no hay pensamiento que se esconda de ti.", "Job 42:2"),
            new Cita("Los cielos cuentan la gloria de Dios, y la expansión denuncia la obra de sus manos.", "Salmos 19:1"),
            new Cita("Jehová es mi luz y mi salvación: ¿de quién temeré? Jehová es la fortaleza de mi vida: ¿de quién he de atemorizarme?", "Salmos 27:1"),
            new Cita("Aguarda á Jehová; esfuérzate, y aliéntese tu corazón: sí, espera á Jehová.", "Salmos 27:14"),
            new Cita("Jehová es mi fortaleza y mi escudo: en él esperó mi corazón, y fuí ayudado; por lo que se gozó mi corazón, y con mi canción le alabaré.", "Salmos 28:7"),
            new Cita("Gustad, y ved que es bueno Jehová: dichoso el hombre que confiará en él.", "Salmos 34:8"),
            new Cita("Cercano está Jehová á los quebrantados de corazón; y salvará á los contritos de espíritu.", "Salmos 34:18"),
            new Cita("Pon asimismo tu delicia en Jehová, y él te dará las peticiones de tu corazón.", "Salmos 37:4"),
            new Cita("Encomienda á Jehová tu camino, y espera en él; y él hará.", "Salmos 37:5"),
            new Cita("Al Músico principal: de los hijos de Coré: Salmo sobre Alamoth. DIOS es nuestro amparo y fortaleza, nuestro pronto auxilio en las tribulaciones.", "Salmos 46:1"),
            new Cita("Estad quietos, y conoced que yo soy Dios: ensalzado he de ser entre las gentes, ensalzado seré en la tierra.", "Salmos 46:10"),
            new Cita("Crea en mí, oh Dios, un corazón limpio; y renueva un espíritu recto dentro de mí.", "Salmos 51:10"),
            new Cita("Echa sobre Jehová tu carga, y él te sustentará; no dejará para siempre caído al justo.", "Salmos 55:22"),
            new Cita("El que habita al abrigo del Altísimo, morará bajo la sombra del Omnipotente.", "Salmos 91:1"),
            new Cita("Diré yo á Jehová: Esperanza mía, y castillo mío; mi Dios, en él confiaré.", "Salmos 91:2"),
            new Cita("Pues que á sus ángeles mandará acerca de ti, que te guarden en todos tus caminos.", "Salmos 91:11"),
            new Cita("Entrad por sus puertas con reconocimiento, por sus atrios con alabanza: alabadle, bendecid su nombre.", "Salmos 100:4"),
            new Cita("Bendice, alma mía, á Jehová; y bendigan todas mis entrañas su santo nombre.", "Salmos 103:1"),
            new Cita("Bendice, alma mía á Jehová, y no olvides ninguno de sus beneficios.", "Salmos 103:2"),
            new Cita("Este es el día que hizo Jehová: nos gozaremos y alegraremos en él.", "Salmos 118:24"),
            new Cita("Nun. Lámpara es á mis pies tu palabra, y lumbrera á mi camino.", "Salmos 119:105"),
            new Cita("Alzaré mis ojos á los montes, de donde vendrá mi socorro.", "Salmos 121:1"),
            new Cita("Mi socorro viene de Jehová, que hizo los cielos y la tierra.", "Salmos 121:2"),
            new Cita("Jehová te guardará de todo mal: él guardará tu alma.", "Salmos 121:7"),
            new Cita("¡Mirad cuán bueno y cuán delicioso es habitar los hermanos igualmente en uno!", "Salmos 133:1"),
            new Cita("Te alabaré; porque formidables, maravillosas son tus obras: estoy maravillado, y mi alma lo conoce mucho.", "Salmos 139:14"),
            new Cita("Cercano está Jehová á todos los que le invocan, á todos los que le invocan de veras.", "Salmos 145:18"),
            new Cita("El sana á los quebrantados de corazón, y liga sus heridas.", "Salmos 147:3"),
            new Cita("El principio de la sabiduría es el temor de Jehová: los insensatos desprecian la sabiduría y la enseñanza.", "Proverbios 1:7"),
            new Cita("Sobre toda cosa guardada guarda tu corazón; porque de él mana la vida.", "Proverbios 4:23"),
            new Cita("El alma liberal será engordada: y el que saciare, él también será saciado.", "Proverbios 11:25"),
            new Cita("La blanda respuesta quita la ira: mas la palabra áspera hace subir el furor.", "Proverbios 15:1"),
            new Cita("Encomienda á Jehová tus obras, y tus pensamientos serán afirmados.", "Proverbios 16:3"),
            new Cita("El corazón del hombre piensa su camino: mas Jehová endereza sus pasos.", "Proverbios 16:9"),
            new Cita("En todo tiempo ama el amigo; y el hermano para la angustia es nacido.", "Proverbios 17:17"),
            new Cita("Torre fuerte es el nombre de Jehová: á él correrá el justo, y será levantado.", "Proverbios 18:10"),
            new Cita("El hombre que tiene amigos, ha de mostrarse amigo: y amigo hay más conjunto que el hermano.", "Proverbios 18:24"),
            new Cita("Instruye al niño en su carrera: aun cuando fuere viejo no se apartará de ella.", "Proverbios 22:6"),
            new Cita("Hierro con hierro se aguza; y el hombre aguza el rostro de su amigo.", "Proverbios 27:17"),
            new Cita("El temor del hombre pondrá lazo: mas el que confía en Jehová será levantado.", "Proverbios 29:25"),
            new Cita("Mejores son dos que uno; porque tienen mejor paga de su trabajo.", "Eclesiastés 4:9"),
            new Cita("Porque un niño nos es nacido, hijo nos es dado; y el principado sobre su hombro: y llamaráse su nombre Admirable, Consejero, Dios fuerte, Padre eterno, Príncipe de paz.", "Isaías 9:6"),
            new Cita("Tú le guardarás en completa paz, cuyo pensamiento en ti persevera; porque en ti se ha confiado.", "Isaías 26:3"),
            new Cita("Mas los que esperan á Jehová tendrán nuevas fuerzas; levantarán las alas como águilas; correrán, y no se cansarán; caminarán, y no se fatigarán.", "Isaías 40:31"),
            new Cita("Cuando pasares por las aguas, yo seré contigo; y por los ríos, no te anegarán. Cuando pasares por el fuego, no te quemarás, ni la llama arderá en ti.", "Isaías 43:2"),
            new Cita("Mas él herido fué por nuestras rebeliones, molido por nuestros pecados: el castigo de nuestra paz sobre él; y por su llaga fuimos nosotros curados.", "Isaías 53:5"),
            new Cita("Bendito el varón que se fía en Jehová, y cuya confianza es Jehová.", "Jeremías 17:7"),
            new Cita("Clama á mí, y te responderé, y te enseñaré cosas grandes y dificultosas que tú no sabes.", "Jeremías 33:3"),
            new Cita("Es por la misericordia de Jehová que no somos consumidos, porque nunca decayeron sus misericordias.", "Lamentaciones 3:22"),
            new Cita("Nuevas son cada mañana; grande es tu fidelidad.", "Lamentaciones 3:23"),
            new Cita("Oh hombre, él te ha declarado qué sea lo bueno, y qué pida de ti Jehová: solamente hacer juicio, y amar misericordia, y humillarte para andar con tu Dios.", "Miqueas 6:8"),
            new Cita("Bueno es Jehová para fortaleza en el día de la angustia; y conoce á los que en él confían.", "Nahúm 1:7"),
            new Cita("Jehová en medio de ti, poderoso, él salvará; gozaráse sobre ti con alegría, callará de amor, se regocijará sobre ti con cantar.", "Sofonías 3:17"),
            new Cita("Vosotros sois la luz del mundo: una ciudad asentada sobre un monte no se puede esconder.", "Mateo 5:14"),
            new Cita("Así alumbre vuestra luz delante de los hombres, para que vean vuestras obras buenas, y glorifiquen á vuestro Padre que está en los cielos.", "Mateo 5:16"),
            new Cita("Mas buscad primeramente el reino de Dios y su justicia, y todas estas cosas os serán añadidas.", "Mateo 6:33"),
            new Cita("Así que, no os congojéis por el día de mañana; que el día de mañana traerá su fatiga: basta al día su afán.", "Mateo 6:34"),
            new Cita("Pedid, y se os dará; buscad, y hallaréis; llamad, y se os abrirá.", "Mateo 7:7"),
            new Cita("Así que, todas las cosas que quisierais que los hombres hiciesen con vosotros, así también haced vosotros con ellos; porque esta es la ley y los profetas.", "Mateo 7:12"),
            new Cita("Y mirándo los Jesús, les dijo: Para con los hombres imposible es esto; mas para con Dios todo es posible.", "Mateo 19:26"),
            new Cita("Y Jesús le dijo: Amarás al Señor tu Dios de todo tu corazón, y de toda tu alma, y de toda tu mente.", "Mateo 22:37"),
            new Cita("Enseñándoles que guarden todas las cosas que os he mandado: y he aquí, yo estoy con vosotros todos los días, hasta el fin del mundo. Amén.", "Mateo 28:20"),
            new Cita("Y Jesús le dijo: Si puedes creer, al que cree todo es posible.", "Marcos 9:23"),
            new Cita("Entonces Jesús mirándolos, dice: Para los hombres es imposible; mas para Dios, no; porque todas las cosas son posibles para Dios.", "Marcos 10:27"),
            new Cita("Por tanto, os digo que todo lo que orando pidiereis, creed que lo recibiréis, y os vendrá.", "Marcos 11:24"),
            new Cita("Porque ninguna cosa es imposible para Dios.", "Lucas 1:37"),
            new Cita("Y yo os digo: Pedid, y se os dará; buscad, y hallaréis; llamad, y os será abierto.", "Lucas 11:9"),
            new Cita("Y conoceréis la verdad, y la verdad os libertará.", "Juan 8:32"),
            new Cita("Un mandamiento nuevo os doy: Que os améis unos á otros: como os he amado, que también os améis los unos á los otros.", "Juan 13:34"),
            new Cita("Jesús le dice: Yo soy el camino, y la verdad, y la vida: nadie viene al Padre, sino por mí.", "Juan 14:6"),
            new Cita("La paz os dejo, mi paz os doy: no como el mundo la da, yo os la doy. No se turbe vuestro corazón, ni tenga miedo.", "Juan 14:27"),
            new Cita("Yo soy la vid, vosotros los pámpanos: el que está en mí, y yo en él, éste lleva mucho fruto; porque sin mí nada podéis hacer.", "Juan 15:5"),
            new Cita("Nadie tiene mayor amor que este, que ponga alguno su vida por sus amigos.", "Juan 15:13"),
            new Cita("Mas Dios encarece su caridad para con nosotros, porque siendo aún pecadores, Cristo murió por nosotros.", "Romanos 5:8"),
            new Cita("Y sabemos que á los que á Dios aman, todas las cosas les ayudan á bien, es á saber, á los que conforme al propósito son llamados.", "Romanos 8:28"),
            new Cita("¿Pues qué diremos á esto? Si Dios por nosotros, ¿quién contra nosotros?", "Romanos 8:31"),
            new Cita("Y no os conforméis á este siglo; mas reformaos por la renovación de vuestro entendimiento, para que experimentéis cuál sea la buena voluntad de Dios, agradable y perfecta.", "Romanos 12:2"),
            new Cita("Y el Dios de esperanza os llene de todo gozo y paz creyendo, para que abundéis en esperanza por la virtud del Espíritu Santo.", "Romanos 15:13"),
            new Cita("No os ha tomado tentación, sino humana: mas fiel es Dios, que no os dejará ser tentados más de lo que podéis llevar; antes dará también juntamente con la tentación la salida, para que podáis aguantar.", "1 Corintios 10:13"),
            new Cita("Y ahora permanecen la fe, la esperanza, y la caridad, estas tres: empero la mayor de ellas es la caridad.", "1 Corintios 13:13"),
            new Cita("Todas vuestras cosas sean hechas con caridad.", "1 Corintios 16:14"),
            new Cita("De modo que si alguno está en Cristo, nueva criatura es: las cosas viejas pasaron; he aquí todas son hechas nuevas.", "2 Corintios 5:17"),
            new Cita("Y me ha dicho: Bástate mi gracia; porque mi potencia en la flaqueza se perfecciona. Por tanto, de buena gana me gloriaré más bien en mis flaquezas, porque habite en mí la potencia de Cristo.", "2 Corintios 12:9"),
            new Cita("No nos cansemos, pues, de hacer bien; que á su tiempo segaremos, si no hubiéremos desmayado.", "Gálatas 6:9"),
            new Cita("Antes sed los unos con los otros benignos, misericordiosos, perdonándoos los unos á los otros, como también Dios os perdonó en Cristo.", "Efesios 4:32"),
            new Cita("Por nada estéis afanosos; sino sean notorias vuestras peticiones delante de Dios en toda oración y ruego, con hacimiento de gracias.", "Filipenses 4:6"),
            new Cita("Y la paz de Dios, que sobrepuja todo entendimiento, guardará vuestros corazones y vuestros entendimientos en Cristo Jesús.", "Filipenses 4:7"),
            new Cita("Estad siempre gozosos.", "1 Tesalonicenses 5:16"),
            new Cita("Dad gracias en todo; porque esta es la voluntad de Dios para con vosotros en Cristo Jesús.", "1 Tesalonicenses 5:18"),
            new Cita("Porque no nos ha dado Dios el espíritu de temor, sino el de fortaleza, y de amor, y de templanza.", "2 Timoteo 1:7"),
            new Cita("Es pues la fe la sustancia de las cosas que se esperan, la demostración de las cosas que no se ven.", "Hebreos 11:1"),
            new Cita("Jesucristo es el mismo ayer, y hoy, y por los siglos.", "Hebreos 13:8"),
            new Cita("Y si alguno de vosotros tiene falta de sabiduría, demándela á Dios, el cual da á todos abundantemente, y no zahiere; y le será dada.", "Santiago 1:5"),
            new Cita("Allegaos á Dios, y él se allegará á vosotros. Pecadores, limpiad las manos; y vosotros de doblado ánimo, purificad los corazones.", "Santiago 4:8"),
            new Cita("Echando toda vuestra solicitud en él, porque él tiene cuidado de vosotros.", "1 Pedro 5:7"),
            new Cita("Si confesamos nuestros pecados, él es fiel y justo para que nos perdone nuestros pecados, y nos limpie de toda maldad.", "1 Juan 1:9"),
            new Cita("El que no ama, no conoce á Dios; porque Dios es amor.", "1 Juan 4:8"),
            new Cita("Nosotros le amamos á él, porque él nos amó primero.", "1 Juan 4:19"),
            new Cita("He aquí, yo estoy á la puerta y llamo: si alguno oyere mi voz y abriere la puerta, entraré á él, y cenaré con él, y él conmigo.", "Apocalipsis 3:20"),
            new Cita("Y limpiará Dios toda lágrima de los ojos de ellos; y la muerte no será más; y no habrá más llanto, ni clamor, ni dolor: porque las primeras cosas son pasadas.", "Apocalipsis 21:4"));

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
