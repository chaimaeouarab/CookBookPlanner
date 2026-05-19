package com.example.cookbookplanner.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cookbookplanner.data.model.MealPlan
import com.example.cookbookplanner.viewmodel.MealPlanViewModel
import com.example.cookbookplanner.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlanScreen(
    navController: NavController,
    viewModel: MealPlanViewModel = viewModel()
) {
    val mealPlans by viewModel.mealPlans.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var mealToDelete by remember { mutableStateOf<MealPlan?>(null) }

    // Dialog de confirmation de suppression
    if (mealToDelete != null) {
        AlertDialog(
            onDismissRequest = { mealToDelete = null },
            title = { Text("Supprimer le repas") },
            text = { Text("Voulez-vous supprimer « ${mealToDelete?.recipeName} » du planning ?") },
            confirmButton = {
                TextButton(onClick = {
                    mealToDelete?.let { viewModel.deleteMealPlan(it) }
                    mealToDelete = null
                }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mealToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialog d'ajout d'un repas
    if (showAddDialog) {
        AddMealPlanDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { mealPlan ->
                viewModel.insertMealPlan(mealPlan)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        containerColor = BlackRich,
        topBar = {
            TopAppBar(
                title = { Text("Planning des repas", color = WhitePure) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Gold)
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
                onClick = { showAddDialog = true },
                containerColor = Burgundy30,
                contentColor = WhitePure
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un repas")
            }
        }
    ) { padding ->
        if (mealPlans.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = WhiteFaint
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aucun repas planifié",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WhiteMuted
                    )
                    Text(
                        text = "Appuyez sur + pour planifier un repas",
                        style = MaterialTheme.typography.bodySmall,
                        color = WhiteFaint
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                items(mealPlans) { mealPlan ->
                    MealPlanItem(
                        mealPlan = mealPlan,
                        onDelete = { mealToDelete = mealPlan }
                    )
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

// Carte d'un repas planifié
@Composable
fun MealPlanItem(
    mealPlan: MealPlan,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BlackCard)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icône du type de repas
            Icon(
                imageVector = when (mealPlan.mealType) {
                    "Petit-déjeuner" -> Icons.Default.WbSunny
                    "Déjeuner" -> Icons.Default.LunchDining
                    else -> Icons.Default.DinnerDining
                },
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mealPlan.recipeName,
                    style = MaterialTheme.typography.titleMedium,
                    color = WhitePure
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                mealPlan.day,
                                style = MaterialTheme.typography.labelSmall,
                                color = WhiteSoft
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(containerColor = Burgundy20)
                    )
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                mealPlan.mealType,
                                style = MaterialTheme.typography.labelSmall,
                                color = WhiteSoft
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(containerColor = BlackSurface)
                    )
                }
            }
            // Bouton supprimer
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Supprimer",
                    tint = ErrorColor
                )
            }
        }
    }
}

// Dialog pour ajouter un repas au planning
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealPlanDialog(
    onDismiss: () -> Unit,
    onConfirm: (MealPlan) -> Unit
) {
    val days = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    val mealTypes = listOf("Petit-déjeuner", "Déjeuner", "Dîner")

    var recipeName by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf(days[0]) }
    var selectedMealType by remember { mutableStateOf(mealTypes[0]) }
    var expandedDay by remember { mutableStateOf(false) }
    var expandedMeal by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Planifier un repas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Nom de la recette
                OutlinedTextField(
                    value = recipeName,
                    onValueChange = { recipeName = it },
                    label = { Text("Nom de la recette") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Sélecteur de jour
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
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

                // Sélecteur de type de repas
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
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
                if (recipeName.isNotBlank()) {
                    onConfirm(
                        MealPlan(
                            recipeName = recipeName.trim(),
                            day = selectedDay,
                            mealType = selectedMealType
                        )
                    )
                }
            }) {
                Text("Ajouter", color = Burgundy40)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = WhitePure)
            }
        }
    )
}
