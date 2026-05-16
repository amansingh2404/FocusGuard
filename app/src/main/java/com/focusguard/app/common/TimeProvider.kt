package com.focusguard.app.common

import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

interface TimeProvider {
    fun now(): Instant
    fun nowMillis(): Long
}

@Singleton
class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun now(): Instant = Instant.now()
    override fun nowMillis(): Long = System.currentTimeMillis()
}
