package com.example.data

import java.util.Calendar

data class SantoralEntry(
    val monthZeroBased: Int, // 0 = Enero .. 11 = Diciembre
    val dayOfMonth: Int,
    val primaryName: String,
    val secondaryNames: String = "",
    val isMajorMexicoFeast: Boolean = false,
    val feastBadge: String = ""
) {
    val fullDisplay: String
        get() = if (secondaryNames.isNotBlank()) "$primaryName · $secondaryNames" else primaryName
}

/**
 * Curated offline Santoral de México covering every day of the year (366 days including Feb 29)
 * plus major movable liturgical celebrations calculated dynamically for any year.
 */
object SantoralMexico {

    private data class FixedSaint(
        val name: String,
        val extra: String = "",
        val major: Boolean = false,
        val badge: String = ""
    )

    // Key format: (month 1..12) * 100 + (day 1..31)
    private val fixedSaints: Map<Int, FixedSaint> = mapOf(
        // Enero
        101 to FixedSaint("Santa María, Madre de Dios", "Año Nuevo", true, "Solemnidad"),
        102 to FixedSaint("San Basilio Magno", "San Gregorio Nacianceno"),
        103 to FixedSaint("Santísimo Nombre de Jesús", "Santa Genoveva"),
        104 to FixedSaint("Santa Isabel Ana Seton", "San Rigoberto"),
        105 to FixedSaint("San Juan Neumann", "San Telésforo"),
        106 to FixedSaint("Epifanía del Señor", "Día de los Reyes Magos", true, "Tradición MX"),
        107 to FixedSaint("San Raimundo de Peñafort", "San Luciano"),
        108 to FixedSaint("San Severino", "San Apolinario"),
        109 to FixedSaint("San Eulogio", "San Julián y Santa Basilisa"),
        110 to FixedSaint("San Guillermo de Bourges", "San Gonzalo"),
        111 to FixedSaint("San Higinio", "San Teodosio"),
        112 to FixedSaint("San Arcadio", "Santa Tatiana"),
        113 to FixedSaint("San Hilario de Poitiers", "Santa Verónica"),
        114 to FixedSaint("San Félix de Nola", "San Malaquías"),
        115 to FixedSaint("San Pablo Ermitaño", "San Mauro"),
        116 to FixedSaint("San Marcelo I", "San Fulgencio"),
        117 to FixedSaint("San Antonio Abad", "Bendición de animales"),
        118 to FixedSaint("Santa Prisca", "Santa Margarita de Hungría"),
        119 to FixedSaint("San Mario", "San Canuto"),
        120 to FixedSaint("San Sebastián", "San Fabián"),
        121 to FixedSaint("Santa Inés", "San Fructuoso"),
        122 to FixedSaint("San Vicente Mártir", "San Anastasio"),
        123 to FixedSaint("San Ildefonso", "San Emerenciana"),
        124 to FixedSaint("San Francisco de Sales", "Nuestra Señora de la Paz"),
        125 to FixedSaint("Conversión de San Pablo", "San Artemas"),
        126 to FixedSaint("San Timoteo y San Tito", "Santa Paula"),
        127 to FixedSaint("Santa Ángela Merici", "San Enrique de Ossó"),
        128 to FixedSaint("Santo Tomás de Aquino", "San Valero"),
        129 to FixedSaint("San Gildas", "San Pedro Nolasco"),
        130 to FixedSaint("Santa Jacinta de Mariscotti", "Santa Martina"),
        131 to FixedSaint("San Juan Bosco", "Santa Marcela"),

        // Febrero
        201 to FixedSaint("Santa Brígida", "San Cecilio"),
        202 to FixedSaint("Presentación del Señor", "Día de la Candelaria", true, "Tradición MX"),
        203 to FixedSaint("San Blas", "San Óscar"),
        204 to FixedSaint("San Gilberto", "San Andrés Corsini"),
        205 to FixedSaint("San Felipe de Jesús", "Santa Águeda · Protomártir de México", true, "Santo MX"),
        206 to FixedSaint("San Pablo Miki y compañeros", "Santa Dorotea"),
        207 to FixedSaint("San Ricardo", "San Moisés"),
        208 to FixedSaint("San Jerónimo Emiliani", "Santa Josefina Bakhita"),
        209 to FixedSaint("Santa Apolonia", "San Miguel Febres"),
        210 to FixedSaint("Santa Escolástica", "San Guillermo"),
        211 to FixedSaint("Nuestra Señora de Lourdes", "Jornada del Enfermo"),
        212 to FixedSaint("Santa Eulalia de Barcelona", "San Melecio"),
        213 to FixedSaint("San Benigno", "San Esteban de Lyon"),
        214 to FixedSaint("San Valentín", "San Cirilo y San Metodio"),
        215 to FixedSaint("San Claudio", "San Faustino"),
        216 to FixedSaint("Santa Juliana", "San Onésimo"),
        217 to FixedSaint("Los Siete Santos Fundadores", "San Rómulo"),
        218 to FixedSaint("San Simeón", "San Claudio de la Colombière"),
        219 to FixedSaint("San Álvaro de Córdoba", "San Gabino"),
        220 to FixedSaint("San Eleuterio", "San Francisco y Santa Jacinta Marto"),
        221 to FixedSaint("San Pedro Damián", "San Félix"),
        222 to FixedSaint("Cátedra de San Pedro", "Santa Margarita de Cortona"),
        223 to FixedSaint("San Policarpo", "San Lázaro"),
        224 to FixedSaint("San Modesto", "San Sergio"),
        225 to FixedSaint("San Sebastián de Aparicio", "San Cesáreo"),
        226 to FixedSaint("San Néstor", "San Alejandro"),
        227 to FixedSaint("San Gabriel de la Dolorosa", "San Leandro"),
        228 to FixedSaint("San Román", "San Hilario"),
        229 to FixedSaint("San Augusto", "San Osvaldo"),

        // Marzo
        301 to FixedSaint("San David", "San Rosendo"),
        302 to FixedSaint("San Lucio", "San Simplicio"),
        303 to FixedSaint("Santa Cunegunda", "San Emeterio"),
        304 to FixedSaint("San Casimiro", "San Humberto"),
        305 to FixedSaint("San Juan José de la Cruz", "San Eusebio"),
        306 to FixedSaint("Santa Coleta", "San Olegario"),
        307 to FixedSaint("Santa Perpetua y Santa Felicidad", "San Gaudioso"),
        308 to FixedSaint("San Juan de Dios", "San Félix"),
        309 to FixedSaint("Santa Francisca Romana", "Santo Domingo Savio"),
        310 to FixedSaint("San Macario", "Cuarenta Mártires de Sebaste"),
        311 to FixedSaint("San Eulogio de Córdoba", "San Constantino"),
        312 to FixedSaint("San Maximiliano", "San Inocencio"),
        313 to FixedSaint("San Rodrigo", "Santa Eufrasia"),
        314 to FixedSaint("Santa Matilde", "San Lázaro"),
        315 to FixedSaint("San Clemente María Hofbauer", "San Longinos"),
        316 to FixedSaint("San Heriberto", "San Abraham"),
        317 to FixedSaint("San Patricio", "Santa Gertrudis"),
        318 to FixedSaint("San Cirilo de Jerusalén", "San Salvador de Horta"),
        319 to FixedSaint("San José, Esposo de la Virgen María", "Patronazgo", true, "Solemnidad"),
        320 to FixedSaint("San Arquipo", "Santa Alejandra"),
        321 to FixedSaint("San Nicolás de Flüe", "Santa Fabiola"),
        322 to FixedSaint("San Bienvenido", "Santa Lea"),
        323 to FixedSaint("Santo Toribio de Mogrovejo", "San José Oriol"),
        324 to FixedSaint("Santa Catalina de Suecia", "San Óscar Romero"),
        325 to FixedSaint("Anunciación del Señor", "San Dimas", true, "Solemnidad"),
        326 to FixedSaint("San Braulio", "San Manuel"),
        327 to FixedSaint("San Ruperto", "San Alejandro"),
        328 to FixedSaint("San Castor", "San Esteban Harding"),
        329 to FixedSaint("San Eustasio", "San Jonás"),
        330 to FixedSaint("San Juan Clímaco", "San Segundo"),
        331 to FixedSaint("San Benjamín", "Santa Balbina"),

        // Abril
        401 to FixedSaint("San Hugo", "San Venancio"),
        402 to FixedSaint("San Francisco de Paula", "Santa María Egipciaca"),
        403 to FixedSaint("San Ricardo de Chichester", "San Sixto I"),
        404 to FixedSaint("San Isidoro de Sevilla", "San Benito el Negro"),
        405 to FixedSaint("San Vicente Ferrer", "Santa Irene"),
        406 to FixedSaint("San Marcelino", "San Celestino"),
        407 to FixedSaint("San Juan Bautista de la Salle", "San Jorge"),
        408 to FixedSaint("San Dionisio", "Santa Julia Billiart"),
        409 to FixedSaint("Santa Casilda", "San Demetrio"),
        410 to FixedSaint("San Ezequiel", "Santa Magdalena de Canossa"),
        411 to FixedSaint("San Estanislao", "Santa Gema Galgani"),
        412 to FixedSaint("San Julio I", "San Zenón"),
        413 to FixedSaint("San Martín I", "San Hermenegildo"),
        414 to FixedSaint("San Tiburcio", "San Telmo"),
        415 to FixedSaint("San Crescente", "Santa Anastasia"),
        416 to FixedSaint("Santa Bernardita Soubirous", "Santo Toribio"),
        417 to FixedSaint("San Aniceto", "San Esteban Harding"),
        418 to FixedSaint("San Eleuterio", "San Perfecto"),
        419 to FixedSaint("San León IX", "Santa Emma"),
        420 to FixedSaint("Santa Inés de Montepulciano", "San Marcelo"),
        421 to FixedSaint("San Anselmo", "San Conrado"),
        422 to FixedSaint("San Sotero y San Cayo", "San Leónidas"),
        423 to FixedSaint("San Jorge", "San Adalberto"),
        424 to FixedSaint("San Fidel de Sigmaringa", "Santa María Eufrasia"),
        425 to FixedSaint("San Marcos Evangelista", "San Aniano"),
        426 to FixedSaint("San Isidoro", "San Cleto y San Marcelino"),
        427 to FixedSaint("Santa Zita", "Nuestra Señora de Montserrat"),
        428 to FixedSaint("San Pedro Chanel", "San Luis María Grignion"),
        429 to FixedSaint("Santa Catalina de Siena", "San Hugo"),
        430 to FixedSaint("San Pío V", "Día del Niño (MX)"),

        // Mayo
        501 to FixedSaint("San José Obrero", "San Jeremías", true, "Festividad"),
        502 to FixedSaint("San Atanasio", "San Félix"),
        503 to FixedSaint("Santa Cruz", "San Felipe y Santiago Apóstoles", true, "Tradición MX"),
        504 to FixedSaint("San Florián", "Santa Mónica"),
        505 to FixedSaint("San Ángel", "San Máximo"),
        506 to FixedSaint("San Lucio", "Santo Domingo Savio"),
        507 to FixedSaint("Santa Flavia Domitila", "San Augusto"),
        508 to FixedSaint("San Víctor", "San Acacio"),
        509 to FixedSaint("San Pacomio", "San Gregorio Ostiense"),
        510 to FixedSaint("San Juan de Ávila", "Santa Antonina"),
        511 to FixedSaint("San Mamerto", "San Ignacio de Laconi"),
        512 to FixedSaint("San Pancracio", "San Nereo y San Aquileo"),
        513 to FixedSaint("Nuestra Señora de Fátima", "San Pedro Regalado", true, "Festividad"),
        514 to FixedSaint("San Matías Apóstol", "San Bonifacio"),
        515 to FixedSaint("San Isidro Labrador", "Día del Maestro (MX)", true, "Tradición MX"),
        516 to FixedSaint("San Juan Nepomuceno", "San Honorato"),
        517 to FixedSaint("San Pascual Bailón", "San Restituto"),
        518 to FixedSaint("San Juan I", "San Félix de Cantalicio"),
        519 to FixedSaint("San Ivo", "San Pedro Celestino"),
        520 to FixedSaint("San Bernardino de Siena", "Santa Lidia"),
        521 to FixedSaint("San Cristóbal Magallanes y comp.", "Mártires Mexicanos", true, "Santos MX"),
        522 to FixedSaint("Santa Rita de Casia", "Santa Julia"),
        523 to FixedSaint("San Desiderio", "San Juan Bautista de Rossi"),
        524 to FixedSaint("María Auxiliadora", "San Vicente de Lerins"),
        525 to FixedSaint("San Beda el Venerable", "San Gregorio VII"),
        526 to FixedSaint("San Felipe Neri", "Santa Mariana de Jesús"),
        527 to FixedSaint("San Agustín de Canterbury", "San Julio"),
        528 to FixedSaint("San Germán", "San Emilio"),
        529 to FixedSaint("San Pablo VI", "San Maximino"),
        530 to FixedSaint("San Fernando", "Santa Juana de Arco"),
        531 to FixedSaint("Visitación de la Virgen María", "Santa Petronila"),

        // Junio
        601 to FixedSaint("San Justino", "San Íñigo"),
        602 to FixedSaint("San Marcelino y San Pedro", "San Eugenio I"),
        603 to FixedSaint("San Carlos Lwanga y compañeros", "San Kevin"),
        604 to FixedSaint("San Francisco Caracciolo", "San Quirino"),
        605 to FixedSaint("San Bonifacio", "San Doroteo"),
        606 to FixedSaint("San Norberto", "San Marcelino Champagnat"),
        607 to FixedSaint("San Antonio María Gianelli", "San Roberto"),
        608 to FixedSaint("San Medardo", "San Guillermo"),
        609 to FixedSaint("San Efrén", "San Primo y San Feliciano"),
        610 to FixedSaint("San Landelino", "San Maurino"),
        611 to FixedSaint("San Bernabé Apóstol", "Santa Alicia"),
        612 to FixedSaint("San Juan de Sahagún", "San Onofre"),
        613 to FixedSaint("San Antonio de Padua", "San Trifilio", true, "Tradición MX"),
        614 to FixedSaint("San Eliseo", "San Valerio"),
        615 to FixedSaint("San Vito", "Santa Germana"),
        616 to FixedSaint("San Juan Francisco Regis", "San Aureliano"),
        617 to FixedSaint("San Gregorio Barbarigo", "San Rainero"),
        618 to FixedSaint("San Marcos y San Marceliano", "Santa Marina"),
        619 to FixedSaint("San Romualdo", "Santa Juliana Falconieri"),
        620 to FixedSaint("San Silverio", "San Héctor"),
        621 to FixedSaint("San Luis Gonzaga", "San Demetrio"),
        622 to FixedSaint("Santo Tomás Moro", "San Paulino de Nola"),
        623 to FixedSaint("San José Cafasso", "Santa Agripina"),
        624 to FixedSaint("Natividad de San Juan Bautista", "San Juan", true, "Festividad"),
        625 to FixedSaint("San Guillermo", "San Próspero"),
        626 to FixedSaint("San Josemaría Escrivá", "San Pelayo"),
        627 to FixedSaint("Nuestra Señora del Perpetuo Socorro", "San Cirilo"),
        628 to FixedSaint("San Ireneo", "San Paulo I"),
        629 to FixedSaint("San Pedro y San Pablo Apóstoles", "Día del Pontífice", true, "Solemnidad"),
        630 to FixedSaint("Protomártires de Roma", "San Marcial"),

        // Julio
        701 to FixedSaint("San Aarón", "San Junípero Serra"),
        702 to FixedSaint("San Bernardino Realino", "San Otón"),
        703 to FixedSaint("Santo Tomás Apóstol", "San Heliodoro"),
        704 to FixedSaint("Santa Isabel de Portugal", "Nuestra Señora del Refugio", true, "Advocación MX"),
        705 to FixedSaint("San Antonio María Zaccaría", "Santa Filomena"),
        706 to FixedSaint("Santa María Goretti", "San Rómulo"),
        707 to FixedSaint("San Fermín", "San Edda"),
        708 to FixedSaint("San Priscila", "San Adrián III"),
        709 to FixedSaint("San Agustín Zhao Rong y comp.", "Santa Verónica Giuliani"),
        710 to FixedSaint("San Cristóbal", "Santa Amalia"),
        711 to FixedSaint("San Benito Abad", "San Pío I"),
        712 to FixedSaint("San Juan Gualberto", "San Félix y San Nabor"),
        713 to FixedSaint("San Enrique", "Santa Teresa de los Andes"),
        714 to FixedSaint("San Camilo de Lelis", "San Francisco Solano"),
        715 to FixedSaint("San Buenaventura", "San Vladimiro"),
        716 to FixedSaint("Nuestra Señora del Carmen", "Virgen del Carmen", true, "Tradición MX"),
        717 to FixedSaint("San Alejo", "Santa Marcelina"),
        718 to FixedSaint("San Federico", "San Arnulfo"),
        719 to FixedSaint("San Vicente de Paúl (ant.)", "Santa Justa y Santa Rufina"),
        720 to FixedSaint("San Apolinar", "Santa Margarita"),
        721 to FixedSaint("San Lorenzo de Brindis", "San Daniel"),
        722 to FixedSaint("Santa María Magdalena", "San Platón"),
        723 to FixedSaint("Santa Brígida de Suecia", "San Ezequiel"),
        724 to FixedSaint("San Chárbel", "Santa Cristina"),
        725 to FixedSaint("Santiago Apóstol", "San Cristóbal", true, "Festividad"),
        726 to FixedSaint("San Joaquín y Santa Ana", "Abuelos de Jesús", true, "Festividad"),
        727 to FixedSaint("San Pantaleón", "Santa Natalia"),
        728 to FixedSaint("San Víctor I", "San Nazario y San Celso"),
        729 to FixedSaint("Santa Marta, María y Lázaro", "San Olaf"),
        730 to FixedSaint("San Pedro Crisólogo", "San Abdón y San Senén"),
        731 to FixedSaint("San Ignacio de Loyola", "San Fabio"),

        // Agosto
        801 to FixedSaint("San Alfonso María de Ligorio", "San Félix de Gerona"),
        802 to FixedSaint("San Eusebio de Vercelli", "Nuestra Señora de los Ángeles"),
        803 to FixedSaint("San Nicodemo", "Santa Lidia"),
        804 to FixedSaint("San Juan María Vianney", "Santo Cura de Ars"),
        805 to FixedSaint("Santa María de las Nieves", "San Abel"),
        806 to FixedSaint("Transfiguración del Señor", "San Justo y San Pastor", true, "Festividad"),
        807 to FixedSaint("San Cayetano", "San Sixto II"),
        808 to FixedSaint("Santo Domingo de Guzmán", "San Emiliano"),
        809 to FixedSaint("Santa Teresa Benedicta de la Cruz", "San Román"),
        810 to FixedSaint("San Lorenzo Diácono", "Santa Asteria"),
        811 to FixedSaint("Santa Clara de Asís", "Santa Susana"),
        812 to FixedSaint("Santa Juana Francisca de Chantal", "San Euplo"),
        813 to FixedSaint("San Ponciano y San Hipólito", "San Casiano"),
        814 to FixedSaint("San Maximiliano Kolbe", "San Eusebio"),
        815 to FixedSaint("Asunción de la Virgen María", "San Tarsicio", true, "Solemnidad"),
        816 to FixedSaint("San Roque", "San Esteban de Hungría"),
        817 to FixedSaint("San Jacinto", "Santa Beatriz de Silva"),
        818 to FixedSaint("Santa Elena", "San Agapito"),
        819 to FixedSaint("San Juan Eudes", "San Mariano"),
        820 to FixedSaint("San Bernardo de Claraval", "San Samuel"),
        821 to FixedSaint("San Pío X", "San Sidonio"),
        822 to FixedSaint("Santa María Reina", "San Timoteo"),
        823 to FixedSaint("Santa Rosa de Lima", "San Felipe Benicio"),
        824 to FixedSaint("San Bartolomé Apóstol", "Santa Emilia"),
        825 to FixedSaint("San Luis Rey", "San José de Calasanz"),
        826 to FixedSaint("San Ceferino", "Santa Teresa de Jesús Jornet"),
        827 to FixedSaint("Santa Mónica", "San Rufo"),
        828 to FixedSaint("San Agustín de Hipona", "Día del Abuelo (MX)", true, "Festividad"),
        829 to FixedSaint("Martirio de San Juan Bautista", "Santa Sabina"),
        830 to FixedSaint("San Félix", "Santa Gaudencia"),
        831 to FixedSaint("San Ramón Nonato", "San Aristides"),

        // Septiembre
        901 to FixedSaint("San Gil", "Nuestra Señora de los Remedios", true, "Advocación MX"),
        902 to FixedSaint("San Antolín", "San Esteban"),
        903 to FixedSaint("San Gregorio Magno", "San Marino"),
        904 to FixedSaint("Santa Rosalía", "San Moisés"),
        905 to FixedSaint("Santa Teresa de Calcuta", "San Victorino"),
        906 to FixedSaint("San Zacarías", "San Eleuterio"),
        907 to FixedSaint("Santa Regina", "San Clodoaldo"),
        908 to FixedSaint("Natividad de la Virgen María", "Virgen de Covadonga", true, "Festividad"),
        909 to FixedSaint("San Pedro Claver", "San Sergio"),
        910 to FixedSaint("San Nicolás de Tolentino", "San Nemesio"),
        911 to FixedSaint("San Jacinto y San Proto", "San Daniel"),
        912 to FixedSaint("Dulce Nombre de María", "San Guido"),
        913 to FixedSaint("San Juan Crisóstomo", "San Amado"),
        914 to FixedSaint("Exaltación de la Santa Cruz", "San Alberto"),
        915 to FixedSaint("Nuestra Señora de los Dolores", "San Nicomedes"),
        916 to FixedSaint("San Cornelio y San Cipriano", "Independencia de México"),
        917 to FixedSaint("San Roberto Belarmino", "Santa Hildegarda"),
        918 to FixedSaint("San José de Cupertino", "Santa Ricarda"),
        919 to FixedSaint("San Jenaro", "Santa Emilia"),
        920 to FixedSaint("San Andrés Kim Taegon y comp.", "San Eustaquio"),
        921 to FixedSaint("San Mateo Apóstol", "Santa Ifigenia"),
        922 to FixedSaint("San Mauricio", "San Silvano"),
        923 to FixedSaint("San Pío de Pietrelcina", "Santa Tecla"),
        924 to FixedSaint("Nuestra Señora de la Merced", "San Gerardo"),
        925 to FixedSaint("San Cleofás", "San Fermín"),
        926 to FixedSaint("San Cosme y San Damián", "San Nil"),
        927 to FixedSaint("San Vicente de Paúl", "San Adolfo"),
        928 to FixedSaint("San Wenceslao", "San Lorenzo Ruiz"),
        929 to FixedSaint("Santos Arcángeles Miguel, Gabriel y Rafael", "Festividad", true, "Festividad"),
        930 to FixedSaint("San Jerónimo", "Santa Sofía"),

        // Octubre
        1001 to FixedSaint("Santa Teresita del Niño Jesús", "San Remigio"),
        1002 to FixedSaint("Santos Ángeles Custodios", "San Leodegario"),
        1003 to FixedSaint("San Francisco de Borja", "San Gerardo"),
        1004 to FixedSaint("San Francisco de Asís", "Santa Aurea", true, "Tradición MX"),
        1005 to FixedSaint("Santa Faustina Kowalska", "San Plácido"),
        1006 to FixedSaint("San Bruno", "Santa Fe"),
        1007 to FixedSaint("Nuestra Señora del Rosario", "San Marcos I", true, "Festividad"),
        1008 to FixedSaint("Santa Pelagia", "San Simeón"),
        1009 to FixedSaint("San Dionisio y comp.", "San Juan Leonardi"),
        1010 to FixedSaint("San Daniel Comboni", "San Tomás de Villanueva"),
        1011 to FixedSaint("San Juan XXIII", "Santa Soledad"),
        1012 to FixedSaint("Nuestra Señora del Pilar", "San Félix"),
        1013 to FixedSaint("San Eduardo", "San Teófilo"),
        1014 to FixedSaint("San Calixto I", "Santa Fortunata"),
        1015 to FixedSaint("Santa Teresa de Jesús", "Santa Tecla"),
        1016 to FixedSaint("Santa Margarita María Alacoque", "Santa Eduviges"),
        1017 to FixedSaint("San Ignacio de Antioquía", "Santa Solange"),
        1018 to FixedSaint("San Lucas Evangelista", "San Justo"),
        1019 to FixedSaint("San Pedro de Alcántara", "San Pablo de la Cruz"),
        1020 to FixedSaint("Santa Irene", "San Artemio"),
        1021 to FixedSaint("Santa Úrsula", "San Hilarión"),
        1022 to FixedSaint("San Juan Pablo II", "Santa Salomé"),
        1023 to FixedSaint("San Juan de Capistrano", "San Ignacio"),
        1024 to FixedSaint("San Antonio María Claret", "San Rafael Arcángel (ant.)"),
        1025 to FixedSaint("San Crispín y San Crispiniano", "San Bernardo"),
        1026 to FixedSaint("San Evaristo", "San Luciano"),
        1027 to FixedSaint("San Frumencio", "Santa Sabina"),
        1028 to FixedSaint("San Judas Tadeo y San Simón", "Gran devoción en México", true, "Tradición MX"),
        1029 to FixedSaint("San Narciso", "San Feliciano"),
        1030 to FixedSaint("San Alonso Rodríguez", "San Claudio"),
        1031 to FixedSaint("San Quintín", "San Wolfgang"),

        // Noviembre
        1101 to FixedSaint("Todos los Santos", "Día de los Angelitos", true, "Solemnidad"),
        1102 to FixedSaint("Fieles Difuntos", "Día de Muertos (México)", true, "Tradición MX"),
        1103 to FixedSaint("San Martín de Porres", "Santa Silvia"),
        1104 to FixedSaint("San Carlos Borromeo", "San Vidal"),
        1105 to FixedSaint("Santa Isabel y San Zacarías", "Santa Ángela de la Cruz"),
        1106 to FixedSaint("San Leonardo", "San Félix"),
        1107 to FixedSaint("San Ernesto", "San Vilibrordo"),
        1108 to FixedSaint("San Godofredo", "Santa Adeodato"),
        1109 to FixedSaint("Dedicación de la Basílica de Letrán", "San Teodoro"),
        1110 to FixedSaint("San León Magno", "San Andrés Avelino"),
        1111 to FixedSaint("San Martín de Tours", "San Bartolomé"),
        1112 to FixedSaint("San Josafat", "San Diego de Alcalá"),
        1113 to FixedSaint("San Diego de Alcalá", "San Leandro"),
        1114 to FixedSaint("San José Pignatelli", "San Serapio"),
        1115 to FixedSaint("San Alberto Magno", "San Eugenio"),
        1116 to FixedSaint("Santa Margarita de Escocia", "Santa Gertrudis"),
        1117 to FixedSaint("Santa Isabel de Hungría", "San Gregorio Taumaturgo"),
        1118 to FixedSaint("Dedicación de San Pedro y San Pablo", "San Odón"),
        1119 to FixedSaint("San Abdías", "San Crispín"),
        1120 to FixedSaint("San Félix de Valois", "Revolución Mexicana"),
        1121 to FixedSaint("Presentación de la Virgen María", "San Rufo"),
        1122 to FixedSaint("Santa Cecilia", "Patrona de los músicos", true, "Tradición MX"),
        1123 to FixedSaint("San Clemente I", "San Columbano"),
        1124 to FixedSaint("San Andrés Dung-Lac y comp.", "Santa Flora"),
        1125 to FixedSaint("Santa Catalina de Alejandría", "San Moisés"),
        1126 to FixedSaint("San Leonardo de Porto Maurizio", "San Siricio"),
        1127 to FixedSaint("Nuestra Señora de la Medalla Milagrosa", "San Facundo"),
        1128 to FixedSaint("San Santiago de la Marca", "Santa Catalina Labouré"),
        1129 to FixedSaint("San Saturnino", "San Filomeno"),
        1130 to FixedSaint("San Andrés Apóstol", "San Tugdual"),

        // Diciembre
        1201 to FixedSaint("San Eloy", "Santa Natalia"),
        1202 to FixedSaint("Santa Bibiana", "San Silverio"),
        1203 to FixedSaint("San Francisco Javier", "San Claudio"),
        1204 to FixedSaint("San Juan Damasceno", "Santa Bárbara"),
        1205 to FixedSaint("San Sabas", "San Dalmacio"),
        1206 to FixedSaint("San Nicolás de Bari", "Santa Asela"),
        1207 to FixedSaint("San Ambrosio", "Santa María Josefa"),
        1208 to FixedSaint("Inmaculada Concepción", "Santa Concepción", true, "Solemnidad"),
        1209 to FixedSaint("San Juan Diego Cuauhtlatoatzin", "Mensajero del Tepeyac", true, "Santo MX"),
        1210 to FixedSaint("Nuestra Señora de Loreto", "Santa Eulalia"),
        1211 to FixedSaint("San Dámaso I", "San Daniel"),
        1212 to FixedSaint("Nuestra Señora de Guadalupe", "Patrona de México", true, "Patrona MX"),
        1213 to FixedSaint("Santa Lucía", "San Otilio"),
        1214 to FixedSaint("San Juan de la Cruz", "San Nicasio"),
        1215 to FixedSaint("Santa Cristiana", "San Valeriano"),
        1216 to FixedSaint("Inicio de las Posadas", "Santa Adelaida", true, "Tradición MX"),
        1217 to FixedSaint("San Lázaro", "Santa Olimpia"),
        1218 to FixedSaint("Nuestra Señora de la Esperanza", "San Graciano"),
        1219 to FixedSaint("San Anastasio I", "Santa Tea"),
        1220 to FixedSaint("Santo Domingo de Silos", "San Ceferino"),
        1221 to FixedSaint("San Pedro Canisio", "Solsticio de invierno"),
        1222 to FixedSaint("Santa Francisca Javiera Cabrini", "San Honorato"),
        1223 to FixedSaint("San Juan de Kety", "Santa Victoria"),
        1224 to FixedSaint("Nochebuena", "San Adán y Santa Eva", true, "Tradición MX"),
        1225 to FixedSaint("Natividad del Señor (Navidad)", "Santa Anastasia", true, "Solemnidad"),
        1226 to FixedSaint("San Esteban Protomártir", "San Dionisio"),
        1227 to FixedSaint("San Juan Apóstol y Evangelista", "Santa Fabiola"),
        1228 to FixedSaint("Santos Inocentes", "San Antonio de Lérins", true, "Tradición MX"),
        1229 to FixedSaint("Santo Tomás Becket", "San David"),
        1230 to FixedSaint("San Sabino", "San Félix I"),
        1231 to FixedSaint("San Silvestre I", "Fin de Año", true, "Festividad")
    )

    fun forDate(year: Int, monthZeroBased: Int, dayOfMonth: Int): SantoralEntry {
        val movable = movableFeastsForYear(year)[(monthZeroBased + 1) * 100 + dayOfMonth]
        val key = (monthZeroBased + 1) * 100 + dayOfMonth
        val fixed = fixedSaints[key]

        if (movable != null) {
            val extra = listOfNotNull(
                fixed?.name?.takeIf { it.isNotBlank() },
                fixed?.extra?.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            return SantoralEntry(
                monthZeroBased = monthZeroBased,
                dayOfMonth = dayOfMonth,
                primaryName = movable.name,
                secondaryNames = extra,
                isMajorMexicoFeast = true,
                feastBadge = movable.badge
            )
        }

        return if (fixed != null) {
            SantoralEntry(
                monthZeroBased = monthZeroBased,
                dayOfMonth = dayOfMonth,
                primaryName = fixed.name,
                secondaryNames = fixed.extra,
                isMajorMexicoFeast = fixed.major,
                feastBadge = fixed.badge
            )
        } else {
            SantoralEntry(monthZeroBased, dayOfMonth, "Santoral del día")
        }
    }

    fun isMajorFeast(year: Int, monthZeroBased: Int, dayOfMonth: Int): Boolean {
        return forDate(year, monthZeroBased, dayOfMonth).isMajorMexicoFeast
    }

    fun search(query: String, year: Int): List<SantoralEntry> {
        val trimmed = query.trim().lowercase()
        val results = mutableListOf<SantoralEntry>()
        val cal = Calendar.getInstance().apply { set(Calendar.YEAR, year) }
        for (m in 0..11) {
            cal.set(Calendar.MONTH, m)
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            for (d in 1..maxDay) {
                val entry = forDate(year, m, d)
                if (trimmed.isEmpty()) {
                    if (entry.isMajorMexicoFeast) results.add(entry)
                } else if (
                    entry.primaryName.lowercase().contains(trimmed) ||
                    entry.secondaryNames.lowercase().contains(trimmed) ||
                    entry.feastBadge.lowercase().contains(trimmed)
                ) {
                    results.add(entry)
                }
            }
        }
        return results
    }

    /**
     * Anonymous Gregorian algorithm (Computus) for Easter Sunday, deriving key Mexican
     * movable celebrations for any calendar year.
     */
    private fun movableFeastsForYear(year: Int): Map<Int, FixedSaint> {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val easterMonth = (h + l - 7 * m + 114) / 31
        val easterDay = ((h + l - 7 * m + 114) % 31) + 1

        fun offsetFromEaster(days: Int): Int {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, easterMonth - 1)
                set(Calendar.DAY_OF_MONTH, easterDay)
                add(Calendar.DAY_OF_YEAR, days)
            }
            return (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)
        }

        return mapOf(
            offsetFromEaster(-46) to FixedSaint("Miércoles de Ceniza", major = true, badge = "Cuaresma"),
            offsetFromEaster(-7) to FixedSaint("Domingo de Ramos", major = true, badge = "Semana Santa"),
            offsetFromEaster(-3) to FixedSaint("Jueves Santo", major = true, badge = "Semana Santa"),
            offsetFromEaster(-2) to FixedSaint("Viernes Santo", major = true, badge = "Semana Santa"),
            offsetFromEaster(-1) to FixedSaint("Sábado de Gloria", major = true, badge = "Semana Santa"),
            offsetFromEaster(0) to FixedSaint("Domingo de Resurrección (Pascua)", major = true, badge = "Solemnidad"),
            offsetFromEaster(49) to FixedSaint("Pentecostés", major = true, badge = "Solemnidad"),
            offsetFromEaster(60) to FixedSaint("Corpus Christi", major = true, badge = "Solemnidad")
        )
    }
}
