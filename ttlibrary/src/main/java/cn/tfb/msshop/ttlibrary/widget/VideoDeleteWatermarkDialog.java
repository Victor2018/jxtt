package cn.tfb.msshop.ttlibrary.widget;

import android.support.v4.app.FragmentManager;
import android.view.Gravity;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author XiangBill
 * @date 2019-5-8
 * @description 视频去水印成功的弹窗
 * @params
 */
public class VideoDeleteWatermarkDialog extends BaseDialog implements View.OnClickListener {

    @Override
    protected int bindDialogLayout() {
        return R.layout.dialog_video_remove_watermark;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        view.findViewById(R.id.iv_watermark_close).setOnClickListener(this);
        view.findViewById(R.id.iv_watermark_publish).setOnClickListener(this);
        view.findViewById(R.id.iv_watermark_saveAlbum).setOnClickListener(this);
        setAnimations(R.style.BottomDialog_Animation);
        setGravity(Gravity.CENTER);
        setStyle();
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_watermark_close) {
        } else if (viewId == R.id.iv_watermark_publish) {
            if (listener != null) listener.onClickDownload(false);
        } else if (viewId == R.id.iv_watermark_saveAlbum) {
            if (listener != null) listener.onClickDownload(true);
        }
        dismiss();
    }

    public void show(FragmentManager manager, String tag) {
        super.show(manager, tag);
    }

    private OnDownLoadVideoClick listener;

    public void setDownLoadClickListener(OnDownLoadVideoClick clickListener) {
        this.listener = clickListener;
    }

    public interface OnDownLoadVideoClick {
        void onClickDownload(boolean isSaveToAlbum);
    }
}
