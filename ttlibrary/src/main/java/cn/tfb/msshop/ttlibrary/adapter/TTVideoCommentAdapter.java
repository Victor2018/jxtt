package cn.tfb.msshop.ttlibrary.adapter;

import android.annotation.SuppressLint;
import android.graphics.drawable.AnimationDrawable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;

import cn.jzvd.JZMediaManager;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceManager;
import cn.tfb.msshop.ttlibrary.widget.entity.CommentEvent;

/**
 * @author AJY
 * @date 2019/3/11
 * @description
 */
public class TTVideoCommentAdapter extends BaseQuickAdapter<VideoCommentEntity,BaseViewHolder> implements VoiceManager.VoicePlayCallBack {

    private int playIndex = -1;
    private int type;

    public TTVideoCommentAdapter(int type) {
        super(R.layout.tt_item_video_comment);
        this.type = type;
    }

    @SuppressLint("DefaultLocale")
    @Override
    protected void convert(final BaseViewHolder helper, final VideoCommentEntity item) {
        if (item == null) return;
        GlideUtils.load(mContext, item.userLog, R.mipmap.tt_icon_base_user_pic, (ImageView) helper.getView(R.id.civ_avatar));

        helper.setText(R.id.tv_userName,PhoneUtils.format(item.username))
        .setText(R.id.tv_date,item.contentTime)
        .setText(R.id.tv_comment,item.content)
        .setGone(R.id.tv_comment,item.videoType == 0)
        .setGone(R.id.item_voice_comment_voice_layout,item.videoType == 1)
        .setGone(R.id.item_recycler_view,item.clist!=null && item.clist.size()>0)
        .setGone(R.id.space_view,helper.getLayoutPosition()>=getData().size()-1)
        .addOnClickListener(R.id.item_voice_comment_voice_layout);
        ImageView iv = helper.getView(R.id.item_voice_comment_play_iv);
        AnimationDrawable anim = (AnimationDrawable) iv.getBackground();
        if (helper.getLayoutPosition() == playIndex){
            anim.start();
        }else{
            anim.stop();
            iv.setBackground(null);
            iv.setBackgroundResource(R.drawable.voice_playing_anim);
        }
        LinearLayout ll = helper.getView(R.id.item_voice_comment_voice_layout);
        ViewGroup.LayoutParams lp = ll.getLayoutParams();
        lp.width = ScreenUtil.dip2px(62)+(item.voiceLength>3?item.voiceLength-3:0)*ScreenUtil.dip2px(3);
        ll.setLayoutParams(lp);

        TextView tv = helper.getView(R.id.item_voice_comment_size_tv);
        tv.setText(String.format("%d''",item.voiceLength));

        if (item.clist!=null && item.clist.size()>1){
            helper.setGone(R.id.item_more_layout,true).
                    setGone(R.id.item_more_btn,true);
            if (item.isOpen){
                if (item.subCommentCount == item.clist.size() && item.clist.size()<=10){
                    helper.setText(R.id.item_more_btn,"收起")
                        .setGone(R.id.item_more_iv,true)
                        .setGone(R.id.item_more_progress_bar,false);
                    helper.getView(R.id.item_more_iv).setSelected(true);
                }else{
                    if (item.loadStatus ==2) {
                        helper.setText(R.id.item_more_btn,"正在加载...")
                                .setGone(R.id.item_more_iv,false)
                                .setGone(R.id.item_more_progress_bar,true);
                    }else if (item.loadStatus == 3){
                        helper.setText(R.id.item_more_btn,"加载失败，点击重试")
                        .setGone(R.id.item_more_iv,false)
                        .setGone(R.id.item_more_progress_bar,false);
                    }else {
                        helper.setText(R.id.item_more_btn, "展开更多")
                        .setGone(R.id.item_more_progress_bar,false)
                        .setGone(R.id.item_more_iv,true);
                        helper.getView(R.id.item_more_iv).setSelected(false);
                    }
                }
            }else{
                helper.setText(R.id.item_more_btn,String.format("展开%d条回复",item.subCommentCount))
                .setGone(R.id.item_more_progress_bar,false)
                .setGone(R.id.item_more_iv,true);
                helper.getView(R.id.item_more_iv).setSelected(false);
            }
        }else{
            helper.setGone(R.id.item_more_layout,false);
        }

        helper.getView(R.id.item_more_btn).setSelected(item.isOpen);
        if (item.isLike == 1) {
            helper.getView(R.id.iv_like).setSelected(true);
            helper.getView(R.id.tv_count).setSelected(true);
        } else {
            helper.getView(R.id.iv_like).setSelected(false);
            helper.getView(R.id.tv_count).setSelected(false);
        }
        helper.setText(R.id.tv_count,String.valueOf(item.likeNum));
        if (item.clist!=null && item.clist.size()>0){
            final TTVideoReplyAdapter rAdapter = new TTVideoReplyAdapter(item.clist,item.isOpen);
            rAdapter.setOnItemChildClickListener(new OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    int id = view.getId();
                    VideoReplyEntity entity = rAdapter.getData().get(position);
                    if (id == R.id.item_content_layout) {
                        if (contextClick != null) {
                            contextClick.contextClick(new CommentEvent(entity.videoId, CommentEvent.TYPE_ADD_REPLY_SECOND, helper.getLayoutPosition(), entity.fromUserId, item.id, entity.id, entity.fromUserName, entity.content,type));
                        }
                    }else if (id == R.id.ll_like){
                        if (contextClick!=null){
                            contextClick.likeClick(new CommentEvent(entity.videoId,CommentEvent.TYPE_LIKE_REPLY,helper.getLayoutPosition(),position,item.id,entity.id,entity.isLike==1?2:1,type));
                        }
                    }else if (id == R.id.item_user_logo){
                        if (contextClick!=null)
                            contextClick.clickPic(entity);
                    }
                }
            });
            final RecyclerView rView = helper.getView(R.id.item_recycler_view);
            RvUtils.with(mContext).adapter(rAdapter).scrollVertical(false).into(rView);
            ((SimpleItemAnimator) rView.getItemAnimator()).setSupportsChangeAnimations(false);
            helper.getView(R.id.item_more_layout).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!item.isOpen) {
                        item.isOpen = !item.isOpen;
                        if (item.subCommentCount>item.clist.size()){
                            item.loadStatus = 4;
                        }else {
                            item.loadStatus = 5;
                        }
                        rAdapter.toggle(item.isOpen);
                        notifyItemChanged(helper.getLayoutPosition());
//                        helper.itemView.postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
                                LinearLayoutManager llm = (LinearLayoutManager) getRecyclerView().getLayoutManager();
                                llm.scrollToPositionWithOffset(helper.getLayoutPosition(), 0);
//                            }
//                        }, 200);
                    } else if (item.loadStatus==4){
                        //查看更多
                        item.loadStatus = 1;
                        notifyItemChanged(helper.getLayoutPosition());
                        if (contextClick!=null)
                            contextClick.loadMoreReply(item,helper.getLayoutPosition());
                    } else if (item.loadStatus == 5){
                        item.isOpen = !item.isOpen;
                        rAdapter.toggle(item.isOpen);
                        notifyItemChanged(helper.getLayoutPosition());
//                        helper.itemView.postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
                                LinearLayoutManager llm = (LinearLayoutManager) getRecyclerView().getLayoutManager();
                                llm.scrollToPositionWithOffset(helper.getLayoutPosition(), 0);
//                            }
//                        }, 200);
                    }else if (item.loadStatus == 3){
                        //重新加载
                        item.loadStatus = 1;
                        notifyItemChanged(helper.getLayoutPosition());
                        if (contextClick!=null)
                            contextClick.loadMoreReply(item,helper.getLayoutPosition());
                    }
                }
            });
        }

        helper.addOnClickListener(R.id.ll_like)
        .addOnClickListener(R.id.civ_avatar)
        .addOnClickListener(R.id.item_content_layout);
    }

    public void addReply(VideoReplyEntity entity,int position){
        if (getData().get(position).clist == null) getData().get(position).clist = new ArrayList<>();
        getData().get(position).clist.add(0,entity);
        getData().get(position).subCommentCount++;
        notifyItemChanged(position);
    }


    public void setReplyLike(int position,int childPosition){
        VideoReplyEntity entity = getData().get(position).clist.get(childPosition);
        getData().get(position).clist.get(childPosition).isLike = entity.isLike == 1?2:1;
        if (entity.isLike == 1){
            getData().get(position).clist.get(childPosition).likeNum +=1;
        }else{
            getData().get(position).clist.get(childPosition).likeNum -=1;
        }

        BaseViewHolder holder = (BaseViewHolder) getRecyclerView().findViewHolderForAdapterPosition(position);
        final RecyclerView rView = holder.getView(R.id.item_recycler_view);
        if (rView.getAdapter().getItemCount()>=childPosition) {
            rView.getAdapter().notifyItemChanged(childPosition);
        }
    }

    public void setLoadMoreData(List<VideoReplyEntity> list,int position,boolean hasMore){
        if (position<getData().size()){
            getData().get(position).loadStatus = hasMore?4:5;
            getData().get(position).clist.addAll(list);
            getData().get(position).pageNo++;
            notifyItemChanged(position);
        }
    }

    public void setLoadMoreFial(int position){
        if (position<getData().size()) {
            getData().get(position).loadStatus = 4;
            notifyItemChanged(position);
        }
    }

    public void play(int position){
        if (playIndex != position) {
            int oldPlayIndex = playIndex;
            playIndex = position;
            if (oldPlayIndex!=-1){
                notifyItemChanged(oldPlayIndex);
            }
            JZMediaManager.instance().jzMediaInterface.setVolume(0f,0f);
            VoiceManager.getInstance().setVoicePlayListener(this);
            VoiceManager.getInstance().startPlayAsyn(getData().get(position).content);
            notifyItemChanged(playIndex);
        }else {
            stop(false);
        }
    }

    public void stop(boolean isEnd){
        if (playIndex!=-1) {
            int position = playIndex;
            playIndex = -1;
            VoiceManager.getInstance().setVoicePlayListener(null);
            if (!isEnd) {
                VoiceManager.getInstance().stopPlay();
            }
            notifyItemChanged(position);
            JZMediaManager.instance().jzMediaInterface.setVolume(1f,1f);
        }
    }

    private OnContextClick contextClick;

    public void setOnContextClick(OnContextClick contextClick){
        this.contextClick = contextClick;
    }

    @Override
    public void voiceTotalLength(long time, String strTime) {

    }

    @Override
    public void playDoing(long time, String strTime) {

    }

    @Override
    public void playPause() {

    }

    @Override
    public void playStart() {

    }

    @Override
    public void playFinish() {
        stop(true);
    }

    @Override
    public void playError() {
        PromptHelper.showToast(mContext,"读取语音文件失败");
        stop(true);
    }

    public interface OnContextClick{
        void contextClick(CommentEvent event);
        void likeClick(CommentEvent event);
        void loadMoreReply(VideoCommentEntity entity,int position);
        void clickPic(VideoReplyEntity entity);
    }
}
