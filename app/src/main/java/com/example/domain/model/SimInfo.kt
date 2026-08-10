package com.example.domain.model

data class SimInfo(
    val carrierName: String = "SIM 1",
    val state: String = "READY",
    val phoneNumber: String? = null,
    val simCount: Int = 1,
    val isAvailable: Boolean = true
)
