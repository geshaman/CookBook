package ru.pnzgu.cookbook.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.pnzgu.cookbook.data.local.converter.Converters
import ru.pnzgu.cookbook.data.local.dao.RecipeDao
import ru.pnzgu.cookbook.data.local.entity.FavoriteEntity
import ru.pnzgu.cookbook.data.local.entity.RecipeEntity

@Database(
    entities = [
        RecipeEntity::class,
        FavoriteEntity::class
    ],
    version = 1
)

@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase(){
    abstract fun recipeDao(): RecipeDao
}