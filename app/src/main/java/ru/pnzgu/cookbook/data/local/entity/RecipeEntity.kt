package ru.pnzgu.cookbook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import ru.pnzgu.cookbook.data.Step

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey
    val id: Int,

    val title: String,
    val description: String,
    val imageUrl: String,
    val cookingMinutes: Int,

    val ingredients: List<String>,
    val steps: List<Step>
)