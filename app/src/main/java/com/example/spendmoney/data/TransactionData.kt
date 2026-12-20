package com.example.spendmoney.data

import com.example.spendmoney.model.Transaction

object TransactionData {
    val categories: List<String> = listOf(
        "Makanan & Minuman",
        "Tagihan",
        "Hiburan",
        "Transportasi",
        "Belanja",
        "Lainnya",
    )

    val initialTransactions: List<Transaction> = listOf(
        Transaction(
            id = "1",
            title = "Kopi Kenangan",
            category = "Makanan & Minuman",
            amount = 28000.0,
            date = "24 Okt 2023",
            notes = "Kopi kenangan mantan regular",
        ),
        Transaction(
            id = "2",
            title = "Tagihan Listrik",
            category = "Tagihan",
            amount = 350000.0,
            date = "20 Okt 2023",
            notes = "Token PLN rumah bulanan",
        ),
        Transaction(
            id = "3",
            title = "Langganan Spotify",
            category = "Hiburan",
            amount = 54990.0,
            date = "15 Okt 2023",
            notes = "Paket premium individual",
        ),
        Transaction(
            id = "4",
            title = "Bensin Pertamax",
            category = "Transportasi",
            amount = 100000.0,
            date = "12 Okt 2023",
            notes = "Pengisian bensin motor",
        ),
        Transaction(
            id = "5",
            title = "Belanja Supermarket",
            category = "Belanja",
            amount = 425000.0,
            date = "08 Okt 2023",
            notes = "Kebutuhan pokok mingguan",
        ),
    )
}
