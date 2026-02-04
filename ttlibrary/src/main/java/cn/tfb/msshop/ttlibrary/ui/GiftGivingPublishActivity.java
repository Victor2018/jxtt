package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Environment;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.widget.ToolBarView;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;


import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTGiftGivingPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTUCGVideoRecordActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoChooseActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerAct;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.FileUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTGiftGivingView;
import cn.tfb.msshop.ttlibrary.widget.TTProgressBarDialog;
import top.zibin.luban.Luban;
import top.zibin.luban.OnCompressListener;

/**
 * @author XiangBill
 * @date 2019-7-9
 * @description 送禮說發佈頁面
 * @params
 */

public class GiftGivingPublishActivity extends BaseActivity<TTGiftGivingPresenterImpl> implements ITTGiftGivingView,
        TTProgressBarDialog.OnPublishCompleteInterface {

    private TextView tvPublish;
    private TextView tvEnterSum;
    private ImageView ivCover;
    private ToolBarView toolBarView;
    private EditText etContent;
    private TXUGCPublishTypeDef.TXPublishParam param;
    private TTProgressBarDialog progressBarDialog;

    private String fileUrl;//腾讯云上传后的地址，避免上传到服务失败可以重新继续上传
    private int type;//上傳類型 0 錄音 1 視頻
    private int videoFrom;//0 拍摄视频 1 相册选择视频
    private int resourceId;//音频的圖片资源ID 需要做关联，必须传
    private long voiceSize;//录音文件大小
    private long videoOrVoiceCoverSize;//视频或者录音封面图片大小
    private String videoOrVoiceCoverUrl;//视频或者录音封面地址
    private String videoOrVoiceUrl;//视频或者录音地址

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
    private String compressPath;//压缩以后的视频路径
    private String compressCoverPath;//压缩以后的封面地址路径
    private int videoBitrate = 700;//视频码率，默认700 失败以后*0.9后继续重试

    public static final String TYPE = "type";
    public static final String RESOURCEID = "resourceId";
    public static final String VIDEO_OR_VOICE_COVER_URL = "videoOrVoiceCoverUrl";
    public static final String VIDEO_OR_VOICE_URL = "videoOrVoiceUrl";
    public static final String VIDEO_FROM = "videoFrom";
    public static final int GIFT_GIVING_PUBLISH_CODE = 0x001;
    private final static int MD5_FILE_BUFFER_LENGHT = 1024 * 1024; // 1MB

    private boolean isPushCosCompalete = false;


    public static void startAct(Activity context, String videoOrVoiceCoverUrl, String videoOrVoiceUrl,
                                int type, int resourceId,int videoFrom) {
        Intent intent = new Intent(context, GiftGivingPublishActivity.class);
        intent.putExtra(VIDEO_OR_VOICE_COVER_URL, videoOrVoiceCoverUrl);
        intent.putExtra(VIDEO_OR_VOICE_URL, videoOrVoiceUrl);
        intent.putExtra(TYPE, type);
        intent.putExtra(RESOURCEID, resourceId);
        intent.putExtra(VIDEO_FROM, videoFrom);
        context.startActivityForResult(intent, 0);
    }

    @Override
    protected TTGiftGivingPresenterImpl createPresenter() {
        return new TTGiftGivingPresenterImpl(this, videoOrVoiceUrl);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_gift_giving_publish;
    }

    @Override
    protected void initView() {
        videoOrVoiceCoverUrl = getIntent().getStringExtra(VIDEO_OR_VOICE_COVER_URL);
        videoOrVoiceUrl = getIntent().getStringExtra(VIDEO_OR_VOICE_URL);
        videoOrVoiceCoverSize = new File(videoOrVoiceUrl).length();
        voiceSize = new File(videoOrVoiceUrl).length();
        videoFrom = getIntent().getIntExtra(VIDEO_FROM, 0);
        type = getIntent().getIntExtra(TYPE, 0);
        resourceId = getIntent().getIntExtra(RESOURCEID, 0);
        tvEnterSum = findViewById(R.id.tv_giftGivingPublishEnter);
        toolBarView = findViewById(R.id.toolBarView);
        etContent = findViewById(R.id.et_giftGivingPublish_content);
        tvPublish = findViewById(R.id.tv_giftGivingPublish);
        ivCover = findViewById(R.id.iv_giftGivingPublish_cover);
        EdUtils.setDisableEmoji(etContent);
        GlideUtils.loadRound2(mActivity, videoOrVoiceCoverUrl, R.mipmap.img_place_holder, R.mipmap.img_place_holder, 10, ivCover);
        if (TTConfig.userAccount != null) {
            String content = TextUtils.isEmpty(TTConfig.userAccount.getTruncName()) ? TTConfig.userAccount.getUsername() : TTConfig.userAccount.getTruncName();
            etContent.setHint(content + "送你一份礼品...");
        } else {
            etContent.setHint("送你一份礼品...");
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {
        tvPublish.setOnClickListener(this);
        toolBarView.setOnBackClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                back();
            }
        });
        etContent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                tvEnterSum.setText(s.length()+"/15");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mBasePresenter.onDestroy();
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_giftGivingPublish) {
            String hintContent = etContent.getHint().toString();
            String content = etContent.getText().toString();
            if(hintContent.length() > 15 && TextUtils.isEmpty(content)){
                ToastUtils.show(this,"标题超过15个字，请您编辑");
                return;
            }
            if (progressBarDialog == null) {
                progressBarDialog = new TTProgressBarDialog();
            }
            if (type == 0) {
                progressBarDialog.show(getSupportFragmentManager(), this, this);
                if (fileUrl != null && !TextUtils.isEmpty(fileUrl)) {
                    initParam("");
                    mBasePresenter.addVideo(param, type);
                } else {
                    mBasePresenter.uploadVoice(videoOrVoiceUrl);
                }
            } else {
                try {
                    if (isPushCosCompalete){
                        mBasePresenter.addVideo(param,type);
                    }else {
                        if (videoOrVoiceUrl != null && !TextUtils.isEmpty(videoOrVoiceUrl)) {
                            File urlFile = new File(videoOrVoiceUrl);
                            File coverFile = new File(videoOrVoiceCoverUrl);
                            if (urlFile.length() + coverFile.length() > (1.8 * MD5_FILE_BUFFER_LENGHT)) {
                                PromptHelper.showLoadingDialog(this, "压缩中...");
                                compression();
                            } else {
                                progressBarDialog.show(getSupportFragmentManager(), this, this);
                                mBasePresenter.createSignature();
                            }
                        } else {
                            ToastUtils.show(this, "视频地址有问题请重新录制");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * 先压缩图片，成功后再对视频重新编解码
     */

    private void compression() {
        Luban.with(this).load(videoOrVoiceCoverUrl).ignoreBy(100).setTargetDir(Environment.getExternalStorageDirectory() + File.separator + "JXTT")
                .setCompressListener(new OnCompressListener() {
                    @Override
                    public void onStart() {
                    }

                    @Override
                    public void onSuccess(File file) {
                        compressCoverPath = file.getAbsolutePath();
                        long length = new File(videoOrVoiceUrl).length();
                        //大于1.8MB才要压缩
                        if(length  > (1.8 * MD5_FILE_BUFFER_LENGHT)){
                            LogUtils.e( true +"compression onSuccess " +"video:"+ length);
                            videoCode(videoOrVoiceUrl);
                        }else{
                            PromptHelper.dismissLoadingDialog();
                            progressBarDialog.show(getSupportFragmentManager(), GiftGivingPublishActivity.this, GiftGivingPublishActivity.this);
                            mBasePresenter.createSignature();
                            LogUtils.e( false +"compression onSuccess " +"video:"+ length);
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                    }
                }).launch();
    }

    /**
     * 视频重新编解码
     *
     * @param videoUrl
     */
    private void videoCode(String videoUrl) {
        final TXVideoEditer mTXVideoEditer = new TXVideoEditer(getContext());
        mTXVideoEditer.setVideoPath(videoUrl);
        mTXVideoEditer.setVideoGenerateListener(new TXVideoEditer.TXVideoGenerateListener() {
            @Override
            public void onGenerateProgress(float v) {

            }

            @Override
            public void onGenerateComplete(TXVideoEditConstants.TXGenerateResult result) {
                if (result.retCode == TXVideoEditConstants.GENERATE_RESULT_OK) {
                    LogUtils.e(new File(compressPath).length() + " 保存成功：onGenerateComplete " + new File(compressCoverPath).length());
                    if (new File(compressCoverPath).length() + new File(compressPath).length() <= (1.8 * MD5_FILE_BUFFER_LENGHT)) {
                        LogUtils.e("onGenerateComplete 壓縮成功后开始获取签名上传"
                        + "img:"+new File(compressCoverPath).length() +" video:"+ new File(compressPath).length() );
                        PromptHelper.dismissLoadingDialog();
                        progressBarDialog.show(getSupportFragmentManager(), GiftGivingPublishActivity.this, GiftGivingPublishActivity.this);
                        mBasePresenter.setVideoPath(compressPath);
                        mBasePresenter.createSignature();
                    } else {
                        LogUtils.e("onGenerateComplete 大小不達標，繼續壓縮");
                        PromptHelper.showToast(getContext(), "压缩失败，重试中");
                        videoBitrate = (int) (videoBitrate * 0.9);
                        compression();
                    }
                } else {
                    PromptHelper.dismissLoadingDialog();
                    PromptHelper.showToast(getContext(), "压缩失败");
                }
            }
        });
        mTXVideoEditer.setVideoBitrate(videoBitrate);
        mTXVideoEditer.generateVideo(TXVideoEditConstants.VIDEO_COMPRESSED_360P, generateVideoPath());
    }

    /**
     * 生成编辑后输出视频路径
     *
     * @return
     */

    private String generateVideoPath() {
        String outputPath = Environment.getExternalStorageDirectory() + File.separator + "JXTT";
        File outputFolder = new File(outputPath);

        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }
        String current = String.valueOf(System.currentTimeMillis() / 1000);

        String time = sdf.format(new Date(Long.valueOf(current + "000")));
        String saveFileName = String.format("JXTT_%s.mp4", time);
        compressPath = outputPath + "/" + saveFileName;
        return compressPath;
    }

    private void back() {
        finish();
        if (type == 1) {
            if(videoFrom == 1){
                TTVideoEditerAct.start(GiftGivingPublishActivity.this);
            }else{
                TTUCGVideoRecordActivity.backTo(this, TTConstant.VideoFrom.SEND_GIFT_RECODE);
            }
        }
    }

    @Override
    public void onBackPressed() {
        back();
    }

    @Override
    public void postImageListSuccess(List<RecordingImgeEntity> list, boolean isMore) {

    }

    @Override
    public void createSignatureSuccess(String sign) {
        if (sign == null || TextUtils.isEmpty(sign)) {
            dismiss();
            return;
        }
        initParam(sign);
        mBasePresenter.loadVideo();
    }

    /**
     * 初始化上传的参数
     *
     * @param sign
     */
    private void initParam(String sign) {
        String content = etContent.getText().toString();
        if (TextUtils.isEmpty(content.trim())) {
            content = etContent.getHint().toString();
        }
        param = new TXUGCPublishTypeDef.TXPublishParam();
        param.signature = sign;
        param.publishId = TTConfig.publishId;
        param.fileName = content;
        param.coverPath = compressCoverPath == null ? videoOrVoiceCoverUrl : compressCoverPath;
        param.videoLogoSize = compressCoverPath == null ? videoOrVoiceCoverSize : new File(compressCoverPath).length();
        param.serviceType = 1;
        param.title = content;
        if (null != TTConfig.getUserHomeTown()) {
            param.latitude = TTConfig.getUserHomeTown().latitude;
            param.longitude = TTConfig.getUserHomeTown().longitude;
            param.address = TTConfig.getUserHomeTown().address;
        } else {
            param.latitude = "0.0";
            param.longitude = "0.0";
            param.address = "nullCity";
        }
        //如果是录音
        if (type == 0) {
            param.rmsTyp = 2;
            param.cloudVideoUrl = fileUrl;
            param.resourceId = resourceId;
            param.videoSize = voiceSize;
            param.fileId = "0";
        } else {
            param.videoPath = compressPath == null ? videoOrVoiceUrl : compressPath;
            param.rmsTyp = 1;
        }
    }

    @Override
    public void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo) {
        param.width = videoInfo == null ? 0 : videoInfo.width;
        param.height = videoInfo == null ? 0 : videoInfo.height;
        param.duration = videoInfo == null ? 0 : (int) (videoInfo.duration / 1000);
        param.videoSize = videoInfo == null ? 0 : videoInfo.fileSize;
//        Formatter.formatFileSize()
        progressBarDialog.uploadVideo(param);
    }

    @Override
    public void onVoiceInfoResult(boolean isSuccess, String filePath) {
        this.fileUrl = filePath;
        if (isSuccess) {
            initParam("");
            mBasePresenter.addVideo(param, type);
        } else {
            dismiss();
        }
    }

    @Override
    public void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId) {
        PromptHelper.showToast(this, "上传成功");
        this.fileUrl = null;
        dismiss();
        try {
            TTConfig.publishIdList.remove(Integer.valueOf(publishId));
            if (!TTConfig.saveId.contains(param.publishId)) {
                FileUtils.del(param.videoPath);
            }
            FileUtils.del(param.coverPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        EventBus.getDefault().post(BroadcastAction.ACTION_GIFTGIVING_SUCCESS);
        setResult(GiftGivingPublishActivity.GIFT_GIVING_PUBLISH_CODE);
        TTVideoActUtils.exitForName(TTVideoChooseActivity.class);
        mBasePresenter.clearData();
        finish();
    }

    @Override
    public void uploadFail(int publishId) {
        dismiss();
    }

    @Override
    public void postTabCountSuccess(GiftGivingTabCountEntity giftGivingTabCountEntity) {

    }

    @Override
    public void postTabListSuccess(List<GiftGivingTabListEntity> giftGivingTabListEntities, boolean isMor) {

    }

    @Override
    public void giftGivingDelete(boolean isSuccess, int position) {

    }


    @Override
    public void onStartPublish(TTVideoInfo info) {

    }

    @Override
    public void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param) {
        TTConfig.TTPublishing = false;
        isPushCosCompalete = true;
        this.param = param;
        mBasePresenter.addVideo(this.param, type);
    }

    @Override
    public void onPublishServerComplete(int publishId, String videoUrl, String coverUrl, int videoId) {

    }

    @Override
    public void onPublishFail(int publishId, String msg) {

    }

    private void dismiss() {
        if (progressBarDialog != null) {
            progressBarDialog.dismiss();
        }
    }
}
