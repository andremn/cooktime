package com.nicoapps.cooktime.ui.screens.recipe.execute.instructions

import org.junit.Assert.assertEquals
import org.junit.Test

class CenteringScrollDeltaTest {

    @Test
    fun itemBelowTheCenter_scrollsForward() {
        assertEquals(300, centeringScrollDelta(itemOffset = 750, itemSize = 100, viewportStart = 0, viewportEnd = 1000))
    }

    @Test
    fun itemAboveTheCenter_scrollsBackward() {
        assertEquals(-400, centeringScrollDelta(itemOffset = 50, itemSize = 100, viewportStart = 0, viewportEnd = 1000))
    }

    @Test
    fun centeredItem_doesNotScroll() {
        assertEquals(0, centeringScrollDelta(itemOffset = 450, itemSize = 100, viewportStart = 0, viewportEnd = 1000))
    }

    @Test
    fun contentPaddingBeforeTheItems_isPartOfTheViewport() {
        assertEquals(0, centeringScrollDelta(itemOffset = 440, itemSize = 100, viewportStart = -20, viewportEnd = 1000))
    }
}
