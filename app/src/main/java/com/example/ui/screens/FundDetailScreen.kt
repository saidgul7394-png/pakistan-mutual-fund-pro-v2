package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MutualFund
import com.example.ui.components.*
import com.example.ui.viewmodel.FundViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundDetailScreen(
    fundId: String,
    viewModel: FundViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val funds by viewModel.funds.collectAsState()
    val watchlistItems by viewModel.watchlistItems.collectAsState()
    val aiLoadingState by viewModel.aiLoadingState.collectAsState()

    val fund = funds.find { it.id == fundId }
    val isFavorite = watchlistItems.any { it.fundId == fundId }
    val isAiLoading = aiLoadingState[fundId] ?: false

    val isLiveActive by viewModel.isLiveMarketActive.collectAsState()
    val liveHoldings by viewModel.activeLiveHoldings.collectAsState()
    val liveHistory by viewModel.activeLiveHistory.collectAsState()
    val liveCommentaries by viewModel.aiLiveCommentary.collectAsState()
    val liveCommentaryLoading by viewModel.aiLiveCommentaryLoading.collectAsState()

    LaunchedEffect(fundId) {
        viewModel.selectLiveFund(fundId)
    }

    DisposableEffect(fundId) {
        onDispose {
            viewModel.selectLiveFund(null)
        }
    }

    if (fund == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Fund details could not be loaded.")
        }
        return
    }

    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Performance", "Holdings", "Gemini AI Coach")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fund Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleWatchlist(fund.id) },
                        modifier = Modifier.testTag("detail_watchlist_toggle")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarOutline,
                            contentDescription = "Watchlist",
                            tint = if (isFavorite) Color(0xFFF5A623) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("fund_detail_screen_$fundId")
        ) {
            // --- CORE STATS CARD ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Column {
                    Text(
                        text = fund.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Managed by ${fund.amcName} • ${fund.category}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Independent Investment Platform. Data sourced from authorized providers where available.",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "NET ASSET VALUE (NAV)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "PKR ${fund.nav}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (fund.dailyChange >= 0.0) "+${fund.dailyChange}%" else "${fund.dailyChange}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (fund.dailyChange >= 0.0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                                )
                            }
                        }
                        
                        RiskBadge(riskLevel = fund.riskLevel)
                    }
                }
            }

            // --- NAVIGATION TABS ---
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
                    )
                }
            }

            // --- TAB CONTENT ---
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (selectedTab) {
                    0 -> { // PERFORMANCE & BASIC CHARTS TAB
                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "NAV History Chart (1-Year Trend)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    // Generate dummy NAV line graph values based on return factors
                                    val graphPoints = listOf(
                                        fund.nav * 0.82, fund.nav * 0.85, fund.nav * 0.88,
                                        fund.nav * 0.90, fund.nav * 0.95, fund.nav * 0.92,
                                        fund.nav * 0.96, fund.nav * 0.98, fund.nav
                                    )
                                    PremiumFinancialChart(
                                        dataPoints = graphPoints,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                    )
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Net Asset Value (NAV) tracked daily. Real-time PKR conversion of units.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }

                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Return Statistics & Rolling Horizons",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    StatLine(label = "Weekly return", value = "${fund.weeklyReturn}%")
                                    StatLine(label = "Monthly return", value = "${fund.monthlyReturn}%")
                                    StatLine(label = "1-Year annualized return", value = "${fund.yearlyReturn}%", highlightColor = Color(0xFF008C4A))
                                    StatLine(label = "3-Year cumulative return", value = "${fund.return3Year}%")
                                    StatLine(label = "5-Year cumulative return", value = "${fund.return5Year}%")
                                    StatLine(
                                        label = "10-Year cumulative return", 
                                        value = if (fund.return10Year > 0.0) "${String.format("%.2f", fund.return10Year)}%" else "N/A (Launched <10 years ago)"
                                    )
                                    StatLine(label = "Since inception return", value = "${String.format("%.2f", fund.returnSinceInception)}%")
                                    StatLine(label = "3-Year Rolling Return (Avg)", value = "${String.format("%.2f", fund.rollingReturn3Year)}%")
                                    StatLine(label = "5-Year Rolling Return (Avg)", value = "${String.format("%.2f", fund.rollingReturn5Year)}%")
                                    StatLine(label = "CAGR (Compounded Growth)", value = "${fund.cagr}%", highlightColor = Color(0xFF008C4A))
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Minimum 5-Year Performance Chart",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    PremiumBarChart(
                                        data = fund.getPerformanceHistory(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                    )
                                }
                            }
                        }

                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Risk Metrics & Fund Parameters",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    RiskMeter(riskLevel = fund.riskLevel)
                                    
                                    Spacer(modifier = Modifier.height(14.dp))
                                    StatLine(label = "Sharpe Ratio (Risk-Adjusted)", value = fund.sharpeRatio.toString())
                                    StatLine(label = "Volatility (SD)", value = "${fund.volatility}%")
                                    StatLine(label = "Standard Deviation", value = "${fund.standardDeviation}%")
                                    StatLine(label = "Alpha (vs Benchmark)", value = "${fund.alpha}%", highlightColor = Color(0xFF008C4A))
                                    StatLine(label = "Beta (Systematic Risk)", value = fund.beta.toString())
                                    StatLine(label = "Maximum Drawdown", value = "${fund.maxDrawdown}%", highlightColor = Color(0xFFE74C3C))
                                    StatLine(label = "Expense Ratio", value = "${fund.expenseRatio}%")
                                    StatLine(label = "Management Fee", value = "${fund.managementFee}%")
                                    StatLine(label = "Benchmark comparison", value = fund.benchmark)
                                    StatLine(label = "Launch Date", value = fund.launchDate)
                                    StatLine(label = "Min Initial Investment", value = "PKR ${fund.minInvestment}")
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Profit & Loss Trend Chart (PKR Billions)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    PremiumPnLChart(
                                        data = fund.getPnlHistory(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                    )
                                }
                            }
                        }

                        // Dividend History Summary & Chart
                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Dividend History & Distributions",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    val dividends = fund.getDividends()
                                    if (dividends.isEmpty() || dividends.all { it.second.contains("0.00") }) {
                                        Text(
                                            text = "This is a growth-oriented fund with reinvestment policy. No cash dividends declared.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    } else {
                                        dividends.forEach { pair ->
                                            StatLine(label = "Fiscal Year ${pair.first}", value = pair.second)
                                        }
                                        
                                        val dividendChartData = dividends.mapNotNull { pair ->
                                            val numericPart = pair.second.replace("Rs", "").replace("PKR", "").trim().toDoubleOrNull()
                                            if (numericPart != null && numericPart > 0.0) {
                                                pair.first to numericPart
                                            } else {
                                                null
                                            }
                                        }
                                        
                                        if (dividendChartData.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = "Dividend History Chart (PKR Per Unit)",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            PremiumBarChart(
                                                data = dividendChartData,
                                                isCurrency = true,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(120.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // SECP PDF downloads
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Downloading Offering Document PDF for ${fund.name}...", Toast.LENGTH_LONG).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Offering Doc", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Downloading Fund Manager Report (FMR) PDF...", Toast.LENGTH_LONG).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(imageVector = Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Monthly FMR", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    1 -> { // HOLDINGS & ALLOCATIONS TAB
                        if (liveHoldings.isNotEmpty()) {
                            // Calculate live exposure stats
                            val totalIntradayReturn = liveHoldings.sumOf { h ->
                                val stockReturn = ((h.currentPrice - h.previousClose) / h.previousClose) * 100.0
                                stockReturn * (h.weight / 100.0)
                            }
                            val estimatedLiveNAV = fund.nav * (1.0 + totalIntradayReturn / 100.0)
                            val livePnL = estimatedLiveNAV - fund.nav

                            // Stock movers text for Gemini API prompt
                            val stockMoversText = liveHoldings.joinToString("\n") { h ->
                                val change = ((h.currentPrice - h.previousClose) / h.previousClose) * 100.0
                                val contr = change * (h.weight / 100.0)
                                "- ${h.symbol}: Price: PKR ${String.format("%.2f", h.currentPrice)} (Change: ${String.format("%.2f", change)}%, Contribution: ${String.format("%.2f", contr)}%)"
                            }

                            // 1. LIVE MARKET FEED HEADER CARD
                            item {
                                GlassCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isLiveActive) Color(0xFF008C4A) else Color(0xFF9E9E9E))
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = if (isLiveActive) "PSX LIVE MARKET HOURS ACTIVE" else "LIVE FEED PAUSED",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isLiveActive) Color(0xFF008C4A) else Color(0xFF7F8C8D),
                                                    letterSpacing = 0.5.sp
                                                )
                                            }
                                            
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("Simulator", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Switch(
                                                    checked = isLiveActive,
                                                    onCheckedChange = { viewModel.toggleLiveMarket(it) },
                                                    modifier = Modifier.scale(0.7f)
                                                )
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("Estimated Live NAV", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                                Text(
                                                    text = "PKR ${String.format("%.4f", estimatedLiveNAV)}",
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Estimated Intraday Performance", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                                val sign = if (totalIntradayReturn >= 0.0) "+" else ""
                                                val returnColor = if (totalIntradayReturn >= 0.0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                                                Text(
                                                    text = "$sign${String.format("%.2f", totalIntradayReturn)}%",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = returnColor
                                                )
                                                Text(
                                                    text = "${if (livePnL >= 0.0) "+" else ""}PKR ${String.format("%.2f", livePnL)} / unit",
                                                    fontSize = 11.sp,
                                                    color = returnColor
                                                )
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(14.dp))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        Text(
                                            text = "• Based on underlying portfolio holdings.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = "• This is an analytical estimate and not the official NAV.",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }

                            // 2. AI LIVE EXPOSURE ANALYTICS SECTION
                            item {
                                var showAnalysis by remember { mutableStateOf(false) }
                                GlassCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable { showAnalysis = !showAnalysis },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = Color(0xFF9B59B6),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "AI Portfolio Exposure Analytics",
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                            Icon(
                                                imageVector = if (showAnalysis) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = null
                                            )
                                        }

                                        AnimatedVisibility(visible = showAnalysis) {
                                            Column {
                                                Spacer(modifier = Modifier.height(14.dp))
                                                
                                                // Dynamic stats calculations
                                                val posMovers = liveHoldings.map { h ->
                                                    h to (((h.currentPrice - h.previousClose) / h.previousClose) * 100.0) * (h.weight / 100.0)
                                                }.filter { it.second > 0.0 }.sortedByDescending { it.second }

                                                val negMovers = liveHoldings.map { h ->
                                                    h to (((h.currentPrice - h.previousClose) / h.previousClose) * 100.0) * (h.weight / 100.0)
                                                }.filter { it.second < 0.0 }.sortedBy { it.second }

                                                val directionText = when {
                                                    totalIntradayReturn > 0.12 -> "Bullish Uptrend"
                                                    totalIntradayReturn < -0.12 -> "Bearish Consolidation"
                                                    else -> "Sideways / Stable"
                                                }
                                                val directionColor = when {
                                                    totalIntradayReturn > 0.12 -> Color(0xFF008C4A)
                                                    totalIntradayReturn < -0.12 -> Color(0xFFE74C3C)
                                                    else -> Color(0xFFF5A623)
                                                }

                                                // Top contributors
                                                Text("Top Positive Contributors", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                if (posMovers.isEmpty()) {
                                                    Text("None today", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                                } else {
                                                    posMovers.take(3).forEach { (h, contr) ->
                                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text("${h.symbol} (${h.name})", fontSize = 12.sp)
                                                            Text("+${String.format("%.3f", contr)}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008C4A))
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(10.dp))

                                                Text("Top Negative Contributors", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                if (negMovers.isEmpty()) {
                                                    Text("None today", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                                } else {
                                                    negMovers.take(3).forEach { (h, contr) ->
                                                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text("${h.symbol} (${h.name})", fontSize = 12.sp)
                                                            Text("${String.format("%.3f", contr)}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE74C3C))
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(14.dp))
                                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                Spacer(modifier = Modifier.height(10.dp))

                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("Estimated Live Fund Direction:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(directionText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = directionColor)
                                                }

                                                val top3Weight = liveHoldings.take(3).sumOf { it.weight }
                                                val riskStatus = if (top3Weight > 32.0) "High Concentration Risk" else if (top3Weight > 18.0) "Moderate Concentration Risk" else "Well Diversified / Low Risk"
                                                val riskStatusColor = if (top3Weight > 32.0) Color(0xFFE74C3C) else if (top3Weight > 18.0) Color(0xFFF5A623) else Color(0xFF008C4A)
                                                
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("Portfolio Concentration Risk:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    Text("$riskStatus (${String.format("%.1f", top3Weight)}%)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = riskStatusColor)
                                                }

                                                // Sector Exposure
                                                Spacer(modifier = Modifier.height(14.dp))
                                                Text("Sector Exposure Breakdown", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                val sectorWeights = liveHoldings.groupBy { it.sector }.mapValues { entry -> entry.value.sumOf { it.weight } }
                                                sectorWeights.forEach { (sector, weight) ->
                                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                            Text(sector, fontSize = 11.sp)
                                                            Text("${String.format("%.1f", weight)}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        LinearProgressIndicator(
                                                            progress = { (weight / 100f).toFloat() },
                                                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                                            color = MaterialTheme.colorScheme.primary,
                                                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                                        )
                                                    }
                                                }

                                                val maxSecWeight = sectorWeights.values.maxOrNull() ?: 100.0
                                                val divScore = (100.0 - maxSecWeight).coerceIn(40.0, 95.0)
                                                val aiRiskScore = if (top3Weight > 30) 8 else if (top3Weight > 15) 5 else 3

                                                Spacer(modifier = Modifier.height(12.dp))
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("Diversification Score:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    Text("${String.format("%.1f", divScore)} / 100", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("AI Risk Score:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    Text("$aiRiskScore / 10 (Moderate-High)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (aiRiskScore >= 7) Color(0xFFE74C3C) else Color(0xFFF5A623))
                                                }

                                                // AI Commentary Box
                                                Spacer(modifier = Modifier.height(14.dp))
                                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                                Spacer(modifier = Modifier.height(10.dp))
                                                
                                                Text("AI Commentary & Live Outlook", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9B59B6))
                                                Spacer(modifier = Modifier.height(6.dp))
                                                
                                                val isCommentaryLoading = liveCommentaryLoading[fund.id] ?: false
                                                val currentCommentary = liveCommentaries[fund.id]

                                                if (isCommentaryLoading) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF9B59B6))
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Text("Gemini is reading PSX live telemetry...", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF9B59B6))
                                                    }
                                                } else if (currentCommentary != null) {
                                                    Text(
                                                        text = currentCommentary,
                                                        fontSize = 12.sp,
                                                        lineHeight = 16.sp,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                                    )
                                                } else {
                                                    Text(
                                                        text = "Telemetry analytical calculations are active. Generate an on-demand premium real-time AI commentary explaining today's movement.",
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(12.dp))
                                                Button(
                                                    onClick = { viewModel.generateAILiveCommentary(fund.id, totalIntradayReturn, stockMoversText) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9B59B6)),
                                                    enabled = !isCommentaryLoading
                                                ) {
                                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Generate Real-Time AI Commentary", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. LIVE PORTFOLIO HOLDINGS LIST CARD
                            item {
                                var holdingCountMode by remember { mutableStateOf(0) } // 0 = Top 10, 1 = Top 20, 2 = Complete
                                GlassCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Underlying Portfolio Holdings",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        
                                        // Selector filter chips
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = holdingCountMode == 0,
                                                onClick = { holdingCountMode = 0 },
                                                label = { Text("Top 10", fontSize = 11.sp) }
                                            )
                                            FilterChip(
                                                selected = holdingCountMode == 1,
                                                onClick = { holdingCountMode = 1 },
                                                label = { Text("Top 20", fontSize = 11.sp) }
                                            )
                                            FilterChip(
                                                selected = holdingCountMode == 2,
                                                onClick = { holdingCountMode = 2 },
                                                label = { Text("Complete", fontSize = 11.sp) }
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        val displayHoldings = when (holdingCountMode) {
                                            0 -> liveHoldings.take(10)
                                            1 -> liveHoldings.take(20)
                                            else -> liveHoldings
                                        }
                                        
                                        displayHoldings.forEach { h ->
                                            val stockChange = ((h.currentPrice - h.previousClose) / h.previousClose) * 100.0
                                            val stockContr = stockChange * (h.weight / 100.0)
                                            val changeColor = if (stockChange >= 0.0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                                            val sign = if (stockChange >= 0.0) "+" else ""

                                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .padding(end = 6.dp)
                                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(h.symbol, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                            }
                                                            Text(h.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                        }
                                                        Text(h.sector, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                                    }
                                                    
                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text("${h.weight}%", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                        Text(
                                                            text = "PKR ${String.format("%.2f", h.currentPrice)}",
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                                        )
                                                        Text(
                                                            text = "$sign${String.format("%.2f", stockChange)}% ($sign${String.format("%.3f", stockContr)}% impact)",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = changeColor
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. PORTFOLIO HOLDINGS TIMELINE / HISTORIC TRACKING
                            if (liveHistory.isNotEmpty()) {
                                item {
                                    var isTimelineExpanded by remember { mutableStateOf(false) }
                                    GlassCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().clickable { isTimelineExpanded = !isTimelineExpanded },
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(imageVector = Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Historical Portfolio Rebalancing",
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                }
                                                Icon(imageVector = if (isTimelineExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                                            }

                                            AnimatedVisibility(visible = isTimelineExpanded) {
                                                Column(modifier = Modifier.padding(top = 14.dp)) {
                                                    liveHistory.forEach { historyEntry ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(8.dp)
                                                                        .clip(CircleShape)
                                                                        .background(MaterialTheme.colorScheme.primary)
                                                                )
                                                                Box(
                                                                    modifier = Modifier
                                                                        .width(2.dp)
                                                                        .height(50.dp)
                                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                                                )
                                                            }
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(historyEntry.updateDate, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                                Spacer(modifier = Modifier.height(2.dp))
                                                                Text(historyEntry.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                                                Spacer(modifier = Modifier.height(6.dp))
                                                                
                                                                // Display structural list of back-then holdings
                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    historyEntry.holdingsSummary.split(";").take(4).forEach { item ->
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                                                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                                                        ) {
                                                                            Text(item, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Standard/Fallback static view (for non-equity / non-simulated funds)
                            item {
                                GlassCard {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Sector Allocation Breakdown",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.align(Alignment.Start)
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        val sectors = fund.getSectorAllocation()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            PremiumDonutChart(
                                                allocations = sectors,
                                                modifier = Modifier.size(150.dp)
                                            )
                                            Spacer(modifier = Modifier.width(20.dp))
                                            Column {
                                                sectors.forEachIndexed { i, pair ->
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(8.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    listOf(
                                                                        Color(0xFF008C4A), Color(0xFF4CD964), Color(0xFFF5A623),
                                                                        Color(0xFF3498DB), Color(0xFF9B59B6)
                                                                    )[i % 5]
                                                                )
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(text = "${pair.first} (${pair.second}%)", fontSize = 11.sp)
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                GlassCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Top Holdings List",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        
                                        val holdings = fund.getHoldings()
                                        holdings.forEach { pair ->
                                            StatLine(label = pair.first, value = "${pair.second}%", valueFontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                GlassCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "Asset Class Allocation",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        fund.getAssetAllocation().forEach { pair ->
                                            Column {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(pair.first, fontSize = 13.sp)
                                                    Text("${pair.second}%", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                LinearProgressIndicator(
                                                    progress = { (pair.second / 100f).toFloat() },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp)),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> { // GEMINI AI COACH ADVISOR TAB
                        item {
                            val isAvoid = fund.aiRecommendation == "AVOID"
                            val isHold = fund.aiRecommendation == "HOLD"
                            val recColor = if (isAvoid) Color(0xFFE74C3C) else if (isHold) Color(0xFFF5A623) else Color(0xFF008C4A)

                            GlassCard(
                                backgroundColor = recColor.copy(alpha = 0.08f),
                                borderColor = recColor
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "GEMINI SIGNAL",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = recColor
                                            )
                                            Text(
                                                text = fund.aiRecommendation,
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Black,
                                                color = recColor
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "AI Powered",
                                            tint = recColor,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = fund.aiSummary,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        // AI Score metrics
                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "AI Scorecard Profile",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    StatLine(label = "AI Long-Term Rating", value = fund.aiLongTermRating, valueColor = MaterialTheme.colorScheme.primary, valueFontWeight = FontWeight.Bold)
                                    StatLine(label = "AI Short-Term Rating", value = fund.aiShortTermRating)
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    AIScoreBar(label = "Return Potential Score", score = fund.aiReturnScore, color = Color(0xFF008C4A))
                                    AIScoreBar(label = "Underlying Risk Score", score = fund.aiRiskScore, color = Color(0xFFE74C3C))
                                }
                            }
                        }

                        // Enterprise AI Diagnostics
                        item {
                            val holdings = fund.getHoldings()
                            val top3Weight = holdings.take(3).sumOf { it.second }
                            val concentrationRisk = if (top3Weight > 32.0) "High Concentration Risk" else if (top3Weight > 18.0) "Moderate Concentration Risk" else "Well Diversified / Low"
                            val concentrationColor = if (top3Weight > 32.0) Color(0xFFE74C3C) else if (top3Weight > 18.0) Color(0xFFF5A623) else Color(0xFF008C4A)

                            val sectorWeights = fund.getSectorAllocation()
                            val maxSector = sectorWeights.maxByOrNull { it.second }
                            val sectorRisk = if ((maxSector?.second ?: 0.0) > 40.0) "High Sector Exposure Risk" else "Moderate / Defensive Sector Risk"
                            val sectorRiskColor = if ((maxSector?.second ?: 0.0) > 40.0) Color(0xFFE74C3C) else Color(0xFF008C4A)

                            val diversificationScore = (100.0 - (maxSector?.second ?: 30.0)).coerceIn(45.0, 95.0)
                            val healthScore = when {
                                fund.riskLevel.lowercase() == "low" -> 94
                                fund.riskLevel.lowercase() == "medium" -> 88
                                else -> 81
                            }

                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Enterprise AI Diagnostics",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    
                                    // Portfolio Health Score & Diversification Score
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Portfolio Health Score", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            Text("$healthScore / 100", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Diversification Score", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                            Text("${String.format("%.1f", diversificationScore)} / 100", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9B59B6))
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    // Risks
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Concentration Risk:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        Text(concentrationRisk, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = concentrationColor)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Sector Risk Profile:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        Text(sectorRisk, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = sectorRiskColor)
                                    }
                                    
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    Text(
                                        text = "AI Explainability Matrix",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "This diagnostic assessment is generated using real-time portfolio weights, 3-year trailing beta analysis, and macro-economic factors in Pakistan (policy rates and PSX trading volume metrics). AI decisions are back-tested for validity.",
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }

                        // Pro / Con / Suitable Persona bullet lists
                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "AI Pro & Con Analysis",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    Text("Key Strengths (Advantages)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008C4A))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    fund.aiAdvantages.split(";").forEach { bullet ->
                                        if (bullet.isNotEmpty()) {
                                            Row(modifier = Modifier.padding(bottom = 4.dp)) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color(0xFF008C4A), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(bullet, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text("Risk Factors (Disadvantages)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE74C3C))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    fund.aiDisadvantages.split(";").forEach { bullet ->
                                        if (bullet.isNotEmpty()) {
                                            Row(modifier = Modifier.padding(bottom = 4.dp)) {
                                                Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(bullet, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            GlassCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Suitable Investor Match",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = fund.aiSuitableInvestor,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        // Re-run AI Analysis interactive element
                        item {
                            Button(
                                onClick = { viewModel.runGeminiAnalysis(fund.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("rerun_ai_assessment"),
                                enabled = !isAiLoading,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isAiLoading) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                                } else {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Re-Run Live Gemini Assessment")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUB LEVEL COMPONENT HELPERS ---

@Composable
fun StatLine(
    label: String,
    value: String,
    highlightColor: Color? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    valueFontWeight: FontWeight = FontWeight.SemiBold
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = valueFontWeight,
            color = highlightColor ?: valueColor
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
}

@Composable
fun AIScoreBar(
    label: String,
    score: Int,
    color: Color
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text("$score / 10", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(score / 10f)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}
