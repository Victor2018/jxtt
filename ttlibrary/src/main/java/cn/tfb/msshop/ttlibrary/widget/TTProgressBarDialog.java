package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.support.v4.app.FragmentManager;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.TTPublishUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;

public class TTProgressBarDialog extends BaseDialog implements TTPublishUtils.OnPublishListener {

    private FrameLayout videoLayout;
    private CircleProgressBar proView;
    private TextView tvStatus;
    private Context context;
    private OnPublishCompleteInterface onPublishCompleteInterface;

    public TTProgressBarDialog() {
    }

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_download_video_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_ALL;
    }

    @Override
    protected void initSet(View view) {
        setCancelable(false);
        setStyle();
        tvStatus = view.findViewById(R.id.tv_downLoad_status);
        videoLayout = view.findViewById(R.id.video_layout);
        proView = view.findViewById(R.id.pro_view);
        initView();
    }

    public void uploadVideo(TXUGCPublishTypeDef.TXPublishParam param) {
        LogUtils.e("准备上传");
        TTPublishUtils utils = new TTPublishUtils(param);
        utils.setOnPublishListener(this);
        utils.startPublishGiftGiving();
    }

    public void uploadVideo2(TXUGCPublishTypeDef.TXPublishParam param) {
        LogUtils.e("准备上传");
        TTPublishUtils utils = new TTPublishUtils(param);
        utils.setOnPublishListener(this);
        utils.startPublish();
    }

    private void initView() {
        tvStatus.setText("正在上传中...");
    }

    public void show(FragmentManager manager, Context context, OnPublishCompleteInterface onPublishCompleteInterface) {
        super.show(manager, "progressDialog");
        this.onPublishCompleteInterface = onPublishCompleteInterface;
        this.context = context;
    }

    @Override
    public void dismiss() {
        onPublishCompleteInterface = null;
        super.dismiss();
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onStartPublish(TTVideoInfo info) {
        if (onPublishCompleteInterface != null){
            onPublishCompleteInterface.onStartPublish(info);
        }
    }

    @Override
    public void onPublishProgress(int id, int progress) {
        proView.setProgress(progress);
    }

    @Override
    public void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param) {
        if (onPublishCompleteInterface != null) {
            onPublishCompleteInterface.onPublishComplete(param);
        }
    }

    @Override
    public void onPublishError(int id, String msg) {
        ToastUtils.show(context, msg);
        if (onPublishCompleteInterface!=null)
            onPublishCompleteInterface.onPublishFail(id,msg);
        dismiss();
    }

    @Override
    public void onPushServerComplete(int publishId, String videoUrl, String coverUrl, int videoId) {
            if (onPublishCompleteInterface !=null){
                onPublishCompleteInterface.onPublishServerComplete(publishId,videoUrl,coverUrl,videoId);
            }
            dismiss();
    }

    @Override
    public void onPushServerFail(int publishId,String msg) {
        ToastUtils.show(context, msg);
        if (onPublishCompleteInterface!=null)
            onPublishCompleteInterface.onPublishFail(publishId,msg);
        dismiss();
    }

    public interface OnPublishCompleteInterface {
        void onStartPublish(TTVideoInfo info);
        void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param);
        void onPublishServerComplete(int publishId, String videoUrl, String coverUrl, int videoId);
        void onPublishFail(int publishId,String msg);
    }
}
