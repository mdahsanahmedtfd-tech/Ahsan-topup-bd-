package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PackageCategory
import com.example.data.StarterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches AHSAN TOPUP BD`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AHSAN TOPUP BD", appName)
    }

    @Test
    fun `catalog contains all 6 exact English categories`() {
        val categories = PackageCategory.entries
        assertEquals(6, categories.size)
        categories.forEach { cat ->
            assertTrue(
                "Expected starter packages for ${cat.title}",
                StarterCatalog.packages.any { it.categoryEnum == cat }
            )
        }
    }
}
