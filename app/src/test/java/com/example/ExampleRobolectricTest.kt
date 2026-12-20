package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SampleDataRepository
import com.example.model.Story
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name and Bengali strings from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("S S Mingle Chat", context.getString(R.string.app_name))
        assertEquals("বন্ধু", context.getString(R.string.bengali_friends))
        assertEquals("বন্ধুকে রিকোয়েস্ট", context.getString(R.string.bengali_friend_requests))
    }

    @Test
    fun `stories automatically expire after 24 hours`() {
        val now = 1_700_000_000_000L
        val stories = SampleDataRepository.initialStories(now)
        val active = stories.filterNot { it.isExpired(now) }
        val expired = stories.filter { it.isExpired(now) }

        assertEquals(4, active.size)
        assertEquals(1, expired.size)

        val freshStory = active.first()
        assertFalse(freshStory.isExpired(now))
        assertTrue(freshStory.isExpired(freshStory.createdAtMillis + Story.TWENTY_FOUR_HOURS_MS))
    }
}
