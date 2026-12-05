package ru.pnzgu.cookbook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.pnzgu.cookbook.data.local.entity.FavoriteEntity
import ru.pnzgu.cookbook.data.local.entity.RecipeEntity

@Dao
interface RecipeDao {
    @Query("SELECT * FROM RECIPES")
    fun observeRecipes(): Flow<List<RecipeEntity>>

    @Upsert
    suspend fun upsertRecipes(
        recipes: List<RecipeEntity>
    )

    @Query("SELECT recipeId From favorites")
    fun observeFavoritesIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(
        favorite: FavoriteEntity
    )

    @Query("DELETE FROM favorites WHERE recipeId = :id")
    suspend fun removeFavorite(id: Int)
}