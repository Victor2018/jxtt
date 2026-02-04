package com.mvp.base.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.mvp.base.R;

import java.util.List;

/**
 * @Title: SelectItemDialogAdapter.java
 * @Package com.inter.trade.ui.fragment.main.adapter
 * @Description: 选项弹出框的适配器
 * @author cjl
 * @date 2015年1月12日 下午9:45:15
 * @version V1.0
 */

public class SelectItemDialogAdapter extends BaseAdapter {

	private List<String> mDataList;

	private LayoutInflater mLayoutInflater;

	private Context mContext;

	public SelectItemDialogAdapter(Context context, List<String> data) {
		mDataList = data;
		mContext = context;
		mLayoutInflater = LayoutInflater.from(mContext);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see android.widget.Adapter#getCount()
	 */
	@Override
	public int getCount() {
		// TODO Auto-generated method stub
		return mDataList == null ? 0 : mDataList.size();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see android.widget.Adapter#getItem(int)
	 */
	@Override
	public Object getItem(int position) {
		// TODO Auto-generated method stub
		return mDataList == null ? null : mDataList.get(position);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see android.widget.Adapter#getItemId(int)
	 */
	@Override
	public long getItemId(int position) {
		// TODO Auto-generated method stub
		return position;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see android.widget.Adapter#getView(int, android.view.View,
	 * android.view.ViewGroup)
	 */
	@Override
	public View getView(final int position, View convertView, ViewGroup parent) {
		// TODO Auto-generated method stub
		ViewHold hold = null;
		if (convertView == null) {
			convertView = mLayoutInflater.inflate(
					R.layout.item_select_item_dialog, null);
			hold = new ViewHold(convertView);
			convertView.setTag(hold);
		} else {
			hold = (ViewHold) convertView.getTag();
		}
		if (!TextUtils.isEmpty(mDataList.get(position)))
			hold.tv_value.setText(mDataList.get(position));

		if (position == mDataList.size() - 1) {
			hold.view_split.setVisibility(View.GONE);
		} else {
			hold.view_split.setVisibility(View.VISIBLE);
		}
		return convertView;
	}

	class ViewHold {
		public TextView tv_value;
		public View view_split;

		public ViewHold(View view) {
			tv_value = (TextView) view.findViewById(R.id.tv_value);
			view_split = (View) view.findViewById(R.id.view_split);
		}
	}
}
