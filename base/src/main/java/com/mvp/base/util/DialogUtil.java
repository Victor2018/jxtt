package com.mvp.base.util;/**
 * Created by fengyin on 7/14/16.
 */

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;

import com.mvp.base.listener.ISelectItemListener;
import com.mvp.base.widget.LoadingDialog;
import com.mvp.base.widget.SelectItemDialog;

import java.util.List;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-14 16:58
 * @package com.ccb.svca.util
 * @description DialogUtil
 * @params
 */
public class DialogUtil {
    /**
     *
     * @param msg
     * @return
     */
    public static Dialog createLoadingDialog(Context context, String msg){
        LoadingDialog.Builder builder = new LoadingDialog.Builder(context);
        builder.setMessage(msg);
        return builder.create();
    }

    /**
     * 显示选择item的dialog
     *
     * @param context
     * @param list
     * @param listener
     * @param cancelOutSide
     */
    public static void showSelectItemDialog(final Context context,
                                            String title, List<String> list, boolean cancelOutSide,
                                            ISelectItemListener listener) {
        if (context == null)
            return;

        SelectItemDialog selectItemDialog = new SelectItemDialog(context,
                listener);
        selectItemDialog.setListItem(list);
        if (!TextUtils.isEmpty(title))
            selectItemDialog.setTitle(title);
        selectItemDialog.setCanceledOnTouchOutside(cancelOutSide);
        selectItemDialog.show();
    }



}
