package cn.tfb.msshop.ttlibrary.videoediter.bubble.ui.bubble;

import android.content.Context;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;


/**
 * Created by hanszhli on 2017/6/21.
 * <p>
 * 创建 OperationView的工厂
 */

public class TCWordBubbleViewFactory {

    public static TCWordBubbleView newOperationView(Context context) {
        return (TCWordBubbleView) View.inflate(context, R.layout.ugc_layout_default_bubble_view, null);
    }
}
