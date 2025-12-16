package com.example.doan

import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.doan.database.DatabaseHelper
import com.example.doan.model.Bill
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.*

class PaymentActivity : AppCompatActivity() {

    private lateinit var tvTotalPending: TextView
    private lateinit var tvTotalPaid: TextView
    private lateinit var tvTotalDebt: TextView
    private lateinit var rvPendingBills: RecyclerView
    private lateinit var btnQuickPay: MaterialButton
    private lateinit var btnPaymentHistory: MaterialButton
    private lateinit var dbHelper: DatabaseHelper
    private val pendingBills = mutableListOf<Bill>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)
        dbHelper = DatabaseHelper(this)
        setupViews()
        setupRecyclerView()
        setupEvents()
        loadPaymentData()
    }

    private fun setupViews() {
        tvTotalPending = findViewById(R.id.tvTotalPending)
        tvTotalPaid = findViewById(R.id.tvTotalPaid)
        tvTotalDebt = findViewById(R.id.tvTotalDebt)
        rvPendingBills = findViewById(R.id.rvPendingBills)
        btnQuickPay = findViewById(R.id.btnQuickPay)
        btnPaymentHistory = findViewById(R.id.btnPaymentHistory)
    }

    private fun setupRecyclerView() {
        val adapter = PendingBillAdapter(pendingBills) { bill ->
            showBillDetailDialog(bill)
        }
        rvPendingBills.layoutManager = LinearLayoutManager(this)
        rvPendingBills.adapter = adapter
    }

    private fun setupEvents() {
        btnQuickPay.setOnClickListener { showQuickPayDialog() }
        btnPaymentHistory.setOnClickListener {
            Toast.makeText(this, "Mở lịch sử thanh toán", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPaymentData() {
        val allBills = dbHelper.getAllBills()
        val paidBills = allBills.filter { it.isPaid }
        val unpaidBills = allBills.filter { !it.isPaid }
        pendingBills.clear()
        pendingBills.addAll(unpaidBills)
        val totalPaid = paidBills.sumOf { it.totalCost }
        val totalPending = unpaidBills.sumOf { it.totalCost }
        updatePaymentSummary(totalPending, totalPaid)
        rvPendingBills.adapter?.notifyDataSetChanged()
    }

    private fun updatePaymentSummary(pending: Double, paid: Double) {
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
        tvTotalPending.text = "${formatter.format(pending)} đ"
        tvTotalPaid.text = "${formatter.format(paid)} đ"
        tvTotalDebt.text = "${formatter.format(pending)} đ"
    }

    private fun showBillDetailDialog(bill: Bill) {
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
        AlertDialog.Builder(this)
            .setTitle("Chi tiết hóa đơn")
            .setMessage("Tháng: ${bill.month}/${bill.year}\n\n⚡ Điện: ${formatter.format(bill.electricityCost)} đ\n💧 Nước: ${formatter.format(bill.waterCost)} đ\n--------------------\n💰 Tổng: ${formatter.format(bill.totalCost)} đ\n\nTrạng thái: ${if (bill.isPaid) "✅ Đã thanh toán" else "⏳ Chưa thanh toán"}")
            .setPositiveButton("Thanh toán") { _, _ -> processPayment(bill) }
            .setNegativeButton("Đóng", null)
            .setNeutralButton("Hủy hóa đơn") { _, _ -> showCancelBillDialog(bill) }
            .show()
    }

    private fun showQuickPayDialog() {
        if (pendingBills.isEmpty()) {
            Toast.makeText(this, "Không có hóa đơn nào cần thanh toán", Toast.LENGTH_SHORT).show()
            return
        }
        val totalAmount = pendingBills.sumOf { it.totalCost }
        val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
        AlertDialog.Builder(this)
            .setTitle("Thanh toán nhanh")
            .setMessage("Bạn có ${pendingBills.size} hóa đơn chưa thanh toán\n\nTổng số tiền: ${formatter.format(totalAmount)} đ\n\nPhương thức thanh toán:\n1. Chuyển khoản ngân hàng\n2. Ví điện tử\n3. Tiền mặt")
            .setPositiveButton("Chuyển khoản") { _, _ -> processBulkPayment("bank") }
            .setNegativeButton("Ví điện tử") { _, _ -> processBulkPayment("ewallet") }
            .setNeutralButton("Tiền mặt") { _, _ -> processBulkPayment("cash") }
            .show()
    }

    private fun processPayment(bill: Bill) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận thanh toán")
            .setMessage("Xác nhận thanh toán hóa đơn tháng ${bill.month}?")
            .setPositiveButton("Thanh toán") { _, _ ->
                dbHelper.updatePaymentStatus(bill.id, true)
                loadPaymentData()
                Toast.makeText(this, "Đã thanh toán thành công!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // SỬA LỖI Ở ĐÂY - SỬ DỤNG CÁCH AN TOÀN NHẤT
    private fun processBulkPayment(method: String) {
        pendingBills.forEach { bill ->
            dbHelper.updatePaymentStatus(bill.id, true)
        }
        loadPaymentData()
        Toast.makeText(this, "Đã thanh toán tất cả hóa đơn!", Toast.LENGTH_LONG).show()
    }


    private fun showCancelBillDialog(bill: Bill) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận hủy")
            .setMessage("Bạn có chắc muốn hủy hóa đơn tháng ${bill.month}?")
            .setPositiveButton("Hủy hóa đơn") { _, _ ->
                dbHelper.deleteBill(bill.id)
                loadPaymentData()
                Toast.makeText(this, "Đã hủy hóa đơn", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Giữ lại", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadPaymentData()
    }

    class PendingBillAdapter(
        private val bills: List<Bill>,
        private val onItemClick: (Bill) -> Unit
    ) : RecyclerView.Adapter<PendingBillAdapter.ViewHolder>() {

        class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
            val tvMonth: TextView = view.findViewById(R.id.tvMonth)
            val tvAmount: TextView = view.findViewById(R.id.tvAmount)
            val tvDueDate: TextView = view.findViewById(R.id.tvDueDate)
            val btnPayNow: MaterialButton = view.findViewById(R.id.btnPayNow)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_pending_bill, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val bill = bills[position]
            val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
            holder.tvMonth.text = "Tháng ${bill.month}/${bill.year}"
            holder.tvAmount.text = "${formatter.format(bill.totalCost)} đ"
            holder.tvDueDate.text = "Hạn: 10/${bill.month}"
            holder.btnPayNow.setOnClickListener { onItemClick(bill) }
            holder.itemView.setOnClickListener { onItemClick(bill) }
        }

        override fun getItemCount(): Int = bills.size
    }
}