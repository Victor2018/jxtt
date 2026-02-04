package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenterImpl;

import cn.jzvd.JZUserActionStd;
import cn.jzvd.Jzvd;
import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTVideoPlayer;

/**
 * @author XiangBill
 * @date 2019-10-17
 * @description 视频预览页面
 * @params
 */

public class BringGoodsPreviewActivity extends BaseActivity<BasePresenterImpl> {

    private static final String PRODUCT_INFO = "productInfo";
    private static final String SERVICE_INFO = "serviceInfo";
    private static final String VIDEO_URL = "videoUrl";
    private static final String VIDEO_LOGO_URL = "videoLogo";
    private TTVideoPlayer nowPlayView;
    private ImageView ivClose;
    private ImageView ivImageLogo;
    private TextView tvTitle;
    private TextView tvContent;
    private ProductInfo productInfo;
    private ServiceInfo serviceInfo;
    private String videoUrl;
    private String videoLogo;

    public static void start(Activity context, ProductInfo productInfo, String videoUrl, String videoLogo) {
        Intent starter = new Intent(context, BringGoodsPreviewActivity.class);
        starter.putExtra(PRODUCT_INFO, productInfo);
        starter.putExtra(VIDEO_URL, videoUrl);
        starter.putExtra(VIDEO_LOGO_URL, videoLogo);
        context.startActivity(starter);
    }

    public static void start(Activity context, ServiceInfo productInfo, String videoUrl, String videoLogo) {
        Intent starter = new Intent(context, BringGoodsPreviewActivity.class);
        starter.putExtra(SERVICE_INFO, productInfo);
        starter.putExtra(VIDEO_URL, videoUrl);
        starter.putExtra(VIDEO_LOGO_URL, videoLogo);
        context.startActivity(starter);
    }


    @Override
    protected BasePresenterImpl createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_bring_goods_preview;
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        productInfo = (ProductInfo) getIntent().getSerializableExtra(PRODUCT_INFO);
        serviceInfo = (ServiceInfo) getIntent().getSerializableExtra(SERVICE_INFO);
        videoUrl = getIntent().getStringExtra(VIDEO_URL);
        videoLogo = getIntent().getStringExtra(VIDEO_LOGO_URL);
        nowPlayView = findViewById(R.id.player_preview);
        ivClose = findViewById(R.id.iv_videoClose);
        ivImageLogo = findViewById(R.id.iv_previewLogo);
        tvTitle = findViewById(R.id.tv_previewTitle);
        tvContent = findViewById(R.id.tv_previewContent);
        initPlayView();
    }

    private void initPlayView() {
        GlideUtils.load(this, videoLogo, R.color.black, R.color.black, nowPlayView.thumbImageView);
        nowPlayView.setWifiTip(new TTVideoPlayer.WifiTip() {
            @Override
            public boolean onShowWifiTip(JzvdStd jzvdStd) {
                showWifiDialog();
                return true;
            }
        });
        nowPlayView.setUp(videoUrl, "", Jzvd.SCREEN_WINDOW_NORMAL);
        nowPlayView.startVideo(true);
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
        dialog.show(getSupportFragmentManager(), "ttWifiTip");
    }

    @Override
    protected void onDestroy() {
        Jzvd.releaseAllVideos();
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        if (nowPlayView != null) {
            nowPlayView.onVideoPause();
        }
        super.onPause();
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        if (productInfo != null) {
            tvTitle.setText("视频中的商品");
            tvContent.setText(productInfo.productFullTitle);
            GlideUtils.loadRound(this, productInfo.productMainImgUrl, R.color.black, R.color.black, ivImageLogo);
        }
        if(serviceInfo!=null){
            tvTitle.setText("视频中的服务");
            tvContent.setText(serviceInfo.goodsName);
            GlideUtils.loadRound(this, serviceInfo.goodsImage, R.color.black, R.color.black, ivImageLogo);
        }
    }

    @Override
    protected void registerListener() {
        ivClose.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_videoClose) {
            onBackPressed();
        }
    }
}
