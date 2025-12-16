package com.example.doan

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    // Khai báo các view
    private lateinit var tvCurrentMonth: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var tvPaymentStatus: TextView
    private lateinit var rvBills: RecyclerView
    private lateinit var btnAddNew: Button
    private lateinit var btnViewReport: Button
    private lateinit var btnManagePayment: Button

    // THÊM: Toolbar
    private lateinit var toolbar: Toolbar
    private lateinit var tvToolbarTitle: TextView
    private lateinit var ivNotification: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nhap_chi_so_thai_phat)

        // 0. THÊM: Setup Toolbar
        setupToolbar()

        // 1. Ánh xạ view
        setupViews()

        // 2. Cài đặt sự kiện cho nút
        setupButtons()

        // 3. Hiển thị thông tin tháng hiện tại
        displayCurrentMonth()

        // 4. Cài đặt RecyclerView (tạm để trống)
        setupRecyclerView()
    }

    // THÊM: Hàm setup Toolbar
    private fun setupToolbar() {
        toolbar = findViewById(R.id.toolbar)
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle)
        ivNotification = findViewById(R.id.ivNotification)

        // Set toolbar làm action bar
        setSupportActionBar(toolbar)

        // Ẩn title mặc định
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // Set title
        tvToolbarTitle.text = "QUẢN LÝ HÓA ĐƠN"

        // Sự kiện notification icon
        ivNotification.setOnClickListener {
            Toast.makeText(this, "Thông báo", Toast.LENGTH_SHORT).show()
            // TODO: Mở activity thông báo
        }
    }

    private fun setupViews() {
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        tvPaymentStatus = findViewById(R.id.tvPaymentStatus)
        rvBills = findViewById(R.id.rvBills)
        btnAddNew = findViewById(R.id.btnAddNew)
        btnViewReport = findViewById(R.id.btnViewReport)
        btnManagePayment = findViewById(R.id.btnManagePayment)
    }

    private fun setupButtons() {
        // Nút thêm mới
        btnAddNew.setOnClickListener {
            val intent = Intent(this, InputActivity::class.java)
            startActivity(intent)
        }

        // Nút xem báo cáo
        btnViewReport.setOnClickListener {
            val intent = Intent(this, ReportActivity::class.java)
            startActivity(intent)
        }

        // Nút quản lý thanh toán
        btnManagePayment.setOnClickListener {
            val intent = Intent(this, PaymentActivity::class.java)
            startActivity(intent)
        }
    }

    private fun displayCurrentMonth() {
        val calendar = java.util.Calendar.getInstance()
        val month = calendar.get(java.util.Calendar.MONTH) + 1
        val year = calendar.get(java.util.Calendar.YEAR)

        tvCurrentMonth.text = "Tháng $month/$year"
        tvTotalAmount.text = "Tổng tiền: Chưa có dữ liệu"
        tvPaymentStatus.text = "Trạng thái: ---"
    }

    private fun setupRecyclerView() {
        rvBills.layoutManager = LinearLayoutManager(this)
        // Tạm thời để adapter rỗng
    }

    override fun onResume() {
        super.onResume()
        displayCurrentMonth()
        Toast.makeText(this, "Đã làm mới dữ liệu", Toast.LENGTH_SHORT).show()
    }

    // THÊM: Tạo menu (nếu muốn)
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // menuInflater.inflate(R.menu.main_menu, menu) // Nếu có file menu
        return true
    }

    // THÊM: Xử lý menu item
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}