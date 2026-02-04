package com.mvp.base.widget;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mvp.base.R;
import com.mvp.base.util.ActivityUtil;


public class ToolBarView extends RelativeLayout {

	private TextView mTitleView;// 标题
	private ImageView mIvBack;// 返回按钮
//	private TextView mTvBack;// 返回按钮
	private TextView mTvRight;// 分享按钮
	private Button mBtnClose;// 关闭按钮
	private ImageView mIvRight;// 按钮
	private View mVLine;

	public ToolBarView(Context context) {
		super(context);
		// 初始化视图
		init();
	}

	@SuppressLint("Recycle")
	public ToolBarView(Context context, AttributeSet attrs) {
		super(context, attrs);
		// 初始化视图
		init();
		if (attrs == null) {
			return;
		}
		TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.ToolBar);
		String title = a.getString(R.styleable.ToolBar_titleName);
		String rightText = a.getString(R.styleable.ToolBar_rightText);
		int rightTextColor = a.getInt(R.styleable.ToolBar_rightTextColor, 0);
		int rightBg = a.getResourceId(R.styleable.ToolBar_rightBg, 0);
		// 设置标题
		if (!TextUtils.isEmpty(title)) {
			int i = title.indexOf("/");
			if (i >= 0) {
				String name = title.substring(i + 1);
				String value = null;
				if (title.startsWith("@string")) {
					value = getResources().getString(
							getResources().getIdentifier(name, "string",
									getContext().getPackageName()));
				} else if (title.startsWith("@android:string")) {
					value = getResources().getString(
							getResources().getIdentifier(name, "string",
									"android"));
				}
				if (!TextUtils.isEmpty(value) && mTitleView != null) {
					mTitleView.setText(value);
				}
			} else {
				if (mTitleView != null) {
					mTitleView.setText(title);
				}
			}
		}
		// 设置是否显示返回图标，默认为true
		boolean showBack = a.getBoolean(R.styleable.ToolBar_showBack, true);
		// 设置显示返回如果为true则显示，false则不显示
		mIvBack.setVisibility(showBack ? View.VISIBLE : View.GONE);
		// 设置是否显示分享图标，默认为true
		boolean showShare = a.getBoolean(R.styleable.ToolBar_showShare,
				false);
		// 设置显示分享。如果为true则显示，false则不显示
		mTvRight.setVisibility(showShare ? View.VISIBLE : View.GONE);
		if (!TextUtils.isEmpty(rightText)) {
			mTvRight.setVisibility(VISIBLE);
			mTvRight.setText(rightText);
			if (rightTextColor != 0) {
				mTvRight.setTextColor(rightTextColor);
			}
			if (rightBg != 0) {
				mTvRight.setBackgroundColor(rightBg);
			}
		}
		// 设置是否显示分享图标，默认为true
		boolean showClose = a.getBoolean(R.styleable.ToolBar_showClose,
				false);
		// 设置显示分享。如果为true则显示，false则不显示
		mBtnClose.setVisibility(showClose ? View.VISIBLE : View.GONE);

		int rightResource = a.getResourceId(R.styleable.ToolBar_rightPic, 0);
		if (rightResource != 0) {
			mIvRight.setVisibility(VISIBLE);
			mIvRight.setImageResource(rightResource);
		}

		int backImg = a.getResourceId(R.styleable.ToolBar_backImg, R.mipmap.icon_fanhui_nav_nor);
		if (backImg != 0) {
			mIvBack.setImageResource(backImg);
		}
	}

	/**
	 * 设置返回的点击事件监听
	 * 
	 * @param listener
	 *            事件监听
	 */
	public void setOnBackClickListener(View.OnClickListener listener) {
		if (mIvBack != null) {
			mIvBack.setOnClickListener(listener);
		}
	}

	/**
	 * 设置右按钮的点击事件监听
	 *
	 * @param listener
	 *            事件监听
	 */
	public void setOnRightClickListener(View.OnClickListener listener) {
		if (mIvRight != null) {
			mIvRight.setOnClickListener(listener);
		}
	}

	/**
	 * 设置分享的点击事件监听
	 *
	 * @param listener
	 *            事件监听
	 */
	public void setOnShareClickListener(View.OnClickListener listener) {
		if (mTvRight != null) {
			mTvRight.setOnClickListener(listener);
		}
	}
	/**
	 * 设置分享的点击事件监听
	 *
	 * @param listener
	 *            事件监听
	 */
	public void setOnCloseClickListener(View.OnClickListener listener) {
		if (mBtnClose != null) {
			mBtnClose.setOnClickListener(listener);
		}
	}

	/**
	 * 设置标题
	 * 
	 * @param title
	 *            标题内容
	 */
	public void setTitle(String title) {
		if (!TextUtils.isEmpty(title) && mTitleView != null) {
			mTitleView.setText(title);
		}
	}

	/**
	 * 设置标题颜色
	 *
	 * @param color
	 *            标题内容
	 */
	public void setTitleColor(int color) {
		if (mTitleView != null) {
			mTitleView.setTextColor(color);
		}
	}

	/**
	 * 设置标题
	 * 
	 * @param resId
	 *            根据本地资源id
	 */
	public void setTitle(int resId) {
		if (resId <= 0) {
			return;
		}

		String title = getResources().getString(resId);
		if (!TextUtils.isEmpty(title) && mTitleView != null) {
			mTitleView.setText(title);
		}
	}

	/**
	 * 设置分享的点击事件监听
	 *
	 * @param str
	 *            内容
	 */
	public void setShareText(String str) {
		mTvRight.setText(str);
	}


	public void setLineVisibility(int visibility) {
		mVLine.setVisibility(visibility);
	}
	/**
	 * 设置背景颜色
	 * @param color
	 *
	 */

	@SuppressLint("ResourceAsColor")
	public void setTitleBackground(int color) {
		RelativeLayout iv = (RelativeLayout)findViewById(R.id.toolbar_view);
		iv.setBackgroundColor(color);
	}

	public void setRightBg(int resource) {
		if (resource != 0) {
			mIvRight.setVisibility(VISIBLE);
			mIvRight.setImageResource(resource);
		}
	}

	public TextView getRightView() {
		return mTvRight;
	}

	/**
	 * 初始化界面
	 */
	private void init() {
		LayoutParams lp = (LayoutParams) getLayoutParams();
		if (lp == null) {
			lp = new LayoutParams(
					android.view.ViewGroup.LayoutParams.MATCH_PARENT,
					android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
			setLayoutParams(lp);
		}

		LayoutInflater inflater = (LayoutInflater) getContext()
				.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		inflater.inflate(R.layout.toolbar, this);

		mIvBack = (ImageView) findViewById(R.id.iv_back);
		mTvRight = (TextView) findViewById(R.id.btn_share);
		mBtnClose = (Button) findViewById(R.id.btn_close);
		mTitleView = (TextView) findViewById(R.id.tv_header_title);
		mIvRight = (ImageView) findViewById(R.id.iv_right);
		mVLine = findViewById(R.id.v_line);
		mIvBack.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				if (getContext() instanceof Activity) {
					ActivityUtil.stopActivity((Activity) getContext());
				}
			}
		});
	}
}
