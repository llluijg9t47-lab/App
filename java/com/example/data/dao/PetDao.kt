package com.example.data.dao

import androidx.room.*
import com.example.data.entity.PetState
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM pet_state WHERE id = 1 LIMIT 1")
    fun getPetState(): Flow<PetState?>

    @Query("SELECT * FROM pet_state WHERE id = 1 LIMIT 1")
    suspend fun getPetStateSync(): PetState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(petState: PetState)

    @Delete
    suspend fun delete(petState: PetState)

    @Query("DELETE FROM pet_state")
    suspend fun clearAll()
}
