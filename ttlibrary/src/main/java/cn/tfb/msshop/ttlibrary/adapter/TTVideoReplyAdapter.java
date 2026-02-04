package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.widget.ImageView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;

/**
 * @author AJY
 * @date 2019/4/18
 * @description
 */
public class TTVideoReplyAdapter extends BaseQuickAdapter<VideoReplyEntity,BaseViewHolder> {
    private boolean isOpen;

    public TTVideoReplyAdapter(@Nullable List<VideoReplyEntity> data,boolean isOpen) {
        super(R.layout.tt_item_video_reply_layout, data);
        this.isOpen = isOpen;
    }

    @Override
    protected void convert(BaseViewHolder helper, VideoReplyEntity item) {
        if (item == null) return;
        GlideUtils.load(mContext, item.fromUserLog, R.mipmap.tt_icon_base_user_pic, (ImageView) helper.getView(R.id.item_user_logo));

        helper.setText(R.id.tv_userName,PhoneUtils.format(item.fromUserName))
                .setText(R.id.tv_date,item.createTimeStr)
                .setText(R.id.tv_comment,item.toUserId==0?item.content:new SpanUtils().append("回复").append(PhoneUtils.format(item.toUserName)+"：").setForegroundColor(ContextCompat.getColor(mContext,R.color.color_666666)).append(item.content).create());
            helper.getView(R.id.iv_like).setSelected(item.isLike == 1);
            helper.getView(R.id.tv_count).setSelected(item.isLike == 1);
        helper.setText(R.id.tv_count,String.valueOf(item.likeNum));
        helper.addOnClickListener(R.id.ll_like)
                .addOnClickListener(R.id.item_user_logo)
                .addOnClickListener(R.id.item_content_layout);
    }

    @Override
    public int getItemCount() {
        return isOpen?getData().size():1;
    }

    public void toggle(boolean isOpen){
        this.isOpen = isOpen;
        notifyDataSetChanged();
    }
}
