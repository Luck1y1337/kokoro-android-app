package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class CourseRepository(private val context: Context) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Volatile
    private var cached: CourseData? = null

    fun loadCourse(): CourseData {
        cached?.let { return it }
        val json = context.assets.open("n5.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val adapter = moshi.adapter(CourseData::class.java)
        val parsed = requireNotNull(adapter.fromJson(json)) { "Failed to parse n5.json" }
        cached = parsed
        return parsed
    }
}
