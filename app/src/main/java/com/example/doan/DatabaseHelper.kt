package com.example.doan.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.doan.model.Bill
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "BillManager.db"
        private const val DATABASE_VERSION = 1

        // Bảng bills
        const val TABLE_BILLS = "bills"
        const val COLUMN_ID = "id"
        const val COLUMN_MONTH = "month"
        const val COLUMN_YEAR = "year"
        const val COLUMN_ELECTRICITY_INDEX = "electricity_index"
        const val COLUMN_WATER_INDEX = "water_index"
        const val COLUMN_ELECTRICITY_COST = "electricity_cost"
        const val COLUMN_WATER_COST = "water_cost"
        const val COLUMN_TOTAL_COST = "total_cost"
        const val COLUMN_IS_PAID = "is_paid"
        const val COLUMN_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_BILLS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MONTH INTEGER NOT NULL,
                $COLUMN_YEAR INTEGER NOT NULL,
                $COLUMN_ELECTRICITY_INDEX REAL NOT NULL,
                $COLUMN_WATER_INDEX REAL NOT NULL,
                $COLUMN_ELECTRICITY_COST REAL NOT NULL,
                $COLUMN_WATER_COST REAL NOT NULL,
                $COLUMN_TOTAL_COST REAL NOT NULL,
                $COLUMN_IS_PAID INTEGER NOT NULL DEFAULT 0,
                $COLUMN_CREATED_AT TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)

        // Thêm dữ liệu mẫu
        insertSampleData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BILLS")
        onCreate(db)
    }

    private fun insertSampleData(db: SQLiteDatabase) {
        val sampleData = listOf(

            arrayOf(1, 2025, 50.0, 8.0, 90300.0, 120000.0, 210300.0, 1),
            arrayOf(2, 2025, 75.0, 9.0, 136800.0, 135000.0, 271800.0, 1),
            arrayOf(3, 2025, 120.0, 10.0, 243540.0, 150000.0, 393540.0, 0),
            arrayOf(4, 2025, 90.0, 8.5, 173160.0, 127500.0, 300660.0, 1),
            arrayOf(5, 2025, 110.0, 9.5, 225000.0, 142500.0, 367500.0, 0) // Thêm tháng 5
        )

        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        for (data in sampleData) {
            val values = ContentValues().apply {
                put(COLUMN_MONTH, data[0] as Int)
                put(COLUMN_YEAR, data[1] as Int)
                put(COLUMN_ELECTRICITY_INDEX, data[2] as Double)
                put(COLUMN_WATER_INDEX, data[3] as Double)
                put(COLUMN_ELECTRICITY_COST, data[4] as Double)
                put(COLUMN_WATER_COST, data[5] as Double)
                put(COLUMN_TOTAL_COST, data[6] as Double)
                put(COLUMN_IS_PAID, data[7] as Int)
                put(COLUMN_CREATED_AT, dateFormat.format(Date()))
            }
            db.insert(TABLE_BILLS, null, values)
        }
    }

    // ========== CRUD OPERATIONS ==========

    // Thêm hoá đơn mới
    fun addBill(bill: Bill): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MONTH, bill.month)
            put(COLUMN_YEAR, bill.year)
            put(COLUMN_ELECTRICITY_INDEX, bill.electricityIndex)
            put(COLUMN_WATER_INDEX, bill.waterIndex)
            put(COLUMN_ELECTRICITY_COST, bill.electricityCost)
            put(COLUMN_WATER_COST, bill.waterCost)
            put(COLUMN_TOTAL_COST, bill.totalCost)
            put(COLUMN_IS_PAID, if (bill.isPaid) 1 else 0)
            put(COLUMN_CREATED_AT, SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()))
        }
        val id = db.insert(TABLE_BILLS, null, values)
        db.close()
        return id
    }

    // Lấy tất cả hoá đơn
    fun getAllBills(): List<Bill> {
        val billList = mutableListOf<Bill>()
        val selectQuery = "SELECT * FROM $TABLE_BILLS ORDER BY $COLUMN_YEAR DESC, $COLUMN_MONTH DESC"

        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val bill = Bill(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    month = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MONTH)),
                    year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)),
                    electricityIndex = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ELECTRICITY_INDEX)),
                    waterIndex = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WATER_INDEX)),
                    electricityCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ELECTRICITY_COST)),
                    waterCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WATER_COST)),
                    totalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_COST)),
                    isPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_PAID)) == 1
                )
                billList.add(bill)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return billList
    }

    // Lấy hoá đơn theo tháng
    fun getBillsByMonth(month: Int, year: Int): List<Bill> {
        val billList = mutableListOf<Bill>()
        val selectQuery = "SELECT * FROM $TABLE_BILLS WHERE $COLUMN_MONTH = ? AND $COLUMN_YEAR = ?"

        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, arrayOf(month.toString(), year.toString()))

        if (cursor.moveToFirst()) {
            do {
                val bill = Bill(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    month = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MONTH)),
                    year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)),
                    electricityIndex = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ELECTRICITY_INDEX)),
                    waterIndex = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WATER_INDEX)),
                    electricityCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ELECTRICITY_COST)),
                    waterCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WATER_COST)),
                    totalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_COST)),
                    isPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_PAID)) == 1
                )
                billList.add(bill)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return billList
    }

    // Cập nhật trạng thái thanh toán
    fun updatePaymentStatus(billId: Int, isPaid: Boolean): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_IS_PAID, if (isPaid) 1 else 0)
        }
        val result = db.update(TABLE_BILLS, values, "$COLUMN_ID = ?", arrayOf(billId.toString()))
        db.close()
        return result
    }

    // Xoá hoá đơn
    fun deleteBill(billId: Int): Int {
        val db = this.writableDatabase
        val result = db.delete(TABLE_BILLS, "$COLUMN_ID = ?", arrayOf(billId.toString()))
        db.close()
        return result
    }

    // Lấy tổng số tiền chưa thanh toán
    fun getTotalUnpaidAmount(): Double {
        val query = "SELECT SUM($COLUMN_TOTAL_COST) FROM $TABLE_BILLS WHERE $COLUMN_IS_PAID = 0"
        val db = this.readableDatabase
        val cursor = db.rawQuery(query, null)

        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        db.close()
        return total
    }

    fun getBillById(id: Int): Bill? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_BILLS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        return if (cursor.moveToFirst()) {
            val bill = Bill(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                month = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MONTH)),
                year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR)),
                electricityCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ELECTRICITY_COST)),
                waterCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WATER_COST)),
                totalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_COST)),
                isPaid = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_PAID)) == 1
            )
            cursor.close()
            bill
        } else {
            cursor.close()
            null
        }
    }
}