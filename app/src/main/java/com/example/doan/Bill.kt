package com.example.doan.model

import java.io.Serializable

// Tạo file mới: Bill.kt trong package model
data class Bill(
    var id: Int = 0,
    var month: Int = 1,
    var year: Int = 2024,
    var electricityIndex: Double = 0.0,
    var waterIndex: Double = 0.0,
    var electricityCost: Double = 0.0,
    var waterCost: Double = 0.0,
    var totalCost: Double = 0.0,
    var isPaid: Boolean = false,
    var createdAt: String = ""
) : Serializable {

    fun getMonthYear(): String {
        return "Tháng $month/$year"
    }
}