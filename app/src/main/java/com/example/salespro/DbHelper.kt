package com.example.salespro

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DbHelper(context: Context) :
    SQLiteOpenHelper(context, "salespro.db", null, 3) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(partyTable("customers"))
        db.execSQL(partyTable("suppliers"))
        db.execSQL(ITEMS)
        db.execSQL(DOCUMENTS)
        db.execSQL(LINES)
        db.execSQL(PAYMENTS)
        db.execSQL(JOBS)
        db.execSQL(SUPPLIER_PAYMENTS)
        db.execSQL(CATEGORIES)
        db.execSQL(OPTION_GROUPS)
        db.execSQL(OPTION_VALUES)
        db.execSQL(ITEM_OPTIONS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) db.execSQL(SUPPLIER_PAYMENTS)
        if (oldVersion < 3) {
            db.execSQL(CATEGORIES)
            db.execSQL(OPTION_GROUPS)
            db.execSQL(OPTION_VALUES)
            db.execSQL(ITEM_OPTIONS)
            db.execSQL(
                "ALTER TABLE items ADD COLUMN category_id " +
                    "INTEGER NOT NULL DEFAULT 0"
            )
            db.execSQL(
                "ALTER TABLE items ADD COLUMN default_supplier_id " +
                    "INTEGER NOT NULL DEFAULT 0"
            )
        }
    }

    private fun partyTable(name: String) = "CREATE TABLE $name (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
        "phone TEXT NOT NULL DEFAULT '', address TEXT NOT NULL DEFAULT '')"

    companion object {
        private const val ITEMS = "CREATE TABLE items (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
            "type TEXT NOT NULL, unit TEXT NOT NULL DEFAULT 'pcs', " +
            "stock REAL NOT NULL DEFAULT 0, sale_rate REAL NOT NULL DEFAULT 0, " +
            "purchase_rate REAL NOT NULL DEFAULT 0, " +
            "category_id INTEGER NOT NULL DEFAULT 0, " +
            "default_supplier_id INTEGER NOT NULL DEFAULT 0)"

        private const val DOCUMENTS = "CREATE TABLE documents (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, " +
            "number TEXT NOT NULL DEFAULT '', date INTEGER NOT NULL DEFAULT 0, " +
            "party_id INTEGER NOT NULL DEFAULT 0, party_name TEXT NOT NULL DEFAULT '', " +
            "subtotal REAL NOT NULL DEFAULT 0, discount REAL NOT NULL DEFAULT 0, " +
            "tax REAL NOT NULL DEFAULT 0, total REAL NOT NULL DEFAULT 0, " +
            "paid REAL NOT NULL DEFAULT 0, status TEXT NOT NULL DEFAULT '', " +
            "linked_doc_id INTEGER NOT NULL DEFAULT 0, " +
            "profit_status TEXT NOT NULL DEFAULT 'NONE', " +
            "valid_until INTEGER NOT NULL DEFAULT 0, " +
            "supplier_inv_no TEXT NOT NULL DEFAULT '', notes TEXT NOT NULL DEFAULT '')"

        private const val LINES = "CREATE TABLE document_lines (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, doc_id INTEGER NOT NULL, " +
            "item_id INTEGER NOT NULL DEFAULT 0, description TEXT NOT NULL, " +
            "qty REAL NOT NULL, rate REAL NOT NULL, " +
            "purchase_rate REAL NOT NULL DEFAULT 0)"

        private const val PAYMENTS = "CREATE TABLE payments (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER NOT NULL, " +
            "doc_id INTEGER NOT NULL DEFAULT 0, amount REAL NOT NULL, " +
            "date INTEGER NOT NULL DEFAULT 0, note TEXT NOT NULL DEFAULT '')"

        private const val JOBS = "CREATE TABLE service_jobs (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, customer_id INTEGER NOT NULL, " +
            "title TEXT NOT NULL, status TEXT NOT NULL, " +
            "date INTEGER NOT NULL DEFAULT 0, notes TEXT NOT NULL DEFAULT '')"

        private const val SUPPLIER_PAYMENTS = "CREATE TABLE supplier_payments (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, supplier_id INTEGER NOT NULL, " +
            "doc_id INTEGER NOT NULL DEFAULT 0, amount REAL NOT NULL, " +
            "date INTEGER NOT NULL DEFAULT 0, note TEXT NOT NULL DEFAULT '')"

        private const val CATEGORIES = "CREATE TABLE categories (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)"

        private const val OPTION_GROUPS = "CREATE TABLE option_groups (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "category_id INTEGER NOT NULL, name TEXT NOT NULL)"

        private const val OPTION_VALUES = "CREATE TABLE option_values (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "group_id INTEGER NOT NULL, value TEXT NOT NULL)"

        private const val ITEM_OPTIONS = "CREATE TABLE item_options (" +
            "item_id INTEGER NOT NULL, value_id INTEGER NOT NULL)"
    }
}