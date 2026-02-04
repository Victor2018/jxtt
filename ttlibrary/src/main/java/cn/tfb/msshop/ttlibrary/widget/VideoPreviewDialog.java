package cn.tfb.msshop.ttlibrary.widget;

import android.support.v4.app.FragmentManager;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;


import cn.jzvd.JZMediaManager;
import cn.jzvd.JZUserActionStd;
import cn.jzvd.Jzvd;
import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;

/**
 * @author XiangBill
 * @date 2019-5-10
 * @description 視頻庫預覽視頻的弹窗
 * @params
 */
public class VideoPreviewDialog extends BaseDialog implements View.OnClickListener {

    private TTVideoPlayer nowPlayView;
    private LinearLayout rlVideoLibId;
    private ImageView ivClose;
    private View viewDistance;
    private TextView tvUse;
    private TextView tvId;
    private TextView tvTime;
    private String videoPath;
    private String videoLogo;
    private int videoId;//视频Id
    private int videoLength;//视频时长
    private int showType;//用來控制使用按鈕隱藏和顯示 0 默認不顯示 1 顯示
    private GiftGivingTabListEntity giftGivingTabListEntity;

    public VideoPreviewDialog() {
    }

    @Override
    protected int bindDialogLayout() {
        return R.layout.dialog_videolib_preview;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(final View view) {
        nowPlayView = view.findViewById(R.id.player_cloud_preview);
        tvUse = view.findViewById(R.id.tv_videoLibPreview_use);
        ivClose = view.findViewById(R.id.iv_videoLibPreview_close);
        tvId = view.findViewById(R.id.tv_videoLibId);
        tvTime = view.findViewById(R.id.tv_videoLibTime);
        rlVideoLibId = view.findViewById(R.id.rl_videoLibId);
//        viewDistance = view.findViewById(R.id.view_videoPreview);
        ivClose.setOnClickListener(this);
        tvUse.setOnClickListener(this);
        setAnimations(R.style.BottomDialog_Animation);
        setStyle();
        GlideUtils.loadRound(view.getContext(), videoLogo, R.color.black, R.color.black, nowPlayView.thumbImageView);
        nowPlayView.setWifiTip(new TTVideoPlayer.WifiTip() {
            @Override
            public boolean onShowWifiTip(JzvdStd jzvdStd) {
                showWifiDialog();
                return true;
            }
        });
        nowPlayView.setUp(videoPath, "", Jzvd.SCREEN_WINDOW_NORMAL);
        nowPlayView.startVideo(true);

        if (showType == 1) {
            tvUse.setVisibility(View.VISIBLE);
            rlVideoLibId.setVisibility(View.VISIBLE);
            tvId.setText("ID:"+ videoId);
            tvTime.setText(TCUtils.formattedTime(videoLength));
//            setGravity(Gravity.TOP);
//            viewDistance.setVisibility(View.VISIBLE);
        } else {
            tvUse.setVisibility(View.GONE);
            rlVideoLibId.setVisibility(View.GONE);
//            setGravity(Gravity.CENTER);
//            viewDistance.setVisibility(View.GONE);
        }
        setGravity(Gravity.CENTER);
    }


    public void show(FragmentManager manager, String tag, String videoLogo, String videoPath,int videoId,int videoLength) {
        this.videoLogo = videoLogo;
        this.videoPath = videoPath;
        this.showType = 1;
        this.videoId = videoId;
        this.videoLength = videoLength;
        super.show(manager, tag);
    }

    public void show(FragmentManager manager, String tag, int showType, GiftGivingTabListEntity giftGivingTabListEntity) {
        this.showType = showType;
        this.giftGivingTabListEntity = giftGivingTabListEntity;
        this.videoLogo = giftGivingTabListEntity.getVideoLogo();
        this.videoPath = giftGivingTabListEntity.getVideoUrl();
        super.show(manager, tag);
    }

    public void showWifiDialog() {
        final TTMsgDialog dialog = new TTMsgDialog();
        dialog.setMsg("当前为非wifi环境，是否使用流量观看视频");
        dialog.setConfirmClick("播放", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                nowPlayView.onEvent(JZUserActionStd.ON_CLICK_START_WIFIDIALOG);
                Jzvd.WIFI_TIP_DIALOG_SHOWED = true;
                nowPlayView.startVideo();
            }
        });
        dialog.setCancelClick("暂停播放", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                nowPlayView.clearFloatScreen();
            }
        });
        dialog.show(getChildFragmentManager(), "ttWifiTip");
    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_videoLibPreview_close) {
        } else if (viewId == R.id.tv_videoLibPreview_use) {
            if (listener != null) {
                listener.onClickDownload(videoPath);
            } else {
                if (givingListener != null) {
                    givingListener.onGivingVideoClick(giftGivingTabListEntity);
                }
            }
        }
        dismiss();
    }

    @Override
    public void onDestroy() {
        Jzvd.releaseAllVideos();
        super.onDestroy();
    }

    @Override
    public void onPause() {
        videoPause();
        super.onPause();
    }

//    @Override
//    public void onResume() {
//        videoResume();
//        super.onResume();
//    }

    public void videoPause() {
        if (nowPlayView != null) {
            nowPlayView.onVideoPause();
        }
    }

    public void videoResume() {
        if (nowPlayView != null) {
            nowPlayView.onVideoResume(false);
        }
    }

    private VideoPreviewDialog.OnDownLoadVideoClick listener;

    public void setDownLoadClickListener(VideoPreviewDialog.OnDownLoadVideoClick clickListener) {
        this.listener = clickListener;
    }

    /**
     * 视频库里的预览点击
     */
    public interface OnDownLoadVideoClick {
        void onClickDownload(String videoPath);
    }

    private VideoPreviewDialog.OnGivingVideoClick givingListener;

    public void setGivingListener(OnGivingVideoClick givingListener) {
        this.givingListener = givingListener;
    }

    /**
     * 送礼说的预览点击
     */
    public interface OnGivingVideoClick {
        void onGivingVideoClick(GiftGivingTabListEntity giftGivingTabListEntity);
    }
}
