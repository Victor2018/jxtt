package cn.tfb.msshop.ttlibrary.util;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.BitmapTypeRequest;
import com.bumptech.glide.DrawableRequestBuilder;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.io.File;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.CircleImageView;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/6/14)
 */

public class GlideUtils {

    /**
     * 自适应宽度加载图片。保持图片的长宽比例不变，通过修改imageView的高度来完全显示图片。
     */
    public static void loadIntoUseFitWidth(Context context, final String imageUrl, int errorImageId, final ImageView imageView) {
        if (context == null || (context instanceof Activity && ((Activity) context).isFinishing())) {
            return;
        }
        Glide.with(context)
                .load(imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.SOURCE)
//                .listener(new RequestListener<String, GlideDrawable>() {
//                    @Override
//                    public boolean onException(Exception e, String model, Target<GlideDrawable> target, boolean isFirstResource) {
//                        return false;
//                    }
//
//                    @Override
//                    public boolean onResourceReady(GlideDrawable resource, String model, Target<GlideDrawable> target, boolean isFromMemoryCache, boolean isFirstResource) {
//                        if (imageView == null) {
//                            return false;
//                        }
//                        if (imageView.getScaleType() != ImageView.ScaleType.FIT_XY) {
//                            imageView.setScaleType(ImageView.ScaleType.FIT_XY);
//                        }
//                        ViewGroup.LayoutParams params = imageView.getLayoutParams();
//                        int vw = imageView.getWidth() - imageView.getPaddingLeft() - imageView.getPaddingRight();
//                        float scale = (float) vw / (float) resource.getIntrinsicWidth();
//                        int vh = Math.round(resource.getIntrinsicHeight() * scale);
//                        params.height = vh + imageView.getPaddingTop() + imageView.getPaddingBottom();
//                        imageView.setLayoutParams(params);
//                        return false;
//                    }
//                })
                .override(300, 300)
                .placeholder(errorImageId)
                .dontAnimate()
                .error(errorImageId)
                .transform(new GlideRoundTransform(context, context.getResources().getDimensionPixelSize(R.dimen.px1dp)))
                .into(imageView);
    }

    public static void loadRound(Context context, String url, int placeholder, int errImage, ImageView imageView) {
        if (context == null || (context instanceof Activity && ((Activity) context).isFinishing())) {
            return;
        }
        DrawableRequestBuilder drawableRequestBuilder = Glide.with(context).load(url);
        if (placeholder != 0) {
            drawableRequestBuilder.placeholder(placeholder);
        }
        if (errImage != 0) {
            drawableRequestBuilder.error(errImage);
        }
        drawableRequestBuilder.bitmapTransform(new GlideRoundCenterTransform(context));
        drawableRequestBuilder.dontAnimate();
//        imageView.setTag(null);//需要清空tag，否则报错
        drawableRequestBuilder.into(imageView);
    }

    public static void loadRound2(Context context, String url, int placeholder, int errImage, int radius,ImageView imageView) {
        if (context == null || (context instanceof Activity && ((Activity) context).isFinishing())) {
            return;
        }
        DrawableRequestBuilder drawableRequestBuilder = Glide.with(context).load(url);
        if (placeholder != 0) {
            drawableRequestBuilder.placeholder(placeholder);
        }
        if (errImage != 0) {
            drawableRequestBuilder.error(errImage);
        }
        drawableRequestBuilder.bitmapTransform(new GlideRoundCenterTransform(context,radius));
        drawableRequestBuilder.dontAnimate();
//        imageView.setTag(null);//需要清空tag，否则报错
        drawableRequestBuilder.into(imageView);
    }

    public static void load(Context context, String url, int defaultImage, ImageView imageView) {
        load(context, url, defaultImage, defaultImage, imageView);
    }

    public static void load(android.support.v4.app.Fragment context, String url, int defaultImage, ImageView imageView) {
        load(context, url, defaultImage, defaultImage, imageView);
    }

    public static void loadCircle(Context context, String url, int defaultImage, ImageView imageView) {
        loadCircle(context, url, defaultImage, defaultImage, imageView);
    }

    public static void loadCircle(Context context, String url, int placeholder, int errImage, ImageView imageView) {
        if (context == null || (context instanceof Activity && ((Activity) context).isFinishing())) {
            return;
        }
        DrawableRequestBuilder drawableRequestBuilder = Glide.with(context).load(url).bitmapTransform(new GlideCircleTransform(context));
        if (placeholder != 0) {
            drawableRequestBuilder.placeholder(placeholder);
        }
        if (errImage != 0) {
            drawableRequestBuilder.error(errImage);
        }
        if (imageView instanceof CircleImageView) {
            drawableRequestBuilder.bitmapTransform(new GlideCircleTransform(context));
        }
        drawableRequestBuilder.dontAnimate();
//        imageView.setTag(null);//需要清空tag，否则报错
        drawableRequestBuilder.into(imageView);
    }

    public static void load(Context context, String url, int placeholder, int errImage, ImageView imageView) {
        if (context == null || (context instanceof Activity && ((Activity) context).isFinishing())) {
            return;
        }
        DrawableRequestBuilder drawableRequestBuilder = Glide.with(context).load(url);
        if (placeholder != 0) {
            drawableRequestBuilder.placeholder(placeholder);
        }
        if (errImage != 0) {
            drawableRequestBuilder.error(errImage);
        }
        if (imageView instanceof CircleImageView) {
            drawableRequestBuilder.bitmapTransform(new GlideCircleTransform(context));
        }
        drawableRequestBuilder.dontAnimate();
//        imageView.setTag(null);//需要清空tag，否则报错
        drawableRequestBuilder.into(imageView);
    }

    public static void loadUri(Context context, final Uri imageUrl, int errorImageId, final ImageView imageView) {
        if (context == null) {
            return;
        }
        DrawableRequestBuilder drawableRequestBuilder = Glide.with(context).load(imageUrl);
        if (errorImageId != 0) {
            drawableRequestBuilder.placeholder(errorImageId);
            drawableRequestBuilder.error(errorImageId);
        }
//        drawableRequestBuilder.bitmapTransform(new GlideRoundCenterTransform(context.getApplicationContext()));
        drawableRequestBuilder.dontAnimate();
//        imageView.setTag(null);//需要清空tag，否则报错
        drawableRequestBuilder.into(imageView);
    }

    public static void load(android.support.v4.app.Fragment context, String url, int placeholder, int errImage, ImageView imageView) {
        if (context == null || (context instanceof android.support.v4.app.Fragment)) {
            return;
        }
        DrawableRequestBuilder drawableRequestBuilder = Glide.with(context).load(url);
        if (placeholder != 0) {
            drawableRequestBuilder.placeholder(placeholder);
        }
        if (errImage != 0) {
            drawableRequestBuilder.error(errImage);
        }
        if (imageView instanceof CircleImageView) {
            drawableRequestBuilder.bitmapTransform(new GlideCircleTransform(context.getContext()));
        }
        drawableRequestBuilder.dontAnimate();
//        imageView.setTag(null);//需要清空tag，否则报错
        drawableRequestBuilder.into(imageView);
    }

    public static DrawableRequestBuilder load(Context context, String path, int defaultImage) {
        DrawableRequestBuilder builder = Glide.with(context).load(path);
        builder.dontAnimate();
        if (defaultImage != 0) {
            builder.placeholder(defaultImage).error(defaultImage);
        }
        return builder;
    }

    public static DrawableRequestBuilder load(android.support.v4.app.Fragment context, String path, int defaultImage) {
        DrawableRequestBuilder builder = Glide.with(context).load(path);
        builder.dontAnimate();
        if (defaultImage != 0) {
            builder.placeholder(defaultImage).error(defaultImage);
        }
        return builder;
    }

    public static DrawableRequestBuilder load(Context context, String path) {
        return load(context, path, 0);
    }

    public static DrawableRequestBuilder load(Context context, File path, int defaultImage) {
        DrawableRequestBuilder builder = Glide.with(context).load(path);
        builder.dontAnimate();
        if (defaultImage != 0) {
            builder.placeholder(defaultImage).error(defaultImage);
        }
        return builder;
    }


    public static BitmapTypeRequest loadAsBitmap(android.support.v4.app.Fragment context, String path, int defaultImage) {
        BitmapTypeRequest builder = Glide.with(context).load(path).asBitmap();
        builder.dontAnimate();
        if (defaultImage != 0) {
            builder.placeholder(defaultImage).error(defaultImage);
        }
        return builder;
    }

    public static BitmapTypeRequest loadAsBitmap(Context context, String path, int defaultImage) {
        BitmapTypeRequest builder = Glide.with(context).load(path).asBitmap();
        builder.dontAnimate();
        if (defaultImage != 0) {
            builder.placeholder(defaultImage).error(defaultImage);
        }
        return builder;
    }

    public static BitmapTypeRequest loadAsBitmap(android.support.v4.app.Fragment context, String path) {
        return loadAsBitmap(context, path, 0);
    }

    public static BitmapTypeRequest loadAsBitmap(Context context, String path) {
        return loadAsBitmap(context, path, 0);
    }

    public static void load(Context context, String url, ImageView imageVIew) {
        load(context, url, 0, imageVIew);
    }

    public static void loadDefault(Context context, String url, ImageView imageVIew) {
        load(context, url, R.color.color_f7f7f7, imageVIew);
    }

}
