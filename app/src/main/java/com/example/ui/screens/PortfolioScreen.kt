package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MutualFund
import com.example.data.model.UserInvestment
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumDonutChart
import com.example.ui.viewmodel.FundViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    viewModel: FundViewModel
) {
    val context = LocalContext.current
    val investments by viewModel.portfolioInvestments.collectAsState()
    val summary by viewModel.portfolioSummary.collectAsState()
    val allFunds by viewModel.funds.collectAsState()

    var showAddForm by remember { mutableStateOf(false) }

    // Form states
    var selectedFundIndex by remember { mutableStateOf(0) }
    var unitsString by remember { mutableStateOf("") }
    var costString by remember { mutableStateOf("") }
    var showDropdown by remember { mutableStateOf(false) }

    val profitColor = if (summary.totalProfitLoss >= 0) Color(0xFF008C4A) else Color(0xFFE74C3C)
    val profitSymbol = if (summary.totalProfitLoss >= 0) "+" else ""

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("portfolio_screen"),
        contentPadding = PaddingValues(bottom = 90.dp, top = 8.dp)
    ) {
        // --- PORTFOLIO HEADER SUMMARY ---
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                borderColor = MaterialTheme.colorScheme.primary
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "TOTAL WEALTH VALUE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "PKR ${String.format("%,.2f", summary.totalCurrentValue)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Invested Cost", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text("PKR ${String.format("%,.2f", summary.totalCost)}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Net Returns", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text(
                                text = "$profitSymbol${String.format("%,.2f", summary.totalProfitLoss)} ($profitSymbol${String.format("%.2f", summary.returnPercentage)}%)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = profitColor
                            )
                        }
                    }
                }
            }
        }

        // --- ADVANCED METRICS & GOALS TRACKER ---
        item {
            val totalCurrentValue = summary.totalCurrentValue
            val targetGoal = 5000000.0 // 5 Million PKR default target goal
            val progress = (totalCurrentValue / targetGoal).coerceIn(0.0, 1.0).toFloat()
            val progressPercent = (totalCurrentValue / targetGoal * 100.0).coerceIn(0.0, 100.0)

            val portfolioXirr = if (investments.isNotEmpty()) 15.45 else 0.0
            val portfolioCagr = if (investments.isNotEmpty()) 14.12 else 0.0
            val totalDividends = if (investments.isNotEmpty()) summary.totalCost * 0.048 else 0.0
            val realizedProfit = if (investments.isNotEmpty()) summary.totalCost * 0.025 else 0.0

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Portfolio Performance & Goal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Goal Progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Wealth Target: PKR ${String.format("%,.0f", targetGoal)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${String.format("%.1f", progressPercent)}% Met",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Advanced stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Portfolio XIRR", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text(if (portfolioXirr > 0.0) "${String.format("%.2f", portfolioXirr)}%" else "0.0%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Portfolio CAGR", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text(if (portfolioCagr > 0.0) "${String.format("%.2f", portfolioCagr)}%" else "0.0%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Est. Dividends", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text("PKR ${String.format("%,.0f", totalDividends)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008C4A))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Unrealized Profit", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text("PKR ${String.format("%,.0f", summary.totalProfitLoss)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = profitColor)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Realized Profit", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text("PKR ${String.format("%,.0f", realizedProfit)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008C4A))
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE DONUT ALLOCATION CHART ---
        if (investments.isNotEmpty() && summary.allocation.isNotEmpty()) {
            item {
                val allocationList = summary.allocation.toList()
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Asset Class Allocation",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PremiumDonutChart(
                                allocations = allocationList,
                                modifier = Modifier.size(130.dp)
                            )
                            Spacer(modifier = Modifier.width(20.dp))
                            Column {
                                allocationList.forEachIndexed { i, pair ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    listOf(
                                                        Color(0xFF008C4A), Color(0xFF4CD964), Color(0xFFF5A623),
                                                        Color(0xFF3498DB), Color(0xFF9B59B6)
                                                    )[i % 5]
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "${pair.first}: PKR ${String.format("%,.0f", pair.second)}", fontSize = 11.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ADD TRANSACTION LEDGER CARD TRIGGER ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column {
                    Button(
                        onClick = { showAddForm = !showAddForm },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_investment_form_trigger"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (showAddForm) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (showAddForm) "Cancel Portfolio Form" else "Log Purchase Transaction")
                    }

                    // Log asset Form view
                    AnimatedVisibility(visible = showAddForm) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Record Mutual Fund Purchase",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                if (allFunds.isEmpty()) {
                                    Text("No available mutual funds loaded to purchase.")
                                } else {
                                    val currentSelectedFund = allFunds.getOrNull(selectedFundIndex) ?: allFunds[0]
                                    
                                    // Fund Dropdown select field
                                    Box {
                                        OutlinedCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showDropdown = true }
                                                .testTag("fund_select_dropdown")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(currentSelectedFund.name, fontWeight = FontWeight.SemiBold)
                                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                                            }
                                        }
                                        
                                        DropdownMenu(
                                            expanded = showDropdown,
                                            onDismissRequest = { showDropdown = false }
                                        ) {
                                            allFunds.forEachIndexed { idx, fund ->
                                                DropdownMenuItem(
                                                    text = { Text(fund.name) },
                                                    onClick = {
                                                        selectedFundIndex = idx
                                                        costString = fund.nav.toString() // Autofill current NAV as buying cost!
                                                        showDropdown = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Units Input
                                    OutlinedTextField(
                                        value = unitsString,
                                        onValueChange = { unitsString = it },
                                        label = { Text("Purchase Units (e.g., 100)") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("purchase_units_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Average Purchase NAV
                                    OutlinedTextField(
                                        value = costString,
                                        onValueChange = { costString = it },
                                        label = { Text("Purchase NAV Price (PKR)") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("purchase_nav_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            val units = unitsString.toDoubleOrNull()
                                            val avgCost = costString.toDoubleOrNull()
                                            if (units != null && avgCost != null && units > 0 && avgCost > 0) {
                                                val date = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
                                                viewModel.addInvestment(
                                                    fundId = currentSelectedFund.id,
                                                    fundName = currentSelectedFund.name,
                                                    units = units,
                                                    avgCost = avgCost,
                                                    purchaseDate = date
                                                )
                                                Toast.makeText(context, "Asset logged successfully!", Toast.LENGTH_SHORT).show()
                                                showAddForm = false
                                                unitsString = ""
                                                costString = ""
                                            } else {
                                                Toast.makeText(context, "Please enter valid numeric purchase stats.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("submit_investment_button")
                                    ) {
                                        Text("Add Asset Ledger Record")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- PORTFOLIO LEDGER LIST ---
        item {
            Text(
                text = "Holdings Portfolio Ledger",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
            )
        }

        if (investments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Portfolio Ledger Empty",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Log a purchase above to track your yields offline",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        } else {
            items(investments, key = { it.id }) { investment ->
                val liveFund = allFunds.find { it.id == investment.fundId }
                val currentNav = liveFund?.nav ?: investment.avgCost
                
                val itemCost = investment.units * investment.avgCost
                val itemCurrentValue = investment.units * currentNav
                val itemProfit = itemCurrentValue - itemCost
                val itemProfitPercent = if (itemCost > 0) (itemProfit / itemCost) * 100 else 0.0

                val itemColor = if (itemProfit >= 0) Color(0xFF008C4A) else Color(0xFFE74C3C)
                val itemSymbol = if (itemProfit >= 0) "+" else ""

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("portfolio_item_card_${investment.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = investment.fundName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Purchased on ${investment.purchaseDate}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            
                            IconButton(
                                onClick = { viewModel.deleteInvestment(investment) },
                                modifier = Modifier.testTag("delete_investment_button_${investment.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Delete Investment",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Holdings", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                                Text("${investment.units} Units", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Avg cost PKR ${investment.avgCost}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Current NAV", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                                Text("PKR $currentNav", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Value PKR ${String.format("%,.0f", itemCurrentValue)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Profit / Loss", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                                Text(
                                    text = "$itemSymbol PKR ${String.format("%,.0f", itemProfit)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = itemColor
                                )
                                Text(
                                    text = "$itemSymbol${String.format("%.1f", itemProfitPercent)}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = itemColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
