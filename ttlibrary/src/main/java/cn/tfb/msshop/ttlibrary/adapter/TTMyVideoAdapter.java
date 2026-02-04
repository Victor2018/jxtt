package cn.tfb.msshop.ttlibrary.adapter;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.util.FormatUtils;
import cn.tfb.msshop.ttlibrary.util.GlideRoundCenterTransform;
import cn.tfb.msshop.ttlibrary.util.SPUtils;

public class TTMyVideoAdapter extends BaseQuickAdapter<TTVideoInfo,BaseViewHolder> {

    public TTMyVideoAdapter() {
        super(R.layout.tt_my_video_view);
        setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (onAdapterListener!=null) onAdapterListener.onOpenVideo(position,getData());
            }
        });
        setOnItemChildClickListener(new OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                if (onAdapterListener!=null) onAdapterListener.onDelVideo(getData().get(position));
            }
        });
    }

    @Override
    protected void convert(BaseViewHolder helper, TTVideoInfo item) {
        if(item == null) return;
        Glide.with(mContext).load(item.getVideoLogo()).transform(new GlideRoundCenterTransform(mContext,10)).placeholder(R.mipmap.tt_my_video_base_bg).into((ImageView) helper.getView(R.id.iv_cover));
        helper.setText(R.id.tv_title,item.getVideoExplain());
        helper.setText(R.id.tv_like_num,SPUtils.toNumber(item.getLikeCount()));
        helper.setText(R.id.tv_comment_num,SPUtils.toNumber(item.getCommentNum()));
        helper.setText(R.id.tv_time,item.getIssueTime())
                .setText(R.id.tv_play_num,SPUtils.toNumber(item.getPlayNum()))
                .setGone(R.id.tv_msg,item.getIsCheck() == 2)
                .setGone(R.id.ll_bottom,item.getIsCheck() !=2)
                .setGone(R.id.iv_list_label,item.getTopicId()!=0 && !TextUtils.isEmpty(item.getRanking()) &&"1".equals(item.getRanking()));
        if (item.getIsCheck() == 2){
            helper.setText(R.id.tv_msg,item.getRemark());
        }
        helper.addOnClickListener(R.id.iv_del_video);
    }

    private OnAdapterListener onAdapterListener;

    public void setOnAdapterListener(OnAdapterListener onAdapterListener) {
        this.onAdapterListener = onAdapterListener;
    }

    public void setDelId(int videoId) {
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == videoId){
                remove(i);
                return;
            }
        }
    }

    public void setLike(int videoId){
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == videoId){
                if (getData().get(i).getIsLike() == 1) {
                    getData().get(i).setIsLike(2);
                } else {
                    getData().get(i).setIsLike(1);
                }
                notifyItemChanged(i);
                return;
            }
        }
    }

    public void updataData(int videoId, VideoDetailBean bean){
        for (int i = 0; i < getData().size(); i++) {
            TTVideoInfo info = getData().get(i);
            if (info.getId() == videoId){
                info.setShareNum(bean.shareNum);
                info.setCommentNum(bean.shareNum);
                info.setPlayNum(bean.playNum);
                info.setLikeCount(bean.likeCount);
                info.setIsLike(bean.isLike);
                notifyItemChanged(i);
                return;
            }
        }
    }

    public void addComment(int videoId){
        for (int i = 0; i < getData().size(); i++) {
            TTVideoInfo info = getData().get(i);
            if (info.getId() == videoId){
                info.setCommentNum(info.getCommentNum()+1);
                notifyItemChanged(i);
                return;
            }
        }
    }

    public interface OnAdapterListener{
        void onOpenVideo(int position, List<TTVideoInfo> info);
        void onDelVideo(TTVideoInfo info);
    }
}
