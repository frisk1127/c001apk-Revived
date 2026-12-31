package com.example.c001apk.compose.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.ViewOutlineProvider
import androidx.appcompat.widget.AppCompatImageView
import androidx.annotation.ColorInt
import androidx.annotation.IntRange
import androidx.annotation.Px
import net.mikaelzero.mojito.interfaces.CornerRadiusProvider
import kotlin.math.max
import kotlin.math.min

/**
 * 圆角view
 */
// https://github.com/weimingjue/RoundedImageView
open class RoundedImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) :
    AppCompatImageView(context, attrs, defStyleAttr), CornerRadiusProvider {
    private var radii: FloatArray? = null
    private val radiusPath = Path()
    private val radiusPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPath = Path()
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tempRect = RectF()

    private var isOval: Boolean = false
    private var useOutlineClip: Boolean = false

    init {
        super.setCropToPadding(true)//false在使用crop属性时padding会无效，难以计算

        borderPaint.style = Paint.Style.STROKE

        radiusPath.fillType = Path.FillType.INVERSE_WINDING
        radiusPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)

        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                val left = paddingLeft
                val top = paddingTop
                val right = (view.width - paddingRight).coerceAtLeast(left)
                val bottom = (view.height - paddingBottom).coerceAtLeast(top)
                if (right <= left || bottom <= top) {
                    outline.setEmpty()
                    return
                }
                if (isOval) {
                    outline.setOval(left, top, right, bottom)
                } else {
                    val radius = radii?.getOrNull(0) ?: 0f
                    if (radius > 0f) {
                        outline.setRoundRect(left, top, right, bottom, radius)
                    } else {
                        outline.setRect(left, top, right, bottom)
                    }
                }
            }
        }
    }

    private fun updateClippingMode() {
        val r = radii
        val uniform = r != null &&
            r[0] > 0f &&
            r[0] == r[2] &&
            r[0] == r[4] &&
            r[0] == r[6]
        useOutlineClip = isOval || uniform
        if (clipToOutline != useOutlineClip) {
            clipToOutline = useOutlineClip
        }
        invalidateOutline()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w != oldw || h != oldh) {//init完第一次layout时也会走一遍
            if (useOutlineClip) {
                invalidateOutline()
            }
            newRadiusBorderPath()
        }
    }

    private fun setCornerRadiusPrivate(
        @Px @IntRange(from = 0) topLeft: Int,
        @Px @IntRange(from = 0) topRight: Int,
        @Px @IntRange(from = 0) bottomLeft: Int,
        @Px @IntRange(from = 0) bottomRight: Int,
        isInvalidate: Boolean
    ) {
        if ((topLeft <= 0) and (topRight <= 0) and (bottomLeft <= 0) and (bottomRight <= 0)) {
            if (radii == null) return
            radii = null
        } else {
            if (radii == null) {
                radii = FloatArray(8)
            }
            radii?.run {
                if ((this[0] == topLeft.toFloat()) and (this[2] == topRight.toFloat()) and
                    (this[4] == bottomRight.toFloat()) and (this[6] == bottomLeft.toFloat())
                ) {
                    return
                }
                this[0] = topLeft.toFloat()
                this[1] = this[0]
                this[2] = topRight.toFloat()
                this[3] = this[2]
                this[4] = bottomRight.toFloat()
                this[5] = this[4]
                this[6] = bottomLeft.toFloat()
                this[7] = this[6]
            }
        }
        updateClippingMode()
        if (isInvalidate) {
            newRadiusBorderPath()
            invalidate()
        }
    }

    /**
     * 重新计算圆角及path
     */
    protected open fun newRadiusBorderPath() {
        if (width == 0 || height == 0) {
            return
        }

        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val right = (width - paddingRight).toFloat()
        val bottom = (height - paddingBottom).toFloat()
        val strokeInset = if (useOutlineClip) {
            borderPaint.strokeWidth / 2f
        } else {
            (borderPaint.strokeWidth - 2) / 2f
        }

        if (isOval) {//椭圆效果
            val rx = (right - left) / 2f
            val ry = (bottom - top) / 2f

            if (!useOutlineClip) {
                radiusPath.reset()
                tempRect.set(left, top, right, bottom)
                radiusPath.addRoundRect(tempRect, rx, ry, Path.Direction.CW)
            }

            if (borderPaint.strokeWidth > 0f) {
                borderPath.reset()
                tempRect.set(
                    left + strokeInset,
                    top + strokeInset,
                    right - strokeInset,
                    bottom - strokeInset,
                )
                borderPath.addRoundRect(
                    tempRect,
                    max(0f, rx - strokeInset),
                    max(0f, ry - strokeInset),
                    Path.Direction.CW,
                )
            }
        } else {
            radii?.run {
                if (!useOutlineClip) {
                    radiusPath.reset()
                    tempRect.set(left, top, right, bottom)
                    radiusPath.addRoundRect(tempRect, this, Path.Direction.CW)
                }

                if (borderPaint.strokeWidth > 0f) {
                    borderPath.reset()
                    tempRect.set(
                        left + strokeInset,
                        top + strokeInset,
                        right - strokeInset,
                        bottom - strokeInset,
                    )
                    if (useOutlineClip) {
                        val r = max(0f, this[0] - strokeInset)
                        borderPath.addRoundRect(tempRect, r, r, Path.Direction.CW)
                    } else {
                        val topLeft = max(0f, this[0] - strokeInset)
                        val topRight = max(0f, this[2] - strokeInset)
                        val bottomRight = max(0f, this[4] - strokeInset)
                        val bottomLeft = max(0f, this[6] - strokeInset)
                        borderPath.addRoundRect(
                            tempRect,
                            floatArrayOf(
                                topLeft,
                                topLeft,
                                topRight,
                                topRight,
                                bottomRight,
                                bottomRight,
                                bottomLeft,
                                bottomLeft,
                            ),
                            Path.Direction.CW,
                        )
                    }
                }
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        if (useOutlineClip || (!isOval && radii == null)) {
            super.onDraw(canvas)
        } else {
            val saveCount = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
            super.onDraw(canvas)
            canvas.drawPath(radiusPath, radiusPaint)
            canvas.restoreToCount(saveCount)
        }
        if (borderPaint.strokeWidth > 0f && (isOval || radii != null)) {
            canvas.drawPath(borderPath, borderPaint)
        }
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        super.setPadding(left, top, right, bottom)
        if (useOutlineClip) {
            invalidateOutline()
        }
        newRadiusBorderPath()
    }

    @Deprecated("设置false的效果也不好，并且会导致padding难以计算，所以暂不支持设置")
    override fun setCropToPadding(cropToPadding: Boolean) {//空实现
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////
    // 公共方法（public method）
    /////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * =0表示无描边
     */
    fun setBorderWidth(@Px @IntRange(from = 0) borderWidth: Int) {
        borderPaint.strokeWidth = max(0f, borderWidth.toFloat())
        newRadiusBorderPath()
        invalidate()
    }

    fun setBorderColor(@ColorInt borderColor: Int) {
        borderPaint.color = borderColor
        invalidate()
    }

    /**
     * =0表示无圆角
     */
    fun setCornerRadius(@Px @IntRange(from = 0) radius: Int) {
        setCornerRadius(radius, radius, radius, radius)
    }

    fun setCornerRadius(
        @Px @IntRange(from = 0) topLeft: Int,
        @Px @IntRange(from = 0) topRight: Int,
        @Px @IntRange(from = 0) bottomLeft: Int,
        @Px @IntRange(from = 0) bottomRight: Int
    ) {
        setCornerRadiusPrivate(topLeft, topRight, bottomLeft, bottomRight, true)
    }

    /**
     * 是否以椭圆效果绘制
     */
    fun setIsOval(isOval: Boolean) {
        if (this.isOval == isOval) {
            return
        }
        this.isOval = isOval
        updateClippingMode()
        newRadiusBorderPath()
        invalidate()
    }

    override fun getTransitionCornerRadiusPx(): Float {
        if (isOval) {
            return min(width - paddingStart - paddingEnd, height - paddingTop - paddingBottom) / 2f
        }
        return radii?.getOrNull(0) ?: 0f
    }
}