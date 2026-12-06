package com.daygrid.app.core

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

interface TimeProvider {
    fun today(): LocalDate
}

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun today(): LocalDate = LocalDate.now()
}

/** Milliseconds until the next local midnight; small floor so the waiter never spins. */
fun millisUntilTomorrow(today: LocalDate): Long =
    Duration.between(LocalDateTime.now(), today.plusDays(1).atStartOfDay()).toMillis()
        .coerceAtLeast(1_000L)
