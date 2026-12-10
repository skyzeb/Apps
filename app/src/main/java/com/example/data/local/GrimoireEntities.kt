package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Servitor
import com.example.data.model.Sigil
import java.util.UUID

@Entity(tableName = "sigils")
data class SigilEntity(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val intent: String,
  val reducedLetters: String,
  val style: String,
  val inkColor: String,
  val seed: Long,
  val showOuterRing: Boolean,
  val charged: Boolean,
  val notes: String,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
) {
  fun toDomain(): Sigil =
    Sigil(
      id = id,
      intent = intent,
      reducedLetters = reducedLetters,
      style = style,
      inkColor = inkColor,
      seed = seed,
      showOuterRing = showOuterRing,
      charged = charged,
      notes = notes,
      createdAtMillis = createdAtMillis,
      updatedAtMillis = updatedAtMillis,
    )
}

@Entity(tableName = "servitors")
data class ServitorEntity(
  @PrimaryKey val id: String = UUID.randomUUID().toString(),
  val name: String,
  val polarity: String,
  val purpose: String,
  val sustenance: String,
  val vessel: String,
  val dissolutionTrigger: String,
  val status: String,
  val energyLevel: Long,
  val feedCount: Long,
  val threefoldAcknowledged: Boolean,
  val lastLogNote: String,
  val createdAtMillis: Long,
  val updatedAtMillis: Long,
) {
  fun toDomain(): Servitor =
    Servitor(
      id = id,
      name = name,
      polarity = polarity,
      purpose = purpose,
      sustenance = sustenance,
      vessel = vessel,
      dissolutionTrigger = dissolutionTrigger,
      status = status,
      energyLevel = energyLevel,
      feedCount = feedCount,
      threefoldAcknowledged = threefoldAcknowledged,
      lastLogNote = lastLogNote,
      createdAtMillis = createdAtMillis,
      updatedAtMillis = updatedAtMillis,
    )
}
