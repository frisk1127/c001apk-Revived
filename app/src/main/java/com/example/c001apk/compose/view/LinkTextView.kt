package com.example.c001apk.compose.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.Selection
import android.text.Spannable
import android.text.method.LinkMovementMethod
import android.text.method.Touch
import android.text.style.ClickableSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.TextView
import kotlin.math.abs
import com.example.c001apk.compose.util.SpannableStringBuilderUtil

//https://stackoverflow.com/questions/8558732
class LinkTextView : androidx.appcompat.widget.AppCompatTextView {

    override fun getHighlightColor(): Int {
        return Color.TRANSPARENT
    }

    private var dontConsumeNonUrlClicks = true
    var linkHit = false
    private var downX = 0f
    private var downY = 0f
    private var dragHandedOff = false

    private val touchSlop by lazy { ViewConfiguration.get(context).scaledTouchSlop }

    /**
     * 置为 true 后本控件不再消费任何触摸事件，手势完整交给父级，斜向滑动也能
     * 驱动父级滚动。链接点击不受影响——它由 movementMethod 在 ACTION_UP 触发，
     * 与 onTouchEvent 的返回值无关。
     */
    var dragHandoffToParent = false

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) :
            super(context, attrs, defStyleAttr)

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                dragHandedOff = false
            }

            MotionEvent.ACTION_MOVE -> {
                if (dragHandoffToParent && !dragHandedOff &&
                    (abs(event.x - downX) > touchSlop || abs(event.y - downY) > touchSlop)
                ) {
                    dragHandedOff = true
                }
            }

            MotionEvent.ACTION_UP -> {
                // 已经当作拖拽出手势了，抬起时不要再触发链接点击
                if (dragHandedOff) {
                    dragHandedOff = false
                    linkHit = false
                    return false
                }
            }
        }
        linkHit = false
        val res = super.onTouchEvent(event)
        return if (dragHandoffToParent) {
            // 仅在 DOWN 命中链接时消费以接收后续 UP 触发点击；若拖动超过阈值则放弃消费，
            // 其余非链接触摸一律返回 false 交给外层列表 / 弹层处理滚动。
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> linkHit
                MotionEvent.ACTION_MOVE -> !dragHandedOff && linkHit
                MotionEvent.ACTION_UP -> !dragHandedOff && linkHit
                else -> false
            }
        } else {
            if (dontConsumeNonUrlClicks) linkHit else res
        }
    }

    class LocalLinkMovementMethod(private val isReply: Boolean) : LinkMovementMethod() {
        override fun onTouchEvent(
            widget: TextView,
            buffer: Spannable, event: MotionEvent
        ): Boolean {
            val action = event.action
            if (action == MotionEvent.ACTION_UP ||
                action == MotionEvent.ACTION_DOWN
            ) {
                var x = event.x.toInt()
                var y = event.y.toInt()
                x -= widget.totalPaddingLeft
                y -= widget.totalPaddingTop
                x += widget.scrollX
                y += widget.scrollY
                val layout = widget.layout
                val isOutOfLineBounds: Boolean = if (y < 0 || y > layout.height) {
                    true
                } else {
                    val line = layout.getLineForVertical(y)
                    (x < layout.getLineLeft(line) || x > layout.getLineRight(line))
                }
                if (isOutOfLineBounds) {
                    Selection.removeSelection(buffer)
                    return Touch.onTouchEvent(widget, buffer, event)
                }
                val line = layout.getLineForVertical(y)
                val off = layout.getOffsetForHorizontal(line, x.toFloat())
                val link = buffer.getSpans(
                    off, off, ClickableSpan::class.java
                )
                if (link.isNotEmpty()) {
                    if (action == MotionEvent.ACTION_UP) {
                        link[0].onClick(widget)
                    } else {
                        /*Selection.setSelection(
                            buffer,
                            buffer.getSpanStart(link[0]),
                            buffer.getSpanEnd(link[0])
                        )*/
                    }
                    val linkText =
                        buffer.substring(buffer.getSpanStart(link[0]), buffer.getSpanEnd(link[0]))
                    if (widget is LinkTextView) {
                        widget.linkHit = if (isReply) true else linkText != "查看更多"
                    }
                    return true
                } else {
                    Selection.removeSelection(buffer)
                    return Touch.onTouchEvent(widget, buffer, event)
                }
            }
            return super.onTouchEvent(widget, buffer, event)
        }

        companion object {
            private var sInstance: LocalLinkMovementMethod? = null
            private var rInstance: LocalLinkMovementMethod? = null
            val instance: LocalLinkMovementMethod?
                get() {
                    if (sInstance == null) sInstance = LocalLinkMovementMethod(false)
                    return sInstance
                }

            val instanceR: LocalLinkMovementMethod?
                get() {
                    if (rInstance == null) rInstance = LocalLinkMovementMethod(true)
                    return rInstance
                }
        }
    }

    private var lastIsReply: Boolean? = null
    private var lastScaledSizeSp: Float = Float.NaN
    private var lastSpText: String? = null
    private var lastSpColor: Int = 0
    private var lastSpTextSizePx: Float = Float.NaN
    private var lastHasTotalReply: Boolean = false
    private var currentOnShowTotalReply: (() -> Unit)? = null
    private var currentOnOpenLink: ((String, String?) -> Unit)? = null
    private var currentOnShowImages: ((String) -> Unit)? = null

    fun setParams(
        isReply: Boolean = false,
        size: Float,
        fontScale: Float,
    ) {
        if (lastIsReply != isReply) {
            lastIsReply = isReply
            movementMethod =
                if (isReply) LocalLinkMovementMethod.instanceR else LocalLinkMovementMethod.instance
        }
        val scaledSize = size * fontScale
        if (lastScaledSizeSp != scaledSize) {
            lastScaledSizeSp = scaledSize
            setTextSize(TypedValue.COMPLEX_UNIT_SP, scaledSize)
        }
    }


    fun setSpText(
        text: String,
        color: Int,
        onShowTotalReply: (() -> Unit)? = null,
        onOpenLink: (String, String?) -> Unit,
        onShowImages: (String) -> Unit,
    ) {
        currentOnShowTotalReply = onShowTotalReply
        currentOnOpenLink = onOpenLink
        currentOnShowImages = onShowImages
        val hasTotalReply = onShowTotalReply != null
        val currentSizePx = textSize
        if (lastSpText == text &&
            lastSpColor == color &&
            lastSpTextSizePx == currentSizePx &&
            lastHasTotalReply == hasTotalReply
        ) {
            return
        }
        lastSpText = text
        lastSpColor = color
        lastSpTextSizePx = currentSizePx
        lastHasTotalReply = hasTotalReply
        val spText = SpannableStringBuilderUtil.setText(
            context,
            text,
            currentSizePx,
            color,
            if (hasTotalReply) ({ currentOnShowTotalReply?.invoke() }) else null,
            { url, title -> currentOnOpenLink?.invoke(url, title) },
            { url -> currentOnShowImages?.invoke(url) },
        )
        setText(spText)
    }

}
