package com.manekelsa.app.data

data class Worker(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val skill: String = "",
    val photoUrl: String = "",
    val dailyRate: Int = 0,
    val area: String = "",
    val isAvailableToday: Boolean = false,
    val thumbsUpCount: Int = 0,
    val updatedAt: Long = 0L
)
