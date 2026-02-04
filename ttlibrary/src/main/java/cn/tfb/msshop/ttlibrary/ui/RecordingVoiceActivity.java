package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.tencent.ugc.TXVideoEditConstants;

import java.io.File;
import java.util.List;
import java.util.Random;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTGiftGivingPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.voice.Mp3RecodeUtils;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceManager;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceRecordCallBack;
import cn.tfb.msshop.ttlibrary.view.ITTGiftGivingView;
import cn.tfb.msshop.ttlibrary.widget.RecordingView;

/**
 * @author XiangBill
 * @date 2019-7-8
 * @description 录制语音
 * @params
 */
public class RecordingVoiceActivity extends BaseActivity<TTGiftGivingPresenterImpl> implements VoiceRecordCallBack,
        VoiceManager.VoicePlayCallBack, ITTGiftGivingView {

    private LinearLayout llPlay;
    private LinearLayout llChange;
    private RecordingView recordingView;
    private ImageView ivRenew;
    private ImageView ivPlay;
    private ImageView ivSure;
    private ImageView ivVoiceImg;
    private TextView tvStatus;
    private TextView tvPrompt;
    private String path;//录音后的地址
    private long size;//录音后size
    private int imgPos;
    private List<RecordingImgeEntity> imgList;
    private String cover = "";
    private int resourceId;//音频的圖片资源ID 需要做关联，必须传

    public static void startAct(Activity context) {
        Intent intent = new Intent(context, RecordingVoiceActivity.class);
        context.startActivityForResult(intent, 0);
    }

    @Override
    protected TTGiftGivingPresenterImpl createPresenter() {
        return new TTGiftGivingPresenterImpl(this, "");
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_recording_voice_layout;
    }

    @Override
    protected void initView() {
        llChange = findViewById(R.id.ll_recordingVoiceChange);
        llPlay = findViewById(R.id.ll_recordingVoicePlay);
        tvStatus = findViewById(R.id.tv_recordingVoiceStatus);
        recordingView = findViewById(R.id.recordingView_recordingVoice);
        recordingView.setExCircleRadius(100f);
        recordingView.setInnerCircleRadius(100f);
        tvPrompt = findViewById(R.id.tv_recordingVoicePrompt);
        ivRenew = findViewById(R.id.iv_recordingVoiceRenew);
        ivPlay = findViewById(R.id.iv_recordingVoicePlay);
        ivSure = findViewById(R.id.iv_recordingVoiceSure);
        ivVoiceImg = findViewById(R.id.iv_recordingVoiceImg);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.postRecordingImageList();
    }

    @Override
    protected void registerListener() {
        ivSure.setOnClickListener(this);
        ivPlay.setOnClickListener(this);
        ivRenew.setOnClickListener(this);
        ivVoiceImg.setOnClickListener(this);
        llChange.setOnClickListener(this);
        recordingView.setOnRecordListener(new RecordingView.OnRecordListener() {
            @Override
            public void OnRecordStartClick() {
                startRecordVoice();
            }

            @Override
            public void OnFinish(int resultCode) {
                if (resultCode == 0) {
                    ToastUtils.show(RecordingVoiceActivity.this, "录制时间不得小于3s/超过30s");
                    tvStatus.setText("送礼致辞");
                    recordingView.setAnnulusColor(getResources().getColor(R.color.color_FFFF7A3C));
                    tvPrompt.setVisibility(View.VISIBLE);
                    llChange.setVisibility(View.VISIBLE);
                }
                Mp3RecodeUtils.getInstance().stop();
            }
        });
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_recordingVoiceRenew) {
            tvStatus.setText("送礼致辞");
            llPlay.setVisibility(View.GONE);
            recordingView.setVisibility(View.VISIBLE);
            tvPrompt.setVisibility(View.VISIBLE);
            llChange.setVisibility(View.VISIBLE);
            ivPlay.setImageResource(R.mipmap.icon_voice_play_bt);
            VoiceManager.getInstance().stopPlay();
        } else if (viewId == R.id.iv_recordingVoicePlay) {
            VoiceManager.getInstance().setVoicePath(path);
            if (VoiceManager.getInstance().isPlaying()) {
                ivPlay.setImageResource(R.mipmap.icon_voice_play_bt);
            } else {
                ivPlay.setImageResource(R.mipmap.icon_voice_stop_bt);
            }
            VoiceManager.getInstance().continueOrPausePlay();
        } else if (viewId == R.id.ll_recordingVoiceChange) {
            if (imgList != null && !imgList.isEmpty()) {
                cover = null;
                RecordingImgeEntity recordingImgeEntity;
                if (imgPos == imgList.size() - 1) {
                    imgPos = 0;
                    recordingImgeEntity = imgList.get(imgPos);
                } else {
                    imgPos++;
                    recordingImgeEntity = imgList.get(imgPos);
                }
                cover = recordingImgeEntity.getVideoLogoUrl();
                resourceId = recordingImgeEntity.getId();
                GlideUtils.loadRound2(mActivity, cover, R.mipmap.img_place_holder, R.mipmap.img_place_holder, 16, ivVoiceImg);
            }
        } else if (viewId == R.id.iv_recordingVoiceSure) {
            GiftGivingPublishActivity.startAct(this, cover, path, 0, resourceId,0);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == GiftGivingPublishActivity.GIFT_GIVING_PUBLISH_CODE) {
            setResult(GiftGivingPublishActivity.GIFT_GIVING_PUBLISH_CODE);
            finish();
        }
    }

    private void recordingFinish(String path) {
        this.path = path;
        this.size = new File(path).length();
        tvStatus.setText("录制完成");
        recordingView.setAnnulusColor(getResources().getColor(R.color.color_FFFF7A3C));
        llPlay.setVisibility(View.VISIBLE);
        llChange.setVisibility(View.GONE);
        recordingView.setVisibility(View.GONE);
        tvPrompt.setVisibility(View.GONE);
        VoiceManager.getInstance().setVoicePlayListener(this);
//        VoiceManager.getInstance().startPlay(path);
    }

    @Override
    public void recDoing(long time, String strTime) {
        //录制中
        if (time >= TTConstant.MAX_RECORD_VOICE_TIME) {//大于30S自动停止
            Mp3RecodeUtils.getInstance().stop();
        }
    }

    public void startRecordVoice() {
        if (PermissionUtils.isGranted(Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE)) {
            if (TTConfig.hasLogin()) {
                Mp3RecodeUtils.getInstance().setVoiceRecodeCallBack(this);
                Mp3RecodeUtils.getInstance().start();
            } else {
                TTConfig.noUserLoginDo(mContext);
            }
            return;
        }
        PermissionUtils.permission(PermissionConstants.MICROPHONE, PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {

                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(mContext, "语音评论需要麦克风使用权限，请授予相关权限。");
                    }
                })
                .request();
    }

    @Override
    public void recVoiceGrade(int grade) {

    }

    @Override
    public void recStart(boolean init) {
        tvStatus.setText("录制中...");
        tvPrompt.setVisibility(View.GONE);
        llChange.setVisibility(View.GONE);
        recordingView.setAnnulusColor(getResources().getColor(R.color.color_4DFF7A3C));
    }

    @Override
    public void recPause(String str) {

    }

    @Override
    public void recFinish(long length, String strLength, String path) {
        if (length < 3) {
            return;
        }
        recordingFinish(path);
        Mp3RecodeUtils.getInstance().setVoiceRecodeCallBack(null);
    }

    @Override
    public void recError(String msg) {
        toast(msg);
    }

    @Override
    public void recResume() {

    }

    @Override
    public void voiceTotalLength(long time, String strTime) {

    }

    @Override
    public void playDoing(long time, String strTime) {

    }

    @Override
    protected void onPause() {
        super.onPause();
        VoiceManager.getInstance().setVoicePlayListener(null);
        VoiceManager.getInstance().stopPlay();
        ivPlay.setImageResource(R.mipmap.icon_voice_play_bt);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void playStart() {
    }

    @Override
    public void playPause() {

    }

    @Override
    public void playFinish() {
        Log.e("INFO","TEST playFinish");
        ivPlay.setImageResource(R.mipmap.icon_voice_play_bt);
    }

    @Override
    public void playError() {
        Log.e("INFO","TEST playError");
        PromptHelper.showToast(getContext(), "播放语音异常");
        ivPlay.setImageResource(R.mipmap.icon_voice_play_bt);
    }

    @Override
    public void postImageListSuccess(List<RecordingImgeEntity> list, boolean isMore) {
        this.imgList = list;
        if (list != null) {
            RecordingImgeEntity recordingImgeEntity = list.get(new Random().nextInt(imgList.size()));
            cover = recordingImgeEntity.getVideoLogoUrl();
            resourceId = recordingImgeEntity.getId();
            GlideUtils.loadRound2(mActivity, cover, R.mipmap.img_place_holder, R.mipmap.img_place_holder, 16, ivVoiceImg);
        }
    }

    @Override
    public void createSignatureSuccess(String sign) {

    }

    @Override
    public void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo) {

    }

    @Override
    public void onVoiceInfoResult(boolean isSuccess, String filePath) {

    }

    @Override
    public void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId) {

    }

    @Override
    public void uploadFail(int publishId) {

    }

    @Override
    public void postTabCountSuccess(GiftGivingTabCountEntity giftGivingTabCountEntity) {

    }

    @Override
    public void postTabListSuccess(List<GiftGivingTabListEntity> giftGivingTabListEntities, boolean isMore) {

    }

    @Override
    public void giftGivingDelete(boolean isSuccess, int position) {

    }
}
