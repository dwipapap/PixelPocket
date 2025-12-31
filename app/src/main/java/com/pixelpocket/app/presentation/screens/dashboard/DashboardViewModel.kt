package com.pixelpocket.app.presentation.screens.dashboard

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.core.util.CurrencyUtils
import com.pixelpocket.app.core.util.DateUtils
import com.pixelpocket.app.core.util.XpCalculator
import com.pixelpocket.app.domain.model.ItemType
import com.pixelpocket.app.domain.repository.CharacterRepository
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.TransactionRepository
import com.pixelpocket.app.domain.repository.UserRepository
import com.pixelpocket.app.presentation.components.character.AccessoryType
import com.pixelpocket.app.presentation.components.character.CharacterAppearance
import com.pixelpocket.app.presentation.components.character.CharacterType
import com.pixelpocket.app.presentation.components.character.OutfitType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class DashboardUiState(
    val username: String = "",
    val level: Int = 1,
    val currentXp: Int = 0,
    val xpToNextLevel: Int = 100,
    val xpProgress: Float = 0f,
    val coins: Int = 0,
    val todayIncome: String = "Rp 0",
    val todayExpense: String = "Rp 0",
    val completedHabits: Int = 0,
    val totalHabits: Int = 0,
    val currentStreak: Int = 0,
    val characterAppearance: CharacterAppearance = CharacterAppearance(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val transactionRepository: TransactionRepository,
    private val habitRepository: HabitRepository,
    private val characterRepository: CharacterRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        val todayStart = DateUtils.todayStartMillis()
        val todayEnd = DateUtils.todayEndMillis()
        
        combine(
            userRepository.getUser(),
            transactionRepository.getTotalIncome(todayStart, todayEnd),
            transactionRepository.getTotalExpense(todayStart, todayEnd),
            habitRepository.getTodayHabitsWithStatus(),
            characterRepository.getAllCharacters()
        ) { user, income, expense, habits, characters ->
            val currentCharacterId = user?.currentCharacterId ?: 1L
            val currentCharacter = characters.find { it.id == currentCharacterId }
            
            data class CombinedData(
                val user: com.pixelpocket.app.domain.model.User?,
                val income: Long,
                val expense: Long,
                val habits: List<com.pixelpocket.app.domain.model.Habit>,
                val characterName: String,
                val currentCharacterId: Long
            )
            
            CombinedData(user, income, expense, habits, currentCharacter?.name ?: "Sakura", currentCharacterId)
        }.flatMapLatest { data ->
            characterRepository.getEquippedCustomizations(data.currentCharacterId).map { customizations ->
                val xpProgress = data.user?.let {
                    val (current, needed) = XpCalculator.xpProgressInCurrentLevel(it.totalXp)
                    Pair(current, needed)
                } ?: Pair(0, 100)
                
                val completedCount = data.habits.count { it.isCompletedToday }
                val maxStreak = data.habits.maxOfOrNull { it.currentStreak } ?: 0
                
                val characterType = mapNameToCharacterType(data.characterName)
                val equippedOutfit = customizations
                    .find { it.itemType == ItemType.OUTFIT && it.isEquipped }
                    ?.let { mapToOutfitType(it.itemName) }
                    ?: OutfitType.DEFAULT
                val equippedAccessory = customizations
                    .find { it.itemType == ItemType.ACCESSORY && it.isEquipped }
                    ?.let { mapToAccessoryType(it.itemName) }
                    ?: AccessoryType.NONE
                
                DashboardUiState(
                    username = data.user?.username ?: "",
                    level = data.user?.level ?: 1,
                    currentXp = xpProgress.first,
                    xpToNextLevel = xpProgress.second,
                    xpProgress = if (xpProgress.second > 0) xpProgress.first.toFloat() / xpProgress.second.toFloat() else 0f,
                    coins = data.user?.coins ?: 0,
                    todayIncome = CurrencyUtils.formatRupiah(data.income),
                    todayExpense = CurrencyUtils.formatRupiah(data.expense),
                    completedHabits = completedCount,
                    totalHabits = data.habits.size,
                    currentStreak = maxStreak,
                    characterAppearance = CharacterAppearance(
                        characterType = characterType,
                        outfit = equippedOutfit,
                        accessory = equippedAccessory
                    ),
                    isLoading = false
                )
            }
        }.distinctUntilChanged()
        .onEach { state ->
            _uiState.value = state
        }.launchIn(viewModelScope)
    }
    
    private fun mapNameToCharacterType(name: String): CharacterType = when (name.lowercase()) {
        "sakura" -> CharacterType.SAKURA
        "luna" -> CharacterType.LUNA
        "mochi" -> CharacterType.MOCHI
        "kira" -> CharacterType.KIRA
        else -> CharacterType.SAKURA
    }
    
    private fun mapToOutfitType(name: String): OutfitType = when (name.lowercase()) {
        "default", "basic" -> OutfitType.DEFAULT
        "casual" -> OutfitType.CASUAL
        "fancy", "formal" -> OutfitType.FANCY
        "sporty", "athletic" -> OutfitType.SPORTY
        "cozy", "comfy" -> OutfitType.COZY
        else -> OutfitType.DEFAULT
    }
    
    private fun mapToAccessoryType(name: String): AccessoryType = when (name.lowercase()) {
        "bow", "ribbon" -> AccessoryType.BOW
        "hat", "cap" -> AccessoryType.HAT
        "glasses", "specs" -> AccessoryType.GLASSES
        "crown", "tiara" -> AccessoryType.CROWN
        "headphones", "earphones" -> AccessoryType.HEADPHONES
        else -> AccessoryType.NONE
    }
    
    fun initializeUser() {
        viewModelScope.launch {
            userRepository.createUser("Player")
        }
    }
}
