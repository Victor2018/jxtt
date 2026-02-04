package com.mvp.base.widget;

import android.app.Dialog;
import android.content.Context;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.mvp.base.R;
import com.mvp.base.adapter.SelectItemDialogAdapter;
import com.mvp.base.listener.ISelectItemListener;

import java.util.ArrayList;
import java.util.List;

/**
 * @Title: SelectItemDialog.java
 * @Package com.inter.trade.view.dialog
 * @Description: 选项dialog
 * @author cjl
 * @date 2015年1月12日 下午9:45:15
 * @version V1.0
 */

public class SelectItemDialog extends Dialog {

	private TextView mTvCancel;
	private LinearLayout mLlTitle;
	private TextView mTvTitle;
	private ListView mLvDialog;
	private SelectItemDialogAdapter mAdapter;
	private List<String> mDataList;

	private Context mContext;
	private ISelectItemListener mISelectItemListener;

	public SelectItemDialog(Context context, ISelectItemListener listener) {
		super(context, R.style.ActionSheetDialogStyle);
		mContext = context;
		mISelectItemListener = listener;
		init(context);
	}

	private void init(Context context) {
		setCanceledOnTouchOutside(false);

		View view = View.inflate(context, R.layout.widget_dialog_select_item,
				null);
		setContentView(view);
		init(view);
	}

	private void init(View view) {
		mLlTitle = (LinearLayout) view.findViewById(R.id.ll_title);
		mLlTitle.setVisibility(View.GONE);
		mLvDialog = (ListView) view.findViewById(R.id.lv_dialog);
		mTvTitle = (TextView) view.findViewById(R.id.tv_title);
		mTvCancel = (TextView) view.findViewById(R.id.tv_cancel);

		mLvDialog.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
					long arg3) {
				// TODO Auto-generated method stub
				if (mISelectItemListener != null) {
					mISelectItemListener.onSelectItem(mDataList.get(arg2), arg2);
				}
				dismiss();
			}
		});

		mTvCancel.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View arg0) {
				// TODO Auto-generated method stub
				dismiss();
			}
		});

		Window window = getWindow();
		WindowManager.LayoutParams params = window.getAttributes();
		params.gravity = Gravity.BOTTOM;
		params.alpha = 1.0f;
		params.width = getScreenWidth();
		window.setAttributes(params);

		if (mDataList == null)
			mDataList = new ArrayList<String>();
	}

	private void setAdapter() {
		if (mAdapter == null) {
			mAdapter = new SelectItemDialogAdapter(mContext, mDataList);
			mLvDialog.setAdapter(mAdapter);
		}
		mAdapter.notifyDataSetChanged();
	}

	/**
	 * 设置标题
	 * 
	 * @param title
	 */
	public void setTitle(String title) {
		mLlTitle.setVisibility(View.VISIBLE);
		mTvTitle.setText(title);
		mLvDialog
				.setBackgroundResource(R.drawable.btn_transparent_white_bottom_corner_normal);
	}

	/**
	 * 设置标题的颜色
	 * 
	 * @param color
	 */
	public void setTitleColor(int color) {
		mTvTitle.setTextColor(color);
	}

	/**
	 * 设置列表数据
	 * 
	 * @param list
	 */
	public void setListItem(List<String> list) {
		if (list == null)
			return;
		mDataList = list;
		if (mDataList != null && mDataList.size() >= 6) {
			ViewGroup.LayoutParams lp = mLvDialog.getLayoutParams();
			lp.height = dip2px(300);
			mLvDialog.setLayoutParams(lp);
		}
		setAdapter();
	}

	/**
	 * 根据手机分辨率将dp转为px单位
	 */
	private int dip2px(float dpValue) {
		final float scale = mContext.getResources()
				.getDisplayMetrics().density;
		return (int) (dpValue * scale + 0.5f);
	}
	/**
	 * 屏幕宽高
	 *
	 * @return
	 */
	private int[] getScreenSize() {
		DisplayMetrics dm = new DisplayMetrics();
		dm = mContext.getResources().getDisplayMetrics();
		int screenWidth = dm.widthPixels;
		int screenHeight = dm.heightPixels;
		return new int[] { screenWidth, screenHeight };
	}

	/**
	 * @Title: getScreenWidth
	 * @Description: 获取手机屏幕的宽度
	 * @param @return 设定文件
	 * @return int 返回类型
	 * @throws
	 */
	private int getScreenWidth() {
		int screen[] = getScreenSize();
		return screen[0];
	}

	/**
	 * 设置列表数据(全部显示)
	 * 
	 * @param list
	 */
	public void setListAll(List<String> list) {
		if (list == null)
			return;
		mDataList = list;
		setAdapter();
	}
}
