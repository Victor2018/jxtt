package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MyFollowData;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.holder.MyFollowContentViewHolder;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class MyFansAdapter extends BaseRecycleAdapter<MyFollowData, RecyclerView.ViewHolder> {
    public MyFansAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, MyFollowData data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new MyFollowContentViewHolder(mLayoutInflater.inflate(R.layout.rv_my_fans_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, MyFollowData data, int position) {
        MyFollowContentViewHolder contentViewHolder = (MyFollowContentViewHolder) viewHolder;
        contentViewHolder.setFollowStatus(data.followStatus);


        String phoneNumber = data.followUserName;
        if (!TextUtils.isEmpty(phoneNumber)) {
            phoneNumber = phoneNumber.replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2");
        }
        contentViewHolder.mTvNickName.setText(phoneNumber);

        contentViewHolder.mTvAddr.setText(data.city);

        if (data.followStatus == 0) {
//            contentViewHolder.mTvFollowStatus.setText("关注");
//            contentViewHolder.mTvFollowStatus.setBackgroundResource(R.drawable.bg_follow_btn);
            contentViewHolder.mIvFollowStatus.setImageResource(R.mipmap.ic_my_fans_follow);
//            contentViewHolder.mTvFollowStatus.setTextColor(mContext.getResources().getColor(R.color.white));

//            Drawable drawable= mContext.getResources().getDrawable(R.mipmap.ic_follow_btn_icon);///这一步必须要做,否则不会显示.
//            drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
//            contentViewHolder.mTvFollowStatus.setCompoundDrawables(drawable,null,null,null);
//
//            contentViewHolder.mTvFollowStatus.setCompoundDrawablePadding((int) mContext.getResources().getDimension(R.dimen.dp_10));
        } else {
//            contentViewHolder.mTvFollowStatus.setText("互相关注");
//            contentViewHolder.mTvFollowStatus.setBackgroundResource(R.drawable.bg_my_follow_status_btn);
            contentViewHolder.mIvFollowStatus.setImageResource(R.mipmap.ic_my_fans_utual_concern);
//            contentViewHolder.mTvFollowStatus.setTextColor(mContext.getResources().getColor(R.color.color_FF6619));
//            contentViewHolder.mTvFollowStatus.setCompoundDrawables(null,null,null,null);
//            contentViewHolder.mTvFollowStatus.setCompoundDrawablePadding(0);

        }

        Glide.with(mContext).load(data.userLog).placeholder(R.mipmap.ic_avatar_place_holder).into(contentViewHolder.mCivAvatar);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
