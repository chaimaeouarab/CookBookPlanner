package com.example.cookbookplanner.ui.screen

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cookbookplanner.ImageHelper
import com.example.cookbookplanner.data.model.Recipe
import com.example.cookbookplanner.viewmodel.RecipeViewModel
import com.example.cookbookplanner.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun AddEditRecipeScreen(
    navController: NavController,
    recipeId: Int?,
    viewModel: RecipeViewModel = viewModel()
) {
    val context = LocalContext.current
    val isEditMode = recipeId != null
    val recipe by viewModel.selectedRecipe.collectAsState()

    // Charger la recette si on est en mode modification
    LaunchedEffect(recipeId) {
        if (recipeId != null) {
            viewModel.loadRecipeById(recipeId)
        }
    }

    // Champs du formulaire
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var preparationTime by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("Facile") }
    var ingredients by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf("") }

    // Pré-remplir les champs si on modifie une recette
    LaunchedEffect(recipe) {
        if (isEditMode && recipe != null) {
            name = recipe!!.name
            category = recipe!!.category
            preparationTime = recipe!!.preparationTime.toString()
            difficulty = recipe!!.difficulty
            ingredients = recipe!!.ingredients
            instructions = recipe!!.instructions
            isFavorite = recipe!!.isFavorite
            imageUri = recipe!!.imageUri
        }
    }

    // Dropdown difficulté
    val difficulties = listOf("Facile", "Moyenne", "Difficile")
    var expandedDifficulty by remember { mutableStateOf(false) }

    // Dropdown catégorie
    val categories = listOf(
        "Entrée", "Plat principal", "Dessert",
        "Soupe", "Salade", "Petit-déjeuner", "Autre"
    )
    var expandedCategory by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BlackRich,
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Modifier la recette" else "Nouvelle recette", color = WhitePure) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Gold)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Nom de la recette
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom de la recette *") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.RestaurantMenu, contentDescription = null, tint = Gold)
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

            // Catégorie (dropdown)
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = it }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Catégorie *") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WhitePure,
                        unfocusedTextColor = WhitePure,
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = WhiteFaint
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false },
                    modifier = Modifier.background(BlackCard)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, color = WhitePure) },
                            onClick = {
                                category = cat
                                expandedCategory = false
                            }
                        )
                    }
                }
            }

            // Temps de préparation
            OutlinedTextField(
                value = preparationTime,
                onValueChange = { preparationTime = it },
                label = { Text("Temps de préparation (minutes) *") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = Gold)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = WhitePure,
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = WhiteFaint,
                    cursorColor = Gold
                )
            )

            // Difficulté (dropdown)
            ExposedDropdownMenuBox(
                expanded = expandedDifficulty,
                onExpandedChange = { expandedDifficulty = it }
            ) {
                OutlinedTextField(
                    value = difficulty,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Difficulté *") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDifficulty)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WhitePure,
                        unfocusedTextColor = WhitePure,
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = WhiteFaint
                    )
                )
                ExposedDropdownMenu(
                    expanded = expandedDifficulty,
                    onDismissRequest = { expandedDifficulty = false },
                    modifier = Modifier.background(BlackCard)
                ) {
                    difficulties.forEach { diff ->
                        DropdownMenuItem(
                            text = { Text(diff, color = WhitePure) },
                            onClick = {
                                difficulty = diff
                                expandedDifficulty = false
                            }
                        )
                    }
                }
            }

            // Sélecteur d'image depuis drawable
            Text(
                text = "Choisir une image",
                style = MaterialTheme.typography.titleSmall,
                color = Gold
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ImageHelper.availableImages) { imageName ->
                    val resId = ImageHelper.getDrawableId(context, imageName)
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clickable { imageUri = imageName }
                            .border(
                                width = if (imageUri == imageName) 3.dp else 1.dp,
                                color = if (imageUri == imageName)
                                    Gold
                                else
                                    WhiteFaint,
                                shape = MaterialTheme.shapes.small
                            )
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = imageName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // Ingrédients
            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                label = { Text("Ingrédients *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = Gold)
                },
                placeholder = { Text("Ex: poulet, olives, citron...", color = WhiteFaint) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = WhitePure,
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = WhiteFaint,
                    cursorColor = Gold
                )
            )

            // Instructions
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Instructions *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                leadingIcon = {
                    Icon(Icons.Default.Description, contentDescription = null, tint = Gold)
                },
                placeholder = { Text("Étapes de préparation...", color = WhiteFaint) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WhitePure,
                    unfocusedTextColor = WhitePure,
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = WhiteFaint,
                    cursorColor = Gold
                )
            )

            // Case à cocher favori
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ajouter aux favoris",
                    style = MaterialTheme.typography.bodyLarge,
                    color = WhitePure
                )
                Switch(
                    checked = isFavorite,
                    onCheckedChange = { isFavorite = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Gold,
                        checkedTrackColor = Burgundy40,
                        uncheckedThumbColor = WhiteMuted,
                        uncheckedTrackColor = BlackSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bouton sauvegarder
            Button(
                onClick = {
                    // Vérifier que les champs obligatoires sont remplis
                    when {
                        name.isBlank() -> {
                            Toast.makeText(context, "Le nom est obligatoire", Toast.LENGTH_SHORT).show()
                        }
                        category.isBlank() -> {
                            Toast.makeText(context, "La catégorie est obligatoire", Toast.LENGTH_SHORT).show()
                        }
                        preparationTime.isBlank() -> {
                            Toast.makeText(context, "Le temps de préparation est obligatoire", Toast.LENGTH_SHORT).show()
                        }
                        ingredients.isBlank() -> {
                            Toast.makeText(context, "Les ingrédients sont obligatoires", Toast.LENGTH_SHORT).show()
                        }
                        instructions.isBlank() -> {
                            Toast.makeText(context, "Les instructions sont obligatoires", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            val newRecipe = Recipe(
                                id = if (isEditMode && recipeId != null) recipeId else 0,
                                name = name.trim(),
                                category = category,
                                preparationTime = preparationTime.toIntOrNull() ?: 0,
                                difficulty = difficulty,
                                ingredients = ingredients.trim(),
                                instructions = instructions.trim(),
                                isFavorite = isFavorite,
                                imageUri = imageUri
                            )
                            if (isEditMode) {
                                viewModel.updateRecipe(newRecipe)
                                Toast.makeText(context, "Recette modifiée !", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.insertRecipe(newRecipe)
                                Toast.makeText(context, "Recette ajoutée !", Toast.LENGTH_SHORT).show()
                            }
                            navController.popBackStack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Burgundy40,
                    contentColor = WhitePure
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isEditMode) "Modifier" else "Ajouter")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
