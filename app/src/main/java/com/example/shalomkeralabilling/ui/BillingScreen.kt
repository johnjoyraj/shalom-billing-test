package com.example.shalomkeralabilling.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.shalomkeralabilling.util.ReceiptFormatter
import com.example.shalomkeralabilling.util.formatInr
import com.example.shalomkeralabilling.viewmodel.BillingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(viewModel: BillingViewModel) {
    val context = LocalContext.current
    var discountInput by remember { mutableStateOf("") }
    var showReceipt by remember { mutableStateOf(false) }

    val subtotal by viewModel.subtotal
    val discountPercent by viewModel.discountPercent
    val discountAmount by viewModel.discountAmount
    val grandTotal by viewModel.grandTotal

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shalom Kerala Stores") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(viewModel.items, key = { it.id }) { item ->
                    ItemCard(
                        item = item,
                        quantity = viewModel.quantities[item.id] ?: 0,
                        onInc = { viewModel.incQty(item.id) },
                        onDec = { viewModel.decQty(item.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = discountInput,
                onValueChange = { raw ->
                    discountInput = raw
                    val parsed = raw.toDoubleOrNull() ?: 0.0
                    viewModel.setDiscount(parsed)
                },
                label = { Text("Optional Discount (%)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            SummaryRow(label = "Subtotal", value = "₹${subtotal.formatInr()}")
            if (discountPercent > 0.0) {
                SummaryRow(
                    label = "Discount (${discountPercent.formatInr()}%)",
                    value = "-₹${discountAmount.formatInr()}"
                )
            }
            SummaryRow(
                label = "Grand Total",
                value = "₹${grandTotal.formatInr()}",
                bold = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.clearAll()
                        discountInput = ""
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear")
                }
                Button(
                    onClick = { showReceipt = true },
                    modifier = Modifier.weight(2f)
                ) {
                    Text("Generate Receipt")
                }
            }
        }
    }

    if (showReceipt) {
        val receiptText = ReceiptFormatter.formatReceipt(
            items = viewModel.items,
            quantities = viewModel.quantities,
            subtotal = subtotal,
            discountPercent = discountPercent,
            discountAmount = discountAmount,
            grandTotal = grandTotal
        )
        ReceiptDialog(
            receiptText = receiptText,
            onCopyOrShare = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, receiptText)
                }
                context.startActivity(Intent.createChooser(intent, "Print / Share Receipt"))
            },
            onDismiss = { showReceipt = false }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}
