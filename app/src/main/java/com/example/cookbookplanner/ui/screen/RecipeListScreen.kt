package com.example.cookbookplanner.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cookbookplanner.ImageHelper
import com.example.cookbookplanner.data.model.Recipe
import com.example.cookbookplanner.ui.navigation.Routes
import com.example.cookbookplanner.viewmodel.RecipeViewModel
import com.example.cookbookplanner.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    navController: NavController,
    viewModel: RecipeViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BlackRich,
        topBar = {
            TopAppBar(
                title = { Text("Mes Recettes", color = WhitePure) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Gold)
                    }
                },
                actions = {
                    // Bouton filtre favoris
                    IconButton(onClick = {
                        showFavoritesOnly = !showFavoritesOnly
                        if (showFavoritesOnly) viewModel.loadFavorites()
                        else viewModel.loadAllRecipes()
                    }) {
                        Icon(
                            imageVector = if (showFavoritesOnly)
                                Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favoris",
                            tint = if (showFavoritesOnly)
                                ErrorColor
                            else
                                Gold
                        )
                    }
                    // Bouton tri
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Trier", tint = Gold)
                    }
                    // Menu de tri
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(BlackCard)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Ordre alphabétique", color = WhitePure) },
                            onClick = {
                                viewModel.loadAllRecipes()
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Temps croissant", color = WhitePure) },
                            onClick = {
                                viewModel.sortByTimeAsc()
                                showSortMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Temps décroissant", color = WhitePure) },
                            onClick = {
                                viewModel.sortByTimeDesc()
                                showSortMenu = false
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BlackSurface,
                    titleContentColor = WhitePure,
                    navigationIconContentColor = Gold,
                    actionIconContentColor = Gold
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.ADD_RECIPE) },
                containerColor = Burgundy30,
                contentColor = WhitePure
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter une recette")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Barre de recherche
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    searchQuery = query
                    if (query.isEmpty()) viewModel.loadAllRecipes()
                    else viewModel.searchRecipes(query)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Rechercher une recette...", color = WhiteFaint) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Gold)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = ""
                            viewModel.loadAllRecipes()
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Effacer", tint = Gold)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = WhitePure,
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = WhiteFaint,
                    cursorColor = Gold
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Message si aucune recette trouvée
            if (recipes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = WhiteFaint
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aucune recette trouvée",
                            style = MaterialTheme.typography.bodyLarge,
                            color = WhiteMuted
                        )
                        Text(
                            text = "Appuyez sur + pour ajouter une recette",
                            style = MaterialTheme.typography.bodySmall,
                            color = WhiteFaint
                        )
                    }
                }
            } else {
                // Liste des recettes avec LazyColumn
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(recipes) { recipe ->
                        RecipeItem(
                            recipe = recipe,
                            onClick = {
                                navController.navigate(Routes.recipeDetail(recipe.id))
                            },
                            onFavoriteClick = {
                                viewModel.toggleFavorite(recipe)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// Carte d'une recette dans la liste
@Composable
fun RecipeItem(
    recipe: Recipe,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BlackCard)
    ) {
        Column {
            // Image de la recette
            if (recipe.imageUri.isNotEmpty()) {
                Image(
                    painter = painterResource(id = ImageHelper.getDrawableId(LocalContext.current, recipe.imageUri)),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = WhitePure
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    recipe.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WhiteSoft
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = Burgundy20,
                                labelColor = WhiteSoft
                            ),
                            border = AssistChipDefaults.assistChipBorder(borderColor = Burgundy30, enabled = true)
                        )
                        AssistChip(
                            onClick = {},
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Timer,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = Gold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "${recipe.preparationTime} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WhiteSoft
                                    )
                                }
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = BlackSurface,
                                labelColor = WhiteSoft
                            ),
                            border = AssistChipDefaults.assistChipBorder(borderColor = Gold, enabled = true)
                        )
                    }
                }
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (recipe.isFavorite)
                            Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favori",
                        tint = if (recipe.isFavorite)
                            ErrorColor
                        else
                            Gold
                    )
                }
            }
        }
    }
}
