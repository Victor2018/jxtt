package cn.tfb.msshop.ttlibrary.widget;

import android.graphics.drawable.AnimationDrawable;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceManager;

/**
 * @author XiangBill
 * @date 2019-7-8
 * @description 預覽錄音的弹窗
 * @params
 */
public class VoicePreviewDialog extends BaseDialog implements View.OnClickListener, VoiceManager.VoicePlayCallBack {

    private TextView tvUse;
    private ImageView ivVoiceImg;
    private ImageView ivVoice;
    private View viewVoice;
    private AnimationDrawable anim;
    private GiftGivingTabListEntity givingTabListEntity;
    private String voiceUrl;
    private int showType;//用來控制使用按鈕隱藏和顯示 0 默認不顯示 1顯示

    public VoicePreviewDialog() {
    }

    @Override
    protected int bindDialogLayout() {
        return R.layout.dialog_voice_preview;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(final View view) {
        viewVoice = view.findViewById(R.id.view_voicePreview);
        ivVoiceImg = view.findViewById(R.id.iv_voiceImg);
        tvUse = view.findViewById(R.id.tv_voiceUse);
        view.findViewById(R.id.iv_voiceClose).setOnClickListener(this);
        view.findViewById(R.id.rl_voicePlay).setOnClickListener(this);
        ivVoice = view.findViewById(R.id.iv_voiceImgIcon);
        tvUse.setOnClickListener(this);
        setAnimations(R.style.BottomDialog_Animation);
        setStyle();
        if (givingTabListEntity != null && givingTabListEntity.getVideoLogo() != null) {
            GlideUtils.loadRound2(view.getContext(), givingTabListEntity.getVideoLogo(), R.color.white, R.color.white, 10, ivVoiceImg);
        }
        if (showType == 1) {
            tvUse.setVisibility(View.VISIBLE);
            viewVoice.setVisibility(View.VISIBLE);
            setGravity(Gravity.TOP);
        } else {
            viewVoice.setVisibility(View.GONE);
            tvUse.setVisibility(View.GONE);
            setGravity(Gravity.CENTER);
        }
        play();
    }

    public void show(FragmentManager manager, String tag, String voiceUrl) {
        this.voiceUrl = voiceUrl;
        super.show(manager, tag);
    }

    public void show(FragmentManager manager, String tag, int showType, GiftGivingTabListEntity givingTabListEntity) {
        this.givingTabListEntity = givingTabListEntity;
        this.showType = showType;
        this.voiceUrl = givingTabListEntity.getVideoUrl();
        super.show(manager, tag);
    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_voiceClose) {
            dismiss();
        } else if (viewId == R.id.tv_voiceUse) {
            if (listener != null)
                listener.onGivingVoiceClick(givingTabListEntity);
            dismiss();
        } else if (viewId == R.id.rl_voicePlay) {
            play();
        }
    }

    public void play() {
        if (voiceUrl != null && !TextUtils.isEmpty(voiceUrl)) {
            anim = (AnimationDrawable) ivVoice.getBackground();
            if (anim != null) {
                anim.start();
            }
            VoiceManager.getInstance().setVoicePlayListener(this);
//            VoiceManager.getInstance().startPlayAsyn(voiceUrl);
            VoiceManager.getInstance().setVoicePath(voiceUrl);
            VoiceManager.getInstance().continueOrPausePlay();
        } else {
            stop();
        }
    }

    public void stop() {
        VoiceManager.getInstance().setVoicePlayListener(null);
        VoiceManager.getInstance().stopPlay();
        stopAnim();
    }

    private void stopAnim() {
        if (anim != null) {
            anim.stop();
        }
        ivVoice.setBackground(null);
        ivVoice.setBackgroundResource(R.drawable.voice_playing_anim);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        stop();
    }

    @Override
    public void onPause() {
        super.onPause();
        stop();
    }

    @Override
    public void voiceTotalLength(long time, String strTime) {

    }

    @Override
    public void playDoing(long time, String strTime) {

    }

    @Override
    public void playPause() {
        stopAnim();
    }

    @Override
    public void playStart() {

    }

    @Override
    public void playFinish() {
        stopAnim();
    }

    @Override
    public void playError() {
        PromptHelper.showToast(getContext(), "播放语音异常");
    }

    private VoicePreviewDialog.OnDownLoadVideoClick listener;

    public void setDownLoadClickListener(VoicePreviewDialog.OnDownLoadVideoClick clickListener) {
        this.listener = clickListener;
    }

    public interface OnDownLoadVideoClick {
        void onGivingVoiceClick(GiftGivingTabListEntity givingTabListEntity);
    }

//    private OnVoicePlayStatus voiceListener;
//
//    public void setListener(OnVoicePlayStatus voiceListener) {
//        this.voiceListener = voiceListener;
//    }
//
//    public interface OnVoicePlayStatus{
//        void onVoiceStartPlay();
//        void onVoicePlayEnd();
//    }
}
