package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_state")
data class PetState(
    @PrimaryKey val id: Int = 1, // Single pet game state
    val name: String,
    val characterType: String = "TAMACHI", // TAMACHI (standard blob), NYANKO (cat), DORAGON (dino)
    val evolutionStage: String = "BABY", // BABY, CHILD, TEEN, ADULT
    val hunger: Float = 80f, // 0 to 100 (100 is full)
    val happiness: Float = 80f, // 0 to 100 (100 is ecstatic)
    val energy: Float = 90f, // 0 to 100 (100 is fully energized)
    val hygiene: Float = 90f, // 0 to 100 (100 is perfectly clean)
    val coins: Int = 50, // Starting capital
    val poopCount: Int = 0, // Number of items on screen requiring cleaning
    val isSleeping: Boolean = false,
    val isSick: Boolean = false,
    val age: Int = 0, // Age of the pet in hours/cycles
    val experience: Int = 0, // Experience points to level up / evolve
    val isDead: Boolean = false,
    val lastUpdatedTime: Long = System.currentTimeMillis()
)
