package cn.tfb.msshop.ttlibrary.videoediter.paster.view;

import android.content.Context;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;


/**
 * Created by hanszhli on 2017/6/21.
 * <p>
 * 创建 OperationView的工厂
 */

public class TCPasterOperationViewFactory {

    public static PasterOperationView newOperationView(Context context) {
        return (PasterOperationView) View.inflate(context, R.layout.ugc_layout_paster_operation_view, null);
    }
}
