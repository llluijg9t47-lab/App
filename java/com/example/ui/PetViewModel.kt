package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.PetState
import com.example.data.repository.PetRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PetRepository
    val petState: StateFlow<PetState?>

    // In-game logs to show feed/action results to the player in a cute retro way
    private val _gameLog = MutableStateFlow<String>("¡Te damos la bienvenida a Tomorachi!")
    val gameLog: StateFlow<String> = _gameLog.asStateFlow()

    // Screen-specific states (e.g., active mini-game state)
    private val _miniGameActive = MutableStateFlow<Boolean>(false)
    val miniGameActive: StateFlow<Boolean> = _miniGameActive.asStateFlow()

    private val _coinsReward = MutableStateFlow<Int>(0)
    val coinsReward: StateFlow<Int> = _coinsReward.asStateFlow()

    // Accessory choice currently available
    private val _equippedAccessory = MutableStateFlow<String>("")
    val equippedAccessory: StateFlow<String> = _equippedAccessory.asStateFlow()

    // Active tick job for real-time simulation while app is open
    private var tickerJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PetRepository(database.petDao())
        
        // Setup state flow
        petState = repository.petState.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        // Process offline decay and start real-time updates as soon as data loads
        viewModelScope.launch {
            petState.collect { state ->
                if (state != null && tickerJob == null) {
                    processLaunchState(state)
                    startTicker()
                }
            }
        }
    }

    private fun processLaunchState(state: PetState) {
        val currentTime = System.currentTimeMillis()
        val elapsedMs = currentTime - state.lastUpdatedTime

        if (elapsedMs > 30000) { // More than 30 seconds passed
            val updatedState = calculateOfflineDecay(state, elapsedMs)
            viewModelScope.launch {
                repository.savePetState(updatedState)
                val elapsedMins = elapsedMs / 60000
                if (elapsedMins > 5) {
                    _gameLog.value = "¡Tu pet estuvo solo por $elapsedMins minutos! Sus estadísticas han bajado."
                }
            }
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(10000) // Tick every 10 seconds
                val currentState = repository.getPetStateSync() ?: continue
                if (currentState.isDead) continue

                // Apply tiny stat decays for exactly 10 seconds (1/6 of a minute)
                val decayFactor = 10000L
                val tickedState = calculateOfflineDecay(currentState, decayFactor)
                repository.savePetState(tickedState)
            }
        }
    }

    private fun calculateOfflineDecay(state: PetState, timeDiffMs: Long): PetState {
        if (state.isDead) return state

        // Convert ms to minutes
        val minutes = timeDiffMs / 60000f
        if (minutes <= 0.05f) return state // Ignore infinitesimal updates

        // Decay rates (per minute)
        // Hunger: -0.4%/min when awake, -0.1%/min sleep
        // Happiness: -0.3%/min
        // Hygiene: -0.2%/min (more if there is poop)
        // Energy: -0.25%/min awake, +3f/min sleep
        
        val mult = minutes
        val isSleeping = state.isSleeping

        val hungerD = if (isSleeping) 0.05f else 0.4f
        val happinessD = 0.3f
        val hygieneD = if (state.poopCount > 0) 0.5f else 0.2f
        
        val newHunger = (state.hunger - (hungerD * mult)).coerceIn(0f, 100f)
        val newHappiness = (state.happiness - (happinessD * mult)).coerceIn(0f, 100f)
        val newHygiene = (state.hygiene - (hygieneD * mult)).coerceIn(0f, 100f)

        val energyChange = if (isSleeping) {
            4.0f * mult // sleep restores energy quickly
        } else {
            -0.3f * mult
        }
        var newEnergy = (state.energy + energyChange).coerceIn(0f, 100f)

        // Wake up automatically if energy reaches 100%
        var newSleeping = isSleeping
        if (isSleeping && newEnergy >= 100f) {
            newSleeping = false
            newEnergy = 100f
            viewModelScope.launch {
                _gameLog.value = "¡${state.name} se ha despertado lleno de energía!"
            }
        }

        // Random poop generation while awake (about one every 45 minutes)
        var newPoopCount = state.poopCount
        if (!isSleeping && newHunger < 90f) {
            val poopChance = minutes / 45f
            if (Math.random() < poopChance && newPoopCount < 4) {
                newPoopCount++
                viewModelScope.launch {
                    _gameLog.value = "¡Oh oh! ${state.name} se hizo popó. ¡Debes limpiar!"
                }
            }
        }

        // Check sickness criteria
        var isSick = state.isSick
        if (!isSick && !isSleeping && (newPoopCount > 1 || newHygiene < 35f)) {
            val sickChance = minutes / 60f // Chance of getting sick increases in dirty states
            if (Math.random() < sickChance.coerceAtMost(0.7f)) {
                isSick = true
                viewModelScope.launch {
                    _gameLog.value = "⚠️ ¡Oh no! ${state.name} se ha enfermado. Dale medicina."
                }
            }
        }

        // Check death criteria: if hunger is 0 and happiness is 0, pet is highly neglected
        var isDead = false
        if (newHunger <= 0f && newHappiness <= 0f && state.hunger <= 0f && state.happiness <= 0f) {
            // High death risk accumulated over hours
            val deathChance = minutes / 180f // 3 hours of dual zero absolute risk
            if (Math.random() < deathChance) {
                isDead = true
                viewModelScope.launch {
                    _gameLog.value = "✨ ${state.name} ha partido al cielo de los Tomorachis."
                }
            }
        }

        // Keep age & xp updating
        // 1 XP per minute, 1 hour of age per 60 mins
        val additionalXp = (minutes * 1.5f).toInt()
        val currentXp = state.experience + additionalXp
        val additionalAgeMinutes = (minutes).toInt()
        val currentAge = state.age + (additionalAgeMinutes / 60)

        val newStage = getStageForXp(currentXp)

        return state.copy(
            hunger = newHunger,
            happiness = newHappiness,
            energy = newEnergy,
            hygiene = newHygiene,
            isSleeping = newSleeping,
            poopCount = newPoopCount,
            isSick = isSick,
            isDead = isDead,
            experience = currentXp,
            age = currentAge,
            evolutionStage = newStage,
            lastUpdatedTime = System.currentTimeMillis()
        )
    }

    private fun getStageForXp(xp: Int): String {
        return when {
            xp < 80 -> "BABY"      // 0-80 exp: Baby huevo/burbuja
            xp < 250 -> "CHILD"    // 80-250 exp: Niñito juguetón
            xp < 600 -> "TEEN"     // 250-600 exp: Adolescente rebelde
            else -> "ADULT"        // 600+ exp: Adulto majestuoso
        }
    }

    // --- ACTIONS ---

    fun createPet(name: String, characterType: String) {
        viewModelScope.launch {
            val newPet = PetState(
                name = name.ifBlank { "Tomo" },
                characterType = characterType,
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(newPet)
            _gameLog.value = "🥚 ¡Ha nacido ${newPet.name}! ¡Dale mucho amor!"
            startTicker()
        }
    }

    fun feed(foodType: String) {
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch
            if (current.isSleeping) {
                _gameLog.value = "💤 ${current.name} está durmiendo profundamente."
                return@launch
            }

            var cost = 0
            var hungerBonus = 0f
            var happinessBonus = 0f
            var hygienePenalty = 0f
            var logMsg = ""

            when (foodType) {
                "APPLE" -> { // Manzana
                    cost = 0
                    hungerBonus = 15f
                    happinessBonus = 5f
                    hygienePenalty = 2f
                    logMsg = "¡Le diste una crujiente Manzana 🍎 a ${current.name}!"
                }
                "COOKIE" -> { // Galleta (Premio)
                    cost = 6
                    hungerBonus = 10f
                    happinessBonus = 25f
                    hygienePenalty = 10f
                    logMsg = "¡${current.name} devoró una Galleta Dulce 🍪!"
                }
                "PIZZA" -> { // Pizza
                    cost = 15
                    hungerBonus = 40f
                    happinessBonus = 15f
                    hygienePenalty = 12f
                    logMsg = "¡Súper porción de Pizza 🍕 para ${current.name}!"
                }
            }

            if (current.coins < cost) {
                _gameLog.value = "⚠️ No tienes suficientes monedas. ¡Juega para ganar más!"
                return@launch
            }

            // Pizza causes immediate poop with a 40% probability
            var computedPoop = current.poopCount
            if (foodType == "PIZZA" && Math.random() < 0.40 && computedPoop < 4) {
                computedPoop++
            }

            val updated = current.copy(
                hunger = (current.hunger + hungerBonus).coerceIn(0f, 100f),
                happiness = (current.happiness + happinessBonus).coerceIn(0f, 100f),
                hygiene = (current.hygiene - hygienePenalty).coerceIn(0f, 100f),
                coins = current.coins - cost,
                poopCount = computedPoop,
                experience = current.experience + 5, // Small experience hit
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            _gameLog.value = logMsg
        }
    }

    fun playMiniGame(earnedCoins: Int, happinessGained: Float, desc: String) {
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch
            if (current.isSleeping) {
                _gameLog.value = "💤 ¡No despiertes a ${current.name}!"
                return@launch
            }
            if (current.isSick) {
                _gameLog.value = "🤢 ${current.name} está enfermo y no quiere jugar."
                return@launch
            }
            if (current.energy < 15f) {
                _gameLog.value = "🥱 ${current.name} está demasiado cansado para jugar."
                return@launch
            }

            val updated = current.copy(
                coins = current.coins + earnedCoins,
                happiness = (current.happiness + happinessGained).coerceIn(0f, 100f),
                energy = (current.energy - 10f).coerceIn(0f, 100f), // Playing costs energy
                experience = current.experience + 15, // Great experience builder!
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            _gameLog.value = desc
        }
    }

    fun cleanPoop() {
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch
            if (current.poopCount == 0) {
                _gameLog.value = "✨ ¡La habitación ya está impecable!"
                return@launch
            }

            val rewardCoins = current.poopCount * 5
            val updated = current.copy(
                poopCount = 0,
                hygiene = (current.hygiene + 25f).coerceIn(0f, 100f),
                coins = current.coins + rewardCoins,
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            _gameLog.value = "🧹 ¡Limpiaste los desechos! Ganaste +$rewardCoins 🪙."
        }
    }

    fun toggleSleep() {
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch

            val newStateSleeping = !current.isSleeping
            val updated = current.copy(
                isSleeping = newStateSleeping,
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)

            if (newStateSleeping) {
                _gameLog.value = "💤 Apagaste las luces. ¡Buenas noches, ${current.name}!"
            } else {
                _gameLog.value = "☀️ ¡Buenos días, ${current.name}!"
            }
        }
    }

    fun healPet() {
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch
            if (!current.isSick) {
                _gameLog.value = "✨ ${current.name} está rebosante de salud."
                return@launch
            }

            val medicineCost = 20
            if (current.coins < medicineCost) {
                _gameLog.value = "⚠️ La medicina cuesta $medicineCost 🪙. ¡Necesitas monedas!"
                return@launch
            }

            val updated = current.copy(
                isSick = false,
                coins = current.coins - medicineCost,
                hygiene = (current.hygiene + 20f).coerceIn(0f, 100f),
                happiness = (current.happiness + 15f).coerceIn(0f, 100f),
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            _gameLog.value = "💊 ¡Medicamento administrado! ${current.name} se siente genial."
        }
    }

    fun buyAccessory(accessoryId: String, cost: Int) {
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch

            if (current.coins < cost) {
                _gameLog.value = "⚠️ No tienes monedas suficientes para comprar eso."
                return@launch
            }

            _equippedAccessory.value = if (_equippedAccessory.value == accessoryId) "" else accessoryId
            val updated = current.copy(
                coins = current.coins - cost,
                happiness = (current.happiness + 20f).coerceIn(0f, 100f),
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            
            if (_equippedAccessory.value == accessoryId) {
                _gameLog.value = "👒 ¡Compraste y equipaste $accessoryId!"
            } else {
                _gameLog.value = "👒 Compraste $accessoryId de la tienda."
            }
        }
    }

    fun toggleAccessory(accessoryId: String) {
        _equippedAccessory.value = if (_equippedAccessory.value == accessoryId) "" else accessoryId
    }

    fun forceStatDecayDebug() {
        // Handy debug cheat button to easily experience different moods & sicknesses
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch
            val updated = current.copy(
                hunger = (current.hunger - 30f).coerceAtLeast(10f),
                happiness = (current.happiness - 25f).coerceAtLeast(10f),
                hygiene = (current.hygiene - 20f).coerceAtLeast(10f),
                energy = (current.energy - 20f).coerceAtLeast(10f),
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            _gameLog.value = "🔧 Hack-Cheat: Se restaron estadísticas con éxito."
        }
    }

    fun gainCoinsDebug() {
        // Help user easily buy pizza/medicine/accessories for rapid testing
        viewModelScope.launch {
            val current = repository.getPetStateSync() ?: return@launch
            if (current.isDead) return@launch
            val updated = current.copy(
                coins = current.coins + 100,
                lastUpdatedTime = System.currentTimeMillis()
            )
            repository.savePetState(updated)
            _gameLog.value = "🪙 Hack-Cheat: Ganaste +100 monedas de oro."
        }
    }

    fun resetGame() {
        viewModelScope.launch {
            repository.resetGame()
            _equippedAccessory.value = ""
            _gameLog.value = "🥚 ¡Reiniciaste tu Tomorachi! Un nuevo huevo listo para empollar..."
        }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        super.onCleared()
    }
}
