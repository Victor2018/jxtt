package com.mvp.base.util;

import android.app.Activity;
import android.content.Context;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/6/29)
 */
public class SoftInputUtil {
    /**
     * 隐藏输入法
     *
     * @param content_et
     */
    public static void hideSoftInput(EditText content_et, Context context) {
        InputMethodManager imm = (InputMethodManager) context
                .getSystemService(context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(content_et.getWindowToken(), 0);
    }
    /**
     * 隐藏输入法
     * @param context
     */
    public static void hideSoftInput(Context context) {
        InputMethodManager imm = (InputMethodManager) context
                .getSystemService(context.INPUT_METHOD_SERVICE);
        if(imm != null) {
            imm.hideSoftInputFromWindow(((Activity) context).getWindow().getDecorView().getWindowToken(),  0);
        }
    }

    /**
     * 显示输入法（如果输入法在窗口上已经显示，则隐藏，反之则显示）
     *
     * @param content_et
     */
    public static void showSoftInput(EditText content_et, Context context) {
        InputMethodManager imm = (InputMethodManager) context
                .getSystemService(context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(content_et, InputMethodManager.SHOW_FORCED);
        content_et.setCursorVisible(true);
    }
}
