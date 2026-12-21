package com.nao.foodlog.testutil

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun sampleVisitDateMillis(): Long =
    LocalDate.of(2027, 1, 1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

fun toLocalDate(dateMillis: Long): LocalDate =
    Instant.ofEpochMilli(dateMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
