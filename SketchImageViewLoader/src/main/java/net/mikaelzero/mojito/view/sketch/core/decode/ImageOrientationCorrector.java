/*
 * Copyright (C) 2019 Peng fei Pan <panpfpanpf@outlook.me>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.mikaelzero.mojito.view.sketch.core.decode;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Gainmap;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.exifinterface.media.ExifInterface;

import net.mikaelzero.mojito.view.sketch.core.cache.BitmapPool;
import net.mikaelzero.mojito.view.sketch.core.datasource.DataSource;
import net.mikaelzero.mojito.view.sketch.core.util.SketchUtils;

import java.io.IOException;
import java.io.InputStream;


/**
 * 图片方向纠正器，可让原本被旋转了的图片以正常方向显示
 */
public class ImageOrientationCorrector {

    public static final int PAINT_FLAGS = Paint.DITHER_FLAG | Paint.FILTER_BITMAP_FLAG;

    @NonNull
    public static String toName(int exifOrientation) {
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return "ROTATE_90";
            case ExifInterface.ORIENTATION_TRANSPOSE:
                return "TRANSPOSE";
            case ExifInterface.ORIENTATION_ROTATE_180:
                return "ROTATE_180";
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                return "FLIP_VERTICAL";
            case ExifInterface.ORIENTATION_ROTATE_270:
                return "ROTATE_270";
            case ExifInterface.ORIENTATION_TRANSVERSE:
                return "TRANSVERSE";
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                return "FLIP_HORIZONTAL";
            case ExifInterface.ORIENTATION_UNDEFINED:
                return "UNDEFINED";
            case ExifInterface.ORIENTATION_NORMAL:
                return "NORMAL";
            default:
                return String.valueOf(exifOrientation);
        }
    }

    public static int getExifOrientationDegrees(int exifOrientation) {
        final int degreesToRotate;
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_TRANSPOSE:
            case ExifInterface.ORIENTATION_ROTATE_90:
                degreesToRotate = 90;
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                degreesToRotate = 180;
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
            case ExifInterface.ORIENTATION_ROTATE_270:
                degreesToRotate = 270;
                break;
            default:
                degreesToRotate = 0;

        }
        return degreesToRotate;
    }

    @SuppressWarnings("unused")
    public static int getExifOrientationTranslation(int exifOrientation) {
        int translation;
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
            case ExifInterface.ORIENTATION_TRANSPOSE:
            case ExifInterface.ORIENTATION_TRANSVERSE:
                translation = -1;
                break;
            default:
                translation = 1;
        }
        return translation;
    }

    public static void initializeMatrixForExifRotation(int exifOrientation, Matrix matrix) {
        switch (exifOrientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                matrix.setRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                matrix.setRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                matrix.setRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.setScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                matrix.setRotate(90);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.setRotate(180);
                matrix.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                matrix.setRotate(270);
                matrix.postScale(-1, 1);
                break;
            default:
                // Do nothing.
        }
    }

    /**
     * 根据mimeType判断该类型的图片是否需要通过ExifInterface手动旋转。
     * Android 9+ 上 BitmapFactory 对 HEIF/HEIC/AVIF 已内置应用 EXIF 旋转，不能再次手动旋转。
     */
    public boolean support(@Nullable String mimeType) {
        if (mimeType == null) {
            return true;
        }
        String lower = mimeType.toLowerCase(java.util.Locale.US);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && (lower.equals("image/heif") || lower.equals("image/heic") || lower.equals("image/avif"))) {
            return false;
        }
        return ImageType.JPEG.getMimeType().equalsIgnoreCase(lower)
                || ImageType.WEBP.getMimeType().equalsIgnoreCase(lower);
    }

    /**
     * 根据exifOrientation判断图片是否被旋转了
     *
     * @param exifOrientation from exif info
     * @return true：已旋转
     */
    public boolean hasRotate(int exifOrientation) {
        return exifOrientation != ExifInterface.ORIENTATION_UNDEFINED && exifOrientation != ExifInterface.ORIENTATION_NORMAL;
    }

    /**
     * 读取图片方向
     *
     * @param inputStream 文件输入流
     * @return exif 保存的原始方向
     */
    public int readExifOrientation(@NonNull InputStream inputStream) throws IOException {
        ExifInterface ExifInterface = new ExifInterface(inputStream);
        return ExifInterface.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);
    }

    /**
     * 读取图片方向
     *
     * @param mimeType    图片的类型，某些类型不支持读取旋转角度，需要过滤掉，免得浪费精力
     * @param inputStream 输入流
     * @return exif 保存的原始方向
     */
    public int readExifOrientation(@Nullable String mimeType, @NonNull InputStream inputStream) throws IOException {
        if (!support(mimeType)) {
            return ExifInterface.ORIENTATION_UNDEFINED;
        }

        return readExifOrientation(inputStream);
    }

    /**
     * 读取图片方向
     *
     * @param mimeType   图片的类型，某些类型不支持读取旋转角度，需要过滤掉，免得浪费精力
     * @param dataSource DataSource
     * @return exif 保存的原始方向
     */
    public int readExifOrientation(@Nullable String mimeType, @NonNull DataSource dataSource) {
        if (!support(mimeType)) {
            return ExifInterface.ORIENTATION_UNDEFINED;
        }

        InputStream inputStream = null;
        try {
            inputStream = dataSource.getInputStream();
            ExifInterface exifInterface = new ExifInterface(inputStream);
            int orientation = exifInterface.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_UNDEFINED
            );
            if (!hasRotate(orientation)) {
                return orientation;
            }
            // Android 10+ may auto-orient WebP in BitmapFactory; avoid double-rotating if bounds are already swapped.
            if (ImageType.WEBP.getMimeType().equalsIgnoreCase(mimeType)
                    && (orientation == ExifInterface.ORIENTATION_ROTATE_90
                    || orientation == ExifInterface.ORIENTATION_ROTATE_270
                    || orientation == ExifInterface.ORIENTATION_TRANSPOSE
                    || orientation == ExifInterface.ORIENTATION_TRANSVERSE)) {
                int exifW = exifInterface.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0);
                int exifH = exifInterface.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0);
                if (exifW <= 0 || exifH <= 0) {
                    exifW = exifInterface.getAttributeInt(ExifInterface.TAG_PIXEL_X_DIMENSION, 0);
                    exifH = exifInterface.getAttributeInt(ExifInterface.TAG_PIXEL_Y_DIMENSION, 0);
                }
                if (exifW > 0 && exifH > 0 && exifW != exifH) {
                    InputStream boundStream = null;
                    try {
                        boundStream = dataSource.getInputStream();
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inJustDecodeBounds = true;
                        BitmapFactory.decodeStream(boundStream, null, opts);
                        if (opts.outWidth > 0 && opts.outHeight > 0 && opts.outWidth != opts.outHeight) {
                            boolean exifLandscape = exifW > exifH;
                            boolean decodedLandscape = opts.outWidth > opts.outHeight;
                            if (exifLandscape != decodedLandscape) {
                                return ExifInterface.ORIENTATION_UNDEFINED;
                            }
                        }
                    } finally {
                        SketchUtils.close(boundStream);
                    }
                }
            }
            return orientation;
        } catch (IOException e) {
            e.printStackTrace();
            return ExifInterface.ORIENTATION_UNDEFINED;
        } finally {
            SketchUtils.close(inputStream);
        }
    }

    /**
     * 根据图片方向旋转图片
     *
     * @param exifOrientation 图片方向
     */
    @Nullable
    public Bitmap rotate(@NonNull Bitmap bitmap, int exifOrientation, @NonNull BitmapPool bitmapPool) {
        if (!hasRotate(exifOrientation)) {
            return null;
        }

        Matrix matrix = new Matrix();
        initializeMatrixForExifRotation(exifOrientation, matrix);

        if (Build.VERSION.SDK_INT >= 34 && bitmap.hasGainmap()) {
            return Api34Impl.rotate(bitmap, matrix);
        }

        // 根据旋转角度计算新的图片的尺寸
        RectF newRect = new RectF(0, 0, bitmap.getWidth(), bitmap.getHeight());
        matrix.mapRect(newRect);
        int newWidth = (int) newRect.width();
        int newHeight = (int) newRect.height();

        // 角度不能整除90°时新图片会是斜的，因此要支持透明度，这样倾斜导致露出的部分就不会是黑的
        int degrees = getExifOrientationDegrees(exifOrientation);
        Bitmap.Config config = bitmap.getConfig();
        if (degrees % 90 != 0 && config != Bitmap.Config.ARGB_8888) {
            config = Bitmap.Config.ARGB_8888;
        }

        Bitmap result = bitmapPool.getOrMake(newWidth, newHeight, config);

        matrix.postTranslate(-newRect.left, -newRect.top);

        final Canvas canvas = new Canvas(result);
        final Paint paint = new Paint(PAINT_FLAGS);
        canvas.drawBitmap(bitmap, matrix, paint);

        return result;
    }

    @RequiresApi(34)
    private static class Api34Impl {
        static Bitmap rotate(Bitmap source, Matrix matrix) {
            Bitmap result = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
            // Android 15+ transforms gainmaps in createBitmap; Android 14 needs an explicit copy.
            if (!result.hasGainmap()) {
                result.setGainmap(rotateGainmap(source.getGainmap(), matrix));
            }
            return result;
        }

        private static Gainmap rotateGainmap(Gainmap source, Matrix matrix) {
            Bitmap contents = source.getGainmapContents();
            Gainmap result = new Gainmap(Bitmap.createBitmap(contents, 0, 0,
                    contents.getWidth(), contents.getHeight(), matrix, true));
            float[] values = source.getRatioMin();
            result.setRatioMin(values[0], values[1], values[2]);
            values = source.getRatioMax();
            result.setRatioMax(values[0], values[1], values[2]);
            values = source.getGamma();
            result.setGamma(values[0], values[1], values[2]);
            values = source.getEpsilonSdr();
            result.setEpsilonSdr(values[0], values[1], values[2]);
            values = source.getEpsilonHdr();
            result.setEpsilonHdr(values[0], values[1], values[2]);
            result.setDisplayRatioForFullHdr(source.getDisplayRatioForFullHdr());
            result.setMinDisplayRatioForHdrTransition(source.getMinDisplayRatioForHdrTransition());
            return result;
        }
    }

    /**
     * 根据旋转角度计算新图片旋转后的尺寸
     *
     * @param exifOrientation 图片方向
     */
    public void rotateSize(@NonNull ImageAttrs imageAttrs, int exifOrientation) {
        if (!hasRotate(exifOrientation)) {
            return;
        }

        Matrix matrix = new Matrix();
        initializeMatrixForExifRotation(exifOrientation, matrix);
        RectF newRect = new RectF(0, 0, imageAttrs.getWidth(), imageAttrs.getHeight());
        matrix.mapRect(newRect);

        imageAttrs.resetSize((int) newRect.width(), (int) newRect.height());
    }

    /**
     * 根据旋转角度计算新图片旋转后的尺寸
     *
     * @param exifOrientation 图片方向
     */
    public void rotateSize(@NonNull BitmapFactory.Options options, int exifOrientation) {
        if (!hasRotate(exifOrientation)) {
            return;
        }

        Matrix matrix = new Matrix();
        initializeMatrixForExifRotation(exifOrientation, matrix);
        RectF newRect = new RectF(0, 0, options.outWidth, options.outHeight);
        matrix.mapRect(newRect);

        options.outWidth = (int) newRect.width();
        options.outHeight = (int) newRect.height();
    }

    /**
     * 根据旋转角度计算新图片旋转后的尺寸
     *
     * @param exifOrientation 图片方向
     */
    public void rotateSize(@NonNull Point size, int exifOrientation) {
        if (!hasRotate(exifOrientation)) {
            return;
        }

        Matrix matrix = new Matrix();
        initializeMatrixForExifRotation(exifOrientation, matrix);
        RectF newRect = new RectF(0, 0, size.x, size.y);
        matrix.mapRect(newRect);

        size.x = (int) newRect.width();
        size.y = (int) newRect.height();
    }

    /**
     * 根据图片方向恢复被旋转前的尺寸
     *
     * @param exifOrientation 图片方向
     */
    public void reverseRotate(@NonNull Rect srcRect, int imageWidth, int imageHeight, int exifOrientation) {
        if (!hasRotate(exifOrientation)) {
            return;
        }

        int rotateDegrees = 360 - getExifOrientationDegrees(exifOrientation);
        if (rotateDegrees == 90) {
            int top = srcRect.top;
            srcRect.top = srcRect.left;
            srcRect.left = imageHeight - srcRect.bottom;
            srcRect.bottom = srcRect.right;
            srcRect.right = imageHeight - top;
        } else if (rotateDegrees == 180) {
            int left = srcRect.left, top = srcRect.top;
            srcRect.left = imageWidth - srcRect.right;
            srcRect.right = imageWidth - left;
            srcRect.top = imageHeight - srcRect.bottom;
            srcRect.bottom = imageHeight - top;
        } else if (rotateDegrees == 270) {
            int left = srcRect.left;
            srcRect.left = srcRect.top;
            srcRect.top = imageWidth - srcRect.right;
            srcRect.right = srcRect.bottom;
            srcRect.bottom = imageWidth - left;
        }
    }

    @NonNull
    @Override
    public String toString() {
        return "ImageOrientationCorrector";
    }
}
