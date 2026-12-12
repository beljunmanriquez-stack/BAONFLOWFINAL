package com.example.baonflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.baonflow.data.AppDatabase
import com.example.baonflow.ui.BaonFlowApp
import com.example.baonflow.ui.BaonFlowViewModel
import com.example.baonflow.ui.BaonFlowViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = AppDatabase.getDatabase(applicationContext)
        setContent {
            val baonViewModel: BaonFlowViewModel = viewModel(
                factory = BaonFlowViewModelFactory(database.transactionDao())
            )
            BaonFlowApp(viewModel = baonViewModel)
        }
    }
}