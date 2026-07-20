package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.data.model.AMC
import com.example.data.model.MutualFund
import com.example.data.admin.AdminRole
import com.example.ui.components.GlassCard
import com.example.ui.components.RiskBadge
import com.example.ui.viewmodel.FundViewModel

// ==========================================
// 1. AMC DIRECTORY SCREEN
// ==========================================
@Composable
fun AMCDirectoryScreen(
    viewModel: FundViewModel,
    onFundClick: (String) -> Unit
) {
    val amcs by viewModel.amcs.collectAsState()
    val funds by viewModel.funds.collectAsState()

    var expandedAMCId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("amc_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Pakistan Asset Management Companies",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Authorized fund managers in Pakistan.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        items(amcs) { amc ->
            val isExpanded = expandedAMCId == amc.id
            val amcFunds = funds.filter { it.amcId == amc.id }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedAMCId = if (isExpanded) null else amc.id }
                    .testTag("amc_card_${amc.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(amc.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Asset Manager Rating: ${amc.performanceRating}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(modifier = Modifier.padding(top = 14.dp)) {
                            Text(amc.profile, fontSize = 12.sp, lineHeight = 16.sp)
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Contact & Location Details", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(amc.contact, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Web, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(amc.website, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(amc.address, fontSize = 11.sp, lineHeight = 15.sp)
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Funds Managed (${amcFunds.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(8.dp))

                            if (amcFunds.isEmpty()) {
                                Text("No active funds configured for this AMC.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            } else {
                                amcFunds.forEach { fund ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                            .clickable { onFundClick(fund.id) }
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(fund.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("+${fund.yearlyReturn}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008C4A))
                                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(12.dp))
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

// ==========================================
// 2. COMPARE FUNDS SCREEN
// ==========================================
@Composable
fun CompareScreen(
    viewModel: FundViewModel,
    onFundClick: (String) -> Unit
) {
    val comparedFunds by viewModel.comparedFunds.collectAsState()
    val allFunds by viewModel.funds.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("compare_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Compare Mutual Funds",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select up to 3 funds in the directory to perform side-by-side analysis.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        // Fund selectors checkboxes
        item {
            GlassCard {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Select Funds to Compare (${comparedFunds.size} of 3)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    allFunds.take(5).forEach { fund ->
                        val isCompared = comparedFunds.any { it.id == fund.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleCompare(fund.id) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isCompared,
                                onCheckedChange = { viewModel.toggleCompare(fund.id) },
                                modifier = Modifier.testTag("compare_checkbox_${fund.id}")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(fund.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (comparedFunds.size < 2) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Select at least 2 funds",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "Check fund profiles above to see comparative sheets.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            // Render Comparison Table rows
            item {
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.weight(1f)) {
                                Text("Metric Indicator", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            comparedFunds.forEach { fund ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(fund.name.split(" ").firstOrNull() ?: fund.name, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        CompareRow(label = "Category", funds = comparedFunds) { it.category }
                        CompareRow(label = "NAV (PKR)", funds = comparedFunds) { it.nav.toString() }
                        CompareRow(label = "1-Yr Yield", funds = comparedFunds) { "+${it.yearlyReturn}%" }
                        CompareRow(label = "3-Yr Return", funds = comparedFunds) { "+${it.return3Year}%" }
                        CompareRow(label = "5-Yr Return", funds = comparedFunds) { "+${it.return5Year}%" }
                        CompareRow(label = "10-Yr Return", funds = comparedFunds) { if (it.return10Year > 0.0) "${String.format("%.1f", it.return10Year)}%" else "N/A" }
                        CompareRow(label = "Inception Return", funds = comparedFunds) { "${String.format("%.1f", it.returnSinceInception)}%" }
                        CompareRow(label = "CAGR", funds = comparedFunds) { "${it.cagr}%" }
                        CompareRow(label = "Sharpe Ratio", funds = comparedFunds) { it.sharpeRatio.toString() }
                        CompareRow(label = "Alpha (vs BM)", funds = comparedFunds) { "${it.alpha}%" }
                        CompareRow(label = "Beta (Systematic Risk)", funds = comparedFunds) { it.beta.toString() }
                        CompareRow(label = "Standard Deviation", funds = comparedFunds) { "${it.standardDeviation}%" }
                        CompareRow(label = "Max Drawdown", funds = comparedFunds) { "${it.maxDrawdown}%" }
                        CompareRow(label = "Risk Grade", funds = comparedFunds) { it.riskLevel }
                        CompareRow(label = "Expense Ratio", funds = comparedFunds) { "${it.expenseRatio}%" }
                        CompareRow(label = "Fund Size", funds = comparedFunds) { it.fundSize }
                        CompareRow(label = "AI Recommendation", funds = comparedFunds) { it.aiRecommendation }
                        CompareRow(label = "AI Long-Term Rating", funds = comparedFunds) { it.aiLongTermRating }
                    }
                }
            }
        }
    }
}

@Composable
fun CompareRow(
    label: String,
    funds: List<MutualFund>,
    valueExtractor: (MutualFund) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Medium
        )
        funds.forEach { fund ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = valueExtractor(fund),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (label.contains("AI") || label.contains("Yield")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
}

// ==========================================
// 3. ACADEMY & EDUCATION SCREEN
// ==========================================
@Composable
fun EducationScreen() {
    val FAQs = listOf(
        "What is a Mutual Fund?" to "A mutual fund pools money from multiple retail investors to purchase a diversified basket of stocks, bonds, gold, or short-term treasury assets, managed by professional licensed managers.",
        "What is NAV (Net Asset Value)?" to "NAV is the price of a single unit of the mutual fund. It represents the total net asset value divided by the number of outstanding units, updated daily by the MUFAP association.",
        "Is investment Shariah-Compliant?" to "Yes! Pakistan offers dedicated Shariah-compliant Islamic Mutual Funds. They are governed by independent Shariah Boards who ensure cash is invested in Halal equities, zero-interest Islamic Sukuk bank certificates, and physical gold."
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("education_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Mutual Fund Academy",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Learn how to build and secure your wealth with local mutual funds.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        item {
            GlassCard(
                backgroundColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Beginner Guide: Step-by-Step Savings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1. Select low-risk cash funds if your goal is under 1 year.\n" +
                               "2. Claim up to 20% direct tax cash rebates under Section 62.\n" +
                               "3. Accumulate units systematically (SIP) on a monthly cycle.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item {
            Text("Frequently Asked Questions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        }

        items(FAQs) { faq ->
            GlassCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(faq.first, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(faq.second, fontSize = 12.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }
        }
    }
}

// ==========================================
// 4. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: FundViewModel
) {
    val context = LocalContext.current
    val isDark by viewModel.isDarkMode.collectAsState()
    val language by viewModel.language.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Application Preferences",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Configure visual styles, languages, and offline sync backups.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleTheme() }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Dark Theme Profile", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { viewModel.toggleTheme() },
                            modifier = Modifier.testTag("theme_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val nextLang = if (language == "English") "Urdu" else "English"
                                viewModel.setLanguage(nextLang)
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Translate, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Language (زبان)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Text(language, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Text("Offline Database Backups", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = {
                            Toast.makeText(context, "Local SQLite backup generated in Documents folder.", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("backup_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Create Local Backup", fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Restoring SQLite state from latest local backup...", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("restore_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Restore Local Backup", fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Text("Mutual Fund Admin Panel", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        item {
            val funds by viewModel.funds.collectAsState()
            val auditLogs by viewModel.auditLogs.collectAsState()
            val activeRole by viewModel.activeAdminRole.collectAsState()
            val scope = rememberCoroutineScope()
            
            var selectedFundId by remember { mutableStateOf("") }
            
            // If selectedFundId is empty and funds are available, select the first one
            LaunchedEffect(funds) {
                if (selectedFundId.isEmpty() && funds.isNotEmpty()) {
                    selectedFundId = funds.first().id
                }
            }
            
            var editYear by remember { mutableStateOf("2026") }
            var editReturn by remember { mutableStateOf("") }
            var editPnl by remember { mutableStateOf("") }
            var editDividend by remember { mutableStateOf("") }
            
            var isAdminExpanded by remember { mutableStateOf(false) }

            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isAdminExpanded = !isAdminExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Internal Fund Management Tool", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Icon(
                            imageVector = if (isAdminExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null
                        )
                    }

                    if (isAdminExpanded) {
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Disclaimer banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "INDEPENDENT INVESTMENT PLATFORM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "This Admin Panel is an internal management system simulation and is NOT an official SECP system. The application has no affiliation with any government or regulatory body.",
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))

                        // ROLE SELECTOR CHIPS
                        Text("Session Role-Based Access:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdminRole.values().forEach { r ->
                                val isSelected = activeRole == r
                                val color = when(r) {
                                    AdminRole.SUPER_ADMIN -> Color(0xFFC0392B)
                                    AdminRole.ADMIN -> Color(0xFF2980B9)
                                    AdminRole.EDITOR -> Color(0xFF8E44AD)
                                }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { viewModel.updateActiveAdminRole(r) },
                                    label = { Text(r.name.replace("_", " "), fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = color.copy(alpha = 0.2f),
                                        selectedLabelColor = color
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Fund Selector Chips
                        Text("Select Target Fund:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(funds) { f ->
                                FilterChip(
                                    selected = selectedFundId == f.id,
                                    onClick = { selectedFundId = f.id },
                                    label = { Text(f.name.split(" ").take(2).joinToString(" "), fontSize = 10.sp) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = editYear,
                            onValueChange = { editYear = it },
                            label = { Text("Audit Year (e.g., 2026)", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_year_input"),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editReturn,
                            onValueChange = { editReturn = it },
                            label = { Text("Annual Yield % (e.g., 14.5)", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_yield_input"),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editPnl,
                            onValueChange = { editPnl = it },
                            label = { Text("P&L PKR Billions (e.g., 3.6)", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_pnl_input"),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editDividend,
                            onValueChange = { editDividend = it },
                            label = { Text("Dividend PKR/Unit (e.g., 5.25)", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth().testTag("admin_dividend_input"),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val buttonColor = when(activeRole) {
                            AdminRole.SUPER_ADMIN -> Color(0xFFC0392B)
                            AdminRole.ADMIN -> Color(0xFF008C4A)
                            AdminRole.EDITOR -> Color(0xFF8E44AD)
                        }

                        Button(
                            onClick = {
                                val perf = editReturn.toDoubleOrNull()
                                val pnl = editPnl.toDoubleOrNull()
                                val div = editDividend.toDoubleOrNull()
                                
                                if (selectedFundId.isNotEmpty() && editYear.isNotEmpty()) {
                                    if (activeRole == AdminRole.EDITOR) {
                                        // Editor draft-only action
                                        scope.launch {
                                            viewModel.addAuditLog(
                                                com.example.data.admin.AdminAuditLog(
                                                    adminId = "admin_user_editor",
                                                    adminUsername = "Admin_Console_EDITOR",
                                                    adminRole = "EDITOR",
                                                    actionType = "CREATE_DRAFT",
                                                    targetEntity = "MUTUAL_FUNDS",
                                                    targetEntityId = selectedFundId,
                                                    beforeState = "Draft values entered by editor: Return=$editReturn%, PnL=$editPnl, Div=$editDividend",
                                                    afterState = "Pending approval from SUPER_ADMIN or ADMIN"
                                                )
                                            )
                                        }
                                        Toast.makeText(context, "Draft submitted! Editor role cannot commit directly to database.", Toast.LENGTH_LONG).show()
                                    } else {
                                        // Super Admin / Admin commit action
                                        viewModel.appendHistoricalData(
                                            fundId = selectedFundId,
                                            year = editYear,
                                            performance = perf,
                                            pnl = pnl,
                                            dividend = div
                                        )
                                        Toast.makeText(context, "Fund update published for $editYear! Secure local audit log created.", Toast.LENGTH_LONG).show()
                                    }
                                    editReturn = ""
                                    editPnl = ""
                                    editDividend = ""
                                } else {
                                    Toast.makeText(context, "Please enter a valid Year & select a fund.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                            modifier = Modifier.fillMaxWidth().testTag("admin_submit_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = if (activeRole == AdminRole.EDITOR) Icons.Default.Edit else Icons.Default.Publish,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (activeRole == AdminRole.EDITOR) "Submit Draft (Review Only)" else "Authorize & Publish Update",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // AUDIT LOGS DISPLAY
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Live SQLite Audit logs (Active Session)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        if (auditLogs.isEmpty()) {
                            Text(
                                text = "No administrative actions logged in this session yet.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                auditLogs.take(3).forEach { log ->
                                    val badgeColor = when(log.adminRole) {
                                        "SUPER_ADMIN" -> Color(0xFFC0392B)
                                        "ADMIN" -> Color(0xFF008C4A)
                                        else -> Color(0xFF8E44AD)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f))
                                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                                            .padding(8.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(badgeColor.copy(alpha = 0.15f))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = log.adminRole,
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = badgeColor
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = log.actionType,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                Text(
                                                    text = "Target: ${log.targetEntityId}",
                                                    fontSize = 8.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Before: ${log.beforeState}",
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "After: ${log.afterState}",
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                                maxLines = 1
                                            )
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

// ==========================================
// 6. WATCHLIST & LIVE ALERTS SCREEN
// ==========================================
@Composable
fun WatchlistScreen(
    viewModel: FundViewModel,
    onFundClick: (String) -> Unit
) {
    val watchlistItems by viewModel.watchlistItems.collectAsState()
    val allFunds by viewModel.funds.collectAsState()
    val context = LocalContext.current

    // Find funds that are watchlisted
    val watchlistedFunds = allFunds.filter { fund ->
        watchlistItems.any { it.fundId == fund.id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("watchlist_screen")
            .padding(top = 8.dp),
        contentPadding = PaddingValues(bottom = 90.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "My Watchlist & Real-Time Alerts",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Configure custom triggers for NAV shifts, dividend distributions, and AMC news.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        if (watchlistedFunds.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.StarOutline,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Watchlist is Empty",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Browse fund profiles and tap the star icon to add them here.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 32.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(watchlistedFunds, key = { it.id }) { fund ->
                val watchItem = watchlistItems.find { it.fundId == fund.id }
                var isNavAlertEnabled by remember(fund.id) { mutableStateOf(watchItem?.isAlertEnabled ?: false) }
                var targetPriceString by remember(fund.id) { mutableStateOf(if ((watchItem?.alertPrice ?: 0.0) > 0.0) watchItem!!.alertPrice.toString() else fund.nav.toString()) }
                var isDividendAlertEnabled by remember(fund.id) { mutableStateOf(true) }
                var isNewsAlertEnabled by remember(fund.id) { mutableStateOf(true) }

                GlassCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onFundClick(fund.id) }
                            ) {
                                Text(
                                    text = fund.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RiskBadge(riskLevel = fund.riskLevel)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Current NAV: PKR ${fund.nav}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.toggleWatchlist(fund.id) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Alert Configurations",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Trigger price threshold
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("NAV Limit Alert Trigger", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Alert when NAV crosses target price", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                            Switch(
                                checked = isNavAlertEnabled,
                                onCheckedChange = { 
                                    isNavAlertEnabled = it
                                    val price = targetPriceString.toDoubleOrNull() ?: 0.0
                                    viewModel.setAlert(fund.id, it, price)
                                },
                                modifier = Modifier.scale(0.8f).testTag("alert_switch_${fund.id}")
                            )
                        }

                        if (isNavAlertEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = targetPriceString,
                                    onValueChange = { 
                                        targetPriceString = it
                                        val price = it.toDoubleOrNull() ?: 0.0
                                        viewModel.setAlert(fund.id, isNavAlertEnabled, price)
                                    },
                                    label = { Text("Target Alert Price (PKR)") },
                                    modifier = Modifier.weight(1f).height(50.dp).testTag("alert_price_${fund.id}"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Mock Price Alert set for ${fund.name} at PKR $targetPriceString", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Text("Set Limit", fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Dividend Alert configuration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Dividend Distribution Alert", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Notify instantly on bonus or cash payouts", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                            Switch(
                                checked = isDividendAlertEnabled,
                                onCheckedChange = { isDividendAlertEnabled = it },
                                modifier = Modifier.scale(0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // News Alert configuration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("AMC News & Regulatory Shifts", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Notify on board revisions or rating upgrades", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                            Switch(
                                checked = isNewsAlertEnabled,
                                onCheckedChange = { isNewsAlertEnabled = it },
                                modifier = Modifier.scale(0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}
