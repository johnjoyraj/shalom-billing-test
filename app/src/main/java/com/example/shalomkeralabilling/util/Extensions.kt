package com.example.shalomkeralabilling.util

import java.util.Locale

fun Double.formatInr(): String = String.format(Locale.US, "%.2f", this)
