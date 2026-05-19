package com.example.cookbookplanner.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cookbookplanner.ui.navigation.Routes
import com.example.cookbookplanner.ui.theme.*
import com.example.cookbookplanner.viewmodel.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {
    val totalRecipes by viewModel.totalRecipes.collectAsState()
    val favoriteRecipes by viewModel.favoriteRecipes.collectAsState()
    val totalMealPlans by viewModel.totalMealPlans.collectAsState()
    val unboughtItems by viewModel.unboughtItems.collectAsState()

    Scaffold(
        containerColor = BlackRich,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CookBook",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = WhitePure
                        )
                        Text(
                            text = "Planner",
                            fontSize = 13.sp,
                            color = Gold,
                            fontWeight = FontWeight.Light
                        )
                    }
                },
                actions = {
                    Icon(
                        imageVector = Icons.Default.RestaurantMenu,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(28.dp)
                    )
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
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Bannière de bienvenue
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Burgundy20, Burgundy30)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Bienvenue 👨‍🍳",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = WhitePure
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gérez vos recettes avec élégance",
                        fontSize = 13.sp,
                        color = Burgundy90
                    )
                }
            }

            // Titre statistiques
            Text(
                text = "Statistiques",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gold
            )

            // Grille des statistiques
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ElegantStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Recettes",
                    value = totalRecipes.toString(),
                    icon = Icons.Default.MenuBook,
                    iconTint = Burgundy80
                )
                ElegantStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Favoris",
                    value = favoriteRecipes.toString(),
                    icon = Icons.Default.Favorite,
                    iconTint = ErrorColor
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ElegantStatCard(
                    modifier = Modifier.weight(1f),
                    title = "Planifiés",
                    value = totalMealPlans.toString(),
                    icon = Icons.Default.CalendarMonth,
                    iconTint = GoldSoft
                )
                ElegantStatCard(
                    modifier = Modifier.weight(1f),
                    title = "À acheter",
                    value = unboughtItems.toString(),
                    icon = Icons.Default.ShoppingCart,
                    iconTint = Gold
                )
            }

            // Titre navigation
            Text(
                text = "Navigation",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gold
            )

            // Boutons de navigation élégants
            ElegantNavButton(
                text = "Mes Recettes",
                subtitle = "Gérer votre carnet",
                icon = Icons.Default.MenuBook,
                onClick = { navController.navigate(Routes.RECIPE_LIST) }
            )
            ElegantNavButton(
                text = "Planning des repas",
                subtitle = "Organiser la semaine",
                icon = Icons.Default.CalendarMonth,
                onClick = { navController.navigate(Routes.MEAL_PLAN) }
            )
            ElegantNavButton(
                text = "Liste de courses",
                subtitle = "Gérer vos achats",
                icon = Icons.Default.ShoppingCart,
                onClick = { navController.navigate(Routes.SHOPPING_LIST) }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ElegantStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BlackCard)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = WhitePure
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = WhiteMuted
            )
        }
    }
}

@Composable
fun ElegantNavButton(
    text: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BlackCard)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Burgundy20),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Burgundy80,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WhitePure
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = WhiteMuted
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
