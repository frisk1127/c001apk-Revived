package net.mikaelzero.mojito.impl;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

public class LoadingView extends View {
    private static final long SHOW_DELAY_MS = 120L;
    private static final float PROGRESS_LERP_SPEED = 10f;

    private Paint mPaint;
    private Paint trackPaint;
    private Paint circleBgPaint;
    private final RectF mRectF = new RectF();
    private float mStrokeWidth;

    private boolean isLoading = false;
    private boolean isIndeterminate = true;
    private float mTargetProgress = 0f;
    private float mAnimatedProgress = 0f;
    private float mRotationDeg = 0f;
    private long mLastFrameTimeMs = 0L;
    private View hostContainer;

    private final Runnable delayedShowRunnable = () -> {
        if (!isLoading) {
            return;
        }
        revealNow();
    };

    public LoadingView(Context context) {
        this(context, null);
    }

    public LoadingView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public LoadingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    private void initView() {
        if (!(getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            FrameLayout.LayoutParams layoutParams =
                    new FrameLayout.LayoutParams(
                            dip2Px(getContext(), 48),
                            dip2Px(getContext(), 48),
                            Gravity.CENTER);
            setLayoutParams(layoutParams);
        }

        mStrokeWidth = dip2Px(getContext(), 3.2f);

        mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mPaint.setStrokeWidth(mStrokeWidth);
        mPaint.setColor(Color.WHITE);

        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(mStrokeWidth);
        trackPaint.setColor(Color.argb(64, 255, 255, 255));

        circleBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circleBgPaint.setStyle(Paint.Style.FILL);
        circleBgPaint.setColor(Color.argb(115, 18, 18, 18));
    }

    public void setHostContainer(View hostContainer) {
        this.hostContainer = hostContainer;
    }

    public void startLoading() {
        removeCallbacks(delayedShowRunnable);
        animate().cancel();
        isLoading = true;
        isIndeterminate = true;
        mTargetProgress = 0f;
        mAnimatedProgress = 0f;
        mLastFrameTimeMs = SystemClock.uptimeMillis();
        // Delay reveal briefly so fast/cached images never flash a spinner.
        postDelayed(delayedShowRunnable, SHOW_DELAY_MS);
    }

    private void revealNow() {
        if (hostContainer != null && hostContainer.getVisibility() != VISIBLE) {
            hostContainer.setVisibility(VISIBLE);
        }
        if (getVisibility() != VISIBLE) {
            setVisibility(VISIBLE);
            setAlpha(0f);
            setScaleX(0.9f);
            setScaleY(0.9f);
            animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(180L)
                    .start();
        }
        mLastFrameTimeMs = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) {
            return;
        }
        float centerX = width / 2f;
        float centerY = height / 2f;
        float bgRadius = Math.min(width, height) / 2f;
        float arcRadius = bgRadius - dip2Px(getContext(), 9f);

        canvas.drawCircle(centerX, centerY, bgRadius, circleBgPaint);
        canvas.drawCircle(centerX, centerY, arcRadius, trackPaint);
        mRectF.set(centerX - arcRadius, centerY - arcRadius, centerX + arcRadius, centerY + arcRadius);

        long now = SystemClock.uptimeMillis();
        float dtSec = mLastFrameTimeMs == 0L ? 0.016f : Math.min(0.05f, Math.max(0f, (now - mLastFrameTimeMs) / 1000f));
        mLastFrameTimeMs = now;

        boolean keepAnimating = false;
        if (isIndeterminate) {
            mRotationDeg = (mRotationDeg + dtSec * 300f) % 360f;
            float wave = (float) (0.5 - 0.5 * Math.cos(Math.toRadians(mRotationDeg * 1.5f)));
            float sweep = 55f + wave * 155f;
            canvas.drawArc(mRectF, mRotationDeg - 90f, sweep, false, mPaint);
            keepAnimating = isLoading && getVisibility() == VISIBLE;
        } else {
            float diff = mTargetProgress - mAnimatedProgress;
            if (Math.abs(diff) > 0.002f) {
                float step = 1f - (float) Math.exp(-PROGRESS_LERP_SPEED * dtSec);
                mAnimatedProgress += diff * step;
                keepAnimating = true;
            } else {
                mAnimatedProgress = mTargetProgress;
            }
            float sweepAngle = Math.max(8f, mAnimatedProgress * 360f);
            canvas.drawArc(mRectF, -90f, sweepAngle, false, mPaint);
        }

        if (keepAnimating) {
            postInvalidateOnAnimation();
        }
    }

    public void setProgress(double progress) {
        if (!isLoading) {
            isLoading = true;
            mLastFrameTimeMs = SystemClock.uptimeMillis();
        }
        float targetProgress = (float) (progress / 100f);
        if (targetProgress < 0f) {
            isIndeterminate = true;
            if (getVisibility() == VISIBLE) {
                postInvalidateOnAnimation();
            }
            return;
        }
        if (targetProgress > 1f) {
            targetProgress = 1f;
        }
        isIndeterminate = false;
        if (targetProgress > mTargetProgress) {
            mTargetProgress = targetProgress;
        }
        if (getVisibility() == VISIBLE) {
            postInvalidateOnAnimation();
        }
    }

    public void loadCompleted() {
        removeCallbacks(delayedShowRunnable);
        isLoading = false;
        if (getVisibility() != VISIBLE) {
            if (hostContainer != null) {
                hostContainer.setVisibility(GONE);
            }
            return;
        }
        if (!isIndeterminate) {
            mTargetProgress = 1f;
            mAnimatedProgress = 1f;
            invalidate();
        }
        animate().cancel();
        animate()
                .alpha(0f)
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(160L)
                .withEndAction(() -> {
                    setVisibility(GONE);
                    setAlpha(1f);
                    setScaleX(1f);
                    setScaleY(1f);
                    if (hostContainer != null) {
                        hostContainer.setVisibility(GONE);
                    }
                })
                .start();
    }

    public void loadFaild() {
        loadCompleted();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(delayedShowRunnable);
        animate().cancel();
        isLoading = false;
        super.onDetachedFromWindow();
    }

    public void setOutsideCircleColor(int color) {
        trackPaint.setColor(color);
    }

    public void setInsideCircleColor(int color) {
        mPaint.setColor(color);
    }

    public void setTargetView(View target) {
        if (getParent() != null) {
            ((ViewGroup) getParent()).removeView(this);
        }

        if (target == null) {
            return;
        }

        if (target.getParent() instanceof FrameLayout) {
            ((FrameLayout) target.getParent()).addView(this);
        } else if (target.getParent() instanceof ViewGroup) {
            ViewGroup parentContainer = (ViewGroup) target.getParent();
            int groupIndex = parentContainer.indexOfChild(target);
            parentContainer.removeView(target);

            FrameLayout badgeContainer = new FrameLayout(getContext());
            ViewGroup.LayoutParams parentLayoutParams = target.getLayoutParams();

            badgeContainer.setLayoutParams(parentLayoutParams);
            target.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            parentContainer.addView(badgeContainer, groupIndex, parentLayoutParams);
            badgeContainer.addView(target);
            badgeContainer.addView(this);
        }
    }

    public static int dip2Px(Context context, float dip) {
        return (int) (dip * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
