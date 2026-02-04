package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.holder.TurnUpHometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class TurnUpHometownerAdapter extends BaseRecycleAdapter<HometownerInfo, RecyclerView.ViewHolder> {
    public TurnUpHometownerAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, HometownerInfo data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new TurnUpHometownerContentViewHolder(mLayoutInflater.inflate(R.layout.rv_turn_up_hometowner_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, HometownerInfo data, int position) {
        TurnUpHometownerContentViewHolder contentViewHolder = (TurnUpHometownerContentViewHolder) viewHolder;

        contentViewHolder.mTvDate.setText(data.loginTime);

        /*if (!TextUtils.isEmpty(data.nickName)) {
            contentViewHolder.mTvNickName.setVisibility(View.VISIBLE);
            contentViewHolder.mTvNickName.setText(data.nickName);
        } else {
            contentViewHolder.mTvNickName.setVisibility(View.GONE);
        }*/

        if (TextUtils.isEmpty(data.city)) {
            AddressInfo info = TTConfig.getUserHomeTown();
            if (info != null) {
                contentViewHolder.mTvAddr.setText(info.city);
            } else {
                contentViewHolder.mTvAddr.setText(data.city);
            }
        } else {
            contentViewHolder.mTvAddr.setText(data.city);
        }

        String phone = data.userName;
        if (!TextUtils.isEmpty(phone)) {
            phone = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2");
        }
        contentViewHolder.mTvPhone.setText(phone);

        Glide.with(mContext).load(data.headportrait).placeholder(R.mipmap.tt_icon_base_user_pic).into(contentViewHolder.mCIvAvatar);
//        contentViewHolder.mIvPrivateLetter.setImageResource(data.imType == 1 ? R.mipmap.ic_add_friend:R.mipmap.ic_private_letter );

        if (data.imType == 1) {
            contentViewHolder.mIvPrivateLetter.setImageResource(R.mipmap.ic_add_friend);
        } else if (data.imType == 2) {
            contentViewHolder.mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.imType == 3) {
            contentViewHolder.mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.imType == 4) {
            contentViewHolder.mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
        }
        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
