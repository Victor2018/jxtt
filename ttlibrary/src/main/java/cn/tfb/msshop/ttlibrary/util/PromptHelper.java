package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.hjq.toast.ToastUtils;
import com.mvp.base.listener.ISelectItemListener;
import com.mvp.base.widget.SelectItemDialog;

import java.lang.ref.SoftReference;
import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.widget.DGTipDialog;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;


public class PromptHelper {

	public static void showToast(Context context, String text) {
		if (context == null) {
			return;
		}
		ToastUtils.show(text);
	}

	public static void showDebugToast( String text) {
		if (TTConfig.netType.getType() > 2) {
			return;
		}
		ToastUtils.show(text);
	}

	private static SoftReference<LoadingDialog> dialog;

	/**
	 * 弹出加载窗
	 *
	 * @param context
	 */
	public static LoadingDialog getLoadingDialog(Context context, String message) {
		dialog = new SoftReference<>(new LoadingDialog(context));
		dialog.get().setMessage(message);
		return dialog.get();
	}

	/**
	 * 弹出加载窗
	 * 
	 * @param context
	 */
	public synchronized static void showLoadingDialog(Context context) {
		dialog = new SoftReference<>(new LoadingDialog(context));
		dialog.get().show();
	}

	/**
	 * 弹出加载窗
	 * 
	 * @param context
	 */
	public static LoadingDialog showLoadingDialog(Context context, String message) {
		dialog = new SoftReference<>(new LoadingDialog(context));
		dialog.get().setMessage(message);
		dialog.get().show();
		return dialog.get();
	}
	/**
	 * 弹出加载窗
	 *
	 * @param context
	 */
	public static LoadingDialog showLoadingDialog(Context context, String message,boolean canceledOnTouchOutside) {
		dialog = new SoftReference<>(new LoadingDialog(context));
		dialog.get().setMessage(message);
		dialog.get().setCanceledOnTouchOutside(canceledOnTouchOutside);
		dialog.get().show();
		return dialog.get();
	}

	/**
	 * 取消加载框
	 */
	public static void dismissLoadingDialog() {
		if (dialog != null && dialog.get() != null) {
			dialog.get().dismiss();
		}
	}

	/**
	 * 销毁加载框
	 * 
	 * @Title: destoryLoadingDialog @Description: 设定文件 @throws
	 */
	public static void destoryLoadingDialog() {
		dialog = null;
	}

	/**
	 * 显示提示框
	 * 
	 * @param context
	 * @param title
	 * @param message
	 * @param btnSure
	 * @param btnCancel
	 * @param listener
	 */
	public static void showTipDialog(final Context context, String title,
			String message, String btnSure, String btnCancel,
			final View.OnClickListener listener) {
		if (context == null)
			return;

		new DGTipDialog(context)
				.builder()
				.setDialogCanceledOnTouchOutside(false)
				.setTitle(title)
				.setMsg(message)
				.setCancelButton(btnCancel, listener)
				.setPositiveButton(btnSure, listener)
				.show();
	}

	/**
	 * 显示提示框
	 *
	 * @param context
	 * @param title
	 * @param message
	 * @param btnSure
	 * @param btnCancel
	 * @param listener
	 */
	public static void showCenterTipDialog(final Context context, String title,
									 String message, String btnSure, String btnCancel,
									 final View.OnClickListener listener) {
		if (context == null)
			return;

		new DGTipDialog(context)
				.builder()
				.setDialogCanceledOnTouchOutside(false)
				.setTitle(title)
				.setMsg(message)
				.setCancelButton(btnCancel, listener)
				.setPositiveButton(btnSure, listener)
				.show();
	}

	/**
	 * 显示单按钮的提示框
	 *
	 * @param context
	 * @param title
	 * @param message
	 * @param btnSure
	 * @param listener
	 */
	public static void showOnlyBtnTipDialog(final Context context,
			String title, String message, String btnSure,
			final View.OnClickListener listener) {
		if (context == null)
			return;

		new DGTipDialog(context)
				.builder()
				.setDialogCanceledOnTouchOutside(false)
				.setTitle(title)
				.setMsg(message)
				.setCancelButtonVisibility(View.GONE)
				.setPositiveButton(btnSure, listener)
				.show();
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
