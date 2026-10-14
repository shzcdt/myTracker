package com.daygrid.app.data

import androidx.test.core.app.ApplicationProvider
import com.daygrid.app.data.repo.WidgetBindings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetBindingsTest {

    @Test
    fun bindLookupUnbindRoundtrip() = runBlocking {
        val bindings = WidgetBindings(ApplicationProvider.getApplicationContext())

        bindings.bind(11, 100)
        bindings.bind(12, 100)
        bindings.bind(13, 200)

        assertEquals(100L, bindings.habitIdFor(11))
        assertEquals(setOf(11, 12), bindings.widgetIdsFor(100).toSet())
        assertEquals(
            mapOf(11 to 100L, 12 to 100L, 13 to 200L),
            bindings.all(),
        )

        bindings.unbind(11)

        assertNull(bindings.habitIdFor(11))
        assertEquals(setOf(12), bindings.widgetIdsFor(100).toSet())
    }
}
