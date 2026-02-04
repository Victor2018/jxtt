package com.mvp.base.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.R;
import com.mvp.base.util.Logger;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (16/8/15)
 */
public class CustomerTipsLayout extends LinearLayout {


    public CustomerTipsLayout(Context context) {
        super(context);
    }

    public CustomerTipsLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CustomerTipsLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * Helper class for creating a dialog
     */
    public static class Builder {

        private Context context;
        private String title;
        private String[] contents;
        private CustomerTipsLayout linearLayout;

        public Builder(Context context) {
            this.context = context;
        }

        /**
         * Set the Dialog message from String
         *
         * @return
         */
        public Builder setContents(String[] contents) {
            this.contents = contents;
            return this;
        }

        /**
         * Set the Dialog title from String
         *
         * @param title
         * @return
         */
        public Builder setTitle(String title) {
            this.title = title;
            return this;
        }

        public CustomerTipsLayout create() {
            linearLayout = new CustomerTipsLayout(context);
            linearLayout.setOrientation(VERTICAL);
            createTitle();
            createContent();
            return linearLayout;
        }

        public void createTitle(){
            TextView titleText = new TextView(context);
            LayoutParams layoutParams = new LayoutParams(LayoutParams.WRAP_CONTENT,
                    LayoutParams.WRAP_CONTENT);
            layoutParams.bottomMargin = 10;
            titleText.setLayoutParams(layoutParams);
            titleText.setText(title);
            titleText.setTextColor(context.getResources().getColor(R.color.customer_title_color));
            linearLayout.addView(titleText);
        }

        private void createContent(){
            LayoutParams layoutParams = new LayoutParams(LayoutParams.WRAP_CONTENT,
                    LayoutParams.WRAP_CONTENT);
            Logger.getInstance().Logi("contents->" + contents.length);

            for (String s : contents) {
                LinearLayout contentLayout = new LinearLayout(context);
                LayoutParams contentLayoutParams = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                contentLayout.setLayoutParams(contentLayoutParams);
                contentLayout.setOrientation(HORIZONTAL);
                Logger.getInstance().Logi("contents->" + s);
                if (contents.length > 1) {
                    layoutParams.leftMargin = 10;
                    layoutParams.rightMargin = 10;
                    TextView pointText = new TextView(context);
                    LayoutParams pointLayoutParams = new LayoutParams(LayoutParams.WRAP_CONTENT,
                            LayoutParams.MATCH_PARENT);
                    pointLayoutParams.leftMargin = 10;
                    pointLayoutParams.rightMargin = 10;
                    pointLayoutParams.topMargin = 13;
                    pointText.setText("●");
                    pointText.setGravity(Gravity.CENTER_HORIZONTAL|Gravity.TOP);
                    pointText.setTextSize(8f);
                    pointLayoutParams.gravity = Gravity.CENTER_HORIZONTAL|Gravity.TOP;
                    pointText.setLayoutParams(pointLayoutParams);
                    pointText.setTextColor(context.getResources().getColor(R.color.customer_content_color));
                    contentLayout.addView(pointText);
                }

                TextView contentText = new TextView(context);
                contentText.setLayoutParams(layoutParams);
                contentText.setLineSpacing(1.2f,1.2f);
                contentText.setText(s);
                contentText.setTextColor(context.getResources().getColor(R.color.customer_content_color));
                contentLayout.addView(contentText);
                linearLayout.addView(contentLayout);
            }
//            Logger.getInstance().Logi("inflaterLayout->" + inflaterLayout.getChildCount());
        }
    }
}
