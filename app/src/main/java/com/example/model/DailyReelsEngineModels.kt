package com.example.model

data class ReelsEngineCategoryCount(
    val categoryName: String,
    val bengaliLabel: String,
    val count: Int
)

data class DailyReelsEngineStats(
    val dailyTarget: Int = 100000,
    val collectedToday: Int = 98450,
    val pendingReviewCount: Int = 142,
    val approvedCount: Int = 98308,
    val failedDownloadsCount: Int = 150,
    val storageUsageGb: Double = 1480.0, // 1.48 TB
    val storageLimitTb: Double = 10.0,
    val categoryCounts: List<ReelsEngineCategoryCount> = listOf(
        ReelsEngineCategoryCount("Bengali", "বাংলা", 14500),
        ReelsEngineCategoryCount("Hindi", "हिंदी", 18200),
        ReelsEngineCategoryCount("English", "English", 12100),
        ReelsEngineCategoryCount("Comedy", "কমেডি", 9300),
        ReelsEngineCategoryCount("Islamic", "ইসলামিক", 8400),
        ReelsEngineCategoryCount("Education", "শিক্ষা", 6100),
        ReelsEngineCategoryCount("Entertainment", "বিনোদন", 10200),
        ReelsEngineCategoryCount("Music", "সঙ্গীত", 7500),
        ReelsEngineCategoryCount("Technology", "প্রযুক্তি", 3400),
        ReelsEngineCategoryCount("Sports", "খেলাধুলা", 4200),
        ReelsEngineCategoryCount("News", "সংবাদ", 2500),
        ReelsEngineCategoryCount("Lifestyle", "লাইফস্টাইল", 3050)
    ),
    val dailyHistory: List<Int> = listOf(99120, 97800, 100000, 98450, 99600, 97900, 98450)
)
