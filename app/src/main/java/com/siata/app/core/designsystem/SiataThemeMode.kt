package com.siata.app.core.designsystem

enum class SiataThemeMode(
    val storageKey: String,
    val label: String,
    val subtitle: String,
) {
    DARK_METAL(
        storageKey = "oscuro_metal",
        label = "Oscuro Metal",
        subtitle = "Acero cepillado y acentos cian",
    ),
    DARK_TOTAL(
        storageKey = "oscuro_total",
        label = "Oscuro Total",
        subtitle = "Negro AMOLED puro #000000",
    ),
    LIGHT_WHITE(
        storageKey = "blanco",
        label = "Blanco",
        subtitle = "Claro minimalista de alta legibilidad",
    ),
    ;

    companion object {
        fun fromKey(key: String?): SiataThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: DARK_METAL
    }
}
