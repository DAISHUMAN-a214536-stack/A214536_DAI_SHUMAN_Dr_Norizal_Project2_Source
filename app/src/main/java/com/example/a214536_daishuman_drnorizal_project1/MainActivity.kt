package com.example.a214536_daishuman_drnorizal_project1

import android.os.Bundle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.animateContentSize
import com.example.a214536_daishuman_drnorizal_project1.ui.theme.AppTheme
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a214536_daishuman_drnorizal_project1.screens.MyFridgeScreen
import com.example.a214536_daishuman_drnorizal_project1.screens.DonateFoodScreen
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity
import com.example.a214536_daishuman_drnorizal_project1.screens.FoodDetailsScreen
import com.example.a214536_daishuman_drnorizal_project1.screens.FoodScannerScreen
import com.example.a214536_daishuman_drnorizal_project1.screens.FirebaseConnectionTestScreen
import com.example.a214536_daishuman_drnorizal_project1.screens.CommunityFoodBankScreen
import com.example.a214536_daishuman_drnorizal_project1.screens.MyDonationsScreen
import com.example.a214536_daishuman_drnorizal_project1.screens.AddFoodScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ZeroWasteBridgeApp()
                }
            }
        }
    }
}



data class FoodRescueItem(
    val title: String,
    val source: String,
    val urgencyScore: Float,
    val targetArea: String,
    val statusText: String,
)

// Horizontal sliding card data model (for promotion and rapid donation campaigns)
data class QuickCampaignItem(
    val id: Int,
    val tag: String,
    val title: String,
    val description: String,
    val imageResId: Int,
    val accentColor: Color,
    val targetGoal: String,
)

// LAB 4: three short routes, one shared Activity-scoped ViewModel.
object Routes {
    const val HOME = "home"
    const val PREVIEW = "preview"
    const val CONFIRMATION = "confirmation"
    const val LIST = "registrations"
    const val DETAIL = "registration/{index}"
    // New Project 2 routes
    const val SCANNER = "scanner"
    const val FOOD_DETAILS = "food_details"
    const val MY_FRIDGE = "my_fridge"
    const val ADD_FOOD = "add_food"
    const val DONATE = "donate"
    const val COMMUNITY = "community"
    const val MY_DONATIONS = "my_donations"
    const val FIREBASE_TEST = "firebase_test"
}

@Composable
fun ZeroWasteBridgeApp() {
    val navController = rememberNavController()
    // Outside destination lambdas: all screens use this same instance.
    val rescueViewModel: RescueViewModel = viewModel()
    val foodViewModel: FoodViewModel = viewModel()
    var selectedFood by remember {
        mutableStateOf<FoodEntity?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            ZeroWasteBridgeScreen(
                rescueViewModel = rescueViewModel,
                onList = { navController.navigate(Routes.LIST) },
                onPreview = {
                    navController.navigate(Routes.PREVIEW) {
                        launchSingleTop = true
                    }
                },
                // Project 2: Open Food Details
                onFoodDetails = {
                    navController.navigate(Routes.FOOD_DETAILS)
                },
                onScanner = {
                    navController.navigate(Routes.SCANNER)
                },
                onMyFridge = {
                    navController.navigate(Routes.MY_FRIDGE)
                },
                onCommunity = {
                    navController.navigate(Routes.COMMUNITY)
                },
                onMyDonations = {
                    navController.navigate(Routes.MY_DONATIONS)
                },
                onAddFood = {
                    navController.navigate(Routes.ADD_FOOD)
                }
            )
        }
        composable(Routes.FOOD_DETAILS) {
            FoodDetailsScreen(
                foodViewModel = foodViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.SCANNER) {
            FoodScannerScreen(
                onBarcodeDetected = { barcode ->

                    foodViewModel.searchFoodByBarcode(barcode)

                    navController.navigate(Routes.FOOD_DETAILS) {
                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(Routes.FIREBASE_TEST) {
            FirebaseConnectionTestScreen()
        }
        // =====================================
// My Fridge Page
// =====================================

        composable(Routes.MY_FRIDGE) {
            MyFridgeScreen(
                foodViewModel = foodViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onDonateClick = { food ->
                    selectedFood = food
                    navController.navigate(Routes.DONATE)
                }
            )
        }
        // =====================================
// Add Food Page
// =====================================

        composable(Routes.ADD_FOOD) {
            AddFoodScreen(
                foodViewModel = foodViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }


// =====================================
// Donate Food Page
// =====================================

        composable(Routes.DONATE) {

            val food = selectedFood

            if (food != null) {
                DonateFoodScreen(
                    food = food,
                    foodViewModel = foodViewModel,
                    onDonationComplete = {
                        foodViewModel.clearDonationStatus()
                        selectedFood = null
                        navController.popBackStack()
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No food selected.")

                    Button(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Text("Back to My Fridge")
                    }
                }
            }
        }
        // =====================================
// Community Food Bank Page
// =====================================

        composable(Routes.COMMUNITY) {
            CommunityFoodBankScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }


// =====================================
// My Donations Page
// =====================================

        composable(Routes.MY_DONATIONS) {
            MyDonationsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PREVIEW) {
            RegistrationPreviewScreen(
                registration = rescueViewModel.registration,
                onBack = { navController.popBackStack() },
                onConfirm = {
                    rescueViewModel.confirmRegistration {
                        navController.navigate(Routes.CONFIRMATION) {
                            popUpTo(Routes.PREVIEW) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(Routes.CONFIRMATION) {
            RegistrationConfirmationScreen(
                registration = rescueViewModel.registrations.lastOrNull(),
                onList = { navController.navigate(Routes.LIST) },
                onHome = {
                    // Reuse the existing home; remove preview/confirmation.
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
        composable(Routes.LIST) {
            RegistrationListScreen(
                registrations = rescueViewModel.registrations,
                onBack = { navController.popBackStack() },
                onOpen = { index -> navController.navigate("registration/$index") }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("index") { type = NavType.IntType })
        ) { entry ->
            val index = entry.arguments?.getInt("index") ?: -1
            RegistrationDetailScreen(
                registration = rescueViewModel.registrations.getOrNull(index),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZeroWasteBridgeScreen(
    rescueViewModel: RescueViewModel,
    onPreview: () -> Unit,
    onList: () -> Unit,
    onFoodDetails: () -> Unit,
    onScanner: () -> Unit,
    onMyFridge: () -> Unit,
    onCommunity: () -> Unit,
    onMyDonations: () -> Unit,
    onAddFood: () -> Unit
) {
    val sampleList = remember {
        listOf(
            FoodRescueItem("Fresh Bakery & Grain Packs (45kg)", "Metro Mart Central", 0.88f, "B40 Community Center 1", "Expires in 4h"),
            FoodRescueItem("Assorted Vegetables & Fruits (20kg)", "P2P Community Drop", 0.65f, "Shelter Hope Subang", "Best within 12h"),
            FoodRescueItem("Dairy & Pasteurized Milk (30L)", "Eco Mart Bangi", 0.92f, "Flat Desa Children Home", "Critical: 2h left"),
        )
    }


    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val campaignList = remember(primary, secondary, tertiary) {
        listOf(
            QuickCampaignItem(
                id = 1,
                tag = "URGENT NEED",
                title = "Emergency Rice & Grain Drive",
                description = "Directly matches surplus rice to families in PPR Sri Pantai.",
                imageResId = R.drawable.a1,
                accentColor = primary,
                targetGoal = "Target: 500kg",
            ),
            QuickCampaignItem(
                id = 2,
                tag = "COMMUNITY P2P",
                title = "Neighborhood Fruit Basket",
                description = "Share excess homegrown fruit harvests with local soup kitchens.",
                imageResId = R.drawable.a2,
                accentColor = secondary,
                targetGoal = "Target: 120 Packs",
            ),
            QuickCampaignItem(
                id = 3,
                tag = "HOT MEAL RESCUE",
                title = "Campus Canteen Surplus",
                description = "Packs unsold university canteen lunch sets before evening expiry.",
                imageResId = R.drawable.a3,
                accentColor = tertiary,
                targetGoal = "Target: 80 Meals",
            ),
        )
    }


    // LAB 4: input lives in the shared ViewModel, not local remember state.
    val registration = rescueViewModel.registration
    val confirmedName = rescueViewModel.confirmedName

    var selectedChannel by remember { mutableIntStateOf(0) }
    val channels = listOf("All Rescue", "Commercial Surplus", "Community P2P")
    //main
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        //  logo.jpg
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "App Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ZeroWasteBridge",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "SDG 2: Zero Hunger | DAI SHUMAN (A214536)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // 1. Top-level global rescue statistics panel (Row + Column + Card)
            item {
                ImpactMetricCard(totalMeals = "1,420", rescuedKg = "580 kg")
            }

            // LAB 2 START: one input, one button, one dynamic result.
            item {
                VolunteerRegistrationCard(
                    volunteerName = registration.volunteerName,
                    rescueArea = registration.rescueArea,
                    confirmedName = confirmedName,
                    onNameChange = rescueViewModel::updateName,
                    onAreaChange = rescueViewModel::updateArea,
                    onJoinClick = onPreview
                )
            }
            item {
                OutlinedButton(onClick = onList) {
                    Text("View Registrations")
                }
            }
            // Phase 5: Camera Barcode Scanner
            item {
                Button(
                    onClick = onScanner,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Scan Food Barcode")
                }
            }
            // My Fridge Navigation
            item {
                Button(
                    onClick = onMyFridge,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("My Fridge")
                }
            }
            item {
                Button(
                    onClick = onAddFood,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Food")
                }
            }
            // Community Food Bank
            item {
                Button(
                    onClick = onCommunity,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Community Food Bank")
                }
            }

// My Donations
            item {
                Button(
                    onClick = onMyDonations,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("My Donations")
                }
            }

// Project 2: OpenFoodFacts API Navigation
            item {
                Button(
                    onClick = onFoodDetails,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Search Food by Barcode")
                }
            }
            // LAB 2 END

            // 2. AI Dynamic Urgency Recommendation Banner(Box)
            item {
                AiUrgencyHighlightCard()
            }

            // 3. Horizontal sliding card section （a1, a2, a3 )
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Fast Impact Initiatives",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Swipe for more →",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(campaignList) { campaign ->
                            HorizontalCampaignCard(
                                campaign = campaign,
                                onDonateClick = {},
                            ) {}
                        }
                    }
                }
            }

            // 4. Safeguard Channel Screening Tag(Row + FilterChip)
            item {
                Column {
                    Text(
                        text = "Distribution Channels",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                channels.forEachIndexed { index, title ->
                                    FilterChip(
                                        selected = selectedChannel == index,
                                        onClick = { selectedChannel = index },
                                        label = { Text(title, style = MaterialTheme.typography.bodySmall) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Real-time Material Allocation List Title
            item {
                Text(
                    text = "Active Food Rescue Stream",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // 6. List of Material Cards (LazyColumn Dynamic loading)
            items(sampleList) { item ->
                FoodRescueCard(item = item)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}


@Composable
fun HorizontalCampaignCard(
    campaign: QuickCampaignItem,
    onDonateClick: () -> Unit,
    onLearnMoreClick: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(320.dp)
            .height(180.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = campaign.tag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = campaign.accentColor,
                            modifier = Modifier
                                .background(
                                    color = campaign.accentColor.copy(alpha = 0.12f),
                                    shape = MaterialTheme.shapes.small,
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                        Text(
                            text = campaign.targetGoal,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = campaign.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = campaign.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = onDonateClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = campaign.accentColor,
                            contentColor = when (campaign.id) {
                                1 -> MaterialTheme.colorScheme.onPrimary
                                2 -> MaterialTheme.colorScheme.onSecondary
                                else -> MaterialTheme.colorScheme.onTertiary
                            },
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.height(30.dp),
                    ) {
                        Text(text = "Donate", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onLearnMoreClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.height(30.dp),
                    ) {
                        Text(text = "Info", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // a1, a2, a3
            Image(
                painter = painterResource(id = campaign.imageResId),
                contentDescription = campaign.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 95.dp, height = 136.dp)
                    .clip(MaterialTheme.shapes.medium),
            )
        }
    }
}

@Composable
fun ImpactMetricCard(totalMeals: String, rescuedKg: String) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Meals Delivered", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(text = totalMeals, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            HorizontalDivider(
                modifier = Modifier
                    .height(36.dp)
                    .width(1.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Food Diverted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(text = rescuedKg, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
fun AiUrgencyHighlightCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.medium)
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "AI URGENCY DISPATCH",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "High Priority",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiary, MaterialTheme.shapes.small)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Commercial Bakery Surplus (45kg)",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Text(
                text = "Predicted Spoilage Window: < 3 Hours | Matched to B40 Shelter A",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun FoodRescueCard(item: FoodRescueItem) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Source: ${item.source}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.statusText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = if (item.urgencyScore > 0.8f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "AI Dynamic Spoilage Index (${(item.urgencyScore * 100).toInt()}%)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { item.urgencyScore },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (item.urgencyScore > 0.8f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Destination: ${item.targetArea}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
                Button(
                    onClick = {},
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(text = "Route Rescue", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// LAB 2 START: state is held by ZeroWasteBridgeScreen, not this card.
@Composable
fun VolunteerRegistrationCard(
    volunteerName: String,
    rescueArea: String,
    confirmedName: String,
    onNameChange: (String) -> Unit,
    onAreaChange: (String) -> Unit,
    onJoinClick: () -> Unit
) {
    // LAB 3: false = collapsed, true = expanded.
    var expanded by remember { mutableStateOf(value = false) }

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Join Food Rescue",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = volunteerName,
                onValueChange = onNameChange,
                label = { Text("Volunteer name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = rescueArea,
                onValueChange = onAreaChange,
                label = { Text("Rescue area") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onJoinClick,
                enabled = volunteerName.isNotBlank() && rescueArea.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Preview Registration")
            }
            if (confirmedName.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Welcome, $confirmedName! Thank you for joining food rescue.",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            // LAB 3: click to show/hide extra information.
            TextButton(onClick = { expanded = !expanded }) {
                Text(if (expanded) "Hide details" else "Show details")
            }
            if (expanded) {
                Text(
                    text = "Help collect surplus food and support people in need. " +
                            "Together, we reduce food waste and support SDG 2: Zero Hunger.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
// LAB 2 END

// LAB 4: a reusable simple page layout; all colors/styles come from Lab 3.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegistrationPage(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "DAI SHUMAN | A214536",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text(backLabel) }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
fun RegistrationPreviewScreen(
    registration: RescueRegistration,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    RegistrationPage(
        title = "Registration Preview",
        backLabel = "Back",
        onBack = onBack
    ) {
        Text("Check your details", style = MaterialTheme.typography.titleMedium)
        Text("Name: ${registration.volunteerName}")
        Text("Rescue area: ${registration.rescueArea}")
        Text("Go back to edit, or confirm below.")
        Button(
            onClick = onConfirm,
            enabled = registration.volunteerName.isNotBlank() &&
                registration.rescueArea.isNotBlank()
        ) {
            Text("Confirm Registration")
        }
    }
}

@Composable
fun RegistrationConfirmationScreen(
    registration: RescueRegistration?,
    onList: () -> Unit,
    onHome: () -> Unit
) {
    RegistrationPage(
        title = "Registration Confirmed",
        backLabel = "Home",
        onBack = onHome
    ) {
        if (registration == null) {
            Text("No saved registration in this session.")
        } else {
            Text(
                "Thank you, ${registration.volunteerName}!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Rescue area: ${registration.rescueArea}")
            Text("Registration added to the list.")
        }
        Button(onClick = onList) { Text("View Registrations") }
        Text(
            "Click to directly return to the main page.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onHome) { Text("Back to Home") }
    }
}

@Composable
private fun RegistrationListScreen(
    registrations: List<RescueRegistration>,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit
) {
    RegistrationPage("Registration List", "Back", onBack) {
        Text("Total registrations: ${registrations.size}")
        if (registrations.isEmpty()) {
            Text("No registrations yet. Go to Home to add one.")
        }
        registrations.forEachIndexed { index, registration ->
            OutlinedButton(
                onClick = { onOpen(index) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${index + 1}. ${registration.volunteerName} — ${registration.rescueArea}")
            }
        }
    }
}

@Composable
private fun RegistrationDetailScreen(
    registration: RescueRegistration?,
    onBack: () -> Unit
) {
    RegistrationPage("Registration Detail", "Back", onBack) {
        if (registration == null) {
            Text("This registration is no longer available.")
        } else {
            Text("Volunteer name: ${registration.volunteerName}")
            Text("Rescue area: ${registration.rescueArea}")
        }
    }
}
