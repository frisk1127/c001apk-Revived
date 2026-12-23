package net.mikaelzero.mojito.impl;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import net.mikaelzero.mojito.interfaces.IProgress;

/**
 * Created by mikaelzero.
 * Date:  2018/10/17
 * 进度加载
 */
public class DefaultPercentProgress implements IProgress {
    private LoadingView loadingView;
    private FrameLayout parentContainer;

    @Override
    public void attach(int position, FrameLayout parent) {
        if (parent == null) {
            return;
        }
        this.parentContainer = parent;
        Context context = parent.getContext();
        int progressSize = LoadingView.dip2Px(context, 48);
        FrameLayout.LayoutParams progressLp = new FrameLayout.LayoutParams(progressSize, progressSize);
        progressLp.gravity = Gravity.CENTER;
        loadingView = new LoadingView(context);
        loadingView.setLayoutParams(progressLp);
        loadingView.setHostContainer(parent);
        loadingView.setVisibility(View.GONE);
        parent.addView(loadingView);
    }

    @Override
    public void onStart(int position) {
        if (loadingView != null) {
            loadingView.startLoading();
        }
    }

    @Override
    public void onProgress(int position, int progress) {
        if (loadingView != null) {
            loadingView.setProgress(progress);
        }
    }

    @Override
    public void onFinish(int position) {
        if (loadingView != null) {
            loadingView.loadCompleted();
        } else if (parentContainer != null) {
            parentContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public void onFailed(int position) {
        if (loadingView != null) {
            loadingView.loadFaild();
        } else if (parentContainer != null) {
            parentContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public View getProgressView(int position) {
        return loadingView;
    }
}
