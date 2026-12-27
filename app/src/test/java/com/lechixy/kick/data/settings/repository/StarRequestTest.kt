package com.lechixy.kick.data.settings.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.lechixy.kick.data.settings.model.SettingsKeys
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StarRequestTest {
    @Test
    fun aStarIsAskedForOnceAfterThreeDaysOfUse() = runBlocking {
        val settings = SettingsRepository(object : DataStore<Preferences> {
            override val data = MutableStateFlow(emptyPreferences())

            override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
                transform(data.value).also { data.value = it }
        })
        val monday = LocalDate.of(2027, 1, 4)
        repeat(3) { assertFalse(settings.recordDayForStar(monday)) }
        // Days in between do not matter, only those with the app open.
        assertFalse(settings.recordDayForStar(monday.plusDays(1)))
        assertTrue(settings.recordDayForStar(monday.plusDays(31)))
        // Still due while something stood in the way that day.
        assertTrue(settings.recordDayForStar(monday.plusDays(31)))
        settings.set(SettingsKeys.STAR_ASKED, true)
        assertFalse(settings.recordDayForStar(monday.plusDays(32)))
    }
}
