package cn.tfb.msshop.ttlibrary.common.view;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

public class MToast {

    private static Toast toast;
    private static TextView tv;

    public static void show(Context context,String msg){
        if (toast == null) {
            toast = new Toast(context.getApplicationContext());
            tv = createTextView(context.getApplicationContext());
            toast.setView(tv);
            toast.setGravity(Gravity.CENTER,0,0);
            toast.setDuration(Toast.LENGTH_SHORT);
        }
        tv.setText(msg);
        toast.show();
    }

    /**
     * 生成默认的 TextView 对象
     */
    private static TextView createTextView(Context context) {

        GradientDrawable drawable = new GradientDrawable();
        // 设置背景色
        drawable.setColor(0XCC000000);
        // 设置圆角大小
        drawable.setCornerRadius(dp2px(context,4));

        TextView textView = new TextView(context);
        textView.setId(android.R.id.message);
        textView.setTextColor(0XEEFFFFFF);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, sp2px(context, 14));
        textView.setPadding(dp2px(context, 24), dp2px(context, 16),
                dp2px(context, 24), dp2px(context, 16));
        textView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // setBackground API版本兼容
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            textView.setBackground(drawable);
        }else {
            textView.setBackgroundDrawable(drawable);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 设置 Z 轴阴影
            textView.setZ( 30);
        }
        return textView;
    }


    /**
     * dp转px
     *
     * @param context       上下文
     * @param dpValue       dp值
     * @return              px值
     */
    private static int dp2px(Context context, float dpValue) {
        final float scale = context.getResources().getDisplayMetrics().density;
        return (int) (dpValue * scale + 0.5f);
    }

    /**
     * sp转px
     *
     * @param context       上下文
     * @param spValue       sp值
     * @return              px值
     */
    private static int sp2px(Context context, float spValue) {
        final float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        return (int) (spValue * fontScale + 0.5f);
    }
}
