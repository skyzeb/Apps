package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.GrimoireDao
import com.example.data.local.ServitorEntity
import com.example.data.local.SigilEntity
import com.example.data.model.Servitor
import com.example.data.model.ServitorPolarity
import com.example.data.model.ServitorStatus
import com.example.data.model.Sigil
import com.example.data.model.SigilInkColor
import com.example.data.model.SigilStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class GrimoireRepository(
  private val dao: GrimoireDao,
) {
  constructor(context: Context) : this(AppDatabase.getInstance(context).grimoireDao())

  fun observeSigils(): Flow<List<Sigil>> =
    dao.observeSigils().map { entities -> entities.map { it.toDomain() } }

  suspend fun createSigil(
    intent: String,
    reducedLetters: String,
    style: SigilStyle,
    inkColor: SigilInkColor,
    seed: Long,
    showOuterRing: Boolean,
    charged: Boolean,
    notes: String,
  ): Result<Unit> {
    return try {
      val cleanIntent = intent.trim().take(240)
      val cleanLetters = reducedLetters.trim().take(60)
      val cleanNotes = notes.trim().take(500)
      require(cleanIntent.isNotEmpty()) { "Intent cannot be empty." }
      require(cleanLetters.isNotEmpty()) { "Reduced glyph letters cannot be empty." }
      val now = System.currentTimeMillis()
      dao.insertSigil(
        SigilEntity(
          id = UUID.randomUUID().toString(),
          intent = cleanIntent,
          reducedLetters = cleanLetters,
          style = style.name,
          inkColor = inkColor.name,
          seed = seed.coerceIn(0L, 999999L),
          showOuterRing = showOuterRing,
          charged = charged,
          notes = cleanNotes,
          createdAtMillis = now,
          updatedAtMillis = now,
        )
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun updateSigilCharge(sigilId: String, charged: Boolean, notes: String): Result<Unit> {
    return try {
      require(sigilId.isNotBlank()) { "Sigil ID must not be blank." }
      dao.updateSigilCharge(
        sigilId = sigilId,
        charged = charged,
        notes = notes.trim().take(500),
        updatedAt = System.currentTimeMillis(),
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun deleteSigil(sigilId: String): Result<Unit> {
    return try {
      require(sigilId.isNotBlank()) { "Sigil ID must not be blank." }
      dao.deleteSigilById(sigilId)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  fun observeServitors(): Flow<List<Servitor>> =
    dao.observeServitors().map { entities -> entities.map { it.toDomain() } }

  suspend fun createServitor(
    name: String,
    polarity: ServitorPolarity,
    purpose: String,
    sustenance: String,
    vessel: String,
    dissolutionTrigger: String,
    initialEnergy: Long,
    threefoldAcknowledged: Boolean,
    initialLogNote: String,
  ): Result<Unit> {
    return try {
      val cleanName = name.trim().take(80)
      val cleanPurpose = purpose.trim().take(400)
      val cleanSustenance = sustenance.trim().take(200)
      val cleanVessel = vessel.trim().take(150)
      val cleanTrigger = dissolutionTrigger.trim().take(250)
      val cleanNote = initialLogNote.trim().take(300)

      require(cleanName.length >= 2) { "Servitor name must be at least 2 characters." }
      require(cleanPurpose.length >= 5) { "Purpose must be at least 5 characters." }
      require(cleanSustenance.length >= 2) { "Sustenance protocol is required." }
      require(cleanVessel.length >= 2) { "Physical or symbolic vessel is required." }
      require(cleanTrigger.length >= 2) { "Dissolution trigger is required." }
      require(threefoldAcknowledged) {
        "You must acknowledge the Law of Threefold Return before creating a servitor."
      }

      val now = System.currentTimeMillis()
      dao.insertServitor(
        ServitorEntity(
          id = UUID.randomUUID().toString(),
          name = cleanName,
          polarity = polarity.name,
          purpose = cleanPurpose,
          sustenance = cleanSustenance,
          vessel = cleanVessel,
          dissolutionTrigger = cleanTrigger,
          status = ServitorStatus.ACTIVE.name,
          energyLevel = initialEnergy.coerceIn(0L, 100L),
          feedCount = 1L,
          threefoldAcknowledged = true,
          lastLogNote = cleanNote,
          createdAtMillis = now,
          updatedAtMillis = now,
        )
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun feedServitor(
    servitor: Servitor,
    note: String = "Ritual feeding logged.",
  ): Result<Unit> {
    return try {
      require(servitor.id.isNotBlank()) { "Servitor ID missing." }
      require(servitor.resolvedStatus() != ServitorStatus.DISSOLVED) {
        "Dissolved servitors cannot be fed."
      }
      dao.updateServitorState(
        servitorId = servitor.id,
        status = ServitorStatus.ACTIVE.name,
        energyLevel = (servitor.energyLevel + 20L).coerceIn(0L, 100L),
        feedCount = (servitor.feedCount + 1L).coerceIn(0L, 100000L),
        lastLogNote = note.trim().take(300),
        updatedAt = System.currentTimeMillis(),
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun toggleServitorDormant(servitor: Servitor): Result<Unit> {
    return try {
      require(servitor.id.isNotBlank()) { "Servitor ID missing." }
      val current = servitor.resolvedStatus()
      require(current != ServitorStatus.DISSOLVED) { "Dissolved servitors are permanently closed." }
      val nextStatus =
        if (current == ServitorStatus.ACTIVE) ServitorStatus.DORMANT else ServitorStatus.ACTIVE
      dao.updateServitorState(
        servitorId = servitor.id,
        status = nextStatus.name,
        energyLevel = servitor.energyLevel,
        feedCount = servitor.feedCount,
        lastLogNote =
          if (nextStatus == ServitorStatus.DORMANT) "Placed into dormant standby."
          else "Reactivated on dashboard.",
        updatedAt = System.currentTimeMillis(),
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun updateServitorNote(
    servitor: Servitor,
    note: String,
    energyLevel: Long,
  ): Result<Unit> {
    return try {
      require(servitor.id.isNotBlank()) { "Servitor ID missing." }
      require(servitor.resolvedStatus() != ServitorStatus.DISSOLVED) {
        "Dissolved servitors cannot be modified."
      }
      dao.updateServitorState(
        servitorId = servitor.id,
        status = servitor.status,
        energyLevel = energyLevel.coerceIn(0L, 100L),
        feedCount = servitor.feedCount,
        lastLogNote = note.trim().take(300),
        updatedAt = System.currentTimeMillis(),
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun dissolveServitor(servitor: Servitor, closingNote: String): Result<Unit> {
    return try {
      require(servitor.id.isNotBlank()) { "Servitor ID missing." }
      require(servitor.resolvedStatus() != ServitorStatus.DISSOLVED) {
        "Servitor is already dissolved."
      }
      dao.updateServitorState(
        servitorId = servitor.id,
        status = ServitorStatus.DISSOLVED.name,
        energyLevel = 0L,
        feedCount = servitor.feedCount,
        lastLogNote =
          closingNote.trim().ifEmpty { "Dissolved and energy reabsorbed." }.take(300),
        updatedAt = System.currentTimeMillis(),
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun deleteServitor(servitorId: String): Result<Unit> {
    return try {
      require(servitorId.isNotBlank()) { "Servitor ID must not be blank." }
      dao.deleteServitorById(servitorId)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
