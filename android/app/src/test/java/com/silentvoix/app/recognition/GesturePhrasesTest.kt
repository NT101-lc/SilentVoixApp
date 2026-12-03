package com.silentvoix.app.recognition

import com.silentvoix.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GesturePhrasesTest {

    @Test
    fun `each gesture stands for one patient need`() {
        assertEquals(R.string.gesture_thumb_up, phraseFor("Thumb_Up")) // Có
        assertEquals(R.string.gesture_thumb_down, phraseFor("Thumb_Down")) // Không
        assertEquals(R.string.gesture_closed_fist, phraseFor("Closed_Fist")) // Gọi người nhà
        assertEquals(R.string.gesture_open_palm, phraseFor("Open_Palm")) // Tôi bị đau
        assertEquals(R.string.gesture_pointing_up, phraseFor("Pointing_Up")) // Khát nước
        assertEquals(R.string.gesture_victory, phraseFor("Victory")) // Đi vệ sinh
        assertEquals(R.string.gesture_i_love_you, phraseFor("ILoveYou")) // Gọi bác sĩ
    }

    @Test
    fun `the model's None category and unknown labels have no phrase`() {
        assertNull(phraseFor("None"))
        assertNull(phraseFor("Wave"))
    }

    @Test
    fun `yes and no lead the catalogue`() {
        assertEquals(listOf("Thumb_Up", "Thumb_Down"), SupportedGestures.take(2).map { it.label })
    }
}
