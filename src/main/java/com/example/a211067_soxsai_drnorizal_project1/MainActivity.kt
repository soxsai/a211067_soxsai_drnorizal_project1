package com.example.a211067_soxsai_drnorizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a211067_soxsai_drnorizal_project1.ui.theme.A211067_Soxsai_DrNorizal_Project1Theme

// 5 Distinct Navigation Routes for Project 1
enum class Project1Screen {
    Home,           // Screen 1: Home Menu & Catalog
    AddSighting,    // Screen 2: Form Input
    RiskCalculator, // Screen 3: Calculation / Processing
    Detail,         // Screen 4: Item Detail / Profile
    SummaryList     // Screen 5: Summary List of All Added Sightings
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A211067_Soxsai_DrNorizal_Project1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VerdentEyeProject1App()
                }
            }
        }
    }
}

@Composable
fun VerdentEyeProject1App(
    navController: NavHostController = rememberNavController(),
    viewModel: VerdentEyeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Project1Screen.Home.name
    ) {
        // SCREEN 1: HOME MENU
        composable(route = Project1Screen.Home.name) {
            VerdentEyeHomeScreen(
                uiState = uiState,
                onNavigateToAddForm = { navController.navigate(Project1Screen.AddSighting.name) },
                onNavigateToCalculator = { navController.navigate(Project1Screen.RiskCalculator.name) },
                onNavigateToList = { navController.navigate(Project1Screen.SummaryList.name) },
                onInspectCatalogItem = { species ->
                    viewModel.selectSighting(
                        SightingData(
                            id = 0,
                            speciesName = species.title,
                            location = "Malaysian Tropical Forest",
                            threatLevel = "Protected",
                            populationCount = 1,
                            notes = "${species.subtitle}. ${species.careDetails}"
                        )
                    )
                    navController.navigate(Project1Screen.Detail.name)
                }
            )
        }

        // SCREEN 2: FORM INPUT
        composable(route = Project1Screen.AddSighting.name) {
            AddSightingScreen(
                onSaveSighting = { name, location, threat, count, notes ->
                    viewModel.addSighting(name, location, threat, count, notes)
                    navController.navigate(Project1Screen.SummaryList.name)
                },
                onCancel = { navController.popBackStack() }
            )
        }

        // SCREEN 3: CALCULATION / PROCESSING
        composable(route = Project1Screen.RiskCalculator.name) {
            RiskCalculatorScreen(
                uiState = uiState,
                onSaveCalculation = { score, status ->
                    viewModel.saveCalculationResult(score, status)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // SCREEN 4: ITEM DETAIL / PROFILE
        composable(route = Project1Screen.Detail.name) {
            SightingDetailScreen(
                sighting = uiState.selectedSighting,
                onBack = { navController.popBackStack() }
            )
        }

        // SCREEN 5: SUMMARY LIST
        composable(route = Project1Screen.SummaryList.name) {
            SightingsListScreen(
                uiState = uiState,
                onSelectSighting = { sighting ->
                    viewModel.selectSighting(sighting)
                    navController.navigate(Project1Screen.Detail.name)
                },
                onAddAnother = { navController.navigate(Project1Screen.AddSighting.name) },
                onBackToHome = {
                    navController.popBackStack(Project1Screen.Home.name, inclusive = false)
                }
            )
        }
    }
}

data class SpeciesItem(
    val imageRes: Int,
    val title: String,
    val subtitle: String,
    val category: String,
    val careDetails: String
)

// -----------------------------------------------------------------------------
// SCREEN 1: HOME MENU (PRESERVED LAB 3/4 UI + PROJECT NAME HEADER)
// -----------------------------------------------------------------------------
@Composable
fun VerdentEyeHomeScreen(
    uiState: VerdentEyeUiState,
    onNavigateToAddForm: () -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToList: () -> Unit,
    onInspectCatalogItem: (SpeciesItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableStateOf("Home") }

    val allSpecies = listOf(
        SpeciesItem(R.drawable.leaf, "Monstera Deliciosa", "Native to tropical forests", "Flora", "Care: Requires bright indirect light and watering once per week."),
        SpeciesItem(R.drawable.fern, "Boston Fern", "Thrives in moist ecosystems", "Flora", "Care: Keep soil consistently moist and maintain high humidity."),
        SpeciesItem(R.drawable.tree, "Meranti Tree", "Indigenous hardwood tree", "Trees", "Conservation: Protected species under Malaysian forest reserve act."),
        SpeciesItem(R.drawable.fungi, "Reishi Mushroom", "Medicinal forest fungus", "Fungi", "Habitat: Grows at the base of deciduous trees in humid zones."),
        SpeciesItem(R.drawable.pest, "Aphid Infestation", "Common foliage pest", "Pests", "Treatment: Apply neem oil spray to affected leaves immediately.")
    )

    val filteredSpecies = allSpecies.filter { species ->
        (selectedCategory == "All" || species.category == selectedCategory) &&
                (activeFilter.isEmpty() || species.title.contains(activeFilter, ignoreCase = true) ||
                        species.subtitle.contains(activeFilter, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // TOP HEADER: LOCATION TAG + PROJECT NAME (VSR REQUIREMENT #4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_location),
                        contentDescription = "Location Icon",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Malaysia",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "A211067_Soxsai_DrNorizal_Project1",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // SEARCH BAR & BUTTON
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search species...", fontSize = 14.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { activeFilter = searchQuery },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(text = "Search", color = MaterialTheme.colorScheme.onPrimary)
                }
            }

            if (activeFilter.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Results for: \"$activeFilter\"",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Clear",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable {
                            searchQuery = ""
                            activeFilter = ""
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // HERO BANNER (LINKS TO SCREEN 2: ADD SIGHTING FORM)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .clickable { onNavigateToAddForm() }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.hero_leaf_bg),
                        contentDescription = "Background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.3f
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_camera_scan),
                            contentDescription = "Scan Icon",
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Snap & Report Land Species",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap to log new SDG 15 sighting >",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // QUICK NAVIGATION ROW FOR VIEWMODEL SUMMARY LIST & RISK CALCULATOR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToList() }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Sightings Log (${uiState.sightingsList.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "View all added items >",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToCalculator() }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Risk Calculator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Score: ${uiState.lastUrgencyScore}/100 >",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // QUICK CATEGORIES
            Text(
                text = "Explore Quick Categories",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val categories = listOf("Trees", "Flora", "Fungi", "Pests")
                val iconMap = mapOf(
                    "Trees" to R.drawable.tree,
                    "Flora" to R.drawable.flora,
                    "Fungi" to R.drawable.fungi,
                    "Pests" to R.drawable.pest
                )

                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    CategoryItem(
                        iconRes = iconMap[cat] ?: R.drawable.tree,
                        label = cat,
                        isSelected = isSelected,
                        onClick = { selectedCategory = if (isSelected) "All" else cat }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // FEATURED SPECIES CARDS
            Text(
                text = if (selectedCategory == "All") "Featured Species Care" else "$selectedCategory Species",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredSpecies.forEach { species ->
                    SpeciesCard(
                        species = species,
                        onViewFullProfile = { onInspectCatalogItem(species) }
                    )
                }
            }
        }

        // BOTTOM NAVIGATION BAR WIRED TO SCREENS
        BottomNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = { tab ->
                selectedTab = tab
                when (tab) {
                    "Diagnose" -> onNavigateToAddForm()
                    "My Plants" -> onNavigateToList()
                    "More" -> onNavigateToCalculator()
                }
            }
        )
    }
}

// -----------------------------------------------------------------------------
// SCREEN 2: FORM INPUT (ADD NEW SIGHTING TO VIEWMODEL)
// -----------------------------------------------------------------------------
@Composable
fun AddSightingScreen(
    onSaveSighting: (String, String, String, Int, String) -> Unit,
    onCancel: () -> Unit
) {
    var speciesName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var countText by remember { mutableStateOf("1") }
    var threatLevel by remember { mutableStateOf("Low") }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Log New Species Sighting",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Screen 2 of 5 • Form Input",
            fontSize = 12.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = speciesName,
            onValueChange = { speciesName = it },
            label = { Text("Species Name (e.g., Rafflesia)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Forest Reserve / Location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = countText,
            onValueChange = { countText = it.filter { char -> char.isDigit() } },
            label = { Text("Estimated Count Observed") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text("Threat / Vulnerability Level:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Low", "Moderate", "High").forEach { level ->
                FilterChip(
                    selected = threatLevel == level,
                    onClick = { threatLevel = level },
                    label = { Text(level) }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Field Observations & Habitat Notes") },
            modifier = Modifier.fillMaxWidth().height(110.dp),
            maxLines = 4
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(onClick = onCancel) {
                Text("Cancel")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = {
                    val count = countText.toIntOrNull() ?: 1
                    onSaveSighting(speciesName, location, threatLevel, count, notes)
                },
                enabled = speciesName.isNotBlank() && location.isNotBlank()
            ) {
                Text("Add to Sightings List")
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 3: CALCULATION / PROCESSING (ECOSYSTEM URGENCY CALCULATOR)
// -----------------------------------------------------------------------------
@Composable
fun RiskCalculatorScreen(
    uiState: VerdentEyeUiState,
    onSaveCalculation: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    var deforestationIndex by remember { mutableFloatStateOf(40f) }
    var invasivePestFound by remember { mutableStateOf(false) }
    var endemicSpecies by remember { mutableStateOf(true) }

    // Calculation Logic
    val baseScore = deforestationIndex.toInt()
    val pestBonus = if (invasivePestFound) 25 else 0
    val endemicBonus = if (endemicSpecies) 20 else 0
    val totalScore = (baseScore + pestBonus + endemicBonus).coerceIn(0, 100)

    val statusLabel = when {
        totalScore >= 75 -> "Critical Conservation Priority"
        totalScore >= 45 -> "Moderate Monitoring Required"
        else -> "Stable Ecosystem"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Ecosystem Risk Calculator",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Screen 3 of 5 • Conservation Processing",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Calculated Urgency Score", fontSize = 14.sp)
                    Text(
                        text = "$totalScore / 100",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = statusLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Habitat Disturbance Level: ${deforestationIndex.toInt()}%", fontWeight = FontWeight.Medium)
            Slider(
                value = deforestationIndex,
                onValueChange = { deforestationIndex = it },
                valueRange = 0f..55f
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Invasive Foliage Pests Present (+25)")
                Switch(checked = invasivePestFound, onCheckedChange = { invasivePestFound = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Protected / Endemic Species (+20)")
                Switch(checked = endemicSpecies, onCheckedChange = { endemicSpecies = it })
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onSaveCalculation(totalScore, statusLabel) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Score to Dashboard")
            }

            if (uiState.lastUrgencyScore > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Saved in ViewModel: ${uiState.lastUrgencyScore}/100 (${uiState.lastUrgencyStatus})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Home")
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 4: ITEM DETAIL / PROFILE
// -----------------------------------------------------------------------------
@Composable
fun SightingDetailScreen(
    sighting: SightingData?,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Species Sighting Profile",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Screen 4 of 5 • Detailed Record",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (sighting == null) {
                Text("No sighting selected.")
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DetailRow("Species Name", sighting.speciesName)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DetailRow("Observed Location", sighting.location)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DetailRow("Threat Status", sighting.threatLevel)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DetailRow("Population Count", "${sighting.populationCount} specimen(s)")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DetailRow("Field Notes", sighting.notes.ifBlank { "No additional notes recorded." })
                    }
                }
            }
        }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back")
        }
    }
}

// -----------------------------------------------------------------------------
// SCREEN 5: SUMMARY LIST (DISPLAYS ALL ITEMS ADDED TO VIEWMODEL)
// -----------------------------------------------------------------------------
@Composable
fun SightingsListScreen(
    uiState: VerdentEyeUiState,
    onSelectSighting: (SightingData) -> Unit,
    onAddAnother: () -> Unit,
    onBackToHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Recorded Sightings Summary",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Screen 5 of 5 • Total Logged: ${uiState.sightingsList.size}",
            fontSize = 12.sp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            uiState.sightingsList.forEach { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSighting(item) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.speciesName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${item.location} • Count: ${item.populationCount}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = item.threatLevel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Details >",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onBackToHome, modifier = Modifier.weight(1f)) {
                Text("Home Menu")
            }
            Button(onClick = onAddAnother, modifier = Modifier.weight(1f)) {
                Text("+ Add Sighting")
            }
        }
    }
}

// -----------------------------------------------------------------------------
// REUSABLE UI SUB-COMPOSABLES
// -----------------------------------------------------------------------------
@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SpeciesCard(species: SpeciesItem, onViewFullProfile: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = species.imageRes),
                    contentDescription = species.title,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = species.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = species.subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = species.careDetails,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Open Full Species Profile >",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onViewFullProfile() }
                )
            }
        }
    }
}

@Composable
fun CategoryItem(iconRes: Int, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BottomNavigationBar(selectedTab: String, onTabSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val navItems = listOf(
            Triple("Home", R.drawable.home, "Home"),
            Triple("Report", R.drawable.diagnose, "Diagnose"),
            Triple("Sightings", R.drawable.myplant, "My Plants"),
            Triple("Risk Calc", R.drawable.ic_more, "More")
        )

        navItems.forEach { (label, iconRes, tabName) ->
            val isSelected = selectedTab == tabName
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onTabSelected(tabName) }
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}