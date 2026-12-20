package com.example.shalomkeralabilling.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shalomkeralabilling.viewmodel.BillingViewModel

@Composable
fun ShalomKeralaApp() {
    MaterialTheme {
        val vm: BillingViewModel = viewModel()
        BillingScreen(viewModel = vm)
    }
}
