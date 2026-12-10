package com.nao.foodlog.testutil

import java.time.LocalDate
import java.time.ZoneId

fun sampleVisitDateMillis(): Long =
    LocalDate.of(2027, 1, 1)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
