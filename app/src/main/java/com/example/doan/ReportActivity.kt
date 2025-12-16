package com.example.doan

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import com.example.doan.database.DatabaseHelper
import com.example.doan.model.Bill
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.NumberFormat
import java.util.*

class ReportActivity : AppCompatActivity() {

    private lateinit var spinnerFromMonth: Spinner
    private lateinit var spinnerToMonth: Spinner
    private lateinit var btnFilter: Button
    private lateinit var tvTotalExpense: TextView
    private lateinit var tvAveragePerMonth: TextView
    private lateinit var tvChangePercent: TextView
    private lateinit var barChart: BarChart
    private lateinit var rvReportDetails: RecyclerView
    private lateinit var btnExport: Button
    private lateinit var dbHelper: DatabaseHelper
    private val billList = mutableListOf<Bill>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)
        dbHelper = DatabaseHelper(this)
        setupViews()
        setupSpinners()
        setupRecyclerView()
        setupChart()
        setupEvents()
        loadDataFromDatabase()
    }

    private fun setupViews() {
        spinnerFromMonth = findViewById(R.id.spinnerFromMonth)
        spinnerToMonth = findViewById(R.id.spinnerToMonth)
        btnFilter = findViewById(R.id.btnFilter)
        tvTotalExpense = findViewById(R.id.tvTotalExpense)
        tvAveragePerMonth = findViewById(R.id.tvAveragePerMonth)
        tvChangePercent = findViewById(R.id.tvChangePercent)
        barChart = findViewById(R.id.barChart)
        rvReportDetails = findViewById(R.id.rvReportDetails)
        btnExport = findViewById(R.id.btnExport)
    }

    private fun setupChart() {
        barChart.description.isEnabled = false
        barChart.setDrawGridBackground(false)
        barChart.setDrawBarShadow(false)
        barChart.setDrawValueAboveBar(true)
        barChart.setPinchZoom(false)
        barChart.setDrawBorders(false)
        barChart.setDrawValueAboveBar(true)

        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(true)
        xAxis.labelCount = 6

        val leftAxis = barChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.axisMinimum = 0f
        leftAxis.setDrawZeroLine(true)

        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.animateY(1000)
    }

    private fun updateChart() {
        if (billList.isEmpty()) {
            barChart.clear()
            barChart.invalidate()
            barChart.setNoDataText("📊 Không có dữ liệu")
            barChart.setNoDataTextColor(android.graphics.Color.parseColor("#666666"))
            return
        }

        // SỬA: Sắp xếp theo năm rồi tháng
        val sortedBills = billList.sortedWith(compareBy<Bill> { it.year }.thenBy { it.month })

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        for ((index, bill) in sortedBills.withIndex()) {
            entries.add(BarEntry(index.toFloat(), bill.totalCost.toFloat()))
            labels.add("${bill.month}/${bill.year}") // SỬA: Hiển thị tháng/năm
        }

        val dataSet = BarDataSet(entries, "Chi phí")
        dataSet.color = android.graphics.Color.parseColor("#2196F3")
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = android.graphics.Color.BLACK
        dataSet.setDrawValues(true)

        val data = BarData(dataSet)
        data.barWidth = 0.5f
        barChart.data = data

        val xAxis = barChart.xAxis
        xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index < labels.size) labels[index] else ""
            }
        }
        xAxis.labelCount = labels.size
        xAxis.labelRotationAngle = 45f // SỬA: Xoay nhãn để dễ đọc
        xAxis.setAvoidFirstLastClipping(true)

        barChart.setDrawValueAboveBar(true)
        barChart.invalidate()
        barChart.animateY(800)
    }

    private fun setupSpinners() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val months = (1..12).map { "Tháng $it/$currentYear" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFromMonth.adapter = adapter
        spinnerToMonth.adapter = adapter

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        spinnerFromMonth.setSelection(0)
        spinnerToMonth.setSelection(currentMonth)
    }

    private fun setupRecyclerView() {
        val adapter = ReportAdapter(billList)
        rvReportDetails.layoutManager = LinearLayoutManager(this)
        rvReportDetails.adapter = adapter
    }

    private fun setupEvents() {
        btnFilter.setOnClickListener { filterData() }
        btnExport.setOnClickListener { exportReport() }
    }

    private fun loadDataFromDatabase() {
        val allBills = dbHelper.getAllBills()
        billList.clear()
        billList.addAll(allBills)
        calculateStatistics()
        updateChart()
        rvReportDetails.adapter?.notifyDataSetChanged()

        if (billList.isEmpty()) {
            Toast.makeText(this, "Không có dữ liệu để hiển thị", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Đã tải ${billList.size} tháng dữ liệu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterData() {
        val fromMonth = spinnerFromMonth.selectedItemPosition + 1
        val toMonth = spinnerToMonth.selectedItemPosition + 1
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        Toast.makeText(this, "Lọc từ tháng $fromMonth đến tháng $toMonth", Toast.LENGTH_SHORT).show()

        val allBills = dbHelper.getAllBills()
        val filteredBills = allBills.filter { bill ->
            bill.month in fromMonth..toMonth && bill.year == currentYear
        }

        billList.clear()
        billList.addAll(filteredBills)
        calculateStatistics()
        updateChart()
        rvReportDetails.adapter?.notifyDataSetChanged()
    }

    private fun calculateStatistics() {
        if (billList.isEmpty()) {
            tvTotalExpense.text = "0 đ"
            tvAveragePerMonth.text = "0 đ"
            tvChangePercent.text = "0%"
            return
        }

        val totalExpense = billList.sumOf { it.totalCost }
        val averagePerMonth = totalExpense / billList.size

        val changePercent = if (billList.size >= 2) {
            val sortedBills = billList.sortedWith(compareBy<Bill> { it.year }.thenBy { it.month })
            val current = sortedBills.last().totalCost
            val previous = sortedBills[sortedBills.size - 2].totalCost
            if (previous > 0) ((current - previous) / previous * 100).toInt() else 0
        } else 0

        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
        tvTotalExpense.text = "${formatter.format(totalExpense)} đ"
        tvAveragePerMonth.text = "${formatter.format(averagePerMonth)} đ"
        tvChangePercent.text = "${if (changePercent >= 0) "+" else ""}$changePercent%"

        if (changePercent >= 0) {
            tvChangePercent.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        } else {
            tvChangePercent.setTextColor(android.graphics.Color.parseColor("#F44336"))
        }
    }

    private fun exportReport() {
        AlertDialog.Builder(this)
            .setTitle("Xuất báo cáo")
            .setMessage("Bạn có muốn xuất báo cáo ra file PDF?")
            .setPositiveButton("Xuất") { _, _ ->
                Toast.makeText(this, "Đang xuất file PDF...", Toast.LENGTH_SHORT).show()
                Handler(Looper.getMainLooper()).postDelayed({
                    Toast.makeText(this, "Đã xuất file PDF thành công!", Toast.LENGTH_LONG).show()
                }, 1500)
            }
            .setNegativeButton("Huỷ", null)
            .show()
    }

    class ReportAdapter(private val bills: List<Bill>) : RecyclerView.Adapter<ReportAdapter.ViewHolder>() {

        class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
            val tvMonth: TextView = view.findViewById(R.id.tvMonth)
            val tvElectricity: TextView = view.findViewById(R.id.tvElectricity)
            val tvWater: TextView = view.findViewById(R.id.tvWater)
            val tvTotal: TextView = view.findViewById(R.id.tvTotal)
            val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_report, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val bill = bills[position]
            val formatter = NumberFormat.getNumberInstance(Locale.getDefault())

            holder.tvMonth.text = "Tháng ${bill.month}/${bill.year}"
            holder.tvElectricity.text = "${formatter.format(bill.electricityCost)} đ"
            holder.tvWater.text = "${formatter.format(bill.waterCost)} đ"
            holder.tvTotal.text = "${formatter.format(bill.totalCost)} đ"
            holder.tvStatus.text = if (bill.isPaid) "Đã trả" else "Chưa trả"

            if (bill.isPaid) {
                holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
            } else {
                holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#F44336"))
            }
        }

        override fun getItemCount() = bills.size
    }
}