package com.example.data.repository

import com.example.data.db.FundDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FundRepository(private val fundDao: FundDao) : IMutualFundRepository {

    // --- MUTUAL FUNDS ---
    override val allFunds: Flow<List<MutualFund>> = fundDao.getAllFunds()

    override fun getFundsByCategory(category: String): Flow<List<MutualFund>> = fundDao.getFundsByCategory(category)

    override fun getFundsByAMC(amcId: String): Flow<List<MutualFund>> = fundDao.getFundsByAMC(amcId)

    override fun getFundByIdFlow(id: String): Flow<MutualFund?> = fundDao.getFundByIdFlow(id)

    override suspend fun getFundById(id: String): MutualFund? = fundDao.getFundById(id)

    override fun searchFunds(query: String): Flow<List<MutualFund>> = fundDao.searchFunds(query)

    override suspend fun updateFund(fund: MutualFund) = fundDao.updateFund(fund)

    // --- AMCS ---
    override val allAMCs: Flow<List<AMC>> = fundDao.getAllAMCs()

    override suspend fun getAMCById(id: String): AMC? = fundDao.getAMCById(id)

    // --- PORTFOLIO ---
    override val portfolioInvestments: Flow<List<UserInvestment>> = fundDao.getPortfolioInvestments()

    override suspend fun addInvestment(investment: UserInvestment) = fundDao.insertInvestment(investment)

    override suspend fun deleteInvestment(investment: UserInvestment) = fundDao.deleteInvestment(investment)

    override suspend fun deleteInvestmentById(id: Long) = fundDao.deleteInvestmentById(id)

    // --- WATCHLIST ---
    override val watchlistItems: Flow<List<WatchlistItem>> = fundDao.getWatchlistItems()
    
    override val watchlistFunds: Flow<List<MutualFund>> = fundDao.getWatchlistFunds()

    override fun isFavoriteFlow(fundId: String): Flow<Boolean> = fundDao.isFavoriteFlow(fundId)

    override suspend fun isFavorite(fundId: String): Boolean = fundDao.isFavorite(fundId)

    override suspend fun addToWatchlist(fundId: String, alertEnabled: Boolean, alertPrice: Double) {
        fundDao.insertWatchlistItem(WatchlistItem(fundId, alertEnabled, alertPrice))
    }

    override suspend fun removeFromWatchlist(fundId: String) {
        fundDao.removeFromWatchlist(fundId)
    }

    // --- NEWS ---
    override val allNews: Flow<List<NewsArticle>> = fundDao.getAllNews()

    override fun getNewsByCategory(category: String): Flow<List<NewsArticle>> = fundDao.getNewsByCategory(category)

    // --- ADMIN & AUDIT LOGS ---
    override val allAuditLogs: Flow<List<com.example.data.admin.AdminAuditLog>> = fundDao.getAllAuditLogs()

    override suspend fun addAuditLog(log: com.example.data.admin.AdminAuditLog) {
        fundDao.insertAuditLog(log)
    }

    // --- FUND HOLDINGS & LIVE TICKERS ---
    override fun getHoldingsByFund(fundId: String): Flow<List<FundHolding>> = fundDao.getHoldingsByFund(fundId)

    override suspend fun insertHoldings(holdings: List<FundHolding>) {
        fundDao.insertHoldings(holdings)
    }

    override suspend fun deleteHoldingsByFund(fundId: String) {
        fundDao.deleteHoldingsByFund(fundId)
    }

    override suspend fun updateHolding(holding: FundHolding) {
        fundDao.updateHolding(holding)
    }

    override fun getHistoryByFund(fundId: String): Flow<List<FundHoldingHistory>> = fundDao.getHistoryByFund(fundId)

    override suspend fun insertHoldingHistory(history: FundHoldingHistory) {
        fundDao.insertHoldingHistory(history)
    }

    // --- INITIAL SEEDING ---
    override suspend fun seedDatabaseIfEmpty() {
        // We'll check if the AMCs list is empty, and if so, insert all seed data
        val existingAMCs = fundDao.getAllAMCs().first()
        if (existingAMCs.isEmpty()) {
            fundDao.insertAMCs(SeedData.amcs)
            fundDao.insertFunds(SeedData.funds)
            fundDao.insertNews(SeedData.news)

            // Seed Fund Holdings and History for Equity, Index and Asset Allocation funds
            val seededFunds = SeedData.funds
            seededFunds.forEach { fund ->
                val categoryLower = fund.category.lowercase()
                if (categoryLower.contains("equity") || categoryLower.contains("allocation") || categoryLower.contains("index")) {
                    // Seed holding records from the holdingsString
                    val holdingsList = mutableListOf<FundHolding>()
                    val parsedHoldings = fund.getHoldings()
                    parsedHoldings.forEach { (name, weight) ->
                        val details = mapHoldingDetails(name)
                        holdingsList.add(
                            FundHolding(
                                fundId = fund.id,
                                symbol = details.first,
                                name = name,
                                weight = weight,
                                sector = details.second,
                                currentPrice = details.third,
                                previousClose = details.third
                            )
                        )
                    }
                    if (holdingsList.isNotEmpty()) {
                        fundDao.insertHoldings(holdingsList)
                    }

                    // Seed holding history
                    val historyEntries = when (fund.id) {
                        "meezan_islamic_fund" -> listOf(
                            FundHoldingHistory(
                                fundId = fund.id,
                                updateDate = "June 2026",
                                holdingsSummary = "MARI:11.8;SYS:9.0;MEBL:8.5;HUBC:8.0;ENGRO:7.0",
                                description = "Increased MARI exposure to leverage strong sector earnings reports. Cash balance preserved at 9%."
                            ),
                            FundHoldingHistory(
                                fundId = fund.id,
                                updateDate = "March 2026",
                                holdingsSummary = "MARI:10.5;SYS:9.5;MEBL:9.0;HUBC:7.5;ENGRO:6.8",
                                description = "Quarterly rebalancing. Traded part of MEBL gains into HUBC high-yielding power generation assets."
                            )
                        )
                        "hbl_equity_fund" -> listOf(
                            FundHoldingHistory(
                                fundId = fund.id,
                                updateDate = "June 2026",
                                holdingsSummary = "LUCK:10.8;SYS:10.0;OGDC:9.0;MCB:8.0;EFERT:7.2",
                                description = "Expanded tech weights to ride global software services uptick. Retained defensive position in commercial banking."
                            )
                        )
                        "lakson_tactical_asset_allocation" -> listOf(
                            FundHoldingHistory(
                                fundId = fund.id,
                                updateDate = "May 2026",
                                holdingsSummary = "MARI:7.5;SYS:6.0;T-BILL:45.0;CASH:15.0;SUKUK:26.5",
                                description = "Tactical shifting. Raised Government T-Bill exposure to 45% due to attractive risk-free yield margins."
                            )
                        )
                        else -> listOf(
                            FundHoldingHistory(
                                fundId = fund.id,
                                updateDate = "June 2026",
                                holdingsSummary = fund.holdingsString,
                                description = "Standard portfolio tracking update aligned with quarterly fund performance reporting."
                            )
                        )
                    }
                    historyEntries.forEach { entry ->
                        fundDao.insertHoldingHistory(entry)
                    }
                }
            }
        }
    }

    private fun mapHoldingDetails(name: String): Triple<String, String, Double> {
        val cleanName = name.trim().lowercase()
        return when {
            cleanName.contains("mari") -> Triple("MARI", "Oil & Gas Exploration", 2530.0)
            cleanName.contains("systems limited") || cleanName.contains("systems ltd") -> Triple("SYS", "Technology", 415.5)
            cleanName.contains("meezan") -> Triple("MEBL", "Commercial Banks", 182.0)
            cleanName.contains("hub") || cleanName.contains("hubco") -> Triple("HUBC", "Power Generation", 116.8)
            cleanName.contains("engro corp") || cleanName.contains("engro corporation") -> Triple("ENGRO", "Fertilizer & Conglomerates", 312.4)
            cleanName.contains("lucky") -> Triple("LUCK", "Cement", 678.5)
            cleanName.contains("oil & gas") || cleanName.contains("ogdc") -> Triple("OGDC", "Oil & Gas Exploration", 124.6)
            cleanName.contains("mcb") -> Triple("MCB", "Commercial Banks", 196.2)
            cleanName.contains("fertilizer") || cleanName.contains("efert") -> Triple("EFERT", "Fertilizer", 141.0)
            cleanName.contains("petroleum") || cleanName.contains("ppl") -> Triple("PPL", "Oil & Gas Exploration", 109.8)
            cleanName.contains("fauji") || cleanName.contains("ffc") -> Triple("FFC", "Fertilizer", 161.2)
            cleanName.contains("pso") || cleanName.contains("state oil") -> Triple("PSO", "Oil & Gas Marketing", 174.5)
            cleanName.contains("habib") || cleanName.contains("hbl") -> Triple("HBL", "Commercial Banks", 111.5)
            cleanName.contains("gold") -> Triple("GOLD", "Commodities", 2350.0)
            cleanName.contains("kse-100") || cleanName.contains("index") || cleanName.contains("basket") -> Triple("KSE100", "Index Tracking", 1000.0)
            cleanName.contains("sukuk") -> Triple("SUKUK", "Sovereign Debt", 100.0)
            cleanName.contains("treasury") || cleanName.contains("t-bill") -> Triple("T-BILL", "Government Securities", 100.0)
            cleanName.contains("cash") || cleanName.contains("deposit") -> Triple("CASH", "Liquid Cash & Banks", 1.0)
            else -> Triple(name.split(" ").firstOrNull()?.take(4)?.uppercase()?.replace(" ", "X") ?: "TEMP", "Diversified Holdings", 100.0)
        }
    }
}
