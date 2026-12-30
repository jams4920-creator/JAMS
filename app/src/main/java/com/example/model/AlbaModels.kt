package com.example.model

enum class SoundCategory(val labelEs: String) {
    ALL("Todos"),
    GENTLE("Suaves"),
    MELODIC("Melódicos"),
    ENERGETIC("Enérgicos"),
    SYSTEM("Sistema")
}

enum class AlarmToneId(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SoundCategory,
    val durationHint: String,
    val isGentleRecommended: Boolean = false
) {
    AMANECER_DORADO(
        id = "alba_amanecer",
        title = "Amanecer Dorado",
        subtitle = "Arpegio cálido con acorde mayor novena",
        category = SoundCategory.GENTLE,
        durationHint = "Suave · 6 s",
        isGentleRecommended = true
    ),
    CAMPANAS_CRISTAL(
        id = "alba_cristal",
        title = "Campanas de Cristal",
        subtitle = "Armónicos luminosos de timbre cristalino",
        category = SoundCategory.MELODIC,
        durationHint = "Melódico · 5 s",
        isGentleRecommended = true
    ),
    BRISA_MARIMBA(
        id = "alba_marimba",
        title = "Brisa de Marimba",
        subtitle = "Motivo rítmico de madera para empezar alegre",
        category = SoundCategory.MELODIC,
        durationHint = "Alegre · 4 s"
    ),
    PULSO_ZEN(
        id = "alba_zen",
        title = "Pulso Zen",
        subtitle = "Cuenco resonante profundo con aura serena",
        category = SoundCategory.GENTLE,
        durationHint = "Sereno · 7 s",
        isGentleRecommended = true
    ),
    PIANO_MATINAL(
        id = "alba_piano",
        title = "Piano Matinal",
        subtitle = "Progresión envolvente de piano eléctrico",
        category = SoundCategory.MELODIC,
        durationHint = "Cálido · 6 s"
    ),
    CLASICO_DESPERTADOR(
        id = "alba_clasico",
        title = "Clásico Despertador",
        subtitle = "Doble campana metálica de precisión vintage",
        category = SoundCategory.ENERGETIC,
        durationHint = "Intenso · 3 s"
    ),
    HORIZONTE_DIGITAL(
        id = "alba_digital",
        title = "Horizonte Digital",
        subtitle = "Pulsos ascendentes modernos y nítidos",
        category = SoundCategory.ENERGETIC,
        durationHint = "Moderno · 4 s"
    ),
    SIRENA_ENFOQUE(
        id = "alba_enfoque",
        title = "Faro de Enfoque",
        subtitle = "Señal firme de doble tono para sueño profundo",
        category = SoundCategory.ENERGETIC,
        durationHint = "Fuerte · 3 s"
    );

    companion object {
        fun fromId(id: String): AlarmToneId? = entries.find { it.id == id }
    }
}

data class SystemRingtoneItem(
    val uriString: String,
    val title: String
)

enum class EventCategory(
    val id: String,
    val labelEs: String,
    val colorHex: Long
) {
    WORK("work", "Trabajo", 0xFFF5A623),
    PERSONAL("personal", "Personal", 0xFF4ECDC4),
    HEALTH("health", "Salud", 0xFF7ED957),
    BIRTHDAY("birthday", "Celebración", 0xFFFF6B6B),
    TRAVEL("travel", "Viaje", 0xFF6EA8FE);

    companion object {
        fun fromId(id: String): EventCategory = entries.find { it.id == id } ?: PERSONAL
    }
}

enum class ReminderOffset(val minutesBefore: Int, val labelEs: String) {
    NONE(-1, "Sin aviso"),
    AT_TIME(0, "A la hora"),
    MIN_10(10, "10 min antes"),
    MIN_30(30, "30 min antes"),
    HOUR_1(60, "1 hora antes"),
    DAY_1(1440, "1 día antes");

    companion object {
        fun fromMinutes(minutes: Int): ReminderOffset =
            entries.find { it.minutesBefore == minutes } ?: NONE
    }
}

enum class ThemePreference(val id: String, val labelEs: String) {
    DARK("dark", "Nocturno"),
    LIGHT("light", "Marfil"),
    SYSTEM("system", "Sistema");

    companion object {
        fun fromId(id: String): ThemePreference =
            entries.find { it.id == id } ?: DARK
    }
}

enum class ClockFaceStyle(
    val id: String,
    val labelEs: String,
    val subtitleEs: String,
    val isDigital: Boolean = false
) {
    SWISS_AMBER("swiss_amber", "Suiza Ámbar", "Clásica de precisión"),
    ROMAN_CLASSIC("roman_classic", "Romana Clásica", "Números romanos y marfil"),
    CHRONOGRAPH("chronograph", "Cronógrafo", "Subesferas de 24 h y seg."),
    NEON_NOCTURNE("neon_nocturne", "Arcos Nocturnos", "Anillos de hora, min. y seg."),
    ZEN_MINIMAL("zen_minimal", "Minimalista Zen", "Esfera serena de amanecer"),
    DIGITAL_MONO("digital_mono", "Digital Alba", "Números grandes y progreso", isDigital = true),
    DIGITAL_FLIP("digital_flip", "Volteado Retro", "Tarjetas estilo aeropuerto", isDigital = true);

    companion object {
        fun fromId(id: String): ClockFaceStyle =
            entries.find { it.id == id } ?: SWISS_AMBER
    }
}

data class WorldCityPreset(
    val zoneId: String,
    val city: String,
    val country: String
)

val WORLD_CITY_PRESETS = listOf(
    WorldCityPreset("Europe/Madrid", "Madrid", "España"),
    WorldCityPreset("America/Mexico_City", "Ciudad de México", "México"),
    WorldCityPreset("America/Argentina/Buenos_Aires", "Buenos Aires", "Argentina"),
    WorldCityPreset("America/Bogota", "Bogotá", "Colombia"),
    WorldCityPreset("America/Santiago", "Santiago", "Chile"),
    WorldCityPreset("America/Lima", "Lima", "Perú"),
    WorldCityPreset("America/Caracas", "Caracas", "Venezuela"),
    WorldCityPreset("America/New_York", "Nueva York", "EE. UU."),
    WorldCityPreset("America/Los_Angeles", "Los Ángeles", "EE. UU."),
    WorldCityPreset("Europe/London", "Londres", "Reino Unido"),
    WorldCityPreset("Europe/Paris", "París", "Francia"),
    WorldCityPreset("Europe/Rome", "Roma", "Italia"),
    WorldCityPreset("Asia/Tokyo", "Tokio", "Japón"),
    WorldCityPreset("Asia/Seoul", "Seúl", "Corea del Sur"),
    WorldCityPreset("Asia/Dubai", "Dubái", "Emiratos Árabes"),
    WorldCityPreset("Australia/Sydney", "Sídney", "Australia")
)

enum class DismissChallenge(
    val id: String,
    val labelEs: String,
    val descriptionEs: String
) {
    NONE("none", "Normal", "Botón rápido para descartar"),
    MATH("math", "Matemático", "Resuelve 2 sumas o restas sencillas"),
    MEMORY("memory", "Memoria", "Repite una secuencia luminosa de 4 toques");

    companion object {
        fun fromId(id: String?): DismissChallenge =
            entries.find { it.id == id } ?: NONE
    }
}

enum class AmbientSoundId(
    val id: String,
    val title: String,
    val subtitle: String,
    val moodTag: String
) {
    LLUVIA_SUAVE(
        id = "amb_lluvia",
        title = "Lluvia Suave",
        subtitle = "Cortina serena de lluvia tibia en la ventana",
        moodTag = "Calma"
    ),
    RUIDO_MARRON(
        id = "amb_marron",
        title = "Ruido Marrón",
        subtitle = "Frecuencia grave y constante para sueño profundo",
        moodTag = "Profundo"
    ),
    OLAS_MAR(
        id = "amb_olas",
        title = "Olas del Mar",
        subtitle = "Vaivén rítmico lento de marea nocturna",
        moodTag = "Océano"
    ),
    BRISA_NOCTURNA(
        id = "amb_brisa",
        title = "Brisa Nocturna",
        subtitle = "Aire suave con matiz armónico flotante",
        moodTag = "Aire"
    ),
    CHIMENEA_CALIDA(
        id = "amb_chimenea",
        title = "Chimenea Cálida",
        subtitle = "Resplandor grave y chasquidos tenues de madera",
        moodTag = "Hogar"
    );

    companion object {
        fun fromId(id: String): AmbientSoundId? = entries.find { it.id == id }
    }
}

enum class NightstandTint(
    val id: String,
    val labelEs: String,
    val colorHex: Long
) {
    AMBER("amber", "Ámbar", 0xFFF5A623),
    RED("red", "Rojo suave", 0xFFE05A47),
    EMERALD("emerald", "Esmeralda", 0xFF4ECDC4),
    IVORY("ivory", "Marfil", 0xFFE6DEC8);

    companion object {
        fun fromId(id: String?): NightstandTint =
            entries.find { it.id == id } ?: AMBER
    }
}

enum class SleepTimerOption(val minutes: Int, val labelEs: String) {
    M15(15, "15 min"),
    M30(30, "30 min"),
    M45(45, "45 min"),
    M60(60, "60 min"),
    CONTINUOUS(0, "Continuo")
}

