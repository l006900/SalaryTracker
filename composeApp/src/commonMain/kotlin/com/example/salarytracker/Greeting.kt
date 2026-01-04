package com.example.salarytracker

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return "薪资计时器正在运行在 ${platform.name}"
    }
}