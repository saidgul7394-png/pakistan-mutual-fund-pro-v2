package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.viewmodel.FundViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    viewModel: FundViewModel
) {
    var selectedCategoryTab by remember { mutableStateOf(0) }
    val categoryTabs = listOf("Investment", "Tax & Zakat", "Goal Planners")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tools_screen")
    ) {
        // --- SEC COMPONENT NAVIGATION ---
        TabRow(
            selectedTabIndex = selectedCategoryTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            categoryTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedCategoryTab == index,
                    onClick = { selectedCategoryTab = index },
                    text = { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedCategoryTab) {
                0 -> { // --- INVESTMENT TAB: SIP & LUMP SUM ---
                    item {
                        SIPCalculatorSection(viewModel)
                    }
                    item {
                        LumpSumCalculatorSection(viewModel)
                    }
                }
                1 -> { // --- TAX & ZAKAT TAX CREDIT REBATES TAB ---
                    item {
                        ZakatCalculatorSection(viewModel)
                    }
                    item {
                        TaxCreditCalculatorSection(viewModel)
                    }
                }
                2 -> { // --- RETIREMENT, INFLATION, GOAL PLANNERS ---
                    item {
                        InflationCalculatorSection(viewModel)
                    }
                    item {
                        RetirementPlannerSection(viewModel)
                    }
                }
            }
        }
    }
}

// --- SUB-CALCULATOR VIEWS ---

@Composable
fun SIPCalculatorSection(viewModel: FundViewModel) {
    var monthlyInput by remember { mutableStateOf("5000") }
    var rateInput by remember { mutableStateOf("15") }
    var yearsInput by remember { mutableStateOf("10") }

    val monthly = monthlyInput.toDoubleOrNull() ?: 0.0
    val rate = rateInput.toDoubleOrNull() ?: 0.0
    val years = yearsInput.toDoubleOrNull() ?: 0.0

    val result = viewModel.calculateSIP(monthly, rate, years)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Systematic Investment Plan (SIP) Calculator",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(14.dp))

            CalculatorInputField(value = monthlyInput, onValueChange = { monthlyInput = it }, label = "Monthly Savings (PKR)")
            CalculatorInputField(value = rateInput, onValueChange = { rateInput = it }, label = "Expected Annual Return (%)")
            CalculatorInputField(value = yearsInput, onValueChange = { yearsInput = it }, label = "Duration (Years)")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            CalculatorResultRow(label = "Total Invested Principal", value = "PKR ${String.format("%,.0f", result.totalInvested)}")
            CalculatorResultRow(label = "Estimated Compound Gain", value = "PKR ${String.format("%,.0f", result.wealthGain)}", valueColor = Color(0xFF008C4A))
            CalculatorResultRow(label = "Total Future Maturity Value", value = "PKR ${String.format("%,.0f", result.futureValue)}", isTotal = true)
        }
    }
}

@Composable
fun LumpSumCalculatorSection(viewModel: FundViewModel) {
    var principalInput by remember { mutableStateOf("50000") }
    var rateInput by remember { mutableStateOf("16") }
    var yearsInput by remember { mutableStateOf("5") }

    val principal = principalInput.toDoubleOrNull() ?: 0.0
    val rate = rateInput.toDoubleOrNull() ?: 0.0
    val years = yearsInput.toDoubleOrNull() ?: 0.0

    val result = viewModel.calculateLumpSum(principal, rate, years)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Lump Sum Return Calculator",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(14.dp))

            CalculatorInputField(value = principalInput, onValueChange = { principalInput = it }, label = "One-Time Investment (PKR)")
            CalculatorInputField(value = rateInput, onValueChange = { rateInput = it }, label = "Expected Annual Return (%)")
            CalculatorInputField(value = yearsInput, onValueChange = { yearsInput = it }, label = "Duration (Years)")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            CalculatorResultRow(label = "Initial Invested Principal", value = "PKR ${String.format("%,.0f", result.totalInvested)}")
            CalculatorResultRow(label = "Estimated Growth Gain", value = "PKR ${String.format("%,.0f", result.wealthGain)}", valueColor = Color(0xFF008C4A))
            CalculatorResultRow(label = "Total Maturity Value", value = "PKR ${String.format("%,.0f", result.futureValue)}", isTotal = true)
        }
    }
}

@Composable
fun ZakatCalculatorSection(viewModel: FundViewModel) {
    var cashInput by remember { mutableStateOf("50000") }
    var goldInput by remember { mutableStateOf("100000") }
    var fundsInput by remember { mutableStateOf("150000") }

    val cash = cashInput.toDoubleOrNull() ?: 0.0
    val gold = goldInput.toDoubleOrNull() ?: 0.0
    val funds = fundsInput.toDoubleOrNull() ?: 0.0

    val zakatResult = viewModel.calculateZakat(cash, gold, 0.0, funds)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Shariah Zakat Calculator",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Zakat is obligatory on assets exceeding Nisab threshold (approx PKR 1.0M) over 1 lunar year.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(14.dp))

            CalculatorInputField(value = cashInput, onValueChange = { cashInput = it }, label = "Cash on Hand & Bank Savings (PKR)")
            CalculatorInputField(value = goldInput, onValueChange = { goldInput = it }, label = "Value of Gold & Silver Owned (PKR)")
            CalculatorInputField(value = fundsInput, onValueChange = { fundsInput = it }, label = "Value of Shares & Mutual Funds (PKR)")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            val totalLiable = cash + gold + funds
            CalculatorResultRow(label = "Total Zakat Liable Assets", value = "PKR ${String.format("%,.0f", totalLiable)}")
            CalculatorResultRow(
                label = "Annual Zakat Payable (2.5%)", 
                value = if (zakatResult > 0) "PKR ${String.format("%,.2f", zakatResult)}" else "Below Nisab Threshold (Rs. 0)", 
                isTotal = true,
                valueColor = if (zakatResult > 0) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun TaxCreditCalculatorSection(viewModel: FundViewModel) {
    var salaryInput by remember { mutableStateOf("2400000") }
    var investedInput by remember { mutableStateOf("150000") }

    val salary = salaryInput.toDoubleOrNull() ?: 0.0
    val invested = investedInput.toDoubleOrNull() ?: 0.0

    val rebateResult = viewModel.calculateTaxRebate(salary, invested)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Pakistan Section 62 Mutual Fund Tax Credit",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Saves up to 20% tax on salaried income under SECP Section 62 regulations.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(14.dp))

            CalculatorInputField(value = salaryInput, onValueChange = { salaryInput = it }, label = "Annual Salaried Income (PKR)")
            CalculatorInputField(value = investedInput, onValueChange = { investedInput = it }, label = "Annual Mutual Fund Investment (PKR)")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            CalculatorResultRow(label = "Estimated Bracket Average Tax Rate", value = "${String.format("%.1f", rebateResult.averageTaxRate)}%")
            CalculatorResultRow(label = "Maximum Eligible Claim Amount (20%)", value = "PKR ${String.format("%,.0f", rebateResult.maxEligibleAmount)}")
            CalculatorResultRow(label = "Annual Tax Credit Rebate Cash Back", value = "PKR ${String.format("%,.0f", rebateResult.estimatedRebate)}", isTotal = true, valueColor = Color(0xFF008C4A))
        }
    }
}

@Composable
fun InflationCalculatorSection(viewModel: FundViewModel) {
    var wealthInput by remember { mutableStateOf("1000000") }
    var rateInput by remember { mutableStateOf("9") }
    var yearsInput by remember { mutableStateOf("10") }

    val wealth = wealthInput.toDoubleOrNull() ?: 0.0
    val rate = rateInput.toDoubleOrNull() ?: 0.0
    val years = yearsInput.toDoubleOrNull() ?: 0.0

    val futureValue = viewModel.calculateInflation(wealth, rate, years)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Inflation Impact Calculator",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(14.dp))

            CalculatorInputField(value = wealthInput, onValueChange = { wealthInput = it }, label = "Current Wealth Value (PKR)")
            CalculatorInputField(value = rateInput, onValueChange = { rateInput = it }, label = "Expected Annual Inflation Rate (%)")
            CalculatorInputField(value = yearsInput, onValueChange = { yearsInput = it }, label = "Duration (Years)")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            val loss = wealth - futureValue
            CalculatorResultRow(label = "Wealth Value After inflation", value = "PKR ${String.format("%,.0f", futureValue)}")
            CalculatorResultRow(label = "Estimated Purchasing Power Loss", value = "PKR ${String.format("%,.0f", loss)}", isTotal = true, valueColor = Color(0xFFC62828))
        }
    }
}

@Composable
fun RetirementPlannerSection(viewModel: FundViewModel) {
    var monthlyInput by remember { mutableStateOf("10000") }
    var yearsInput by remember { mutableStateOf("25") }

    val monthly = monthlyInput.toDoubleOrNull() ?: 0.0
    val years = yearsInput.toDoubleOrNull() ?: 0.0

    // Average return of pension funds: 15%
    val result = viewModel.calculateSIP(monthly, 15.0, years)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Retirement Savings Planner",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(14.dp))

            CalculatorInputField(value = monthlyInput, onValueChange = { monthlyInput = it }, label = "Monthly Retirement Savings (PKR)")
            CalculatorInputField(value = yearsInput, onValueChange = { yearsInput = it }, label = "Years to Retirement")

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            CalculatorResultRow(label = "Total Cash Saved Principal", value = "PKR ${String.format("%,.0f", result.totalInvested)}")
            CalculatorResultRow(label = "Compound Growth Interest (15% CAGR)", value = "PKR ${String.format("%,.0f", result.wealthGain)}", valueColor = Color(0xFF008C4A))
            CalculatorResultRow(label = "Maturity Retirement Corpus Value", value = "PKR ${String.format("%,.0f", result.futureValue)}", isTotal = true)
        }
    }
}

// --- SHARED CALC COMPONENTS ---

@Composable
fun CalculatorInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

@Composable
fun CalculatorResultRow(
    label: String,
    value: String,
    isTotal: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isTotal) 14.sp else 12.sp,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Medium,
            color = if (isTotal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = if (isTotal) 16.sp else 13.sp,
            fontWeight = if (isTotal) FontWeight.Black else FontWeight.Bold,
            color = if (isTotal) MaterialTheme.colorScheme.primary else valueColor
        )
    }
}
