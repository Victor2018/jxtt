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
import cn.tfb.msshop.ttlibrary.holder.HometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.TurnUpHometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.GlideRoundCenterTransform;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class HometownerAdapter extends BaseRecycleAdapter<HometownerInfo, RecyclerView.ViewHolder> {
    private boolean isNearbyHometown;
    public HometownerAdapter(Context context, AdapterView.OnItemClickListener listener) {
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
        return new HometownerContentViewHolder(mLayoutInflater.inflate(R.layout.rv_hometowner_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, HometownerInfo data, int position) {
        HometownerContentViewHolder contentViewHolder = (HometownerContentViewHolder) viewHolder;
        if (data.distance > 1000) {
            double distance = data.distance / 1000.0;
            contentViewHolder.mTvDistance.setText((int)Math.ceil(distance) + mContext.getString(R.string.with_inkmeters));
        } else {
            double distance = data.distance / 100.0;
            contentViewHolder.mTvDistance.setText((int)Math.ceil(distance) * 100 + mContext.getString(R.string.with_inmeters));
        }

        contentViewHolder.mTvDistance.setVisibility(isNearbyHometown ? View.VISIBLE : View.GONE);
//        contentViewHolder.mTvNickName.setText(data.nickName);
//        contentViewHolder.mTvDate.setText(data.loginTime);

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
            if (phone.length()>12){
                phone = phone.substring(0,12)+"...";
            }
        }
        contentViewHolder.mTvNickName.setText(phone);

        Glide.with(mContext).load(data.headportrait).placeholder(R.mipmap.ic_avatar_place_holder).transform(new GlideCircleTransform(mContext)).crossFade().into(contentViewHolder.mCIvAvatar);

        if (data.imType == 1) {
            contentViewHolder.mIvTurnupPrivateLetter.setImageResource(R.mipmap.ic_add_friend);
        } else if (data.imType == 2) {
            contentViewHolder.mIvTurnupPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.imType == 3) {
            contentViewHolder.mIvTurnupPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.imType == 4) {
            contentViewHolder.mIvTurnupPrivateLetter.setImageResource(R.mipmap.ic_pending);
        }

        contentViewHolder.mIvPrimaryAgent.setVisibility(data.headPicType == 4?View.VISIBLE:View.GONE);

        contentViewHolder.mIvPicRole.setVisibility((data.headPicType == 2 || data.headPicType == 3 || data.headPicType == 5) ? View.VISIBLE:View.GONE);
        contentViewHolder.mIvPicRole.setImageResource(data.headPicType == 2?R.mipmap.ic_square_user_marker_village_representative
                        :(data.headPicType == 3?R.mipmap.ic_square_user_marker_webmaster:R.mipmap.ic_square_user_marker_store_manager));
        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

    public void setIsNearbyHometown (boolean isNearbyHometown) {
        this.isNearbyHometown = isNearbyHometown;
    }

}
