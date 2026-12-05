package ru.pnzgu.cookbook.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.pnzgu.cookbook.data.Recipe
import ru.pnzgu.cookbook.data.remote.RecipeApi
import ru.pnzgu.cookbook.data.local.dao.RecipeDao
import ru.pnzgu.cookbook.data.local.entity.FavoriteEntity

class RoomRecipeRepository(
    private val api: RecipeApi,
    private val dao: RecipeDao
) {
    val recipes: Flow<List<Recipe>> =
        dao.observeRecipes().map { list ->
            list.map {it.toRecipe()}
        }

    val favoriteIds: Flow<Set<Int>> =
        dao.observeFavoritesIds().map { it.toSet() }

    suspend fun refresh() {
        val recipes = api.getRecipes()
        dao.upsertRecipes(
            recipes.map { it.toEntity() }
        )
    }

    suspend fun setFavorite(id: Int, fav: Boolean) {
        if (fav) {
            dao.addFavorite(FavoriteEntity(id))
        }
        else {
            dao.removeFavorite(id)
        }
    }
}