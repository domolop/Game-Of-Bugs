package com.example.gameofbugs.data

data class RecordItem(
    val userId: Long,
    val displayName: String,
    val bestScore: Int,
    val misses: Int,
    val difficulty: Int,
    val course: String,
    val gameSpeed: Int,
    val maxBugs: Int,
    val roundDurationSeconds: Int,
    val multiplierPercent: Int,
    val finishedAt: Long
)
