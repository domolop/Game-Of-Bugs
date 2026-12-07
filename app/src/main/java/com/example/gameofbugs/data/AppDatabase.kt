package com.example.gameofbugs.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UserEntity::class, GameRecordEntity::class, DailyActivityEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun gameRecordDao(): GameRecordDao
    abstract fun dailyActivityDao(): DailyActivityDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE game_records ADD COLUMN multiplierPercent INTEGER NOT NULL DEFAULT 0"
                )
                database.execSQL(
                    """CREATE TABLE IF NOT EXISTS daily_activity (
                        activityId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        activityDate TEXT NOT NULL,
                        streakDay INTEGER NOT NULL,
                        multiplierPercent INTEGER NOT NULL,
                        FOREIGN KEY(userId) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_daily_activity_userId_activityDate ON daily_activity (userId, activityDate)"
                )
            }
        }
    }
}
