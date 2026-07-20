package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import com.example.data.admin.AdminAuditLog
import kotlinx.coroutines.flow.Flow

@Dao
interface FundDao {

    // --- MUTUAL FUNDS ---
    @Query("SELECT * FROM mutual_funds ORDER BY name ASC")
    fun getAllFunds(): Flow<List<MutualFund>>

    @Query("SELECT * FROM mutual_funds WHERE category = :category ORDER BY name ASC")
    fun getFundsByCategory(category: String): Flow<List<MutualFund>>

    @Query("SELECT * FROM mutual_funds WHERE amcId = :amcId ORDER BY name ASC")
    fun getFundsByAMC(amcId: String): Flow<List<MutualFund>>

    @Query("SELECT * FROM mutual_funds WHERE id = :id LIMIT 1")
    suspend fun getFundById(id: String): MutualFund?

    @Query("SELECT * FROM mutual_funds WHERE id = :id")
    fun getFundByIdFlow(id: String): Flow<MutualFund?>

    @Query("SELECT * FROM mutual_funds WHERE name LIKE '%' || :query || '%' OR fundManager LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchFunds(query: String): Flow<List<MutualFund>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFunds(funds: List<MutualFund>)

    @Update
    suspend fun updateFund(fund: MutualFund)

    // --- AMCS ---
    @Query("SELECT * FROM amcs ORDER BY name ASC")
    fun getAllAMCs(): Flow<List<AMC>>

    @Query("SELECT * FROM amcs WHERE id = :id LIMIT 1")
    suspend fun getAMCById(id: String): AMC?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAMCs(amcs: List<AMC>)

    // --- PORTFOLIO ---
    @Query("SELECT * FROM portfolio ORDER BY id DESC")
    fun getPortfolioInvestments(): Flow<List<UserInvestment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestment(investment: UserInvestment)

    @Delete
    suspend fun deleteInvestment(investment: UserInvestment)

    @Query("DELETE FROM portfolio WHERE id = :id")
    suspend fun deleteInvestmentById(id: Long)

    // --- WATCHLIST ---
    @Query("SELECT * FROM watchlist")
    fun getWatchlistItems(): Flow<List<WatchlistItem>>

    @Query("SELECT * FROM mutual_funds WHERE id IN (SELECT fundId FROM watchlist)")
    fun getWatchlistFunds(): Flow<List<MutualFund>>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE fundId = :fundId)")
    fun isFavoriteFlow(fundId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE fundId = :fundId)")
    suspend fun isFavorite(fundId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlistItem(item: WatchlistItem)

    @Delete
    suspend fun deleteWatchlistItem(item: WatchlistItem)

    @Query("DELETE FROM watchlist WHERE fundId = :fundId")
    suspend fun removeFromWatchlist(fundId: String)

    // --- NEWS ---
    @Query("SELECT * FROM news ORDER BY timestamp DESC")
    fun getAllNews(): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news WHERE category = :category ORDER BY timestamp DESC")
    fun getNewsByCategory(category: String): Flow<List<NewsArticle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: List<NewsArticle>)

    // --- ADMIN OPERATIONS & AUDIT LOGS ---
    @Query("SELECT * FROM admin_audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AdminAuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AdminAuditLog)

    // --- FUND HOLDINGS & LIVE TICKERS ---
    @Query("SELECT * FROM fund_holdings WHERE fundId = :fundId ORDER BY weight DESC")
    fun getHoldingsByFund(fundId: String): Flow<List<FundHolding>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHoldings(holdings: List<FundHolding>)

    @Query("DELETE FROM fund_holdings WHERE fundId = :fundId")
    suspend fun deleteHoldingsByFund(fundId: String)

    @Update
    suspend fun updateHolding(holding: FundHolding)

    @Query("SELECT * FROM fund_holdings_history WHERE fundId = :fundId ORDER BY id DESC")
    fun getHistoryByFund(fundId: String): Flow<List<FundHoldingHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHoldingHistory(history: FundHoldingHistory)
}
