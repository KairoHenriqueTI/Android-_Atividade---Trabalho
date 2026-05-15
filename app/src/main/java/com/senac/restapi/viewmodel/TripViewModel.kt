package com.senac.restapi.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.senac.restapi.database.AppDatabase
import com.senac.restapi.database.TripEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class TripOperationState {
    object Idle : TripOperationState()
    object Loading : TripOperationState()
    object Success : TripOperationState()
    data class Error(val message: String) : TripOperationState()
}

class TripViewModel(application: Application) : AndroidViewModel(application) {

    private val tripDao = AppDatabase.getInstance(application).tripDao()

    private val _operationState = MutableStateFlow<TripOperationState>(TripOperationState.Idle)
    val operationState: StateFlow<TripOperationState> = _operationState

    private val _currentUserId = MutableStateFlow<Int?>(null)
    private val _currentCity = MutableStateFlow<String?>(null)

    fun setCurrentUserId(userId: Int) {
        _currentUserId.value = userId
    }

    fun setCurrentCity(city: String) {
        _currentCity.value = city
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val userTrips: StateFlow<List<TripEntity>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null) {
                tripDao.getTripsByUserId(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentCityTrip: StateFlow<TripEntity?> = combine(_currentUserId, _currentCity) { userId, city ->
        userId to city
    }.flatMapLatest { (userId, city) ->
        if (userId != null && !city.isNullOrBlank()) {
            tripDao.getCurrentTripByCity(
                userId = userId,
                cidade = city,
                dataAtual = System.currentTimeMillis()
            )
        } else {
            flowOf(null)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun addTrip(
        userId: Int,
        destino: String,
        tipo: String,
        dataInicio: Long,
        dataFim: Long,
        orcamento: Double
    ) {
        viewModelScope.launch {
            _operationState.value = TripOperationState.Loading
            try {
                val trip = TripEntity(
                    userId = userId,
                    destino = destino,
                    tipo = tipo,
                    dataInicio = dataInicio,
                    dataFim = dataFim,
                    orcamento = orcamento
                )
                tripDao.insertTrip(trip)
                _operationState.value = TripOperationState.Success
            } catch (e: Exception) {
                _operationState.value = TripOperationState.Error("Erro ao adicionar viagem: ${e.message}")
            }
        }
    }

    fun updateTrip(trip: TripEntity) {
        viewModelScope.launch {
            _operationState.value = TripOperationState.Loading
            try {
                tripDao.updateTrip(trip)
                _operationState.value = TripOperationState.Success
            } catch (e: Exception) {
                _operationState.value = TripOperationState.Error("Erro ao atualizar viagem: ${e.message}")
            }
        }
    }

    fun deleteTrip(trip: TripEntity) {
        viewModelScope.launch {
            _operationState.value = TripOperationState.Loading
            try {
                tripDao.deleteTrip(trip)
                _operationState.value = TripOperationState.Success
            } catch (e: Exception) {
                _operationState.value = TripOperationState.Error("Erro ao excluir viagem: ${e.message}")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = TripOperationState.Idle
    }
}
