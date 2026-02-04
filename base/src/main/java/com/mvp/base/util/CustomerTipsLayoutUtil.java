package com.mvp.base.util;/**
 * Created by fengyin on 7/14/16.
 */

import android.content.Context;
import android.widget.LinearLayout;

import com.mvp.base.widget.CustomerTipsLayout;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-14 16:58
 * @package com.ccb.svca.util
 * @description DialogUtil
 * @params
 */
public class CustomerTipsLayoutUtil {

    public static LinearLayout createLinearLayout(Context context, String title, String[] contents){
        CustomerTipsLayout.Builder builder = new CustomerTipsLayout.Builder(context);
        builder.setTitle(title);
        builder.setContents(contents);
        return builder.create();
    }
}
