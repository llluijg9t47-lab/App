package com.example.data.repository

import com.example.data.dao.PetDao
import com.example.data.entity.PetState
import kotlinx.coroutines.flow.Flow

class PetRepository(private val petDao: PetDao) {

    val petState: Flow<PetState?> = petDao.getPetState()

    suspend fun getPetStateSync(): PetState? {
        return petDao.getPetStateSync()
    }

    suspend fun savePetState(state: PetState) {
        petDao.insertOrUpdate(state)
    }

    suspend fun resetGame() {
        petDao.clearAll()
    }
}
