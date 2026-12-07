package com.example.gameofbugs.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DailyActivityDao {
    @Query("SELECT * FROM daily_activity WHERE userId = :userId AND activityDate = :date LIMIT 1")
    suspend fun getByDate(userId: Long, date: String): DailyActivityEntity?

    @Query("SELECT * FROM daily_activity WHERE userId = :userId ORDER BY activityDate DESC LIMIT 1")
    suspend fun getLatest(userId: Long): DailyActivityEntity?

    @Query("SELECT MIN(activityDate) FROM daily_activity WHERE userId = :userId")
    suspend fun getFirstDate(userId: Long): String?

    @Query("SELECT * FROM daily_activity WHERE userId = :userId AND activityDate BETWEEN :fromDate AND :toDate ORDER BY activityDate")
    suspend fun getForPeriod(userId: Long, fromDate: String, toDate: String): List<DailyActivityEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(activity: DailyActivityEntity): Long
}
