package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;

import java.io.File;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTVideoEditerImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTVideoLibPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerAct;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTVideoLibView;
import cn.tfb.msshop.ttlibrary.widget.VideoDeleteWatermarkDialog;
import cn.tfb.msshop.ttlibrary.widget.DownLoadVideoDialog;

/**
 * @author XiangBill
 * @date 2019-5-8
 * @description 視頻刪除水印
 * @params
 */

public class VideoRemoveWatermarkActivity extends BaseActivity<TTVideoLibPresenterImpl> implements VideoDeleteWatermarkDialog.OnDownLoadVideoClick,
        DownLoadVideoDialog.OnDownLoadSuccessCallBack, ITTVideoLibView {

    private TextView tvCompositeVideo;
    private EditText etVideoUrl;
    private VideoDeleteWatermarkDialog watermarkDialog;
    private String videoUrl;

    public static void startAct(Activity context) {
        Intent intent = new Intent(context, VideoRemoveWatermarkActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected TTVideoLibPresenterImpl createPresenter() {
        return new TTVideoLibPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.activity_video_remove_watermark;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        tvCompositeVideo = findViewById(R.id.tv_watermark_CompositeVideo);
        etVideoUrl = findViewById(R.id.et_watermark_videoUrl);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {
        tvCompositeVideo.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_watermark_CompositeVideo) {
            String videoUrl = etVideoUrl.getText().toString().trim();
            if (TextUtils.isEmpty(videoUrl)){
                ToastUtils.showShort(this, "请输入正确视频地址");
            } else{
                if (videoUrl.contains("http")) {
                    PromptHelper.showLoadingDialog(this, "正在去水印", false);
                    mBasePresenter.postVideoDeleteWatermark(videoUrl);
                }else{
                    ToastUtils.showShort(this, "请输入带有http的视频地址，前后不要留空格");
                }
            }
        }
    }

    private boolean isSaveToAlbum;

    @Override
    public void onClickDownload(boolean isSaveToAlbum) {
        this.isSaveToAlbum = isSaveToAlbum;
        if (TTConfig.TTPublishing) {
            PromptHelper.showToast(this, "正在上传视频，为了保证避免引起上传失败，请稍后再试。");
            return;
        }
        requestPermission();
    }

    private void requestPermission() {
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                }).callback(new PermissionUtils.SimpleCallback() {
            @Override
            public void onGranted() {
                DownLoadVideoDialog downLoadVideoDialog = new DownLoadVideoDialog();
                downLoadVideoDialog.setDownLoadSuccessListener(VideoRemoveWatermarkActivity.this);
                downLoadVideoDialog.show(getSupportFragmentManager(), videoUrl);
            }

            @Override
            public void onDenied() {
                PromptHelper.showToast(VideoRemoveWatermarkActivity.this, "保存视频到本地需要使用存储卡使用权限，请授予相关权限。");
            }
        }).request();
    }

    @Override
    public void onDownloadSuccess(File file) {
        if (!isSaveToAlbum) {
            Intent intent = new Intent(this, TTVideoEditerAct.class);
            intent.putExtra(TCConstants.VIDEO_EDITER_IMPORT, true);
            intent.putExtra(TCConstants.VIDEO_EDITER_PATH, file.getAbsolutePath());
            intent.putExtra(TTConstant.EDITER_VIDEO_TYPE, TTConstant.VideoFrom.CLOUD_VIDEO_MARK);
            startActivity(intent);
        }
    }

    @Override
    public void videoWatermarkSuccess(String videoUrl) {
        this.videoUrl = videoUrl;
        if (videoUrl != null && !TextUtils.isEmpty(videoUrl)) {
            if (watermarkDialog == null) {
                watermarkDialog = new VideoDeleteWatermarkDialog();
            }
            watermarkDialog.setDownLoadClickListener(this);
            watermarkDialog.show(getSupportFragmentManager(), "removeWatermark");
        }
    }

    @Override
    public void videoLibListSuccess(VideoLibListInfo videoLibListInfo, boolean isMore) {

    }

    @Override
    public void videoLibTabListSuccess(VideoLibListInfo videoLibListInfo, boolean isMore) {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }
}
