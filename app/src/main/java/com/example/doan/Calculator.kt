package com.example.doan.utils

import java.text.NumberFormat
import java.util.Locale

object Calculator {

    // Tính tiền điện theo 6 bậc (VN)
    fun calculateElectricityCost(kwh: Double): Double {
        return when {
            kwh <= 50 -> kwh * 1806
            kwh <= 100 -> 50 * 1806 + (kwh - 50) * 1866
            kwh <= 200 -> 50 * 1806 + 50 * 1866 + (kwh - 100) * 2167
            kwh <= 300 -> 50 * 1806 + 50 * 1866 + 100 * 2167 + (kwh - 200) * 2729
            kwh <= 400 -> 50 * 1806 + 50 * 1866 + 100 * 2167 + 100 * 2729 + (kwh - 300) * 3050
            else -> 50 * 1806 + 50 * 1866 + 100 * 2167 + 100 * 2729 + 100 * 3050 + (kwh - 400) * 3151
        }
    }

    // Tính tiền nước
    fun calculateWaterCost(m3: Double): Double {
        return m3 * 15000.0 // 15,000 VND/m³
    }

    // Format tiền VND
    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
        return "${formatter.format(amount)} đ"
    }

    // Tính % thay đổi
    fun calculateChangePercent(current: Double, previous: Double): Double {
        return if (previous > 0) ((current - previous) / previous * 100) else 0.0
    }
}