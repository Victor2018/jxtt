package cn.tfb.msshop.ttlibrary.adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.drawable.AnimationDrawable;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.VoiceInfo;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceManager;

/**
 * @author AJY
 * @date 2019/5/7
 * @description
 */
public class VoiceCommentAdapter extends BaseQuickAdapter<VoiceInfo,BaseViewHolder> implements VoiceManager.VoicePlayCallBack {
    private int playIndex = -1;


    public VoiceCommentAdapter() {
        super(R.layout.tt_item_voice_comment_layout);
        setOnItemChildClickListener(new OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int id = view.getId();
                VoiceInfo info = getData().get(position);
                if (id == R.id.item_voice_comment_user_pic){
                    if (TTConfig.hasLogin() && String.valueOf(info.userId).equals(TTConfig.getUserId())){
                        MyPageActivity.intentStart((Activity) mContext);
                    }else {
                        if (info.setPrivacy == 0) {
                            OtherPageActivity.intentStart((Activity) mContext, info.userId,OtherPageActivity.SOURCE_VIDEO_PAGE);
                        }else{
                            PromptHelper.showToast(mContext,mContext.getString(R.string.user_turned_on_privacy_settings));
                        }
                    }
                }else if (id == R.id.item_voice_comment_voice_layout){
                    play(position);
                }
            }
        });
    }

    @SuppressLint("DefaultLocale")
    @Override
    protected void convert(BaseViewHolder helper, VoiceInfo item) {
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
        lp.width = ScreenUtil.dip2px(62)+(item.voiceLength>3?(item.voiceLength>30?30:item.voiceLength)-3:0)*ScreenUtil.dip2px(3);
        ll.setLayoutParams(lp);

        TextView tv = helper.getView(R.id.item_voice_comment_size_tv);
        tv.setText(String.format("%d''",item.voiceLength));
        helper.addOnClickListener(R.id.item_voice_comment_voice_layout)
                .addOnClickListener(R.id.item_voice_comment_user_pic);
        Glide.with(mContext).load(item.userLogo).placeholder(R.mipmap.tt_icon_base_user_pic).bitmapTransform(new GlideCircleTransform(mContext)).into((ImageView) helper.getView(R.id.item_voice_comment_user_pic));
    }

    public void play(int position){
        if (playIndex != position) {
            int oldPlayIndex = playIndex;
            playIndex = position;
            if (oldPlayIndex!=-1){
                notifyItemChanged(oldPlayIndex);
            }
            if (listener!=null) listener.onVoiceStartPlay();
            VoiceManager.getInstance().setVoicePlayListener(this);
            VoiceManager.getInstance().startPlayAsyn(getData().get(position).voiceUrl);
            notifyItemChanged(playIndex);
        }else {
            stop();
        }
    }

    public void playNext(){
        Log.e("voicePlay","播放下一个");
        if (getData().size()>playIndex+1) {
            getRecyclerView().smoothScrollToPosition(playIndex+1);
            play(playIndex+1);
        }else{
            Log.e("voicePlay","播放结束");
            int index = playIndex;
            playIndex = -1;
            notifyItemChanged(index);
            if (listener!=null) listener.onVoicePlayEnd();
        }
    }

    public void stop(){
        if (playIndex!=-1) {
            int position = playIndex;
            playIndex = -1;
            VoiceManager.getInstance().setVoicePlayListener(null);
            VoiceManager.getInstance().stopPlay();
            notifyItemChanged(position);
            if (listener!=null) listener.onVoicePlayEnd();
        }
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
        Log.e("voicePlayer","播放完成");
        playNext();
    }

    @Override
    public void playError() {
        PromptHelper.showToast(mContext,"播放语音异常");
        Log.e("voicePlayer","播放异常");
        playNext();
    }

    private OnVoicePlayStatus listener;

    public void setListener(OnVoicePlayStatus listener) {
        this.listener = listener;
    }

    public interface OnVoicePlayStatus{
        void onVoiceStartPlay();
        void onVoicePlayEnd();
    }
}
