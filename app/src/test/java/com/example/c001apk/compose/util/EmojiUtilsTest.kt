package com.example.c001apk.compose.util

import com.example.c001apk.compose.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class EmojiUtilsTest {

    @Test
    fun missingOfficialNiuniuEmotionsAreRegisteredAndInPickerPages() {
        assertEquals(R.drawable.niuniu_emotion_delicious, EmojiUtils.resolveDrawable("[牛牛真香]"))
        assertEquals(R.drawable.niuniu_emotion_super_praise, EmojiUtils.resolveDrawable("[牛牛爆赞]"))
        val pickerTags = EmojiUtils.niuniuList.flatten().map { it.first }
        assertEquals(32, pickerTags.size)
        assert(pickerTags.contains("[牛牛真香]"))
        assert(pickerTags.contains("[牛牛爆赞]"))
    }

    @Test
    fun resolveDrawableHandlesCaseInsensitiveAndKnownAliases() {
        assertEquals(EmojiUtils.emojiMap["[ok]"], EmojiUtils.resolveDrawable("[OK]"))
        assertEquals(EmojiUtils.emojiMap["[doge]"], EmojiUtils.resolveDrawable("[Doge]"))
        assertEquals(EmojiUtils.emojiMap["[yyds]"], EmojiUtils.resolveDrawable("[YYDS]"))
        assertEquals(EmojiUtils.emojiMap["[py交易]"], EmojiUtils.resolveDrawable("[PY交易]"))
        assertEquals(EmojiUtils.emojiMap["[新币1分]"], EmojiUtils.resolveDrawable("[新酷币1分]"))
        assertNotNull(EmojiUtils.resolveDrawable("[cos滑稽]"))
        assertNull(EmojiUtils.resolveDrawable("[不存在的表情]"))
    }
}
