package com.example.shalomkeralabilling.util

import com.example.shalomkeralabilling.model.GroceryItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptFormatter {
    private const val WIDTH = 32
    private val divider = "-".repeat(WIDTH)

    fun formatReceipt(
        items: List<GroceryItem>,
        quantities: Map<Int, Int>,
        subtotal: Double,
        discountPercent: Double,
        discountAmount: Double,
        grandTotal: Double,
        now: Date = Date()
    ): String {
        val sb = StringBuilder()
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(now)

        sb.appendLine(center("SHALOM KERALA STORES"))
        sb.appendLine(center("Fresh Kerala Groceries"))
        sb.appendLine(center(dateStr))
        sb.appendLine(divider)
        sb.appendLine(leftRight("Item          Qty", "Amount"))
        sb.appendLine(divider)

        val selected = items.filter { (quantities[it.id] ?: 0) > 0 }
        if (selected.isEmpty()) {
            sb.appendLine(center("(No items selected)"))
        } else {
            for (item in selected) {
                val qty = quantities[item.id] ?: 0
                val lineTotal = item.price * qty
                val namePart = item.name.take(15).padEnd(15)
                val qtyPart = "x$qty".padStart(4)
                val amtPart = lineTotal.formatInr().padStart(WIDTH - 19)
                sb.appendLine("$namePart$qtyPart$amtPart")
            }
        }

        sb.appendLine(divider)
        sb.appendLine(leftRight("Subtotal", "Rs.${subtotal.formatInr()}"))
        if (discountPercent > 0.0) {
            sb.appendLine(
                leftRight(
                    "Discount (${discountPercent.formatInr()}%)",
                    "-Rs.${discountAmount.formatInr()}"
                )
            )
        }
        sb.appendLine(divider)
        sb.appendLine(leftRight("GRAND TOTAL", "Rs.${grandTotal.formatInr()}"))
        sb.appendLine(divider)
        sb.appendLine(center("Thank you! Visit again!"))
        return sb.toString()
    }

    private fun center(text: String): String {
        val trimmed = text.take(WIDTH)
        val pad = ((WIDTH - trimmed.length) / 2).coerceAtLeast(0)
        return " ".repeat(pad) + trimmed
    }

    private fun leftRight(left: String, right: String): String {
        val maxLeft = (WIDTH - right.length - 1).coerceAtLeast(1)
        val l = left.take(maxLeft)
        val spaces = (WIDTH - l.length - right.length).coerceAtLeast(1)
        return l + " ".repeat(spaces) + right
    }
}
