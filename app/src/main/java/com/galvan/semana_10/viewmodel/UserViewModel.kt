package com.galvan.semana_10.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.galvan.semana_10.data.model.User
import com.galvan.semana_10.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estados posibles de la UI
 */
sealed class UserUiState {
    object Loading : UserUiState()
    data class Success(val users: List<User>) : UserUiState()
    data class Error(val message: String) : UserUiState()
}

/**
 * ViewModel que maneja la lógica de negocio y el estado de la UI
 */
class UserViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading)
    val uiState: StateFlow<UserUiState> = _uiState

    // Lista completa de usuarios (sin filtrar)
    private var allUsers: List<User> = emptyList()

    // Estado del texto de búsqueda
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    init {
        loadUsers()
    }

    /**
     * Función para cargar usuarios
     */
    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserUiState.Loading
            try {
                val users = repository.getUsers()
                allUsers = users
                _uiState.value = UserUiState.Success(users)
            } catch (e: Exception) {
                _uiState.value = UserUiState.Error(
                    e.message ?: "Error desconocido al cargar usuarios"
                )
            }
        }
    }

    /**
     * Actualizar el query de búsqueda y filtrar usuarios
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        filterUsers(query)
    }

    /**
     * Filtrar usuarios por nombre, email o username
     */
    private fun filterUsers(query: String) {
        if (query.isBlank()) {
            // Si no hay búsqueda, mostrar todos
            _uiState.value = UserUiState.Success(allUsers)
        } else {
            // Filtrar por nombre, email o username
            val filteredUsers = allUsers.filter { user ->
                user.name.contains(query, ignoreCase = true) ||
                        user.email.contains(query, ignoreCase = true) ||
                        user.username.contains(query, ignoreCase = true)
            }
            _uiState.value = UserUiState.Success(filteredUsers)
        }
    }

    /**
     * Limpiar búsqueda
     */
    fun clearSearch() {
        updateSearchQuery("")
    }
}
