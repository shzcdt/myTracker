package com.daygrid.app.ui.components

import com.daygrid.app.data.model.Habit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconCatalogTest {

    @Test
    fun `all ids resolve to themselves`() {
        IconCatalog.ALL.forEach { id -> assertEquals(id, IconCatalog.byId(id)) }
    }

    @Test
    fun `unknown id falls back to default`() {
        assertEquals(Habit.DEFAULT_ICON_ID, IconCatalog.byId("nonexistent"))
        assertEquals(Habit.DEFAULT_ICON_ID, IconCatalog.byId(""))
    }

    @Test
    fun `every id has a drawable resource`() {
        IconCatalog.ALL.forEach { id -> assertTrue(IconCatalog.res(id) != 0) }
    }
}
