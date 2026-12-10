package com.example.data.model

enum class SigilStyle(val label: String, val subtitle: String) {
  CHAOSPHERE("Chaosphere Wheel", "Eight-ray star radial geometry"),
  KAMEA("Planetary Kamea", "3x3 Saturnian magic square path"),
  WITCHCRAFT("Hedge Glyph", "Organic lunar & botanical arc fusion"),
}

enum class SigilInkColor(val label: String) {
  GOLD("Burnished Gold"),
  CRIMSON("Ritual Crimson"),
  AMETHYST("Amethyst Violet"),
  SILVER("Lunar Silver"),
}

enum class ServitorPolarity(val label: String) {
  BENEVOLENT("Benevolent Construct"),
  MALEVOLENT("Malevolent (Cautionary)"),
}

enum class ServitorStatus(val label: String) {
  ACTIVE("Active"),
  DORMANT("Dormant"),
  DISSOLVED("Dissolved"),
}

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class Sigil(
  val id: String = "",
  val intent: String = "",
  val reducedLetters: String = "",
  val style: String = SigilStyle.CHAOSPHERE.name,
  val inkColor: String = SigilInkColor.GOLD.name,
  val seed: Long = 101L,
  val showOuterRing: Boolean = true,
  val charged: Boolean = false,
  val notes: String = "",
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
) {
  fun resolvedStyle(): SigilStyle =
    enumValues<SigilStyle>().firstOrNull { it.name == style } ?: SigilStyle.CHAOSPHERE

  fun resolvedInkColor(): SigilInkColor =
    enumValues<SigilInkColor>().firstOrNull { it.name == inkColor } ?: SigilInkColor.GOLD
}

data class Servitor(
  val id: String = "",
  val name: String = "",
  val polarity: String = ServitorPolarity.BENEVOLENT.name,
  val purpose: String = "",
  val sustenance: String = "",
  val vessel: String = "",
  val dissolutionTrigger: String = "",
  val status: String = ServitorStatus.ACTIVE.name,
  val energyLevel: Long = 80L,
  val feedCount: Long = 1L,
  val threefoldAcknowledged: Boolean = true,
  val lastLogNote: String = "",
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
) {
  fun resolvedPolarity(): ServitorPolarity =
    enumValues<ServitorPolarity>().firstOrNull { it.name == polarity }
      ?: ServitorPolarity.BENEVOLENT

  fun resolvedStatus(): ServitorStatus =
    enumValues<ServitorStatus>().firstOrNull { it.name == status } ?: ServitorStatus.ACTIVE
}
