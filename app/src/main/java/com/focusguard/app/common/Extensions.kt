package com.focusguard.app.common

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Instant.toFormattedString(): String =
    DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(this)

fun String.isSystemPackage(): Boolean =
    startsWith("android.") ||
    startsWith("com.android.") ||
    startsWith("com.google.android.") ||
    this == "com.miui.home" ||
    this == "com.sec.android.app.launcher"

suspend fun <T> Result<T>.recoverWith(fallback: suspend () -> Result<T>): Result<T> =
    if (isSuccess) this else fallback()
