package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GrimoireDao {
  @Query("SELECT * FROM sigils ORDER BY createdAtMillis DESC")
  fun observeSigils(): Flow<List<SigilEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSigil(sigil: SigilEntity)

  @Query("UPDATE sigils SET charged = :charged, notes = :notes, updatedAtMillis = :updatedAt WHERE id = :sigilId")
  suspend fun updateSigilCharge(sigilId: String, charged: Boolean, notes: String, updatedAt: Long)

  @Query("DELETE FROM sigils WHERE id = :sigilId")
  suspend fun deleteSigilById(sigilId: String)

  @Query("SELECT * FROM servitors ORDER BY updatedAtMillis DESC")
  fun observeServitors(): Flow<List<ServitorEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertServitor(servitor: ServitorEntity)

  @Query(
    "UPDATE servitors SET status = :status, energyLevel = :energyLevel, feedCount = :feedCount, lastLogNote = :lastLogNote, updatedAtMillis = :updatedAt WHERE id = :servitorId"
  )
  suspend fun updateServitorState(
    servitorId: String,
    status: String,
    energyLevel: Long,
    feedCount: Long,
    lastLogNote: String,
    updatedAt: Long,
  )

  @Query("DELETE FROM servitors WHERE id = :servitorId")
  suspend fun deleteServitorById(servitorId: String)
}
