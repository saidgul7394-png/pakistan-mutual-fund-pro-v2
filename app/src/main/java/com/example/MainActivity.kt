package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.GlassCard
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FundViewModel
import com.example.ui.viewmodel.FundViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Dynamic M3 safe Edge-to-Edge draws
        enableEdgeToEdge()

        setContent {
            val app = application as FundApplication
            val viewModel: FundViewModel by viewModels {
                FundViewModelFactory(app, app.repository)
            }

            val isDark by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppMainLayout(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppMainLayout(viewModel: FundViewModel) {
    val navController = rememberNavController()
    
    // Bottom navigation selection tracker
    var currentBottomTab by remember { mutableStateOf("home") }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("app_bottom_bar")
            ) {
                NavigationBarItem(
                    selected = currentBottomTab == "home",
                    onClick = {
                        currentBottomTab = "home"
                        navController.navigate("home") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_tab_home")
                )
                NavigationBarItem(
                    selected = currentBottomTab == "funds",
                    onClick = {
                        currentBottomTab = "funds"
                        navController.navigate("funds") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Directory") },
                    label = { Text("Funds", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_tab_funds")
                )
                NavigationBarItem(
                    selected = currentBottomTab == "portfolio",
                    onClick = {
                        currentBottomTab = "portfolio"
                        navController.navigate("portfolio") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = "Portfolio") },
                    label = { Text("Portfolio", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_tab_portfolio")
                )
                NavigationBarItem(
                    selected = currentBottomTab == "tools",
                    onClick = {
                        currentBottomTab = "tools"
                        navController.navigate("tools") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(imageVector = Icons.Default.Calculate, contentDescription = "Calculators") },
                    label = { Text("Calcs", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_tab_tools")
                )
                NavigationBarItem(
                    selected = currentBottomTab == "more",
                    onClick = {
                        currentBottomTab = "more"
                        navController.navigate("more_hub") {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(imageVector = Icons.Default.Menu, contentDescription = "More Tools") },
                    label = { Text("More", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("nav_tab_more")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 0.dp) // Maintain tight bottom bar safe margin
        ) {
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.fillMaxSize()
            ) {
                // Dashboard Home route
                composable("home") {
                    DashboardScreen(
                        viewModel = viewModel,
                        onFundClick = { fundId -> navController.navigate("fund_detail/$fundId") },
                        onCategorySelect = { category ->
                            currentBottomTab = "funds"
                            navController.navigate("funds")
                        },
                        onNavigateToCompare = { navController.navigate("compare") },
                        onNavigateToPortfolio = {
                            currentBottomTab = "portfolio"
                            navController.navigate("portfolio")
                        }
                    )
                }

                // Funds Directory route
                composable("funds") {
                    DirectoryScreen(
                        viewModel = viewModel,
                        onFundClick = { fundId -> navController.navigate("fund_detail/$fundId") }
                    )
                }

                // Portfolio Wallet Ledger route
                composable("portfolio") {
                    PortfolioScreen(viewModel = viewModel)
                }

                // Mathematical Calculators route
                composable("tools") {
                    ToolsScreen(viewModel = viewModel)
                }

                // More hub chooser list
                composable("more_hub") {
                    MoreHubScreen(
                        navController = navController,
                        onTabChange = { currentBottomTab = it }
                    )
                }

                // Fund Profile Detail screen
                composable("fund_detail/{fundId}") { backStackEntry ->
                    val fundId = backStackEntry.arguments?.getString("fundId") ?: ""
                    FundDetailScreen(
                        fundId = fundId,
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // AMC Directory Screen
                composable("amc_directory") {
                    AMCDirectoryScreen(
                        viewModel = viewModel,
                        onFundClick = { fundId -> navController.navigate("fund_detail/$fundId") }
                    )
                }

                // Comparison matrix
                composable("compare") {
                    CompareScreen(
                        viewModel = viewModel,
                        onFundClick = { fundId -> navController.navigate("fund_detail/$fundId") }
                    )
                }

                // Academy FAQs screen
                composable("academy") {
                    EducationScreen()
                }

                // Settings preferences
                composable("settings") {
                    SettingsScreen(viewModel = viewModel)
                }

                // Watchlist & Alerts Screen
                composable("watchlist") {
                    WatchlistScreen(
                        viewModel = viewModel,
                        onFundClick = { fundId -> navController.navigate("fund_detail/$fundId") }
                    )
                }
            }
        }
    }
}

// --- COHESIVE MORE HUB CHOOSER MATRIX ---
@Composable
fun MoreHubScreen(
    navController: NavHostController,
    onTabChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("more_hub_screen")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "More Premium Utility Features",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Chooser Grid rows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HubSelectionCard(
                title = "Asset Managers (AMCs)",
                icon = Icons.Default.AccountBalance,
                description = "Explore rated Pakistani AMCs",
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("amc_directory") }
            )
            HubSelectionCard(
                title = "Fund Comparison",
                icon = Icons.Default.CompareArrows,
                description = "Side-by-side performance sheet",
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("compare") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HubSelectionCard(
                title = "Investment Academy",
                icon = Icons.Default.School,
                description = "Mutual Fund courses & guides",
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("academy") }
            )
            HubSelectionCard(
                title = "App Settings",
                icon = Icons.Default.Settings,
                description = "Theme & Language settings",
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("settings") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HubSelectionCard(
                title = "Watchlist & Alerts",
                icon = Icons.Default.NotificationsActive,
                description = "Set price NAV thresholds & alerts",
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate("watchlist") }
            )
            Box(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun HubSelectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier
            .height(130.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    lineHeight = 13.sp
                )
            }
        }
    }
}
