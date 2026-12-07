package com.example.gameofbugs.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_activity",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "activityDate"], unique = true)]
)
data class DailyActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val activityId: Long = 0,
    val userId: Long,
    val activityDate: String,
    val streakDay: Int,
    val multiplierPercent: Int
)
