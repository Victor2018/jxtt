package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.widget.CircleImageView;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/11/23)
 */
public class VideoCommentAdapter extends RecyclerView.Adapter<VideoCommentAdapter.RvViewHolder> {

    private LayoutInflater mLayoutInflater;
    private Context mContext;
    private List<VideoCommentEntity> mDatas;
    private OnItemClickListener onItemClickInteractor;

    public void setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickInteractor = onItemClickListener;
    }

    public VideoCommentAdapter(Context mContext, List<VideoCommentEntity> datas) {
        this.mContext = mContext;
        this.mDatas = datas;
        mLayoutInflater = LayoutInflater.from(mContext);
    }

    @Override
    public RvViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mLayoutInflater.inflate(R.layout.tt_item_video_comment, null);
        return new RvViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final RvViewHolder holder, final int position) {
        final VideoCommentEntity entity = mDatas.get(position);
        if (entity == null) return;
        GlideUtils.load(mContext, entity.userLog, R.mipmap.tt_icon_base_user_pic, holder.civAvatar);
        holder.tvUserName.setText(PhoneUtils.format(entity.username));
        holder.tvDate.setText(entity.contentTime);
        holder.tvComment.setText(entity.content);
        if (entity.isLike == 1) {
            holder.cbLike.setSelected(true);
            holder.tvComment.setSelected(true);
        } else {
            holder.cbLike.setSelected(false);
            holder.tvComment.setSelected(false);
        }
        holder.tvCount.setText(SPUtils.toNumber(entity.likeNum));
        holder.llLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onItemClickInteractor != null) {
                    onItemClickInteractor.onLikeClick(position);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return mDatas.size();
    }

    public class RvViewHolder extends RecyclerView.ViewHolder {

        CircleImageView civAvatar;
        TextView tvUserName;
        TextView tvDate;
        TextView tvComment;
        TextView tvCount;
        ImageView cbLike;
        LinearLayout llLike;

        public RvViewHolder(View convertView) {
            super(convertView);
            civAvatar = convertView.findViewById(R.id.civ_avatar);
            tvUserName = convertView.findViewById(R.id.tv_userName);
            tvDate = convertView.findViewById(R.id.tv_date);
            tvComment = convertView.findViewById(R.id.tv_comment);
            tvCount = convertView.findViewById(R.id.tv_count);
            cbLike = convertView.findViewById(R.id.iv_like);
            llLike = convertView.findViewById(R.id.ll_like);
        }
    }

    public interface OnItemClickListener {
        void onLikeClick(int position);
    }
}
