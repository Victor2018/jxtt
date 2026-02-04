package com.mvp.base.util;/**
 * Created by fengyin on 7/11/16.
 */

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-11 10:28
 * @package com.ccb.svca.base.util
 * @description This is view util class.
 * @params
 */
public class ViewUtil {

    /**
     * Convert pix to dip.
     *
     * @param displayMetrics
     * @param sizeInPixels
     * @return
     */
    public static int convertToDip(DisplayMetrics displayMetrics, int sizeInPixels) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, sizeInPixels, displayMetrics);
    }

    /**
     * Convert dip to pix.
     *
     * @param density
     * @param sizeInDips
     * @return
     */
    public static int convertToPix(float density, int sizeInDips) {
        float size = sizeInDips * density;
        return (int) size;
    }

    /**
     * Find view by id in Activity.
     *
     * @param activity
     * @param id
     * @param <T>
     * @return
     */
    public static <T extends View> T findViewById(Activity activity, int id) {
        T view = null;
        View genericView = activity.findViewById(id);
        view = (T) genericView;
        return view;
    }

    /**
     * Find view by id in View.
     *
     * @param parentView
     * @param id
     * @param <T>
     * @return
     */
    public static <T extends View> T findViewById(View parentView, int id) {
        T view = null;
        View genericView = parentView.findViewById(id);
        view = (T) genericView;
        return view;
    }

    /**
     * Get text in textview.
     *
     * @param view textview.
     * @return
     */
    public static String getText(TextView view) {
        return view == null ? "" : view.getText().toString().trim();
    }

    public static int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
    }

    public static int getScreenHeight(Context c) {
        WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        return size.y;
    }

    public static int getScreenWidth(Context c) {
        WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);
        return size.x;
    }

    public static Bitmap convertViewToBitmap(View view) {
        view.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.buildDrawingCache();
        Bitmap bitmap = view.getDrawingCache();
        return bitmap;
    }
}
