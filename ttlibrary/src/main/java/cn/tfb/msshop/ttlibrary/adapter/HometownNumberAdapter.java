package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberBean;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.holder.HometownNumberContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyPageVideoContentViewHolder;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class HometownNumberAdapter extends BaseRecycleAdapter<HometownNumberBean, RecyclerView.ViewHolder> {
    private int currentPosition = -1;
    public HometownNumberAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, HometownNumberBean data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new HometownNumberContentViewHolder(mLayoutInflater.inflate(R.layout.rv_hometown_number, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, HometownNumberBean data, int position) {
        HometownNumberContentViewHolder contentViewHolder = (HometownNumberContentViewHolder) viewHolder;

        contentViewHolder.mTvHometownNumber.setText(data.rNum + "");
        if (currentPosition == position) {
            contentViewHolder.mCvRoot.setBackgroundResource(R.drawable.bg_hometown_number_item_pressed);
        } else {
            contentViewHolder.mCvRoot.setBackgroundResource(R.drawable.bg_hometown_number_item_normal);

        }

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

    public void setCurrentPosition (int position) {
        currentPosition = position;
        notifyDataSetChanged();
    }

}
