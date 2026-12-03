package com.example

import com.example.data.PackageCategory
import com.example.data.StarterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalog_has_exact_six_english_categories() {
        val titles = PackageCategory.entries.map { it.title }
        assertEquals(
            listOf(
                "Free Fire (BD SERVER)",
                "Free Fire Membership",
                "Weekly Lite Membership",
                "Free Fire Level Up Pass BD",
                "Free Fire Indonesia",
                "Level Up Pass Indonesia"
            ),
            titles
        )
        PackageCategory.entries.forEach { cat ->
            assertTrue(
                "Missing starter packages for ${cat.title}",
                StarterCatalog.packages.any { it.categoryEnum == cat }
            )
        }
    }
}
