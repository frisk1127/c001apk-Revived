package com.example.c001apk.compose.util

import android.content.Context
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.URLSpan
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.text.HtmlCompat
import com.example.c001apk.compose.view.CenteredImageSpan
import com.example.c001apk.compose.view.MyURLSpan
import java.util.regex.Pattern

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
object SpannableStringBuilderUtil {

    private val EMOJI_PATTERN = Pattern.compile("\\[[^\\]]+\\]")
    private val BADGE_TAGS = setOf("[楼主]", "[层主]", "[置顶]")

    fun setText(
        mContext: Context,
        text: String,
        size: Float,
        linkTextColor: Int,
        onShowTotalReply: (() -> Unit)? = null,
        onOpenLink: (String, String?) -> Unit,
        onShowImages: (String) -> Unit,
    ): SpannableStringBuilder {
        val mess = HtmlCompat.fromHtml(
            text.replace("\n", "<br/>"),
            HtmlCompat.FROM_HTML_MODE_COMPACT
        )
        val builder = SpannableStringBuilder(mess)
        val urls = builder.getSpans(
            0, mess.length,
            URLSpan::class.java
        )
        urls.forEach {
            val myURLSpan =
                MyURLSpan(it.url, linkTextColor, onShowTotalReply, onOpenLink, onShowImages)
            val start = builder.getSpanStart(it)
            val end = builder.getSpanEnd(it)
            val flags = builder.getSpanFlags(it)
            builder.setSpan(myURLSpan, start, end, flags)
            builder.removeSpan(it)
        }
        if (CookieUtil.showEmoji) {
            val matcher = EMOJI_PATTERN.matcher(builder)
            while (matcher.find()) {
                val group = matcher.group()
                EmojiUtils.resolveDrawable(group)?.let { resId ->
                    AppCompatResources.getDrawable(mContext, resId)?.let { rawDrawable ->
                        val emoji = if (group == "[图片]" || group in BADGE_TAGS) {
                            rawDrawable.mutate().also { DrawableCompat.setTint(it, linkTextColor) }
                        } else {
                            rawDrawable
                        }
                        if (group in BADGE_TAGS) {
                            emoji.setBounds(0, 0, (size * 2).toInt(), size.toInt())
                        } else {
                            val iconPx = (size * 1.3f).toInt()
                            emoji.setBounds(0, 0, iconPx, iconPx)
                        }
                        val imageSpan = CenteredImageSpan(emoji, (size * 1.3f).toInt(), group)
                        builder.setSpan(
                            imageSpan,
                            matcher.start(),
                            matcher.end(),
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    }
                }
            }
        }
        return builder
    }

}