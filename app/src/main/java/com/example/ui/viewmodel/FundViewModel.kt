package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.FundApplication
import com.example.BuildConfig
import com.example.data.api.GeminiAnalyzer
import com.example.data.model.*
import com.example.data.admin.*
import com.example.data.repository.IMutualFundRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.pow

class FundViewModel(
    application: Application,
    private val repository: IMutualFundRepository
) : AndroidViewModel(application) {

    // --- SEARCH & FILTER STATES ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _selectedShariah = MutableStateFlow<Int>(0) // 0 for Shariah-Compliant, 1 for Conventional
    val selectedShariah = _selectedShariah.asStateFlow()

    // --- CORE FLOWS ---
    val amcs: StateFlow<List<AMC>> = repository.allAMCs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val news: StateFlow<List<NewsArticle>> = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- ADMIN & AUDIT LOG STATE ---
    private val _activeAdminRole = MutableStateFlow(AdminRole.SUPER_ADMIN)
    val activeAdminRole = _activeAdminRole.asStateFlow()

    val auditLogs: StateFlow<List<AdminAuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateActiveAdminRole(role: AdminRole) {
        _activeAdminRole.value = role
    }

    // --- LIVE EXPOSURE ENGINE ---
    private val _isLiveMarketActive = MutableStateFlow(true)
    val isLiveMarketActive = _isLiveMarketActive.asStateFlow()

    private val _selectedLiveFundId = MutableStateFlow<String?>(null)
    val selectedLiveFundId = _selectedLiveFundId.asStateFlow()

    private val _aiLiveCommentary = MutableStateFlow<Map<String, String>>(emptyMap())
    val aiLiveCommentary = _aiLiveCommentary.asStateFlow()

    private val _aiLiveCommentaryLoading = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val aiLiveCommentaryLoading = _aiLiveCommentaryLoading.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(4000)
                if (_isLiveMarketActive.value) {
                    fluctuateHoldingPrices()
                }
            }
        }
    }

    fun selectLiveFund(fundId: String?) {
        _selectedLiveFundId.value = fundId
    }

    fun toggleLiveMarket(active: Boolean) {
        _isLiveMarketActive.value = active
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeLiveHoldings: StateFlow<List<FundHolding>> = _selectedLiveFundId
        .flatMapLatest { fundId ->
            if (fundId != null) repository.getHoldingsByFund(fundId) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeLiveHistory: StateFlow<List<FundHoldingHistory>> = _selectedLiveFundId
        .flatMapLatest { fundId ->
            if (fundId != null) repository.getHistoryByFund(fundId) else flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private suspend fun fluctuateHoldingPrices() {
        val fundId = _selectedLiveFundId.value ?: return
        val currentHoldings = activeLiveHoldings.value
        if (currentHoldings.isEmpty()) return

        currentHoldings.forEach { holding ->
            // Randomly fluctuate price between -1.5% and +1.8%
            val percentChange = (java.util.Random().nextDouble() * 3.3) - 1.5
            val oldPrice = holding.currentPrice
            val newPrice = (oldPrice * (1.0 + percentChange / 100.0)).coerceAtLeast(1.0)
            val updatedHolding = holding.copy(currentPrice = newPrice)
            repository.updateHolding(updatedHolding)
        }
    }

    fun updateFundHoldings(fundId: String, holdings: List<FundHolding>) {
        viewModelScope.launch {
            repository.deleteHoldingsByFund(fundId)
            repository.insertHoldings(holdings)
            
            // Add custom history entry automatically to track change over time
            val summary = holdings.joinToString(";") { "${it.symbol}:${it.weight}" }
            val history = FundHoldingHistory(
                fundId = fundId,
                updateDate = "July 2026",
                holdingsSummary = summary,
                description = "Portfolio structure updated from Administrative Console."
            )
            repository.insertHoldingHistory(history)
            
            // Add audit log
            val currentRole = _activeAdminRole.value
            val auditLog = AdminAuditLog(
                adminId = "admin_user_${currentRole.name.lowercase()}",
                adminUsername = "Admin_Console_${currentRole.name}",
                adminRole = currentRole.name,
                actionType = "REBALANCE",
                targetEntity = "PORTFOLIO_HOLDINGS",
                targetEntityId = fundId,
                beforeState = "Previous structure rebalanced.",
                afterState = "New holdings: $summary"
            )
            repository.addAuditLog(auditLog)
        }
    }

    fun generateAILiveCommentary(fundId: String, currentReturn: Double, stockDetails: String) {
        viewModelScope.launch {
            _aiLiveCommentaryLoading.update { it + (fundId to true) }
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                // Intelligent simulated fallback commentary based on real-time returns
                kotlinx.coroutines.delay(1200)
                val commentary = getSimulatedCommentary(fundId, currentReturn, stockDetails)
                _aiLiveCommentary.update { it + (fundId to commentary) }
                _aiLiveCommentaryLoading.update { it + (fundId to false) }
                return@launch
            }

            val prompt = """
                You are an elite live PSX market analyst and Shariah fund advisor.
                Analyze the following live intraday mutual fund performance and explain why the estimated fund value is moving.
                
                Fund: $fundId
                Estimated Intraday Return: ${String.format("%.2f", currentReturn)}%
                Movers & Contributions:
                $stockDetails
                
                Write an analytical, highly engaging 3-sentence commentary explaining what is driving this estimated intraday change.
                Ensure you reference the key positive or negative stock contributors, discuss any macro or sector trends, and mention Shariah compliance factors if relevant.
                Do not use any markdown formatting or bullet points. Just return the pure plain text.
            """.trimIndent()

            val request = com.example.data.api.GeminiRequest(
                contents = listOf(com.example.data.api.Content(parts = listOf(com.example.data.api.Part(text = prompt))))
            )

            try {
                val response = com.example.data.api.GeminiRetrofitClient.apiService.analyzeFund(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!responseText.isNullOrEmpty()) {
                    _aiLiveCommentary.update { it + (fundId to responseText.trim()) }
                } else {
                    _aiLiveCommentary.update { it + (fundId to getSimulatedCommentary(fundId, currentReturn, stockDetails)) }
                }
            } catch (e: Exception) {
                _aiLiveCommentary.update { it + (fundId to getSimulatedCommentary(fundId, currentReturn, stockDetails)) }
            } finally {
                _aiLiveCommentaryLoading.update { it + (fundId to false) }
            }
        }
    }

    private fun getSimulatedCommentary(fundId: String, currentReturn: Double, stockDetails: String): String {
        val direction = if (currentReturn >= 0) "bullish upswing" else "downward consolidation"
        val shariahCompliance = if (fundId.contains("islamic", ignoreCase = true) || fundId.contains("hamra", ignoreCase = true)) {
            "Shariah-compliant energy and technology sectors"
        } else {
            "broad-market commercial banking and commodity weights"
        }
        val leadMover = if (currentReturn >= 0) "robust gains in high-weight components" else "pressure in key exploration or technology holdings"
        return "The fund is experiencing a $direction of ${String.format("%.2f", currentReturn)}% today, heavily influenced by $shariahCompliance. This intraday performance is driven by $leadMover. Advisors recommend holding to ride out the short-term PSX fluctuations as long-term fundamentals remain sound."
    }

    // Filtered & Searched Funds
    val funds: StateFlow<List<MutualFund>> = combine(
        repository.allFunds,
        _searchQuery,
        _selectedCategory,
        _selectedShariah
    ) { allFunds, query, category, shariahIndex ->
        var filtered = allFunds
        
        // Filter by Shariah compliance
        val targetShariah = shariahIndex == 0
        filtered = filtered.filter { it.isShariahCompliant == targetShariah }
        
        if (category != "All") {
            filtered = filtered.filter { it.category.equals(category, ignoreCase = true) }
        }
        
        if (query.isNotEmpty()) {
            filtered = filtered.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.amcName.contains(query, ignoreCase = true) ||
                it.fundManager.contains(query, ignoreCase = true)
            }
        }
        
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- WATCHLIST & ALERTS ---
    val watchlistFunds: StateFlow<List<MutualFund>> = repository.watchlistFunds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchlistItems: StateFlow<List<WatchlistItem>> = repository.watchlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleWatchlist(fundId: String) {
        viewModelScope.launch {
            val isFav = repository.isFavorite(fundId)
            if (isFav) {
                repository.removeFromWatchlist(fundId)
            } else {
                repository.addToWatchlist(fundId)
            }
        }
    }

    fun setAlert(fundId: String, alertEnabled: Boolean, alertPrice: Double) {
        viewModelScope.launch {
            repository.addToWatchlist(fundId, alertEnabled, alertPrice)
        }
    }

    fun isFavorite(fundId: String): Flow<Boolean> = repository.isFavoriteFlow(fundId)

    // --- COMPARE FUNDS STATE ---
    private val _comparedFundIds = MutableStateFlow<Set<String>>(emptySet())
    val comparedFundIds = _comparedFundIds.asStateFlow()

    val comparedFunds: StateFlow<List<MutualFund>> = combine(
        repository.allFunds,
        _comparedFundIds
    ) { allFunds, comparedIds ->
        allFunds.filter { it.id in comparedIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleCompare(fundId: String) {
        _comparedFundIds.update { current ->
            if (current.contains(fundId)) {
                current - fundId
            } else {
                if (current.size < 3) { // Limit comparison to 3 funds max
                    current + fundId
                } else {
                    current
                }
            }
        }
    }

    fun clearCompare() {
        _comparedFundIds.value = emptySet()
    }

    // --- PORTFOLIO SYSTEM ---
    val portfolioInvestments: StateFlow<List<UserInvestment>> = repository.portfolioInvestments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Complex reactive combining of investments and live NAVs
    val portfolioSummary: StateFlow<PortfolioSummary> = combine(
        portfolioInvestments,
        repository.allFunds
    ) { investments, allFunds ->
        if (investments.isEmpty()) {
            return@combine PortfolioSummary()
        }

        var totalCost = 0.0
        var totalCurrentValue = 0.0
        val fundAllocation = mutableMapOf<String, Double>()

        investments.forEach { investment ->
            val liveFund = allFunds.find { it.id == investment.fundId }
            val currentNav = liveFund?.nav ?: investment.avgCost
            val investmentCost = investment.units * investment.avgCost
            val investmentCurrentValue = investment.units * currentNav

            totalCost += investmentCost
            totalCurrentValue += investmentCurrentValue
            
            val category = liveFund?.category ?: "Other"
            fundAllocation[category] = (fundAllocation[category] ?: 0.0) + investmentCurrentValue
        }

        val totalProfitLoss = totalCurrentValue - totalCost
        val returnPercentage = if (totalCost > 0) (totalProfitLoss / totalCost) * 100 else 0.0

        PortfolioSummary(
            totalCost = totalCost,
            totalCurrentValue = totalCurrentValue,
            totalProfitLoss = totalProfitLoss,
            returnPercentage = returnPercentage,
            allocation = fundAllocation
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PortfolioSummary())

    fun addInvestment(fundId: String, fundName: String, units: Double, avgCost: Double, purchaseDate: String) {
        viewModelScope.launch {
            repository.addInvestment(
                UserInvestment(
                    fundId = fundId,
                    fundName = fundName,
                    units = units,
                    avgCost = avgCost,
                    purchaseDate = purchaseDate
                )
            )
        }
    }

    fun deleteInvestment(investment: UserInvestment) {
        viewModelScope.launch {
            repository.deleteInvestment(investment)
        }
    }

    // --- GEMINI REALTIME AI ANALYSIS ---
    private val _aiLoadingState = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val aiLoadingState = _aiLoadingState.asStateFlow()

    fun runGeminiAnalysis(fundId: String) {
        viewModelScope.launch {
            _aiLoadingState.update { it + (fundId to true) }
            val fund = repository.getFundById(fundId)
            if (fund != null) {
                val analysisResult = GeminiAnalyzer.analyzeFund(fund)
                if (analysisResult != null) {
                    val updatedFund = fund.copy(
                        aiRecommendation = analysisResult.recommendation,
                        aiRiskScore = analysisResult.riskScore,
                        aiReturnScore = analysisResult.returnScore,
                        aiLongTermRating = analysisResult.longTermRating,
                        aiShortTermRating = analysisResult.shortTermRating,
                        aiSummary = analysisResult.summary,
                        aiAdvantages = analysisResult.advantages.joinToString(";"),
                        aiDisadvantages = analysisResult.disadvantages.joinToString(";"),
                        aiSuitableInvestor = analysisResult.suitableInvestor
                    )
                    repository.updateFund(updatedFund)
                }
            }
            _aiLoadingState.update { it + (fundId to false) }
        }
    }

    fun appendHistoricalData(
        fundId: String,
        year: String,
        performance: Double?,
        pnl: Double?,
        dividend: Double?
    ) {
        viewModelScope.launch {
            val fund = repository.getFundById(fundId)
            if (fund != null) {
                var updatedPerf = fund.performanceHistoryString
                if (performance != null) {
                    updatedPerf = if (updatedPerf.isEmpty()) "$year:$performance" else "$updatedPerf;$year:$performance"
                }
                
                var updatedPnl = fund.pnlHistoryString
                if (pnl != null) {
                    updatedPnl = if (updatedPnl.isEmpty()) "$year:$pnl" else "$updatedPnl;$year:$pnl"
                }
                
                var updatedDiv = fund.dividendsString
                if (dividend != null) {
                    updatedDiv = if (updatedDiv.isEmpty()) "$year:Rs $dividend" else "$updatedDiv;$year:Rs $dividend"
                }
                
                val updatedFund = fund.copy(
                    performanceHistoryString = updatedPerf,
                    pnlHistoryString = updatedPnl,
                    dividendsString = updatedDiv
                )
                repository.updateFund(updatedFund)

                // Log the action to the secure audit logger based on the current active role
                val currentRole = _activeAdminRole.value
                val auditLog = AdminAuditLog(
                    adminId = "admin_user_${currentRole.name.lowercase()}",
                    adminUsername = "Admin_Console_${currentRole.name}",
                    adminRole = currentRole.name,
                    actionType = "AUTHORIZE",
                    targetEntity = "MUTUAL_FUNDS",
                    targetEntityId = fundId,
                    beforeState = "Yield: ${fund.performanceHistoryString}; Pnl: ${fund.pnlHistoryString}; Div: ${fund.dividendsString}",
                    afterState = "Yield: $updatedPerf; Pnl: $updatedPnl; Div: $updatedDiv"
                )
                repository.addAuditLog(auditLog)
            }
        }
    }

    fun addAuditLog(log: AdminAuditLog) {
        viewModelScope.launch {
            repository.addAuditLog(log)
        }
    }

    // --- GLOBAL ACTIONS ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateShariahFilter(index: Int) {
        _selectedShariah.value = index
        // When switching main categories, reset subcategory fundType to "All" to avoid dead states
        _selectedCategory.value = "All"
    }

    // --- STATISTICAL CALCULATORS ---
    fun calculateSIP(monthly: Double, rate: Double, years: Double): SIPResult {
        val n = 12
        val i = (rate / 100) / n
        val t = years * n
        val totalInvested = monthly * t
        
        // Future Value formula for SIP: FV = P * [((1 + i)^t - 1) / i] * (1 + i)
        val futureValue = if (i > 0) {
            monthly * (((1 + i).pow(t) - 1) / i) * (1 + i)
        } else {
            totalInvested
        }
        
        val wealthGain = futureValue - totalInvested
        return SIPResult(totalInvested, futureValue, wealthGain)
    }

    fun calculateLumpSum(principal: Double, rate: Double, years: Double): LumpSumResult {
        val totalInvested = principal
        val futureValue = principal * (1 + (rate / 100)).pow(years)
        val wealthGain = futureValue - totalInvested
        return LumpSumResult(totalInvested, futureValue, wealthGain)
    }

    fun calculateInflation(amount: Double, rate: Double, years: Double): Double {
        // PV = FV / (1 + r)^n
        return amount / (1 + (rate / 100)).pow(years)
    }

    fun calculateZakat(cash: Double, goldVal: Double, silverVal: Double, fundsVal: Double): Double {
        val nisabGoldLimitPKR = 1000000.0 // Approximate gold Nisab threshold in PKR (7.5 Tolas)
        val totalAssets = cash + goldVal + silverVal + fundsVal
        
        return if (totalAssets >= nisabGoldLimitPKR) {
            totalAssets * 0.025 // 2.5% Zakat
        } else {
            0.0
        }
    }

    fun calculateTaxRebate(annualSalary: Double, investedAmount: Double): TaxRebateResult {
        // Pakistan Section 62 allows tax credit on mutual funds up to 20% of taxable salary or actual investment, whichever is lower.
        // Simplified tax brackets for Pakistan (FY 2025/2026):
        // Up to 600,000 -> 0%
        // 600,000 to 1,200,000 -> 5%
        // 1,200,000 to 2,200,000 -> 15%
        // 2,200,000 to 3,200,000 -> 25%
        // Above 3,200,000 -> 35%
        
        val averageTaxRate = when {
            annualSalary <= 600000 -> 0.0
            annualSalary <= 1200000 -> 0.05
            annualSalary <= 2200000 -> 0.12
            annualSalary <= 3200000 -> 0.22
            else -> 0.30
        }
        
        val maxEligibleAmount = annualSalary * 0.20
        val actualEligible = minOf(investedAmount, maxEligibleAmount)
        val estimatedRebate = actualEligible * averageTaxRate
        
        return TaxRebateResult(
            averageTaxRate = averageTaxRate * 100,
            maxEligibleAmount = maxEligibleAmount,
            estimatedRebate = estimatedRebate
        )
    }

    // --- SETTINGS PREFERENCES (Simulated Local/Session cache) ---
    private val _isDarkMode = MutableStateFlow(true) // Premium dark by default
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _language = MutableStateFlow("English") // English / Urdu
    val language = _language.asStateFlow()

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setLanguage(lang: String) {
        _language.value = lang
    }
}

// --- DATA STRUCTS FOR STATE TRANSFERS ---

data class PortfolioSummary(
    val totalCost: Double = 0.0,
    val totalCurrentValue: Double = 0.0,
    val totalProfitLoss: Double = 0.0,
    val returnPercentage: Double = 0.0,
    val allocation: Map<String, Double> = emptyMap()
)

data class SIPResult(
    val totalInvested: Double,
    val futureValue: Double,
    val wealthGain: Double
)

data class LumpSumResult(
    val totalInvested: Double,
    val futureValue: Double,
    val wealthGain: Double
)

data class TaxRebateResult(
    val averageTaxRate: Double,
    val maxEligibleAmount: Double,
    val estimatedRebate: Double
)

// Factory boilerplate
class FundViewModelFactory(
    private val application: Application,
    private val repository: IMutualFundRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FundViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FundViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
