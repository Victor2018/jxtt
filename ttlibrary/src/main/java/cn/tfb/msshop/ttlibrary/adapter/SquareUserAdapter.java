package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.amap.api.maps.model.Marker;
import com.bumptech.glide.Glide;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberBean;
import cn.tfb.msshop.ttlibrary.holder.SquareMessageContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.SquareUserContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.square.Cluster;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class SquareUserAdapter extends BaseRecycleAdapter<Cluster, RecyclerView.ViewHolder> {
    public SquareUserAdapter(Context context, AdapterView.OnItemClickListener listener) {
        super(context,listener);
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, Cluster data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new SquareUserContentViewHolder(mLayoutInflater.inflate(R.layout.rv_square_user_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, Cluster data, int position) {
        SquareUserContentViewHolder contentViewHolder = (SquareUserContentViewHolder) viewHolder;
        if (data.getIconRes() != null) {
            Glide.with(mContext).load(data.getIconRes().iconRemote).placeholder(R.mipmap.ic_avatar_place_holder).into(contentViewHolder.mCIvAvatar);
        }
        if (data.getMarkerInfo() != null) {
            if (data.getMarkerInfo().videoSquareInfo != null) {
                contentViewHolder.mTvNickName.setText(data.getMarkerInfo().videoSquareInfo.nickName);

                if (data.getMarkerInfo().videoSquareInfo.headPicType == 1) {//普通用户
                    contentViewHolder.mIvRole.setVisibility(View.GONE);
                    contentViewHolder.mAivPrimaryAgent.setVisibility(View.GONE);
                } else if (data.getMarkerInfo().videoSquareInfo.headPicType == 2) {//村文建代表
                    contentViewHolder.mIvRole.setVisibility(View.VISIBLE);
                    contentViewHolder.mAivPrimaryAgent.setVisibility(View.GONE);
                    contentViewHolder.mIvRole.setImageResource(R.mipmap.ic_square_user_marker_village_representative);
                } else if (data.getMarkerInfo().videoSquareInfo.headPicType == 3) {//站长
                    contentViewHolder.mIvRole.setVisibility(View.VISIBLE);
                    contentViewHolder.mAivPrimaryAgent.setVisibility(View.GONE);
                    contentViewHolder.mIvRole.setImageResource(R.mipmap.ic_square_user_marker_webmaster);
                } else if (data.getMarkerInfo().videoSquareInfo.headPicType == 4) {//一级代理商
                    contentViewHolder.mIvRole.setVisibility(View.GONE);
                    contentViewHolder.mAivPrimaryAgent.setVisibility(View.VISIBLE);
                } else if (data.getMarkerInfo().videoSquareInfo.headPicType == 5) {//店长
                    contentViewHolder.mIvRole.setVisibility(View.VISIBLE);
                    contentViewHolder.mAivPrimaryAgent.setVisibility(View.GONE);
                    contentViewHolder.mIvRole.setImageResource(R.mipmap.ic_square_user_marker_store_manager);
                }
            }
        }



        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }

}
