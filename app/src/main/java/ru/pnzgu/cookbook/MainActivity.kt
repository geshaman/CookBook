package ru.pnzgu.cookbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import ru.pnzgu.cookbook.ui.theme.CookBookTheme
import ru.pnzgu.cookbook.ui.theme.viewmodels.AppUiState
import ru.pnzgu.cookbook.ui.theme.viewmodels.RecipesViewModel
import ru.pnzgu.cookbook.ui.theme.viewmodels.UiEvent
import ru.pnzgu.cookbook.ui.theme.common.ErrorNotifier
import ru.pnzgu.cookbook.ui.theme.common.LocalErrorNotifier
import ru.pnzgu.cookbook.ui.theme.common.LocalPlaceholderNotifier
import ru.pnzgu.cookbook.ui.theme.common.PlaceholderNotifier
import ru.pnzgu.cookbook.ui.theme.common.errorNotifier
import ru.pnzgu.cookbook.ui.theme.common.showLoadError
import ru.pnzgu.cookbook.ui.theme.common.showNotImplemented
import ru.pnzgu.cookbook.ui.theme.screens.CookingScreen
import ru.pnzgu.cookbook.ui.theme.screens.FavoritesScreen
import ru.pnzgu.cookbook.ui.theme.screens.HomeScreen
import ru.pnzgu.cookbook.ui.theme.screens.RecipeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CookBookTheme {
                CookBookApp()
            }
        }
    }
}

object Routes {
    const val HOME = "home"
    const val HOME_GRAPH = "home_graph"
    const val FAVORITES = "favorites"
    const val FAVORITES_GRAPH = "favorites_graph"
    const val RECIPE = "recipe/{recipeId}"
    const val COOKING = "cooking/{recipeId}"
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Крутилка, ошибка с кнопкой "Повторить" или само содержимое. */
@Composable
private fun LoadingContent(
    state: AppUiState,
    onRetry: () -> Unit,
    content: @Composable () -> Unit
) {
    when {
        state.isLoading && state.recipes.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        !state.isLoading && state.recipes.isEmpty() -> Column {
            Text(stringResource(R.string.empty_list));
            Button(onClick = onRetry) {Text(stringResource(R.string.retry)) }}
        else -> content()
    }
}

private fun NavGraphBuilder.recipeDestinations(
    prefix: String,
    rootRoute: String,
    navController: NavHostController,
    viewModel: RecipesViewModel
) {
    composable(
        route = "$prefix/${Routes.RECIPE}",
        arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
    ) { entry ->
        val state by viewModel.state.collectAsStateWithLifecycle()
        val id = entry.arguments?.getInt("recipeId")
        LoadingContent(state, viewModel::load) {
            val recipe = state.recipes.find { it.id == id }
            if (recipe != null) {
                RecipeScreen(
                    recipe = recipe,
                    isAdmin = state.isAdmin,
                    isFavorite = recipe.id in state.favoriteIds,
                    onFavoriteChange = { viewModel.toggleFavorite(recipe.id, it) },
                    onStartCooking = { navController.navigate("$prefix/cooking/${recipe.id}") },
                    onRecipeDeleted = { navController.popBackStack(rootRoute, inclusive = false) }
                )
            }
        }
    }
    composable(
        route = "$prefix/${Routes.COOKING}",
        arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
    ) { entry ->
        val state by viewModel.state.collectAsStateWithLifecycle()
        val id = entry.arguments?.getInt("recipeId")
        LoadingContent(state, viewModel::load) {
            val recipe = state.recipes.find { it.id == id }
            if (recipe != null) CookingScreen(recipe = recipe)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookBookApp(viewModel: RecipesViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val message = stringResource(R.string.notice_not_implemented)
    val notifier = remember(message, snackbarHostState) {
        PlaceholderNotifier { scope.showNotImplemented(snackbarHostState, message) }
    }
    val loadErrorMessage = stringResource(R.string.load_error)
    val errorNotifier = remember(loadErrorMessage, snackbarHostState) {
        ErrorNotifier { scope.showLoadError(snackbarHostState, loadErrorMessage)}
    }


    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val currentRoute = destination?.route
    val inFavorites = destination?.hierarchy?.any { it.route == Routes.FAVORITES_GRAPH } == true
    val inHome = !inFavorites

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    CompositionLocalProvider(
        LocalPlaceholderNotifier provides notifier,
        LocalErrorNotifier provides errorNotifier
        ) {
        val currentErrorNotifier = MaterialTheme.errorNotifier
        LaunchedEffect(Unit) {
            viewModel.events.collect { event ->
                when (event) {
                    UiEvent.LoadFailed -> currentErrorNotifier.notifyLoadError()
                }
            }
        }
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                AnimatedVisibility(visible = state.isAdmin && currentRoute == Routes.HOME) {
                    ExtendedFloatingActionButton(
                        onClick = notifier::notifyPlaceholder,
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.add_recipe)) }
                    )
                }
            },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(
                                when (currentRoute) {
                                    Routes.HOME -> R.string.app_name
                                    Routes.FAVORITES -> R.string.nav_favorites
                                    else -> R.string.default_recipe_title
                                }
                            )
                        )
                    },
                    actions = {
                        if (currentRoute != Routes.FAVORITES) {
                            Text(stringResource(R.string.role_admin))
                            Spacer(Modifier.width(8.dp))
                            Switch(checked = state.isAdmin, onCheckedChange = viewModel::setAdmin)
                            Spacer(Modifier.width(8.dp))
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = inHome,
                        onClick = {
                            if (inHome) navController.popBackStack(Routes.HOME, inclusive = false)
                            else navController.navigateTopLevel(Routes.HOME_GRAPH)
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) }
                    )
                    NavigationBarItem(
                        selected = inFavorites,
                        onClick = {
                            if (inFavorites) navController.popBackStack(Routes.FAVORITES, inclusive = false)
                            else navController.navigateTopLevel(Routes.FAVORITES_GRAPH)
                        },
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_favorites)) }
                    )
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME_GRAPH,
                modifier = Modifier.padding(paddingValues)
            ) {
                navigation(startDestination = Routes.HOME, route = Routes.HOME_GRAPH) {
                    composable(Routes.HOME) {
                        val s by viewModel.state.collectAsStateWithLifecycle()
                        LoadingContent(s, viewModel::load) {
                            HomeScreen(
                                recipes = s.recipes,
                                onRecipeClick = { id ->
                                    navController.navigate("${Routes.HOME_GRAPH}/recipe/$id")
                                }
                            )
                        }
                    }
                    recipeDestinations(Routes.HOME_GRAPH, Routes.HOME, navController, viewModel)
                }
                navigation(startDestination = Routes.FAVORITES, route = Routes.FAVORITES_GRAPH) {
                    composable(Routes.FAVORITES) {
                        val s by viewModel.state.collectAsStateWithLifecycle()
                        LoadingContent(s, viewModel::load) {
                            FavoritesScreen(
                                recipes = s.recipes.filter { it.id in s.favoriteIds },
                                onRecipeClick = { id ->
                                    navController.navigate("${Routes.FAVORITES_GRAPH}/recipe/$id")
                                }
                            )
                        }
                    }
                    recipeDestinations(Routes.FAVORITES_GRAPH, Routes.FAVORITES, navController, viewModel)
                }
            }
        }
    }
}