package com.daygrid.app.core

import java.time.LocalDate
import javax.inject.Inject

interface TimeProvider {
    fun today(): LocalDate
}

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun today(): LocalDate = LocalDate.now()
}
