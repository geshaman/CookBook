package ru.pnzgu.cookbook.data.repository

import ru.pnzgu.cookbook.data.Recipe
import ru.pnzgu.cookbook.data.local.entity.RecipeEntity

fun RecipeEntity.toRecipe(): Recipe {
    return Recipe(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        cookingMinutes = cookingMinutes,
        ingredients = ingredients,
        steps = steps
    )
}

fun Recipe.toEntity(): RecipeEntity {
    return RecipeEntity(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        cookingMinutes = cookingMinutes,
        ingredients = ingredients,
        steps = steps
    )
}