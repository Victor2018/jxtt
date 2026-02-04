package cn.tfb.msshop.ttlibrary.widget;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;


/**
 * @Title: LoadingDialog.java
 * @Package com.inter.trade.view.dialog
 * @Description: 加载提示框
 * @author cjl
 * @date 2015年1月12日 下午9:45:15
 * @version V1.0
 */

public class LoadingDialog extends Dialog {

	private TextView mTvMessage = null;

	public LoadingDialog(Context context) {
		super(context, R.style.Alert_Dialog_Style);
		initProgressDialog(context);
	}

	private void initProgressDialog(Context context) {
		setCanceledOnTouchOutside(false);

		View view = View.inflate(context, R.layout.widget_dialog_loading, null);
		setContentView(view);

		mTvMessage = (TextView) view.findViewById(R.id.tv_message);
		mTvMessage.setText("加载中...");

		Window window = getWindow();
		WindowManager.LayoutParams params = window.getAttributes();
		params.gravity = Gravity.CENTER;
		params.alpha = 1.0f;
		params.width = -2;
		params.height = -2;
		window.setAttributes(params);
	}

	public void setMessage(String msg) {
		if (TextUtils.isEmpty(msg))
			mTvMessage.setText("加载中...");
		else
			mTvMessage.setText(msg);
	}
}
