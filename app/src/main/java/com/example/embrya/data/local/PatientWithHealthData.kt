package com.example.embrya.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class PatientWithHealthData(
    @Embedded val patient: UserEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val dailyChecks: List<DailyCheckEntity> = emptyList(),
    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val weeklyRecaps: List<WeeklyRecapEntity> = emptyList()
) {
    val latestDailyCheck: DailyCheckEntity?
        get() = dailyChecks.maxByOrNull { it.tanggal }

    val latestWeeklyRecap: WeeklyRecapEntity?
        get() = weeklyRecaps.maxByOrNull { it.mingguKe }
}
