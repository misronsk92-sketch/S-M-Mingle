package com.example

import com.example.data.SampleDataRepository
import com.example.model.PostType
import com.example.model.Story
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun stories_expire_after_24_hours() {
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

    @Test
    fun profile_posts_and_reels_are_seeded_for_current_user() {
        val me = SampleDataRepository.currentUser()
        val myPosts = SampleDataRepository.initialPosts().filter { it.authorId == me.id }

        assertTrue(myPosts.size >= 6)
        assertTrue(myPosts.any { it.postType == PostType.POST })
        assertTrue(myPosts.any { it.postType == PostType.REEL })
    }

    @Test
    fun creator_levels_unlock_only_when_real_thresholds_are_met() {
        val emptyStats = com.example.model.LiveStatistics(totalFriends = 5)
        val initialLevels = com.example.viewmodel.buildLevelsFromStats(emptyStats)
        assertTrue(initialLevels[0].isUnlocked)
        assertFalse(initialLevels[0].isCompleted)
        assertFalse(initialLevels[1].isUnlocked)
        assertFalse(initialLevels[2].isUnlocked)

        val level1Done = com.example.model.LiveStatistics(
            totalFriends = 2_000,
            totalViews = 10_000,
            totalLikes = 1_000,
            totalComments = 500
        )
        val afterL1 = com.example.viewmodel.buildLevelsFromStats(level1Done)
        assertTrue(afterL1[0].isCompleted)
        assertTrue(afterL1[1].isUnlocked)
        assertFalse(afterL1[1].isCompleted)
        assertFalse(afterL1[2].isUnlocked)

        val level3Done = com.example.model.LiveStatistics(
            totalFriends = 10_000,
            totalViews = 50_000,
            totalLikes = 5_000,
            totalComments = 2_000
        )
        val afterL3 = com.example.viewmodel.buildLevelsFromStats(level3Done)
        assertTrue(afterL3.all { it.isUnlocked && it.isCompleted })
    }
}
