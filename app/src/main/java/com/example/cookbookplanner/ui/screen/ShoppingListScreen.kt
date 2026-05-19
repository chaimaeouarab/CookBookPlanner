package com.example.cookbookplanner.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cookbookplanner.data.model.ShoppingItem
import com.example.cookbookplanner.viewmodel.ShoppingViewModel
import com.example.cookbookplanner.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    navController: NavController,
    viewModel: ShoppingViewModel = viewModel()
) {
    val items by viewModel.items.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<ShoppingItem?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    // Compter les articles achetés et non achetés
    val boughtCount = items.count { it.isBought }
    val unboughtCount = items.count { !it.isBought }

    // Dialog confirmation suppression d'un article
    if (itemToDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Supprimer l'article") },
            text = { Text("Voulez-vous supprimer « ${itemToDelete?.name} » ?") },
            confirmButton = {
                TextButton(onClick = {
                    itemToDelete?.let { viewModel.deleteItem(it) }
                    itemToDelete = null
                }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialog confirmation suppression des articles achetés
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Nettoyer la liste") },
            text = { Text("Voulez-vous supprimer tous les articles achetés ?") },
            confirmButton = {
                TextButton(onClick = {
                    items.filter { it.isBought }.forEach { viewModel.deleteItem(it) }
                    showClearDialog = false
                }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialog ajout d'un article
    if (showAddDialog) {
        AddShoppingItemDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { item ->
                viewModel.insertItem(item)
                showAddDialog = false
            }
        )
    }

    Scaffold(
        containerColor = BlackRich,
        topBar = {
            TopAppBar(
                title = { Text("Liste de courses", color = WhitePure) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour", tint = Gold)
                    }
                },
                actions = {
                    // Bouton nettoyer les articles achetés
                    if (boughtCount > 0) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(
                                Icons.Default.CleaningServices,
                                contentDescription = "Nettoyer",
                                tint = Gold
                            )
                        }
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
                Icon(Icons.Default.Add, contentDescription = "Ajouter un article")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Résumé des articles
            if (items.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Carte articles restants
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = BlackCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = unboughtCount.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Gold
                            )
                            Text(
                                text = "À acheter",
                                style = MaterialTheme.typography.labelSmall,
                                color = WhiteMuted
                            )
                        }
                    }
                    // Carte articles achetés
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = BlackCard
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = boughtCount.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Burgundy80
                            )
                            Text(
                                text = "Achetés",
                                style = MaterialTheme.typography.labelSmall,
                                color = WhiteMuted
                            )
                        }
                    }
                }
            }

            // Liste vide
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = WhiteFaint
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Liste de courses vide",
                            style = MaterialTheme.typography.bodyLarge,
                            color = WhiteMuted
                        )
                        Text(
                            text = "Appuyez sur + pour ajouter un article",
                            style = MaterialTheme.typography.bodySmall,
                            color = WhiteFaint
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(items) { item ->
                        ShoppingItemRow(
                            item = item,
                            onToggle = { viewModel.toggleBought(item) },
                            onDelete = { itemToDelete = item }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

// Ligne d'un article de courses
@Composable
fun ShoppingItemRow(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BlackCard)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Case à cocher
            Checkbox(
                checked = item.isBought,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Burgundy40,
                    uncheckedColor = Gold,
                    checkmarkColor = WhitePure
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        // Texte barré si acheté
                        textDecoration = if (item.isBought)
                            TextDecoration.LineThrough
                        else
                            TextDecoration.None
                    ),
                    color = if (item.isBought)
                        WhiteFaint
                    else
                        WhitePure
                )
                if (item.quantity.isNotBlank()) {
                    Text(
                        text = item.quantity,
                        style = MaterialTheme.typography.bodySmall,
                        color = WhiteMuted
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

// Dialog pour ajouter un article
@Composable
fun AddShoppingItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (ShoppingItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter un article") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom du produit *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantité (ex: 1 kg, 500 g)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    onConfirm(
                        ShoppingItem(
                            name = name.trim(),
                            quantity = quantity.trim(),
                            isBought = false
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
