package ru.pnzgu.cookbook.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import ru.pnzgu.cookbook.data.Recipe

interface RecipeApi {
    @GET("recipes")
    suspend fun getRecipes(): List<Recipe>

    @GET("recipes/{id}")
    suspend fun getRecipe(@Path("id") id: Int): Recipe
}