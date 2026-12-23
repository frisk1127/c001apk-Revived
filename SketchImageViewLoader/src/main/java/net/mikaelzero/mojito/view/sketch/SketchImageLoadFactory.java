package net.mikaelzero.mojito.view.sketch;

import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.View;

import net.mikaelzero.mojito.interfaces.ImageViewLoadFactory;
import net.mikaelzero.mojito.loader.ContentLoader;
import net.mikaelzero.mojito.view.sketch.core.Sketch;
import net.mikaelzero.mojito.view.sketch.core.SketchImageView;
import net.mikaelzero.mojito.view.sketch.core.display.DefaultImageDisplayer;
import net.mikaelzero.mojito.view.sketch.core.state.OldStateImage;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.WeakHashMap;


public class SketchImageLoadFactory implements ImageViewLoadFactory {
    private final WeakHashMap<View, String> lastLoadedKeys = new WeakHashMap<>();

    @Override
    public void loadSillContent(@NotNull View view, @NotNull Uri uri) {
        if (view instanceof SketchImageView) {
            SketchImageView sketchView = (SketchImageView) view;
            String path = uri.getPath();
            if (path == null) {
                return;
            }
            File file = new File(path);
            String fileKey = file.getAbsolutePath() + ":" + file.length();
            if (fileKey.equals(lastLoadedKeys.get(sketchView)) && sketchView.getDrawable() != null) {
                return;
            }
            lastLoadedKeys.put(sketchView, fileKey);

            Drawable current = sketchView.getDrawable();
            // Source files are already managed in Mojito's disk cache; skip duplicating processed copies in Sketch disk cache.
            sketchView.getOptions().setCacheProcessedImageInDisk(false);
            net.mikaelzero.mojito.view.sketch.core.request.DisplayHelper helper =
                    Sketch.with(view.getContext()).display(path, sketchView);

            // Keep current thumbnail or preview bitmap visible while decoding HD image to avoid black flashes.
            if (current != null && !(current instanceof pl.droidsonroids.gif.GifDrawable)) {
                helper.loadingImage(new OldStateImage());
            }
            helper.displayer(new DefaultImageDisplayer());
            helper.commit();
        }
    }

    @Override
    public void loadContentFail(@NotNull View view, int drawableResId) {
        if (view instanceof SketchImageView) {
            lastLoadedKeys.remove(view);
            ((SketchImageView) view).displayResourceImage(drawableResId);
        }
    }

    @NotNull
    @Override
    public ContentLoader newContentLoader() {
        return new SketchContentLoaderImpl();
    }
}
