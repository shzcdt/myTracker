package com.daygrid.app.core

fun formatDouble(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
