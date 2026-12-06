package app.noxis.desktop

import androidx.compose.ui.graphics.Color

/** Цветовая схема (перенос из Android-версии). */
data class Scheme(
    val id: String, val name: String,
    val accent: Long, val onAccent: Long, val panel: Long, val deep: Long,
    val card: Long, val cardStroke: Long, val btn: Long, val stroke: Long,
    val field: Long, val fieldFocus: Long, val gray: Long, val sub: Long
) {
    val accentColor get() = Color(0xFF000000L or accent)
    val onAccentColor get() = Color(0xFF000000L or onAccent)
    val panelColor get() = Color(0xFF000000L or panel)
    val deepColor get() = Color(0xFF000000L or deep)
    val cardColor get() = Color(0xFF000000L or card)
    val cardStrokeColor get() = Color(0xFF000000L or cardStroke)
    val btnColor get() = Color(0xFF000000L or btn)
    val strokeColor get() = Color(0xFF000000L or stroke)
    val fieldColor get() = Color(0xFF000000L or field)
    val grayColor get() = Color(0xFF000000L or gray)
    val subColor get() = Color(0xFF000000L or sub)
}

object Schemes {
    val all = listOf(
        Scheme("teal", "Бирюзовая", 0x6FE3C1, 0x06231B, 0x101519, 0x0F1519, 0x151D23, 0x202B32, 0x26323B, 0x3A4A54, 0x1B252C, 0x24343D, 0x8A9AA5, 0xC3D3DC),
        Scheme("blue", "Синяя", 0x6CB6FF, 0x071A2E, 0x0E1320, 0x0D111C, 0x141B2B, 0x1F2A40, 0x24304A, 0x3A4A6B, 0x1A2338, 0x243252, 0x8A98B5, 0xB9C8E4),
        Scheme("amber", "Янтарная", 0xFFB84D, 0x2B1A00, 0x161310, 0x14110E, 0x1E1A15, 0x2D2820, 0x332D24, 0x54493A, 0x262119, 0x3A3226, 0xA39A8A, 0xD8CDBA),
        Scheme("purple", "Фиолетовая", 0xC39BFF, 0x1D0B38, 0x15111E, 0x130F1B, 0x1B1726, 0x2A2438, 0x2E2840, 0x4D4566, 0x221D30, 0x322B47, 0x9A93B0, 0xC9C1DE),
        Scheme("red", "Красная", 0xFF7A7A, 0x330909, 0x1A1111, 0x170F0F, 0x211717, 0x312222, 0x3A2828, 0x5E4141, 0x2A1D1D, 0x3E2A2A, 0xAD9393, 0xD8C0C0),
        Scheme("contrast", "Контрастная", 0xFFE600, 0x000000, 0x000000, 0x000000, 0x0A0A0A, 0x444444, 0x1A1A1A, 0x777777, 0x0F0F0F, 0x2A2A00, 0xCCCCCC, 0xFFFFFF)
    )
    fun byId(id: String?) = all.firstOrNull { it.id == id } ?: all[0]

    /** Цвета состояний архива (как в Android-версии 2.9.40). */
    val archiveInk = Color(0xFF7FC8FF)
}
