package com.example.ui.sigil

import androidx.compose.ui.geometry.Offset
import com.example.data.model.SigilStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class SigilReductionResult(
  val normalizedInput: String,
  val vowelsRemoved: String,
  val uniqueGlyphs: String,
)

object SigilEngine {
  private val vowels = setOf('A', 'E', 'I', 'O', 'U')

  // 3x3 Saturnian Kamea magic square coordinates (normalized 0f..1f)
  private val kameaGrid =
    listOf(
      Offset(0.22f, 0.22f), // 1
      Offset(0.50f, 0.22f), // 2
      Offset(0.78f, 0.22f), // 3
      Offset(0.22f, 0.50f), // 4
      Offset(0.50f, 0.50f), // 5
      Offset(0.78f, 0.50f), // 6
      Offset(0.22f, 0.78f), // 7
      Offset(0.50f, 0.78f), // 8
      Offset(0.78f, 0.78f), // 9
    )

  fun reduceIntent(rawIntent: String, stripVowels: Boolean): SigilReductionResult {
    val normalized = rawIntent.uppercase().filter { it in 'A'..'Z' }
    val afterVowels =
      if (stripVowels) {
        val noVowels = normalized.filter { it !in vowels }
        if (noVowels.isNotEmpty()) noVowels else normalized
      } else {
        normalized
      }
    val seen = LinkedHashSet<Char>()
    for (ch in afterVowels) {
      seen.add(ch)
    }
    val unique = seen.joinToString("")
    return SigilReductionResult(
      normalizedInput = normalized,
      vowelsRemoved = afterVowels,
      uniqueGlyphs = unique.ifEmpty { "KIA" },
    )
  }

  fun computeVertices(
    glyphString: String,
    style: SigilStyle,
    seed: Long,
  ): List<Offset> {
    val chars = glyphString.ifEmpty { "CHAOS" }.toList()
    return when (style) {
      SigilStyle.CHAOSPHERE -> {
        chars.mapIndexed { idx, ch ->
          val code = (ch - 'A').coerceIn(0, 25)
          val angleDeg = ((code * 13.846 + (seed % 360) + idx * 17.0) % 360.0)
          val angleRad = angleDeg * PI / 180.0
          val radius = 0.16f + (((code * 7 + seed + idx * 3) % 10) / 10f) * 0.24f
          Offset(
            x = (0.5f + radius * cos(angleRad).toFloat()).coerceIn(0.12f, 0.88f),
            y = (0.5f + radius * sin(angleRad).toFloat()).coerceIn(0.12f, 0.88f),
          )
        }
      }
      SigilStyle.KAMEA -> {
        chars.mapIndexed { idx, ch ->
          val code = (ch - 'A').coerceIn(0, 25)
          val cellIndex = ((code + (seed % 9).toInt() + idx) % 9)
          val base = kameaGrid[cellIndex]
          val jitterX = (((code + seed + idx * 5) % 5) - 2) * 0.015f
          val jitterY = (((code * 3 + seed + idx) % 5) - 2) * 0.015f
          Offset(
            x = (base.x + jitterX).coerceIn(0.15f, 0.85f),
            y = (base.y + jitterY).coerceIn(0.15f, 0.85f),
          )
        }
      }
      SigilStyle.WITCHCRAFT -> {
        chars.mapIndexed { idx, ch ->
          val code = (ch - 'A').coerceIn(0, 25)
          val t = (idx + 1).toFloat() / (chars.size + 1).toFloat()
          val theta = (t * 2.0 * PI) + ((seed % 180) * PI / 180.0) + (code * 0.22)
          val r = 0.14f + 0.26f * ((idx % 3 + 1) / 3f)
          Offset(
            x = (0.5f + r * cos(theta).toFloat()).coerceIn(0.14f, 0.86f),
            y = (0.5f + r * sin(theta).toFloat()).coerceIn(0.14f, 0.86f),
          )
        }
      }
    }
  }
}
