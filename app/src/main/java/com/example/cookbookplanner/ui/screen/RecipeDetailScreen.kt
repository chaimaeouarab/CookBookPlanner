package com.example.cookbookplanner.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.example.cookbookplanner.data.model.MealPlan
import com.example.cookbookplanner.ui.navigation.Routes
import com.example.cookbookplanner.viewmodel.MealPlanViewModel
import com.example.cookbookplanner.viewmodel.RecipeViewModel
import com.example.cookbookplanner.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    navController: NavController,
    recipeId: Int,
    viewModel: RecipeViewModel = viewModel()
) {
    val recipe by viewModel.selectedRecipe.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPlanDialog by remember { mutableStateOf(false) }

    LaunchedEffect(recipeId) {
        viewModel.loadRecipeById(recipeId)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Supprimer la recette") },
            text = { Text("Voulez-vous vraiment supprimer « ${recipe?.name} » ?") },
            confirmButton = {
                TextButton(onClick = {
                    recipe?.let { viewModel.deleteRecipe(it) }
                    showDeleteDialog = false
                    navController.popBackStack()
                }) {
                    Text("Supprimer", color = ErrorColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    if (showPlanDialog && recipe != null) {
        AddToPlanDialog(
            recipeName = recipe!!.name,
            onDismiss = { showPlanDialog = false }
        )
    }

    Scaffold(
        containerColor = BlackRich,
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "Détail", color = WhitePure) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Gold)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        recipe?.let { viewModel.toggleFavorite(it) }
                    }) {
                        Icon(
                            imageVector = if (recipe?.isFavorite == true)
                                Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (recipe?.isFavorite == true)
                                ErrorColor
                            else
                                Gold
                        )
                    }
                    IconButton(onClick = {
                        recipe?.let {
                            navController.navigate(Routes.editRecipe(it.id))
                        }
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = Gold)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = ErrorColor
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
        }
    ) { padding ->
        recipe?.let { r ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Afficher l'image si elle existe
                if (r.imageUri.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        colors = CardDefaults.cardColors(containerColor = BlackCard)
                    ) {
                        Image(
                            painter = painterResource(id = ImageHelper.getDrawableId(LocalContext.current, r.imageUri)),
                            contentDescription = "Image de la recette",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BlackCard)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoRow(icon = Icons.Default.Category, label = "Catégorie", value = r.category)
                        InfoRow(icon = Icons.Default.Timer, label = "Temps", value = "${r.preparationTime} minutes")
                        InfoRow(icon = Icons.Default.SignalCellularAlt, label = "Difficulté", value = r.difficulty)
                        InfoRow(
                            icon = Icons.Default.Favorite,
                            label = "Favori",
                            value = if (r.isFavorite) "Oui" else "Non"
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BlackCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ingrédients",
                            style = MaterialTheme.typography.titleMedium,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = r.ingredients,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhitePure
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BlackCard)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Instructions",
                            style = MaterialTheme.typography.titleMedium,
                            color = Gold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = r.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = WhitePure
                        )
                    }
                }

                Button(
                    onClick = { showPlanDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Burgundy40,
                        contentColor = WhitePure
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajouter au planning")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        } ?: Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Gold)
        }
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = Gold
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label : ",
            style = MaterialTheme.typography.bodyMedium,
            color = WhiteMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = WhitePure
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlanDialog(
    recipeName: String,
    onDismiss: () -> Unit,
    mealPlanViewModel: MealPlanViewModel = viewModel()
) {
    val days = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    val mealTypes = listOf("Petit-déjeuner", "Déjeuner", "Dîner")
    var selectedDay by remember { mutableStateOf(days[0]) }
    var selectedMealType by remember { mutableStateOf(mealTypes[0]) }
    var expandedDay by remember { mutableStateOf(false) }
    var expandedMeal by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter au planning") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Recette : $recipeName")

                ExposedDropdownMenuBox(
                    expanded = expandedDay,
                    onExpandedChange = { expandedDay = it }
                ) {
                    OutlinedTextField(
                        value = selectedDay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jour") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDay)
                        },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDay,
                        onDismissRequest = { expandedDay = false }
                    ) {
                        days.forEach { day ->
                            DropdownMenuItem(
                                text = { Text(day) },
                                onClick = {
                                    selectedDay = day
                                    expandedDay = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = expandedMeal,
                    onExpandedChange = { expandedMeal = it }
                ) {
                    OutlinedTextField(
                        value = selectedMealType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type de repas") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMeal)
                        },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedMeal,
                        onDismissRequest = { expandedMeal = false }
                    ) {
                        mealTypes.forEach { meal ->
                            DropdownMenuItem(
                                text = { Text(meal) },
                                onClick = {
                                    selectedMealType = meal
                                    expandedMeal = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                mealPlanViewModel.insertMealPlan(
                    MealPlan(
                        recipeName = recipeName,
                        day = selectedDay,
                        mealType = selectedMealType
                    )
                )
                onDismiss()
            }) {
                Text("Ajouter", color = Burgundy40)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
