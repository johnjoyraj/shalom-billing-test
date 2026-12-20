package com.example.shalomkeralabilling.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.shalomkeralabilling.model.GroceryItem
import java.math.BigDecimal
import java.math.RoundingMode

class BillingViewModel : ViewModel() {

    val items: List<GroceryItem> = listOf(
        GroceryItem(1, "Matta Rice", 55.00),
        GroceryItem(2, "Coconut Oil", 120.00),
        GroceryItem(3, "Eastern Masala", 45.50),
        GroceryItem(4, "Tapioca", 30.75),
        GroceryItem(5, "Kerala Banana", 25.00)
    )

    private val _quantities = mutableStateMapOf<Int, Int>()
    val quantities: Map<Int, Int> get() = _quantities

    private val _discountPercent = mutableStateOf(0.0)
    val discountPercent: State<Double> = _discountPercent

    val subtotal: State<Double> = derivedStateOf {
        items.sumOf { item ->
            val qty = _quantities[item.id] ?: 0
            item.price * qty
        }.round2()
    }

    val discountAmount: State<Double> = derivedStateOf {
        (subtotal.value * discountPercent.value / 100.0).round2()
    }

    val grandTotal: State<Double> = derivedStateOf {
        (subtotal.value - discountAmount.value).round2()
    }

    fun incQty(id: Int) {
        _quantities[id] = (_quantities[id] ?: 0) + 1
    }

    fun decQty(id: Int) {
        val current = _quantities[id] ?: 0
        if (current > 0) {
            _quantities[id] = current - 1
        }
    }

    fun setDiscount(percent: Double) {
        _discountPercent.value = percent.coerceIn(0.0, 100.0)
    }

    fun clearAll() {
        _quantities.clear()
        _discountPercent.value = 0.0
    }

    private fun Double.round2(): Double =
        BigDecimal.valueOf(this).setScale(2, RoundingMode.HALF_EVEN).toDouble()
}
