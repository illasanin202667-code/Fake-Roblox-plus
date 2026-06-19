package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RobloxViewModel(private val repository: UserRepository) : ViewModel() {

    // Theme and active screen
    private val _currentScreen = MutableStateFlow<Screen>(Screen.AgeCheck)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Loaded profile data
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Temporary age selection
    private val _selectedAge = MutableStateFlow<Int?>(null)
    val selectedAge: StateFlow<Int?> = _selectedAge.asStateFlow()

    private val _selectedTier = MutableStateFlow<RobloxTier?>(null)
    val selectedTier: StateFlow<RobloxTier?> = _selectedTier.asStateFlow()

    // Form inputs and validation errors
    private val _usernameInput = MutableStateFlow("")
    val usernameInput: StateFlow<String> = _usernameInput.asStateFlow()

    private val _passwordInput = MutableStateFlow("")
    val passwordInput: StateFlow<String> = _passwordInput.asStateFlow()

    private val _formError = MutableStateFlow<String?>(null)
    val formError: StateFlow<String?> = _formError.asStateFlow()

    // App alert / blocking overlay state
    private val _isAccountBlocked = MutableStateFlow(false)
    val isAccountBlocked: StateFlow<Boolean> = _isAccountBlocked.asStateFlow()

    // Chat Message state inside game places
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Voice chat microphone state (Verify only)
    private val _isMicEnabled = MutableStateFlow(false)
    val isMicEnabled: StateFlow<Boolean> = _isMicEnabled.asStateFlow()

    // Shop items list
    val shopItems = listOf(
        ShopItem("valk", "Valkyrie Helmet", "HAT", 250, "A legendary golden helmet with wings.", "VALKYRIE"),
        ShopItem("dom", "Dominus Empyreus", "HAT", 800, "The ultimate hood of shadow and prestige.", "DOMINUS"),
        ShopItem("fed", "Classic Fedora", "HAT", 80, "Sleek and classy virtual hat.", "FEDORA"),
        ShopItem("speed", "Speed Coil", "GAMEPASS", 100, "Interact to run twice as fast inside places!", "SPEED_COIL"),
        ShopItem("grav", "Gravity Coil", "GAMEPASS", 120, "Enables you to jump high, defying gravity!", "GRAVITY_COIL"),
        ShopItem("vip", "VIP Lounge Pass", "GAMEPASS", 150, "Gives you premium badge look.", "VIP_PASS")
    )

    // All Playable Places
    val playablePlaces = listOf(
        PlayPlace("adopt", "Adopt Me! 🐾", "Collect ultra-rare flying dragons and style cute pets.", "adopt_me", "Pets", "#FF6F91", coinsToReward = 20),
        PlayPlace("disaster", "Natural Disaster 🌪️", "Survive meteors, acid rain, and volcanic eruptions on interactive islands.", "disaster", "Storm", "#FFC75F", coinsToReward = 35),
        PlayPlace("murder", "Murder Mystery 🔪", "Evade the mysterious chaser, gather clues, and win matching rounds.", "murder", "Knife", "#C34A36", coinsToReward = 45),
        PlayPlace("runway", "Coil Runway ⚡", "Activate your extreme Speed & Gravity Coils to master supersonic speedways.", "runway", "Flash", "#4FFBDF", coinsToReward = 50)
    )

    // Active Place Simulation inside running canvas
    private val _activePlace = MutableStateFlow<PlayPlace?>(null)
    val activePlace: StateFlow<PlayPlace?> = _activePlace.asStateFlow()

    init {
        // Automatically fetch chat responses simulation when place runs
        startSimulatedChatNpcs()
    }

    fun setAge(age: Int) {
        _selectedAge.value = age
        _selectedTier.value = when {
            age in 5..8 -> RobloxTier.KIDS
            age in 9..17 -> RobloxTier.SELECT
            else -> RobloxTier.VERIFY
        }
        _currentScreen.value = Screen.LoginRegistration
        _formError.value = null
    }

    fun setUsername(username: String) {
        _usernameInput.value = username
    }

    fun setPassword(password: String) {
        _passwordInput.value = password
    }

    fun logout() {
        _currentUser.value = null
        _usernameInput.value = ""
        _passwordInput.value = ""
        _selectedAge.value = null
        _selectedTier.value = null
        _isAccountBlocked.value = false
        _currentScreen.value = Screen.AgeCheck
    }

    fun registerOrLogin() {
        val username = _usernameInput.value.trim()
        val password = _passwordInput.value.trim()
        val age = _selectedAge.value ?: 10
        val tier = _selectedTier.value?.name ?: "SELECT"

        if (username.isEmpty() || password.isEmpty()) {
            _formError.value = "Username and password cannot be empty!"
            return
        }

        // Validate Login requirements: Only English letters, digits, and symbols.
        val isEnglishOnly = username.all { it.code in 32..126 } // English ASCII letters, numbers, symbols
        val hasLetter = username.any { (it in 'a'..'z') || (it in 'A'..'Z') }
        val hasDigit = username.any { it.isDigit() }
        val hasSymbol = username.any { !it.isLetterOrDigit() }

        if (!isEnglishOnly) {
            _formError.value = "Only English characters are allowed!"
            return
        }
        if (!hasLetter || !hasDigit || !hasSymbol) {
            _formError.value = "Must contain English letters, at least one number, and one symbol (e.g. @, #, $, !)."
            return
        }

        viewModelScope.launch {
            val existingUser = repository.getUserByUsername(username)
            if (existingUser != null) {
                // If user exists, log in
                if (existingUser.passwordHash == password) {
                    if (existingUser.isBlocked) {
                        _isAccountBlocked.value = true
                        _currentUser.value = existingUser
                    } else {
                        _currentUser.value = existingUser
                        _currentScreen.value = Screen.Dashboard
                    }
                } else {
                    _formError.value = "Incorrect password for existing account!"
                }
            } else {
                // Determine starting Robux: Kids get 200 robux "just like that"
                val startingRobux = if (tier == "KIDS") 200 else 0

                val newUser = UserEntity(
                    username = username,
                    passwordHash = password,
                    age = age,
                    tier = tier,
                    robux = startingRobux
                )
                val newId = repository.insertUser(newUser)
                val savedUser = repository.getUserById(newId.toInt())
                _currentUser.value = savedUser
                // Navigate to Avatar Creator first for a fresh personalized build!
                _currentScreen.value = Screen.AvatarCreator
            }
        }
    }

    fun saveAvatarCustomization(
        torsoColor: String,
        limbColor: String,
        face: String,
        hair: String,
        bodyType: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(
                torsoColorHex = torsoColor,
                limbColorHex = limbColor,
                faceStyle = face,
                hairStyle = hair,
                bodyType = bodyType
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
            _currentScreen.value = Screen.Dashboard
        }
    }

    fun purchaseShopItem(item: ShopItem) {
        val user = _currentUser.value ?: return
        if (user.robux < item.price) {
            return // Not enough Robux
        }

        viewModelScope.launch {
            val updatedUser = when (item.id) {
                "valk" -> user.copy(robux = user.robux - item.price, headAccessory = "VALKYRIE")
                "dom" -> user.copy(robux = user.robux - item.price, headAccessory = "DOMINUS")
                "fed" -> user.copy(robux = user.robux - item.price, headAccessory = "FEDORA")
                "speed" -> user.copy(robux = user.robux - item.price, hasSpeedCoil = true)
                "grav" -> user.copy(robux = user.robux - item.price, hasGravityCoil = true)
                "vip" -> user.copy(robux = user.robux - item.price, hasVipPass = true)
                else -> user
            }
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
        }
    }

    fun buyRobuxPremium() {
        val user = _currentUser.value ?: return
        if (user.isPremium) return // Already premium

        viewModelScope.launch {
            val updatedUser = user.copy(
                isPremium = true,
                robux = user.robux + 1000 // Multiplier / subscriber reward!
            )
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
        }
    }

    fun addRobuxFree(amount: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(robux = user.robux + amount)
            repository.updateUser(updatedUser)
            _currentUser.value = updatedUser
        }
    }

    // Entering a Place
    fun enterPlace(place: PlayPlace) {
        _activePlace.value = place
        _chatMessages.value = listOf(
            ChatMessage("System", "Welcome to ${place.name}! Server size: 12 players. Enjoy! Check your gear."),
            ChatMessage("Builderman", "Hello! Welcome to my favorite place in the Roblox Simulator! 👋")
        )
        _currentScreen.value = Screen.PlaceActive(place.id)
    }

    fun exitPlace() {
        val place = _activePlace.value
        val user = _currentUser.value
        if (place != null && user != null) {
            // Reward user for playing upon completion!
            viewModelScope.launch {
                val reward = place.coinsToReward
                val updatedUser = user.copy(robux = user.robux + reward)
                repository.updateUser(updatedUser)
                _currentUser.value = updatedUser
            }
        }
        _activePlace.value = null
        _currentScreen.value = Screen.Dashboard
    }

    // Toggle voice mic
    fun toggleVoiceMic() {
        _isMicEnabled.value = !_isMicEnabled.value
    }

    // Send a text message with full moderation checks
    fun sendChatMessage(text: String) {
        val user = _currentUser.value ?: return
        if (text.trim().isEmpty()) return

        // 1. Post local user message
        val newMsg = ChatMessage(sender = user.username, text = text, isUser = true)
        _chatMessages.value = _chatMessages.value + newMsg

        // 2. Perform Sweairng/Moderation check
        val textLower = text.lowercase()
        val profanities = listOf(
            "сука", "дебіл", "дебил", "блядь", "блять",
            "шлюха", "гондон", "долбойоб", "долбоеб",
            "fuck", "bitch", "уйобок", "уебок"
        )

        val isSwearVerifyFound = textLower.contains("fuck")
        val isSwearNormalFound = profanities.any { textLower.contains(it) }

        // Rules:
        // Roblox Kids: (No chat exists, input blocked, details handled in UI)
        // Roblox Select: Swearing leads to ban!
        // Roblox Verify: Can write everything except the word "Fuck"!
        if (user.tier == "VERIFY") {
            if (isSwearVerifyFound) {
                blockAccountViolator()
            }
        } else if (user.tier == "SELECT") {
            if (isSwearNormalFound) {
                blockAccountViolator()
            }
        }
    }

    private fun blockAccountViolator() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val blockedUser = user.copy(isBlocked = true)
            repository.updateUser(blockedUser)
            _currentUser.value = blockedUser
            _isAccountBlocked.value = true
        }
    }

    // Simulate other NPC chatting dynamically to model a real active Roblox instance
    private fun startSimulatedChatNpcs() {
        val npcNames = listOf(
            "xX_RobloxFan_Xx", "AdoptMeLover_01", "Builderman", "NoobSlayer99", "PremiumGamer", "Petya_Ukraine", "Misha2015"
        )
        val kidsChats = listOf(
            "I love pet dragons! 🐲", "Is anyone online?", "Who wants to trade puppies?", "Let's run together!"
        )
        val normalChats = listOf(
            "Hey! Anyone want to play MM2?", "Look at my speed coil! ⚡", "I am saving up for Valkyrie hood", "Let's cooperate here guys!", "Add me as friend!", "Is anyone Premium here?"
        )
        val verifyChats = listOf(
            "Anyone on voice chat? Turn your speaker on!", "Yeah I'm verified 18+, got the voice waves!", "Just chilling on mm2 after a busy day", "Check out my visualizers guys", "Wow, that physics engine is cool"
        )

        viewModelScope.launch {
            while (true) {
                delay(8000)
                val user = _currentUser.value
                val place = _activePlace.value
                if (user != null && place != null) {
                    val messagesToChoose = when (user.tier) {
                        "VERIFY" -> verifyChats
                        else -> normalChats
                    }

                    val sender = npcNames.random()
                    val msgText = messagesToChoose.random()

                    // Random active speaker waveform indicator in Roblox Verify
                    val isVoiceActive = user.tier == "VERIFY" && Math.random() > 0.4

                    val incomingMsg = ChatMessage(
                        sender = sender,
                        text = msgText,
                        isUser = false,
                        isVoiceActive = isVoiceActive
                    )
                    _chatMessages.value = _chatMessages.value + incomingMsg
                }
            }
        }
    }
}

class RobloxViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RobloxViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RobloxViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
