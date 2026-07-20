package com.example.data.repository

import com.example.data.model.*
import com.example.data.admin.AdminAuditLog
import kotlinx.coroutines.flow.Flow

interface IMutualFundRepository {
    // --- MUTUAL FUNDS ---
    val allFunds: Flow<List<MutualFund>>
    fun getFundsByCategory(category: String): Flow<List<MutualFund>>
    fun getFundsByAMC(amcId: String): Flow<List<MutualFund>>
    fun getFundByIdFlow(id: String): Flow<MutualFund?>
    suspend fun getFundById(id: String): MutualFund?
    fun searchFunds(query: String): Flow<List<MutualFund>>
    suspend fun updateFund(fund: MutualFund)

    // --- AMCS ---
    val allAMCs: Flow<List<AMC>>
    suspend fun getAMCById(id: String): AMC?

    // --- PORTFOLIO ---
    val portfolioInvestments: Flow<List<UserInvestment>>
    suspend fun addInvestment(investment: UserInvestment)
    suspend fun deleteInvestment(investment: UserInvestment)
    suspend fun deleteInvestmentById(id: Long)

    // --- WATCHLIST ---
    val watchlistItems: Flow<List<WatchlistItem>>
    val watchlistFunds: Flow<List<MutualFund>>
    fun isFavoriteFlow(fundId: String): Flow<Boolean>
    suspend fun isFavorite(fundId: String): Boolean
    suspend fun addToWatchlist(fundId: String, alertEnabled: Boolean = false, alertPrice: Double = 0.0)
    suspend fun removeFromWatchlist(fundId: String)

    // --- NEWS ---
    val allNews: Flow<List<NewsArticle>>
    fun getNewsByCategory(category: String): Flow<List<NewsArticle>>

    // --- ADMIN & AUDIT LOGS ---
    val allAuditLogs: Flow<List<AdminAuditLog>>
    suspend fun addAuditLog(log: AdminAuditLog)

    // --- FUND HOLDINGS & LIVE TICKERS ---
    fun getHoldingsByFund(fundId: String): Flow<List<FundHolding>>
    suspend fun insertHoldings(holdings: List<FundHolding>)
    suspend fun deleteHoldingsByFund(fundId: String)
    suspend fun updateHolding(holding: FundHolding)
    fun getHistoryByFund(fundId: String): Flow<List<FundHoldingHistory>>
    suspend fun insertHoldingHistory(history: FundHoldingHistory)

    // --- INITIAL SEEDING ---
    suspend fun seedDatabaseIfEmpty()
}
