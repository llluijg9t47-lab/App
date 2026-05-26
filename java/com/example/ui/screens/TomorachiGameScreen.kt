package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.PetState
import com.example.ui.PetViewModel
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Color tokens for Natural Tones design theme
val NaturalBg = Color(0xFFFBF8FD)      // Soft light lavender-gray
val NaturalText = Color(0xFF1D1B20)    // Main dark charcoal text
val NaturalLabel = Color(0xFF49454F)   // Muted gray labels
val NaturalPrimary = Color(0xFF6750A4) // Main violet/purple accent
val NaturalCard = Color(0xFFF3EDF7)    // Secondary card background
val NaturalTrack = Color(0xFFE7E0EC)   // Progress track base
val NaturalAccent = Color(0xFFEADDFF)  // Active light violet accent
val NaturalBorder = Color(0xFFD0BCFF)  // Frame border
val NaturalButtonBg = Color(0xFFE8DEF8)// Button background
val NaturalButtonText = Color(0xFF1D192B) // Button text accent
val SolidBlack = Color(0xFF0F0F0F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TomorachiGameScreen(viewModel: PetViewModel) {
    val petState by viewModel.petState.collectAsStateWithLifecycle()
    val gameLog by viewModel.gameLog.collectAsStateWithLifecycle()
    val miniGameActive by viewModel.miniGameActive.collectAsStateWithLifecycle()
    val equippedAccessory by viewModel.equippedAccessory.collectAsStateWithLifecycle()

    var showFoodMenu by remember { mutableStateOf(false) }
    var showMinigameSelector by remember { mutableStateOf(false) }
    var activeMinigameType by remember { mutableStateOf<String?>(null) } // "RPS" or "SPEED"
    var showShopMenu by remember { mutableStateOf(false) }

    // Root screen with safe drawing spacing
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = NaturalBg // Beautiful soft light lavender-gray
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NaturalBg),
            contentAlignment = Alignment.Center
        ) {
            val state = petState
            if (state == null) {
                // HATCHING / ONBOARDING SCREEN
                OnboardingEggView(onCreatePet = { name, breed ->
                    viewModel.createPet(name, breed)
                })
            } else {
                // PRIMARY GAMEPLAY VIEW - Vintage Cyber Egg Console styled in Natural Tones
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Bar showing Pet Title and Basic Info
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🎮 TOMORACHI",
                                color = NaturalText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "Mascota: ${state.name.uppercase(Locale.getDefault())}",
                                color = NaturalPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Gold coins balance
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(NaturalAccent)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = "🪙 ", fontSize = 14.sp)
                            Text(
                                text = "${state.coins}",
                                color = NaturalPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Handheld Console Housing
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(NaturalCard)
                            .border(3.dp, NaturalBorder, RoundedCornerShape(32.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // 1. Digital LCD screen container
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(if (state.isSleeping) SolidBlack else NaturalBorder.copy(alpha = 0.25f))
                                    .border(4.dp, Color.White, RoundedCornerShape(24.dp))
                                    .shadow(2.dp, RoundedCornerShape(24.dp))
                                    .padding(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // LCD-Gauges / Simple icons at top
                                    LcdStatsBar(state = state)
 
                                    // Pet Sprite (Central LCD viewport)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Scanlines visual effect overlay (retro arcade detail)
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            repeat(25) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.dp)
                                                        .background(if (state.isSleeping) Color(0x1AFFFFFF) else Color(0x06000000))
                                                )
                                            }
                                        }
 
                                        // Render character and poop icons
                                        PetDisplay(
                                            state = state,
                                            equippedAccessory = equippedAccessory
                                        )
                                    }
 
                                    // Console Live Info Log Bubble
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (state.isSleeping) Color(0xFF1E1E1E) else NaturalAccent.copy(alpha = 0.6f))
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = gameLog,
                                            color = if (state.isSleeping) Color.LightGray else NaturalText,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
 
                            Spacer(modifier = Modifier.height(16.dp))
 
                            // 2. Physical button deck
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ConsoleButtonAction(
                                    tag = "feed_button",
                                    iconSymbol = "🍖",
                                    label = "COMIDA",
                                    onClick = { showFoodMenu = true }
                                )
                                ConsoleButtonAction(
                                    tag = "play_button",
                                    iconSymbol = "🎮",
                                    label = "JUGAR",
                                    onClick = { showMinigameSelector = true }
                                )
                                ConsoleButtonAction(
                                    tag = "clean_button",
                                    iconSymbol = "🧹",
                                    label = "LIMPIAR",
                                    onClick = { viewModel.cleanPoop() }
                                )
                                ConsoleButtonAction(
                                    tag = "lights_button",
                                    iconSymbol = "💡",
                                    label = if (state.isSleeping) "DESPERT." else "DORMIR",
                                    onClick = { viewModel.toggleSleep() }
                                )
                            }
 
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ConsoleButtonAction(
                                    tag = "heal_button",
                                    iconSymbol = "💊",
                                    label = "CURAR",
                                    onClick = { viewModel.healPet() }
                                )
                                ConsoleButtonAction(
                                    tag = "shop_button",
                                    iconSymbol = "👒",
                                    label = "TIENDA",
                                    onClick = { showShopMenu = true }
                                )
                            }
                        }
                    }
 
                    Spacer(modifier = Modifier.height(16.dp))
 
                    // 3. Bottom developer options panel (cleanly arranged)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp),
                        colors = CardDefaults.cardColors(containerColor = NaturalCard),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, NaturalBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "HERRAMIENTAS DE PRUEBA (TRUCOS)",
                                color = NaturalLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                TextButton(
                                    onClick = { viewModel.forceStatDecayDebug() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = NaturalLabel)
                                ) {
                                    Text("⚡ Forzar Hambre", fontSize = 10.sp)
                                }
                                TextButton(
                                    onClick = { viewModel.gainCoinsDebug() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = NaturalLabel)
                                ) {
                                    Text("🪙 +100 Oro", fontSize = 10.sp)
                                }
                                TextButton(
                                    onClick = { viewModel.resetGame() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = NaturalPrimary)
                                ) {
                                    Text("⚠️ Reiniciar", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // --- FOOD DIALOG MENU ---
            if (showFoodMenu) {
                FoodSelectBottomSheet(
                    coins = petState?.coins ?: 0,
                    onFoodSelected = { type ->
                        viewModel.feed(type)
                        showFoodMenu = false
                    },
                    onDismiss = { showFoodMenu = false }
                )
            }

            // --- MINIGAME SELECTION ---
            if (showMinigameSelector) {
                MinigameSelectorDialog(
                    onChooseGame = { gameId ->
                        activeMinigameType = gameId
                        showMinigameSelector = false
                    },
                    onDismiss = { showMinigameSelector = false }
                )
            }

            // --- DECORATIVE ACCESSORIES SHOP MENU ---
            if (showShopMenu) {
                ShopAccessoryDialog(
                    coins = petState?.coins ?: 0,
                    activeAccessory = equippedAccessory,
                    onBuyEquip = { hatId, cost ->
                        viewModel.buyAccessory(hatId, cost)
                    },
                    onToggle = { hatId ->
                        viewModel.toggleAccessory(hatId)
                    },
                    onDismiss = { showShopMenu = false }
                )
            }

            // --- MINIGAME INTERACTIVE POP-UP SESSIONS ---
            activeMinigameType?.let { miniGameId ->
                when (miniGameId) {
                    "RPS" -> {
                        RockPaperScissorsGameView(
                            onGameFinished = { earnedCoins, happinessGained, logMsg ->
                                viewModel.playMiniGame(earnedCoins, happinessGained, logMsg)
                                activeMinigameType = null
                            },
                            onDismiss = { activeMinigameType = null }
                        )
                    }
                    "SPEED" -> {
                        PopBubblesSpeedGameView(
                            onGameFinished = { earnedCoins, happinessGained, logMsg ->
                                viewModel.playMiniGame(earnedCoins, happinessGained, logMsg)
                                activeMinigameType = null
                            },
                            onDismiss = { activeMinigameType = null }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// ONBOARDING / CREATOR VIEW
// ==========================================
@Composable
fun OnboardingEggView(onCreatePet: (String, String) -> Unit) {
    var nameInput by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("TAMACHI") } // TAMACHI, NYANKO, DORAGON

    val infiniteTransition = rememberInfiniteTransition(label = "eggGlow")
    val eggScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eggScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .widthIn(max = 400.dp),
        colors = CardDefaults.cardColors(containerColor = NaturalCard),
        border = BorderStroke(2.dp, NaturalBorder),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "¡NUEVO TOMORACHI!",
                color = NaturalText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text(
                text = "Personaliza tu huevo digital",
                color = NaturalLabel,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Animated Floating Egg Graphic
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(eggScale),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = when (selectedType) {
                                    "NYANKO" -> listOf(Color(0xFF80DEEA), Color(0xFF00ACC1))
                                    "DORAGON" -> listOf(Color(0xFFFFCC80), Color(0xFFFB8C00))
                                    else -> listOf(Color(0xFFC5E1A5), Color(0xFF7CB342))
                                }
                            )
                        )
                        .border(3.dp, Color.White, CircleShape)
                ) {
                    Text(
                        text = "🥚",
                        fontSize = 56.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                // Glowing aura
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .border(1.dp, NaturalBorder.copy(alpha = 0.5f), CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Breed Choice selection
            Text(
                text = "ELIGE LA ESPECIE:",
                color = NaturalLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    Triple("TAMACHI", "🟢 Planta", "Fácil, alegre"),
                    Triple("NYANKO", "🐱 Gato", "Juguetón, veloz"),
                    Triple("DORAGON", "🐲 Dragón", "Dormilón, fuerte")
                ).forEach { breed ->
                    val isSelected = selectedType == breed.first
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NaturalPrimary else NaturalAccent)
                            .clickable { selectedType = breed.first }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = breed.second,
                            color = if (isSelected) Color.White else NaturalButtonText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = breed.third,
                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else NaturalLabel,
                            fontSize = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text Input for Name
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it.take(12) },
                label = { Text("Nombre de la Mascota") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = NaturalText,
                    unfocusedTextColor = NaturalText,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedLabelColor = NaturalPrimary,
                    unfocusedLabelColor = NaturalLabel,
                    focusedBorderColor = NaturalPrimary,
                    unfocusedBorderColor = NaturalBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Create button
            Button(
                onClick = { onCreatePet(nameInput, selectedType) },
                colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hatch_button")
            ) {
                Text(
                    text = "🍳 ¡EMPOLLAR MASCOTA! 🌈",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// ==========================================
// CUSTOM RENDERING: PET AND POOPS IMAGES
// ==========================================
@Composable
fun PetDisplay(state: PetState, equippedAccessory: String) {
    // 1. Squash bounce visual infinite animation
    val infiniteTransition = rememberInfiniteTransition(label = "petDance")
    val scaleX by infiniteTransition.animateFloat(
        initialValue = 1.06f,
        targetValue = 0.94f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounceX"
    )
    val scaleY by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounceY"
    )

    // Compute expressions based on pet metrics
    val moodSymbol = when {
        state.isDead -> "DEAD"
        state.isSleeping -> "SLEEPING"
        state.isSick -> "SICK"
        state.hunger < 35 -> "HUNGRY"
        state.happiness < 35 -> "SAD"
        state.happiness > 80f -> "EXCITED"
        else -> "NORMAL"
    }

    val spriteText = getPetSprite(state.characterType, state.evolutionStage, moodSymbol)
    val spriteColor = when (state.characterType) {
        "NYANKO" -> if (state.isSleeping) Color.LightGray else Color(0xFFFFF176) // Yellowish nice cat
        "DORAGON" -> if (state.isSleeping) Color.LightGray else Color(0xFFFFB74D) // Amber dragon
        else -> if (state.isSleeping) Color.LightGray else Color(0xFFAED581) // Green tamachi
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Poop graphics layout context (rendered relative to pet base coords)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(4) { i ->
                val visible = state.poopCount > i
                AnimatedVisibility(
                    visible = visible,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Text(text = "💩", fontSize = 24.sp, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }

        // Sleeping ZZZ floaters
        if (state.isSleeping) {
            val zTransition = rememberInfiniteTransition(label = "sleepZ")
            val zOffset by zTransition.animateFloat(
                initialValue = 0f,
                targetValue = -35f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "zFloat"
            )
            val zAlpha by zTransition.animateFloat(
                initialValue = 1f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "zFade"
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-20).dp, y = zOffset.dp)
            ) {
                Text(
                    text = "zZZ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = zAlpha),
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Sick germ animation
        if (state.isSick) {
            Text(
                text = "🤢",
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 10.dp, y = 10.dp)
            )
        }

        // Pet rendering with accessories overlay stack
        Box(
            modifier = Modifier
                .wrapContentSize()
                .scale(
                    scaleX = if (state.isSleeping || state.isDead) 1f else scaleX,
                    scaleY = if (state.isSleeping || state.isDead) 1f else scaleY
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Equiped crown/hat rendering directly resting over pet's forehead!
                if (equippedAccessory.isNotBlank()) {
                    val accessoryIcon = when (equippedAccessory) {
                        "👑 Corona Real" -> "👑"
                        "🕶️ Gafas Cool" -> "🕶️"
                        "🎀 Lazo Rosa" -> "🎀"
                        "🎩 Chef Hat" -> "🎩"
                        else -> ""
                    }
                    Text(
                        text = accessoryIcon,
                        fontSize = 32.sp,
                        modifier = Modifier
                            .offset(y = 12.dp)
                            .shadow(2.dp, CircleShape)
                    )
                }

                // Beautiful circle container representing design theme HTML:
                // w-32 h-32 bg-[#EADDFF] rounded-full relative shadow-lg flex items-center justify-center border-b-8 border-[#D0BCFF]
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .clip(CircleShape)
                        .background(if (state.isSleeping) Color(0x33FFFFFF) else NaturalAccent)
                        .border(BorderStroke(2.dp, Color.White), CircleShape)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = spriteText,
                        color = if (state.isSleeping) Color.DarkGray else NaturalButtonText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Evolution descriptor tag text
                Text(
                    text = "${state.evolutionStage} (Age: ${state.age}h)",
                    color = if (state.isSleeping) Color.DarkGray else NaturalPrimary.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

// Helper to choose the right raw visual text representation
fun getPetSprite(breed: String, stage: String, mood: String): String {
    if (mood == "DEAD") {
        return "👼 (x_x)"
    }
    return when (breed) {
        "NYANKO" -> {
            when (mood) {
                "SLEEPING" -> "  (= 𖦹 - 𖦹 =)\n ฅ   ฅ "
                "SICK" -> "  (； ﹏ ；)\n ฅ   ฅ "
                "HUNGRY" -> "  (=; ｪ ;=)\n ฅ  🍕 ฅ "
                "SAD" -> "   (=‐ ‐=)\n ฅ   ฅ "
                "EXCITED" -> "(=✪ ヮ ✪=)ﾉ\n ฅ   ฅ "
                else -> { // Normal stages
                    when (stage) {
                        "BABY" -> "(=•ㅅ•=)"
                        "CHILD" -> " (๑•͈ᴗ•͈)\nฅ     ฅ"
                        "TEEN" -> " ฅ(⚈ᴗ⚈)ฅ\n  (  ) "
                        else -> "  (=^-ω-^=)\n ฅ(  )(  )ฅ" // Adult NYANKO
                    }
                }
            }
        }
        "DORAGON" -> {
            when (mood) {
                "SLEEPING" -> "  ( - . - ) zZZ\n 🦚  🦚 "
                "SICK" -> "  (o T - T o)\n 🦚  🦚 "
                "HUNGRY" -> "   ( ＿ ＿ )\n 🦚  🔥 🦚 "
                "SAD" -> "   ( ＞Д＜ )\n 🦚  🦚 "
                "EXCITED" -> "(ง★ ▽ ★)ง 🔥\n 🦚  🦚"
                else -> { // Normal stages
                    when (stage) {
                        "BABY" -> "(• ө •)"
                        "CHILD" -> " (づ｡◕‿‿◕｡)づ"
                        "TEEN" -> " 🦖 (ง ˘◇˘ )ง\n  /  \\ "
                        else -> "🐉 (★≧▽^))★☆\n  / == \\ " // Adult
                    }
                }
            }
        }
        else -> { // Standard TAMACHI
            when (mood) {
                "SLEEPING" -> " ( ˘ ω ˘ )\n  u   u "
                "SICK" -> "  (¯ ― ¯٥)\n  u   u "
                "HUNGRY" -> " (；′ ⌒ ｀)\n  u  🍎 u "
                "SAD" -> "  (。‐ _ ‐。)\n  u   u "
                "EXCITED" -> " (☆ ▽ ☆)✧\n  u   u "
                else -> { // Normal stages
                    when (stage) {
                        "BABY" -> "( •_• )"
                        "CHILD" -> " ( • ‿ • )\n  u   u "
                        "TEEN" -> " ( ⌐■ _ ■ )\n  u   u "
                        else -> " ( ง'̀ - '́)ง ♥\n  u   u " // Adult
                    }
                }
            }
        }
    }
}

// ==========================================
// CENTRAL PANEL: LCD GAUGE AND STATUSES
// ==========================================
@Composable
fun LcdStatsBar(state: PetState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Individual stat values
        LcdStatIcon(label = "🍖", value = state.hunger)
        LcdStatIcon(label = "❤️", value = state.happiness)
        LcdStatIcon(label = "⚡", value = state.energy)
        LcdStatIcon(label = "🧹", value = state.hygiene)

        // Sick and Alive indicators
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 2.dp)
        ) {
            Text(
                text = "🩺",
                fontSize = 11.sp,
                color = if (state.isSick) Color.Red else NaturalLabel.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (state.isSick) Color.Red else if (state.isSleeping) Color.DarkGray else Color.Green)
            )
        }
    }
}

@Composable
fun LcdStatIcon(label: String, value: Float) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(NaturalCard)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.width(44.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp
            )
            Text(
                text = "${value.toInt()}%",
                color = NaturalPrimary,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        // Progress track: bg-[#E7E0EC] rounded-full, fill bg-[#6750A4]
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(NaturalTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (value / 100f).coerceIn(0f, 1f))
                    .background(NaturalPrimary)
            )
        }
    }
}

// ==========================================
// CUSTOM ACTION BUTTON MODULE
// ==========================================
@Composable
fun ConsoleButtonAction(
    tag: String,
    iconSymbol: String,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        // Oval tactile micro button - styled matching design theme HTML:
        // bg-[#E8DEF8] text-[#1D192B] rounded-2xl shadow-sm border border-[#D0BCFF]
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NaturalButtonBg)
                .border(1.dp, NaturalBorder, RoundedCornerShape(16.dp))
                .clickable { onClick() }
                .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp))
                .testTag(tag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iconSymbol,
                fontSize = 24.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = NaturalLabel,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.5.sp
        )
    }
}

// ==========================================
// FEED CHOOSER (BOTTOM SHEET / SHEET VIEW)
// ==========================================
@Composable
fun FoodSelectBottomSheet(
    coins: Int,
    onFoodSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = NaturalCard),
            border = BorderStroke(1.dp, NaturalBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🍔 MENU DEL CHEF MASCOTA",
                    color = NaturalText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // List food items
                val foodItems = listOf(
                    Triple("APPLE", "🍎 Manzana crujiente", "Costo: Gratis | Hambre +15"),
                    Triple("COOKIE", "🍪 Galleta de Azúcar", "Costo: 6 🪙 | Hambre +10, Felicidad +25, Higiene -10"),
                    Triple("PIZZA", "🍕 Porción de Pizza", "Costo: 15 🪙 | Hambre +40, Felicidad +15, Higiene -12 (Poop!)")
                )

                foodItems.forEach { food ->
                    val isLocked = food.first == "COOKIE" && coins < 6 || food.first == "PIZZA" && coins < 15

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isLocked) Color.LightGray.copy(alpha = 0.15f) else NaturalButtonBg)
                            .clickable(enabled = !isLocked) { onFoodSelected(food.first) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = food.second,
                                color = if (isLocked) NaturalLabel else NaturalText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = food.third,
                                color = if (isLocked) NaturalLabel.copy(alpha = 0.6f) else NaturalLabel,
                                fontSize = 10.sp
                            )
                        }

                        if (isLocked) {
                            Text(text = "🔒", fontSize = 14.sp)
                        } else {
                            Text(text = "▶️", color = NaturalPrimary, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = NaturalPrimary)
                ) {
                    Text("Cerrar Menú")
                }
            }
        }
    }
}

// ==========================================
// MINIGAME SELECTION VIEW
// ==========================================
@Composable
fun MinigameSelectorDialog(
    onChooseGame: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = NaturalCard),
            border = BorderStroke(1.dp, NaturalBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏆 SELECCIONA MINIJUECO",
                    color = NaturalText,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Matchups
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NaturalButtonBg)
                        .clickable { onChooseGame("RPS") }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "✊✌️✋", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                    Column {
                        Text(
                            text = "Piedra, Papel o Tijera",
                            color = NaturalText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "¡Reta a tu pet! Costo: 10 Energía | Gana hasta +15🪙 y mucho amor.",
                            color = NaturalLabel,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NaturalButtonBg)
                        .clickable { onChooseGame("SPEED") }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⚡💥", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
                    Column {
                        Text(
                            text = "Reflejos del Huevo",
                            color = NaturalText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Tap veloz al destello estelar. ¡Toma 10s! Gana hasta +25🪙 salvajes.",
                            color = NaturalLabel,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = NaturalPrimary)
                ) {
                    Text("Volver")
                }
            }
        }
    }
}

// ==========================================
// ACCESSORY STORE DIALOG
// ==========================================
@Composable
fun ShopAccessoryDialog(
    coins: Int,
    activeAccessory: String,
    onBuyEquip: (String, Int) -> Unit,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = NaturalCard),
            border = BorderStroke(1.dp, NaturalBorder),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "👑 TIENDA DE ACCESORIOS",
                    color = NaturalPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Decora tu pet y aumenta su felicidad radicalmente.",
                    color = NaturalLabel,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val accessories = listOf(
                    Pair("👑 Corona Real", 50),
                    Pair("🕶️ Gafas Cool", 30),
                    Pair("🎀 Lazo Rosa", 20),
                    Pair("🎩 Chef Hat", 40)
                )

                accessories.forEach { item ->
                    val isEquipped = activeAccessory == item.first
                    val isAffordable = coins >= item.second

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isEquipped) NaturalPrimary else NaturalButtonBg
                            )
                            .clickable {
                                if (isEquipped) {
                                    // De-equip
                                    onToggle(item.first)
                                } else {
                                    // Try purchase setup
                                    if (isAffordable) {
                                        onBuyEquip(item.first, item.second)
                                    }
                                }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = item.first,
                                color = if (isEquipped) Color.White else NaturalText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (isEquipped) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.3f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text("EQUIPADO", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (!isEquipped) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${item.second} 🪙",
                                    color = if (isAffordable) NaturalPrimary else Color.Red,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "🛒", fontSize = 12.sp)
                            }
                        } else {
                            Text(text = "❌ Quitar", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = NaturalPrimary)
                ) {
                    Text("Cerrar Tienda")
                }
            }
        }
    }
}

// ==========================================
// MINIGAME A: ROCK PAPER SCISSORS (tactile)
// ==========================================
@Composable
fun RockPaperScissorsGameView(
    onGameFinished: (Int, Float, String) -> Unit,
    onDismiss: () -> Unit
) {
    var gameState by remember { mutableStateOf("CHOOSE") } // CHOOSE, WEIGH, RESULT
    var playerItem by remember { mutableStateOf("") } // ROCK, PAPER, SCISSORS
    var petItem by remember { mutableStateOf("") }
    var resultDeclaration by remember { mutableStateOf("") }
    var earnLog by remember { mutableStateOf(Pair(0, 0f)) }

    val coroutineScope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = NaturalCard),
            border = BorderStroke(1.dp, NaturalBorder),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "✊⚔️✋ CACHIPÚN RETO",
                    color = NaturalText,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (gameState == "CHOOSE") {
                    Text(
                        text = "Elige una táctica rápida:",
                        color = NaturalLabel,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(
                            Pair("ROCK", "✊ Piedra"),
                            Pair("PAPER", "✋ Papel"),
                            Pair("SCISSORS", "✌️ Tijera")
                        ).forEach { tactic ->
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(NaturalButtonBg)
                                    .border(1.dp, NaturalBorder, CircleShape)
                                    .clickable {
                                        playerItem = tactic.first
                                        gameState = "WEIGH"
                                        coroutineScope.launch {
                                            delay(1200) // suspense timing
                                            val choices = listOf("ROCK", "PAPER", "SCISSORS")
                                            petItem = choices.random()
                                            
                                            // Compute match mechanics
                                            val (coins, happiness, summary) = when {
                                                playerItem == petItem -> {
                                                    Triple(6, 10f, "¡Ha sido un EMPATE total!")
                                                }
                                                (playerItem == "ROCK" && petItem == "SCISSORS") ||
                                                (playerItem == "PAPER" && petItem == "ROCK") ||
                                                (playerItem == "SCISSORS" && petItem == "PAPER") -> {
                                                    Triple(16, 25f, "🏆 ¡GANASTE el combate!")
                                                }
                                                else -> {
                                                    Triple(3, 6f, "😢 Perdiste, ¡inténtalo de nuevo!")
                                                }
                                            }

                                            earnLog = Pair(coins, happiness)
                                            resultDeclaration = summary
                                            gameState = "RESULT"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = tactic.second, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NaturalButtonText)
                            }
                        }
                    }
                }

                if (gameState == "WEIGH") {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(text = "✊ 🔄 ✋", fontSize = 48.sp, modifier = Modifier.scale(1.2f))
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(text = "Tu Pet está pensando...", color = NaturalLabel, fontSize = 14.sp)
                }

                if (gameState == "RESULT") {
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tú", color = NaturalLabel, fontSize = 11.sp)
                            Text(
                                text = when (playerItem) {
                                    "ROCK" -> "✊"
                                    "PAPER" -> "✋"
                                    else -> "✌️"
                                },
                                fontSize = 38.sp
                            )
                        }
                        Text("VS", color = NaturalPrimary, fontWeight = FontWeight.Black)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Pet", color = NaturalLabel, fontSize = 11.sp)
                            Text(
                                text = when (petItem) {
                                    "ROCK" -> "✊"
                                    "PAPER" -> "✋"
                                    else -> "✌️"
                                },
                                fontSize = 38.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = resultDeclaration,
                        color = NaturalPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Recibes +${earnLog.first} 🪙 y tu pet gana +${earnLog.second.toInt()}% Felicidad.",
                        color = NaturalText,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val detailText = "🕹️ Jugaste Cachipún contra tu pet. Resultado: $resultDeclaration (+${earnLog.first} 🪙)"
                            onGameFinished(earnLog.first, earnLog.second, detailText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Aceptar Recompensa", color = Color.White)
                    }
                }
            }
        }
    }
}

// ==========================================
// MINIGAME B: CLICK INTENSITY (VELOCIDAD HUEVO)
// ==========================================
@Composable
fun PopBubblesSpeedGameView(
    onGameFinished: (Int, Float, String) -> Unit,
    onDismiss: () -> Unit
) {
    var gameRunning by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }
    var secondsLeft by remember { mutableStateOf(10) }
    var currentTargetCell by remember { mutableStateOf(0) } // Grid cell position 0 to 3

    val coroutineScope = rememberCoroutineScope()

    // Timer control
    LaunchedEffect(gameRunning) {
        if (gameRunning) {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
            gameRunning = false // Game complete!
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = NaturalCard),
            border = BorderStroke(1.dp, NaturalBorder),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🍳 EL HUEVO VELOZ",
                    color = NaturalText,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                if (!gameRunning && secondsLeft == 10) {
                    Text(
                        text = "¡Presiona el destello estelar tan rápido como puedas cuando aparezca en las celdas!",
                        color = NaturalLabel,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    Button(
                        onClick = {
                            gameRunning = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("¡EMPEZAR COMBATE! 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else if (gameRunning && secondsLeft > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Puntaje: $score ⚡", color = NaturalPrimary, fontWeight = FontWeight.Bold)
                        Text(text = "Tiempo: ${secondsLeft}s ⏰", color = NaturalPrimary, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2x2 grid containing only 1 active pulsing star
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NaturalTrack)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (currentTargetCell == 0) NaturalAccent else Color.White.copy(alpha = 0.4f))
                                    .clickable {
                                        if (currentTargetCell == 0) {
                                            score++
                                            currentTargetCell = (0..3).filter { it != 0 }.random()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentTargetCell == 0) {
                                    Text("⭐ TAB!", fontSize = 16.sp, fontWeight = FontWeight.Black, color = NaturalButtonText)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (currentTargetCell == 1) NaturalAccent else Color.White.copy(alpha = 0.4f))
                                    .clickable {
                                        if (currentTargetCell == 1) {
                                            score++
                                            currentTargetCell = (0..3).filter { it != 1 }.random()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentTargetCell == 1) {
                                    Text("⭐ TAB!", fontSize = 16.sp, fontWeight = FontWeight.Black, color = NaturalButtonText)
                                }
                            }
                        }

                        Row(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (currentTargetCell == 2) NaturalAccent else Color.White.copy(alpha = 0.4f))
                                    .clickable {
                                        if (currentTargetCell == 2) {
                                            score++
                                            currentTargetCell = (0..3).filter { it != 2 }.random()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentTargetCell == 2) {
                                    Text("⭐ TAB!", fontSize = 16.sp, fontWeight = FontWeight.Black, color = NaturalButtonText)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (currentTargetCell == 3) NaturalAccent else Color.White.copy(alpha = 0.4f))
                                    .clickable {
                                        if (currentTargetCell == 3) {
                                            score++
                                            currentTargetCell = (0..3).filter { it != 3 }.random()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentTargetCell == 3) {
                                    Text("⭐ TAB!", fontSize = 16.sp, fontWeight = FontWeight.Black, color = NaturalButtonText)
                                }
                            }
                        }
                    }
                } else if (secondsLeft == 0) {
                    // Result computation
                    val (coins, happiness, label) = when {
                        score >= 12 -> Triple(26, 25f, "🏆 ¡SÚPER VELOCIDAD LEGENDARIA!")
                        score >= 6 -> Triple(12, 15f, "👍 ¡Excelente esfuerzo stelar!")
                        else -> Triple(4, 5f, "🐌 ¡Un poco más de velocidad para la próxima!")
                    }

                    Text(
                        text = label,
                        color = NaturalPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "¡Lograste dar $score toques con éxito!",
                        color = NaturalLabel,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = "Te adjudicas +$coins 🪙 y tu pet gana +${happiness.toInt()}% Felicidad.",
                        color = NaturalText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val detail = "⚡ Completaste Huevo Veloz con $score aciertos. Recompensa: $coins🪙"
                            onGameFinished(coins, happiness, detail)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NaturalPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reclamar Premios ✨", color = Color.White)
                    }
                }
            }
        }
    }
}
