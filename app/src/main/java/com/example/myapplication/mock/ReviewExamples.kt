package com.example.myapplication.mock

import com.example.myapplication.R

data class ReviewExample(val id:String, val name:Int, val topic:Int, val report:Int, val evidence:Int,
    val suggested:Int, val reason:Int)

val reviewExamples = listOf(
    ReviewExample("garden", R.string.loop_garden_name, R.string.loop_garden_topic, R.string.loop_garden_report, R.string.loop_garden_evidence,
        2, R.string.loop_garden_feedback),
    ReviewExample("reading", R.string.loop_reading_name, R.string.loop_reading_topic, R.string.loop_reading_report, R.string.loop_reading_evidence,
        0, R.string.loop_reading_feedback),
    ReviewExample("theatre", R.string.loop_theatre_name, R.string.loop_theatre_topic, R.string.loop_theatre_report, R.string.loop_theatre_evidence,
        1, R.string.loop_theatre_feedback),
    ReviewExample("clinic", R.string.loop_clinic_name, R.string.loop_clinic_topic, R.string.loop_clinic_report, R.string.loop_clinic_evidence,
        3, R.string.loop_clinic_feedback),
    ReviewExample("station", R.string.loop_station_name, R.string.loop_station_topic, R.string.loop_station_report, R.string.loop_station_evidence,
        0, R.string.loop_station_feedback)
)

