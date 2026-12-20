package com.example.spendmoney.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.spendmoney.data.TransactionData
import com.example.spendmoney.model.Transaction
import com.example.spendmoney.ui.components.SummaryCard
import com.example.spendmoney.ui.components.TransactionCard
import com.example.spendmoney.ui.theme.SpendMoneyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    windowSizeClass: WindowSizeClass,
    transactions: List<Transaction>,
    onAddClick: () -> Unit,
    onTransactionClick: (String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    modifier: Modifier = Modifier,
    categories: List<String> = TransactionData.categories,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
) {
    var selectedBottomItem by rememberSaveable { mutableIntStateOf(0) }
    val totalExpense = transactions.sumOf(Transaction::amount)
    val periodMonth = "Oktober 2023"

    val isCompactWidth = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact

    val topBarTitle = when (selectedBottomItem) {
        0 -> "SpendMoney"
        1 -> "Daftar Transaksi"
        2 -> "Akun Saya"
        3 -> "Pengaturan"
        else -> "SpendMoney"
    }

    val navRailItemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    val navBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(modifier = modifier.fillMaxSize()) {
        // Adaptif: Pada layar sedang/lebar (Medium/Expanded), gunakan Navigation Rail di kiri
        if (!isCompactWidth) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                header = {
                    FloatingActionButton(
                        onClick = onAddClick,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Transaksi"
                        )
                    }
                }
            ) {
                Spacer(modifier = Modifier.weight(1f))
                NavigationRailItem(
                    selected = selectedBottomItem == 0,
                    onClick = { selectedBottomItem = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") },
                    colors = navRailItemColors
                )
                NavigationRailItem(
                    selected = selectedBottomItem == 1,
                    onClick = { selectedBottomItem = 1 },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Transaksi") },
                    label = { Text("Transaksi") },
                    colors = navRailItemColors
                )
                NavigationRailItem(
                    selected = selectedBottomItem == 2,
                    onClick = { selectedBottomItem = 2 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Akun") },
                    label = { Text("Akun") },
                    colors = navRailItemColors
                )
                NavigationRailItem(
                    selected = selectedBottomItem == 3,
                    onClick = { selectedBottomItem = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
                    label = { Text("Pengaturan") },
                    colors = navRailItemColors
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                // Adaptif: Pada layar HP portrait (Compact), gunakan Bottom Navigation Bar (Footer)
                if (isCompactWidth) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = selectedBottomItem == 0,
                            onClick = { selectedBottomItem = 0 },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                            label = { Text("Beranda") },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedBottomItem == 1,
                            onClick = { selectedBottomItem = 1 },
                            icon = { Icon(Icons.Default.Info, contentDescription = "Transaksi") },
                            label = { Text("Transaksi") },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedBottomItem == 2,
                            onClick = { selectedBottomItem = 2 },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Akun") },
                            label = { Text("Akun") },
                            colors = navBarItemColors
                        )
                        NavigationBarItem(
                            selected = selectedBottomItem == 3,
                            onClick = { selectedBottomItem = 3 },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Pengaturan") },
                            label = { Text("Pengaturan") },
                            colors = navBarItemColors
                        )
                    }
                }
            },
            floatingActionButton = {
                // FAB di pojok kanan bawah hanya ditampilkan pada layar HP Compact untuk tab Beranda & Transaksi
                if (isCompactWidth && (selectedBottomItem == 0 || selectedBottomItem == 1)) {
                    FloatingActionButton(
                        onClick = onAddClick,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Transaksi"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (errorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onRetry) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                when (selectedBottomItem) {
                    0 -> {
                        // Tab Beranda
                        if (isLoading && transactions.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else if (isCompactWidth) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    SummaryCard(
                                        totalExpense = totalExpense,
                                        periodMonth = periodMonth
                                    )
                                }

                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Riwayat Transaksi",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                if (transactions.isEmpty()) {
                                    item {
                                        Text(
                                            text = "Belum ada transaksi",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 24.dp)
                                        )
                                    }
                                } else {
                                    items(
                                        items = transactions,
                                        key = { it.id }
                                    ) { transaction ->
                                        TransactionCard(
                                            transaction = transaction,
                                            onClick = { onTransactionClick(transaction.id) }
                                        )
                                    }
                                }
                            }
                        } else {
                            // Adaptif: Pada Layar Lebar (Tablet / Landscape), gunakan Grid 2 Kolom untuk transaksi
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            ) {
                                SummaryCard(
                                    totalExpense = totalExpense,
                                    periodMonth = periodMonth,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Riwayat Transaksi",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (transactions.isEmpty()) {
                                    Text(
                                        text = "Belum ada transaksi",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 24.dp)
                                    )
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(bottom = 16.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(
                                            items = transactions,
                                            key = { it.id }
                                        ) { transaction ->
                                            TransactionCard(
                                                transaction = transaction,
                                                onClick = { onTransactionClick(transaction.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Tab Transaksi (Adaptif List-Detail Two Pane di Layar Lebar)
                        TransactionsContent(
                            windowSizeClass = windowSizeClass,
                            transactions = transactions,
                            categories = categories,
                            onTransactionClick = onTransactionClick,
                            onDeleteTransaction = onDeleteTransaction
                        )
                    }

                    2 -> {
                        // Tab Akun
                        AccountContent(
                            windowSizeClass = windowSizeClass,
                            totalTransactionCount = transactions.size
                        )
                    }

                    3 -> {
                        // Tab Pengaturan
                        SettingsContent()
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pengaturan Aplikasi",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Menu ini digunakan untuk mengatur preferensi aplikasi seperti tema, notifikasi, mata uang, dan pilihan bahasa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Preview 1: HP Portrait (Compact)
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(name = "Phone - Portrait", device = Devices.PHONE, showBackground = true)
@Composable
fun HomeScreenPhonePreview() {
    SpendMoneyTheme {
        HomeScreen(
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(360.dp, 800.dp)),
            transactions = TransactionData.initialTransactions,
            onAddClick = {},
            onTransactionClick = {},
            onDeleteTransaction = {}
        )
    }
}

// Preview 2: Tablet (Expanded)
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Preview(name = "Tablet - Expanded", device = Devices.TABLET, showBackground = true)
@Composable
fun HomeScreenTabletPreview() {
    SpendMoneyTheme {
        HomeScreen(
            windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(1280.dp, 800.dp)),
            transactions = TransactionData.initialTransactions,
            onAddClick = {},
            onTransactionClick = {},
            onDeleteTransaction = {}
        )
    }
}
