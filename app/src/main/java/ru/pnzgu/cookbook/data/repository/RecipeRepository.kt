package ru.pnzgu.cookbook.data.repository

import ru.pnzgu.cookbook.data.Recipe

interface RecipeRepository {
    suspend fun getRecipes(): List<Recipe>
    suspend fun getRecipe(id: Int): Recipe?
}