package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.RacingCatalog
import com.example.data.RacingRepository
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.RaceRecordEntity
import com.example.model.CarGarageState
import com.example.model.ControlScheme
import com.example.model.RaceMode
import com.example.model.RaceSummary
import com.example.model.TrackSpec
import com.example.model.UpgradeStat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RacingUiState(
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val garageCars: List<CarGarageState> = emptyList(),
    val recentRecords: List<RaceRecordEntity> = emptyList(),
    val bestTimeByTrack: Map<String, Long> = emptyMap(),
    val bestEndlessScore: Int = 0,
    val isLoaded: Boolean = false
) {
    val activeCar: CarGarageState?
        get() = garageCars.firstOrNull { it.spec.id == profile.selectedCarId }
            ?: garageCars.firstOrNull()

    val activeTrack: TrackSpec
        get() = RacingCatalog.getTrack(profile.selectedTrackId)

    val activeMode: RaceMode
        get() = RaceMode.entries.firstOrNull { it.name == profile.selectedMode }
            ?: RaceMode.GRAND_PRIX

    val controlScheme: ControlScheme
        get() = ControlScheme.entries.firstOrNull { it.name == profile.controlScheme }
            ?: ControlScheme.ARCADE_PEDALS
}

class RacingViewModel(private val repository: RacingRepository) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner

    val uiState: StateFlow<RacingUiState> = combine(
        repository.profile,
        repository.garageCars,
        repository.recentRecords,
        repository.bestTimeByTrack,
        repository.bestEndlessScore
    ) { profile, cars, records, bestTimes, bestEndless ->
        RacingUiState(
            profile = profile,
            garageCars = cars,
            recentRecords = records,
            bestTimeByTrack = bestTimes,
            bestEndlessScore = bestEndless,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = RacingUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTrack(trackId: String) {
        viewModelScope.launch { repository.selectTrack(trackId) }
    }

    fun selectMode(mode: RaceMode) {
        viewModelScope.launch { repository.selectMode(mode) }
    }

    fun selectCar(carId: String) {
        viewModelScope.launch { repository.selectCar(carId) }
    }

    fun selectCarPaint(carId: String, paintIndex: Int) {
        viewModelScope.launch { repository.selectCarPaint(carId, paintIndex) }
    }

    fun updateControls(scheme: ControlScheme, autoThrottle: Boolean) {
        viewModelScope.launch { repository.updateControlSettings(scheme, autoThrottle) }
    }

    fun unlockCar(carId: String) {
        viewModelScope.launch {
            val ok = repository.unlockCar(carId)
            _statusBanner.value = if (ok) {
                "${RacingCatalog.getCar(carId).name} unlocked and equipped!"
            } else {
                "Not enough credits to unlock this car."
            }
        }
    }

    fun upgradeCar(carId: String, stat: UpgradeStat) {
        viewModelScope.launch {
            val ok = repository.upgradeCarStat(carId, stat)
            _statusBanner.value = if (ok) {
                "Upgrade installed!"
            } else {
                "Insufficient credits or stat already maxed."
            }
        }
    }

    suspend fun saveRaceSummary(summary: RaceSummary): RaceSummary {
        return repository.recordRaceResult(summary)
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    companion object {
        fun factory(repository: RacingRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RacingViewModel(repository) as T
                }
            }
    }
}
