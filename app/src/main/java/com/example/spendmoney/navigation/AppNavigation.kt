package com.example.spendmoney.navigation

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendmoney.data.TransactionRepository
import com.example.spendmoney.ui.screens.AddTransactionScreen
import com.example.spendmoney.ui.screens.DetailTransactionScreen
import com.example.spendmoney.ui.screens.HomeScreen
import kotlinx.coroutines.launch

object Screen {
    const val Home = "home"
    const val AddTransaction = "add_transaction"
    const val DetailTransaction = "detail_transaction/{transactionId}"
    fun createDetailRoute(transactionId: String) = "detail_transaction/$transactionId"
}

@Composable
fun AppNavigation(
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val repository = remember { TransactionRepository() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        repository.loadTransactions()
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Home,
        modifier = modifier,
    ) {
        composable(Screen.Home) {
            HomeScreen(
                windowSizeClass = windowSizeClass,
                transactions = repository.transactions,
                categories = repository.categories,
                isLoading = repository.isLoading,
                errorMessage = repository.errorMessage,
                onRetry = {
                    coroutineScope.launch {
                        repository.loadTransactions()
                    }
                },
                onAddClick = {
                    navController.navigate(Screen.AddTransaction)
                },
                onTransactionClick = { id ->
                    navController.navigate(Screen.createDetailRoute(id))
                },
                onDeleteTransaction = { id ->
                    coroutineScope.launch {
                        repository.deleteTransaction(id)
                    }
                },
            )
        }

        composable(Screen.AddTransaction) {
            AddTransactionScreen(
                windowSizeClass = windowSizeClass,
                categories = repository.categories,
                onSaveTransaction = { newTransaction ->
                    coroutineScope.launch {
                        if (repository.addTransaction(newTransaction)) {
                            navController.popBackStack()
                        }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Screen.DetailTransaction,
            arguments = listOf(
                navArgument("transactionId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId")
            val transaction = repository.getTransactionById(transactionId)

            DetailTransactionScreen(
                transaction = transaction,
                onBackClick = {
                    navController.popBackStack()
                },
                onDeleteClick = { id ->
                    coroutineScope.launch {
                        if (repository.deleteTransaction(id)) {
                            navController.popBackStack()
                        }
                    }
                },
            )
        }
    }
}
