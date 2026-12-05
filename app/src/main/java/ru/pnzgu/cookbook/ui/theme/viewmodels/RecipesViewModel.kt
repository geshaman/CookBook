package ru.pnzgu.cookbook.ui.theme.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.pnzgu.cookbook.data.Recipe
import ru.pnzgu.cookbook.data.repository.RoomRecipeRepository
import kotlinx.coroutines.flow.combine
import ru.pnzgu.cookbook.data.local.DatabaseProvider
import ru.pnzgu.cookbook.data.remote.RetrofitInstance

sealed interface UiEvent {
    data object LoadFailed: UiEvent
}

data class AppUiState(
    val recipes: List<Recipe> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val isAdmin: Boolean = false,
    val isLoading: Boolean = true,
)

class RecipesViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val repository = RoomRecipeRepository(
        RetrofitInstance.api,
        database.recipeDao()
    )

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _state = MutableStateFlow(AppUiState())
    val state: StateFlow<AppUiState> = _state.asStateFlow()

    init {
        observeData()
        load()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                repository.recipes,
                repository.favoriteIds
            ) { recipes, favoriteIds ->

                AppUiState(
                    recipes = recipes,
                    favoriteIds = favoriteIds,
                    isAdmin = _state.value.isAdmin,
                    isLoading = false
                )

            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                repository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                _events.send(UiEvent.LoadFailed)
            }
        }
    }

    fun toggleFavorite(id: Int, fav: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(id, fav)
        }
    }

    fun setAdmin(value: Boolean) {
        _state.update { it.copy(isAdmin = value) }
    }
}