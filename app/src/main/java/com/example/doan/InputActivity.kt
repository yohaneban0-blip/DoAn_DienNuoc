package com.example.doan
import com.github.mikephil.charting.charts.BarChart
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.doan.database.DatabaseHelper
import com.example.doan.model.Bill
import java.text.NumberFormat
import java.util.*

class InputActivity : AppCompatActivity() {

    // Khai báo các view
    private lateinit var spinnerMonth: Spinner
    private lateinit var etElectricity: EditText
    private lateinit var etWater: EditText
    private lateinit var rgPaymentStatus: RadioGroup
    private lateinit var tvElectricityCost: TextView
    private lateinit var tvWaterCost: TextView
    private lateinit var tvTotalCost: TextView
    private lateinit var btnCalculate: Button
    private lateinit var btnSave: Button

    // Database helper
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.man_hinh_nhap_lieu)

        // Khởi tạo database helper
        dbHelper = DatabaseHelper(this)

        // Ánh xạ view
        setupViews()

        // Cài đặt Spinner tháng
        setupSpinner()

        // Cài đặt sự kiện
        setupEvents()
    }

    private fun setupViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth)
        etElectricity = findViewById(R.id.etElectricity)
        etWater = findViewById(R.id.etWater)
        rgPaymentStatus = findViewById(R.id.rgPaymentStatus)
        tvElectricityCost = findViewById(R.id.tvElectricityCost)
        tvWaterCost = findViewById(R.id.tvWaterCost)
        tvTotalCost = findViewById(R.id.tvTotalCost)
        btnCalculate = findViewById(R.id.btnCalculate)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun setupSpinner() {
        // Tạo danh sách tháng 1-12
        val months = (1..12).map { "Tháng $it" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerMonth.adapter = adapter

        // Chọn tháng hiện tại
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH) // 0-11
        spinnerMonth.setSelection(currentMonth)
    }

    private fun setupEvents() {
        // Nút tính toán
        btnCalculate.setOnClickListener {
            calculateBill()
        }

        // Nút lưu
        btnSave.setOnClickListener {
            saveBill()
        }

        // Tự động tính khi nhập xong
        etElectricity.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) calculateBill()
        }
        etWater.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) calculateBill()
        }
    }

    private fun calculateBill() {
        try {
            // Lấy dữ liệu từ EditText
            val electricityStr = etElectricity.text.toString()
            val waterStr = etWater.text.toString()

            if (electricityStr.isEmpty() || waterStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ chỉ số", Toast.LENGTH_SHORT).show()
                return
            }

            val electricity = electricityStr.toDouble()
            val water = waterStr.toDouble()

            // Tính toán
            val electricityCost = calculateElectricityCost(electricity)
            val waterCost = calculateWaterCost(water)
            val totalCost = electricityCost + waterCost

            // Định dạng tiền VND
            val formatter = NumberFormat.getNumberInstance(Locale.getDefault())

            // Hiển thị kết quả
            tvElectricityCost.text = "Tiền điện: ${formatter.format(electricityCost)} đ"
            tvWaterCost.text = "Tiền nước: ${formatter.format(waterCost)} đ"
            tvTotalCost.text = "Tổng cộng: ${formatter.format(totalCost)} đ"

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Số liệu không hợp lệ", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateElectricityCost(kwh: Double): Double {
        // Công thức tính điện 6 bậc
        return when {
            kwh <= 50 -> kwh * 1806
            kwh <= 100 -> 50 * 1806 + (kwh - 50) * 1866
            kwh <= 200 -> 50 * 1806 + 50 * 1866 + (kwh - 100) * 2167
            kwh <= 300 -> 50 * 1806 + 50 * 1866 + 100 * 2167 + (kwh - 200) * 2729
            kwh <= 400 -> 50 * 1806 + 50 * 1866 + 100 * 2167 + 100 * 2729 + (kwh - 300) * 3050
            else -> 50 * 1806 + 50 * 1866 + 100 * 2167 + 100 * 2729 + 100 * 3050 + (kwh - 400) * 3151
        }
    }

    private fun calculateWaterCost(m3: Double): Double {
        // Giá nước: 15,000 đ/m³
        return m3 * 15000
    }

    private fun saveBill() {
        try {
            // Kiểm tra dữ liệu
            val electricityStr = etElectricity.text.toString()
            val waterStr = etWater.text.toString()

            if (electricityStr.isEmpty() || waterStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return
            }

            // Lấy dữ liệu
            val month = spinnerMonth.selectedItemPosition + 1
            val electricity = electricityStr.toDouble()
            val water = waterStr.toDouble()
            val isPaid = findViewById<RadioButton>(R.id.rbPaid).isChecked

            // Tính toán
            val electricityCost = calculateElectricityCost(electricity)
            val waterCost = calculateWaterCost(water)
            val totalCost = electricityCost + waterCost

            // Tạo đối tượng Bill - SỬA NĂM THÀNH 2025
            val bill = Bill(
                month = month,
                year = 2025, // ĐỔI THÀNH 2025
                electricityIndex = electricity,
                waterIndex = water,
                electricityCost = electricityCost,
                waterCost = waterCost,
                totalCost = totalCost,
                isPaid = isPaid
            )

            // Lưu vào database
            val id = dbHelper.addBill(bill)

            if (id != -1L) {
                Toast.makeText(this, "✅ Đã lưu hoá đơn tháng $month", Toast.LENGTH_SHORT).show()
                finish() // Quay về màn hình chính
            } else {
                Toast.makeText(this, "❌ Lỗi khi lưu dữ liệu", Toast.LENGTH_SHORT).show()
            }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Số liệu không hợp lệ", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}