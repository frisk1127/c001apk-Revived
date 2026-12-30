package com.example.c001apk.compose.view

/*
MIT License

Copyright (c) 2021 Plain

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/


import android.content.Context
import android.graphics.Color
import android.os.Build
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.setPadding
import coil.load
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.CachePolicy
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.constant.Constants.SUFFIX_THUMBNAIL
import com.example.c001apk.compose.util.CookieUtil
import com.example.c001apk.compose.util.ImageShowUtil
import com.example.c001apk.compose.util.ImageShowUtil.getImageLp
import com.example.c001apk.compose.util.dp
import com.example.c001apk.compose.util.http2https
import com.example.c001apk.compose.util.isGifUrl
import com.example.c001apk.media.RichMediaHint
import com.example.c001apk.media.coolApkRichMediaHint
import com.example.c001apk.media.R as MediaR
import jp.wasabeef.transformers.coil.ColorFilterTransformation

class NineGridImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    var userAgent = ""

    var isSingle = false

    private var urlList: List<String>? = null

    var imgHeight = 1
    var imgWidth = 1

    private var singleWidth = 0
    private var singleHeight = 0

    private var totalWidth = 0

    private var columns: Int = 0
    private var rows: Int = 0

    private var gap: Int = 3.dp

    var colorPrimaryContainer: Int = Color.BLACK
    var colorOnPrimaryContainer: Int = Color.WHITE
    private var lastAppliedDimFilter: Boolean = false
    private var lastPrimaryContainer: Int = Color.BLACK
    private var lastOnPrimaryContainer: Int = Color.WHITE

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val sizeWidth = MeasureSpec.getSize(widthMeasureSpec)
        totalWidth = sizeWidth - paddingLeft - paddingRight
        var defaultWidth = (totalWidth - gap * (3 - 1)) / 3
        if (!urlList.isNullOrEmpty()) {
            val childrenCount = urlList?.size ?: 0
            if (childrenCount == 1) {
                if (isSingle) {
                    singleWidth = totalWidth
                    singleHeight =
                        if (imgHeight >= imgWidth * 22f / 9f)
                            totalWidth * 22 / 9
                        else totalWidth * imgHeight / imgWidth
                } else if (imgHeight < imgWidth) {
                    singleHeight = defaultWidth * 2
                    singleWidth = singleHeight * imgWidth / imgHeight
                    if (singleWidth > totalWidth) {
                        singleWidth = totalWidth
                        singleHeight = singleWidth * imgHeight / imgWidth
                    }
                } else if (imgHeight > imgWidth) {
                    if (imgHeight < imgWidth * 1.5) {
                        singleWidth = defaultWidth * 2
                        singleHeight = singleWidth * imgHeight / imgWidth
                    } else if (imgHeight <= imgWidth * 22f / 9f) {
                        singleWidth = defaultWidth
                        singleHeight = singleWidth * imgHeight / imgWidth
                    } else {
                        singleWidth = defaultWidth
                        singleHeight = singleWidth * 22 / 9
                    }
                } else {
                    singleWidth = defaultWidth * 2
                    singleHeight = defaultWidth * 2
                }
            } else if (childrenCount == 2) {
                defaultWidth = (totalWidth - gap * (2 - 1)) / 2
                singleWidth = defaultWidth
                singleHeight = defaultWidth
            } else {
                singleWidth = defaultWidth
                singleHeight = defaultWidth
            }
            measureChildren(
                MeasureSpec.makeMeasureSpec(singleWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(singleHeight, MeasureSpec.EXACTLY)
            )
            val measureHeight: Int = singleHeight * rows + gap * (rows - 1)
            setMeasuredDimension(sizeWidth, measureHeight)
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        layoutChildrenView()
    }

    private fun findPosition(childNum: Int): IntArray {
        val position = IntArray(2)
        for (i in 0 until rows) {
            for (j in 0 until columns) {
                if (i * columns + j == childNum) {
                    position[0] = i //行
                    position[1] = j //列
                    break
                }
            }
        }
        return position
    }

    private fun layoutChildrenView() {
        if (urlList.isNullOrEmpty()) {
            return
        }
        val childrenCount = urlList?.size ?: 0
        for (i in 0 until childrenCount) {
            val position = findPosition(i)
            val left = (singleWidth + gap) * position[1] + paddingLeft
            val top = (singleHeight + gap) * position[0] + paddingTop
            val right = left + singleWidth
            val bottom = top + singleHeight
            val childrenView = getChildAt(i) as ImageView
            if (childrenCount == 1) {
                //只有一张图片
                childrenView.scaleType = ImageView.ScaleType.FIT_CENTER
            } else {
                childrenView.scaleType = ImageView.ScaleType.CENTER_CROP
            }
            urlList?.let { urlList ->
                childrenView.setOnClickListener {
                    ImageShowUtil.startBigImgView(
                        this,
                        childrenView,
                        urlList,
                        i,
                        userAgent = userAgent,
                    )
                }
            }
            childrenView.layout(left, top, right, bottom)
        }
    }


    private fun generateChildrenLayout(length: Int) {
        if (length <= 3) {
            rows = 1
            columns = length
        } else if (length <= 6) {
            rows = 2
            columns = 3
            if (length == 4) {
                columns = 2
            }
        } else {
            rows = 3
            columns = 3
        }
    }

    fun getImageViews(): List<ImageView> {
        val imageViews = mutableListOf<ImageView>()
        for (i in 0 until childCount) {
            val imageView = getChildAt(i)
            if (imageView is ImageView) {
                imageViews.add(imageView)
            }
        }
        return imageViews
    }

    fun getImageViewAt(position: Int) = getChildAt(position) as? ImageView

    fun setUrlList(urlList: List<String>?) {
        if (urlList != null) {
            val normalized = urlList.map { url ->
                val originalUrl = url.replace(SUFFIX_THUMBNAIL, EMPTY_STRING).http2https
                if (originalUrl.isGifUrl) originalUrl else url.http2https
            }
            val shouldDim = CookieUtil.isDarkMode && CookieUtil.imageFilter
            if (normalized == this.urlList && childCount == normalized.size) {
                if (shouldDim != lastAppliedDimFilter ||
                    colorPrimaryContainer != lastPrimaryContainer ||
                    colorOnPrimaryContainer != lastOnPrimaryContainer
                ) {
                    lastAppliedDimFilter = shouldDim
                    lastPrimaryContainer = colorPrimaryContainer
                    lastOnPrimaryContainer = colorOnPrimaryContainer
                    for (i in 0 until childCount) {
                        val child = getChildAt(i) as? BadgedImageView ?: continue
                        val replace = normalized[i].replace(SUFFIX_THUMBNAIL, EMPTY_STRING)
                        child.colorPrimaryContainer = colorPrimaryContainer
                        child.colorOnPrimaryContainer = colorOnPrimaryContainer
                        if (!replace.isGifUrl && shouldDim) {
                            child.setColorFilter(Color.parseColor("#2D000000"), android.graphics.PorterDuff.Mode.SRC_ATOP)
                        } else {
                            child.clearColorFilter()
                        }
                        child.invalidate()
                    }
                }
                return
            }
            this.urlList = normalized
            lastAppliedDimFilter = shouldDim
            lastPrimaryContainer = colorPrimaryContainer
            lastOnPrimaryContainer = colorOnPrimaryContainer
            generateChildrenLayout(normalized.size)
            removeAllViews()

            this.urlList?.forEach {
                val replace = it.replace(SUFFIX_THUMBNAIL, EMPTY_STRING)
                val isGif = replace.isGifUrl
                val imageView = BadgedImageView(context)
                imageView.apply {
                    colorPrimaryContainer = this@NineGridImageView.colorPrimaryContainer
                    colorOnPrimaryContainer = this@NineGridImageView.colorOnPrimaryContainer
                    setCornerRadius(12.dp)
                    setBorderWidth(1.dp)
                    setPadding(1.dp)
                    setBorderColor(context.getColor(R.color.image_stroke))
                    background =
                        AppCompatResources.getDrawable(context, R.drawable.round_corners_12)
                    foreground =
                        AppCompatResources.getDrawable(context, R.drawable.selector_bg_12_trans)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    val imageLp = getImageLp(replace)
                    imgWidth = imageLp.first
                    imgHeight = imageLp.second
                    val mediaHint = replace.coolApkRichMediaHint()
                    val isLongImage = imgHeight > imgWidth * 22f / 9f
                    when (mediaHint) {
                        RichMediaHint.LIVE_PHOTO -> {
                            AppCompatResources.getDrawable(
                                context,
                                MediaR.drawable.ic_live_photo_badge,
                            )
                                ?.let { setBadge(it, 24.dp, 24.dp) }
                        }
                        RichMediaHint.ULTRA_HDR -> {
                            setBadge("HDR")
                            if (isLongImage) setTopStartBadge("长图")
                        }
                        RichMediaHint.NONE -> when {
                            isGif -> setBadge("GIF")
                            isLongImage -> setBadge("长图")
                            else -> Unit
                        }
                    }
                }
                addView(imageView, generateDefaultLayoutParams())
                if (!isGif && CookieUtil.isDarkMode && CookieUtil.imageFilter) {
                    imageView.setColorFilter(Color.parseColor("#2D000000"), android.graphics.PorterDuff.Mode.SRC_ATOP)
                } else {
                    imageView.clearColorFilter()
                }

                imageView.load(it) {
                    memoryCachePolicy(CachePolicy.ENABLED)
                    diskCachePolicy(CachePolicy.ENABLED)
                    memoryCacheKey(it)
                    diskCacheKey(it)
                    crossfade(200)
                    if (isGif) {
                        decoderFactory(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                ImageDecoderDecoder.Factory()
                            } else {
                                GifDecoder.Factory()
                            },
                        )
                    }
                    addHeader("User-Agent", userAgent)
                }
            }
        }
    }

}
