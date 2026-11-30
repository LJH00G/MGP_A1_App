package com.nyp.mgp_a1_app.runtime_data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class Task(
    var taskName: String,
    var taskDescription: String = "",
    var startDate: LocalDateTime = LocalDateTime.now(),
    var endDate: LocalDateTime = LocalDateTime.of(LocalDate.now().plusDays(1), LocalTime.now())) {

}