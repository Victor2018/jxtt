package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.videoediter.common.widget.BaseRecyclerAdapter;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;

/**
 * 小视频列表的Adapter
 * 列表项布局格式: R.layout.listview_ugc_item
 * 列表项数据格式: TCLiveInfo
 */

public class MineTTVideoAdapter extends BaseRecyclerAdapter<MineTTVideoAdapter.VideoVideoHolder> {

    private List<TTVideoInfo> mList;
    private Context mContext;
    private OnItemClickListener listener;

    public void setListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public MineTTVideoAdapter(Context context, List<TTVideoInfo> list) {
        mContext = context;
        mList = list;
    }

    @Override
    public void onBindVH(final VideoVideoHolder holder, final int position) {
        TTVideoInfo data = mList.get(position);
        if (data == null) return;
        GlideUtils.load(mContext, data.getVideoLogo(), R.color.color_f7f7f7, holder.ivCover);
        holder.tvIntroduction.setText(data.getVideoExplain());
        if (data.getIsCheck() == 0) {
            holder.ll_info.setVisibility(View.GONE);
            holder.tv_status.setVisibility(View.VISIBLE);
            holder.tv_status.setText("视频审核中");
        } else if (data.getIsCheck() == 2) {
            holder.ll_info.setVisibility(View.GONE);
            holder.tv_status.setVisibility(View.VISIBLE);
            holder.tv_status.setText("视频审核未通过");
        } else {
            holder.ll_info.setVisibility(View.VISIBLE);
            holder.tv_status.setVisibility(View.GONE);
            holder.tvLike.setText(data.getLikeCount() + "");
            holder.tvPlay.setText(data.getPlayNum() + "");
            holder.tvComment.setText(data.getCommentNum() + "");
        }
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                if (holder.ll_item_s.getVisibility() == View.GONE) {
                    holder.ll_item_s.setVisibility(View.VISIBLE);
                }
                return true;
            }
        });

        holder.ll_item_s.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                holder.ll_item_s.setVisibility(View.GONE);
            }
        });

        holder.btn_item_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onItemDelete(position);
                }
            }
        });
    }

    @Override
    public VideoVideoHolder onCreateVH(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mine_toutiao, null);
        return new VideoVideoHolder(itemView);
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class VideoVideoHolder extends RecyclerView.ViewHolder {

        ImageView ivCover;
        TextView tvIntroduction;
        TextView tvLike;
        TextView tvPlay;
        TextView tvComment;
        View ll_info;
        TextView tv_status;
        View ll_item_s;
        Button btn_item_delete;

        public VideoVideoHolder(View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_cover);
            tvIntroduction = itemView.findViewById(R.id.tv_introduction);
            tvLike = itemView.findViewById(R.id.tv_like);
            tvPlay = itemView.findViewById(R.id.tv_play);
            tvComment = itemView.findViewById(R.id.tv_comment);
            ll_info = itemView.findViewById(R.id.ll_info);
            tv_status = itemView.findViewById(R.id.tv_status);
            ll_item_s = itemView.findViewById(R.id.ll_item_s);
            btn_item_delete = itemView.findViewById(R.id.btn_item_delete);
        }
    }

    public interface OnItemClickListener {
        void onItemDelete(int position);
    }
}


