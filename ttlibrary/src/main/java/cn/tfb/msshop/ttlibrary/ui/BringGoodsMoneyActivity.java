package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.BringGoodsVideoCollectInfo;
import cn.tfb.msshop.ttlibrary.entity.GoodsMoneyInfo;
import cn.tfb.msshop.ttlibrary.entity.MyVideoBean;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTMGoodsBean;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTBringGoodsPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTBringGoodsView;
import cn.tfb.msshop.ttlibrary.widget.TTProgressBarDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUnableAddProductDialog;

/**
 * @author XiangBill
 * @date 2019-10-16
 * @description 门店赚钱页面
 * @params
 */

public class BringGoodsMoneyActivity extends BaseActivity<TTBringGoodsPresenterImpl> implements Observer, ITTBringGoodsView {

    private DecimalFormat df = new DecimalFormat("0.00");
    private RelativeLayout rlChange;
    private RelativeLayout rlChangeVideo;
    private LinearLayout llRefresh;
    private TextView tvCutover;
    private TextView tvPreView;
    private TextView tvCutoverNoData;
    private TextView tvPublish;
    private TextView tvGotoPublish;
    private TextView tvTitle;
    private TextView tvEditTitle;
    private TextView tvVideoContent;
    private TextView tvPrice;
    private TextView tvPredict;
    private TextView tvChange;
    private ImageView ivVideoPlay;
    private ImageView ivCommodityImg;
    private ImageView ivVideoImg;
    private ImageView ivService;
    private RelativeLayout rlRoot;
    private RelativeLayout rlNoData;
    private RelativeLayout rlVideoData;

    private ProductInfo productInfo;//商品对象
    private TTVideoInfo videoItem;//视频对象
    private ServiceInfo serviceInfo;//服务对象
    public static final String VIDEO_INFO = "videoInfo";
    public static final String PRODUCT_INFO = "productInfo";
    public static final String SERVICE_INFO = "serviceInfo";
    public final int webViewRequestCode = 30;
    private TTVideoInfo uploadVideoInfo;
    private boolean isStartSave = false;

    public static void start(Context context) {
        Intent starter = new Intent(context, BringGoodsMoneyActivity.class);
        context.startActivity(starter);
    }

    public static void start(Context context, TTVideoInfo videoItem) {
        Intent starter = new Intent(context, BringGoodsMoneyActivity.class);
        starter.putExtra(VIDEO_INFO, videoItem);
        context.startActivity(starter);
    }

    public static void start(Context context, TTVideoInfo videoItem, ProductInfo productInfo, ServiceInfo serviceInfo) {
        Intent starter = new Intent(context, BringGoodsMoneyActivity.class);
        starter.putExtra(VIDEO_INFO, videoItem);
        starter.putExtra(PRODUCT_INFO, productInfo);
        starter.putExtra(SERVICE_INFO, serviceInfo);
        context.startActivity(starter);
    }

    @Override
    protected TTBringGoodsPresenterImpl createPresenter() {
        return new TTBringGoodsPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_bring_goods_money_layout;
    }

    @Override
    protected void initView() {
        videoItem = (TTVideoInfo) getIntent().getSerializableExtra(VIDEO_INFO);
        productInfo = (ProductInfo) getIntent().getSerializableExtra(PRODUCT_INFO);
        serviceInfo = (ServiceInfo) getIntent().getSerializableExtra(SERVICE_INFO);
        TTVideoActUtils.addTTActivity(this);
        DataObservable.getInstance().addObserver(this);
        rlRoot = findViewById(R.id.rl_bringGoodsRoot);
        ivVideoPlay = findViewById(R.id.iv_bringGoodsMoney_videoPlay);
        rlChange = findViewById(R.id.rl_bringGoodsMoney_change);
        rlChangeVideo = findViewById(R.id.rl_bringGoodsMoney_changeVideo);
        tvCutover = findViewById(R.id.tv_bringGoodsMoney_cutover);
        tvPreView = findViewById(R.id.tv_bringGoodsMoney_preview);
        tvCutoverNoData = findViewById(R.id.tv_bringGoodsMoney_cutoverNoData);
        tvPublish = findViewById(R.id.tv_bringGoodsMoney_publish);
        tvGotoPublish = findViewById(R.id.iv_bringGoodsMoney_gotoPublish);
        ivCommodityImg = findViewById(R.id.iv_bringGoodsMoney_img);
        ivVideoImg = findViewById(R.id.iv_bringGoodsMoney_videoImg);
        tvTitle = findViewById(R.id.tv_bringGoodsMoney_title);
        tvPrice = findViewById(R.id.tv_bringGoodsMoney_price);
        tvPredict = findViewById(R.id.tv_bringGoodsMoney_predict);
        tvEditTitle = findViewById(R.id.tv_bringGoodsMoney_editTitle);
        tvVideoContent = findViewById(R.id.tv_bringGoodsMoney_videoContent);
        rlNoData = findViewById(R.id.rl_bringGoodsMoney_noData);
        rlVideoData = findViewById(R.id.rl_bringGoodsMoney_data);
        llRefresh = findViewById(R.id.ll_bringGoodsMoney_refresh);
        ivService = findViewById(R.id.iv_bringGoodsMoney_service);
        tvChange = findViewById(R.id.tv_bringGoodsMoney_change);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null) {
            TTVideoInfo videoItem = (TTVideoInfo) intent.getSerializableExtra(VIDEO_INFO);
            ProductInfo productInfo = (ProductInfo) intent.getSerializableExtra(PRODUCT_INFO);
            ServiceInfo serviceInfo = (ServiceInfo) intent.getSerializableExtra(SERVICE_INFO);

            if (videoItem != null) {
                this.videoItem = videoItem;
            }
            if (productInfo != null) {
                this.productInfo = productInfo;
                this.serviceInfo = null;
            }
            if (serviceInfo != null) {
                this.serviceInfo = serviceInfo;
                this.productInfo = null;
            }
            initData();
        }
    }

    private void viewStatus() {
        tvPreView.setEnabled(videoItem != null && (productInfo != null || serviceInfo != null));
        tvPublish.setEnabled(videoItem != null && (productInfo != null || serviceInfo != null));
    }

    @Override
    protected void initData() {
        viewStatus();
        if ((productInfo != null || serviceInfo != null) && videoItem != null) {
            updateVideo();
            updateProduct();
        } else {
            updateVideo();
            updateProduct();
            mBasePresenter.getGoodsData(true, true, videoItem);
        }
        if (TTConfig.userAccount == null) {
            mBasePresenter.checkBlacklist(this, false);
        }
    }

    @Override
    protected void registerListener() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        rlChange.setOnClickListener(this);
        rlChangeVideo.setOnClickListener(this);
        tvCutover.setOnClickListener(this);
        ivVideoPlay.setOnClickListener(this);
        tvPreView.setOnClickListener(this);
        tvGotoPublish.setOnClickListener(this);
        tvEditTitle.setOnClickListener(this);
        tvCutoverNoData.setOnClickListener(this);
        tvPublish.setOnClickListener(this);
        ivCommodityImg.setOnClickListener(this);
        ivVideoImg.setOnClickListener(this);
        rlRoot.setOnClickListener(this);
        llRefresh.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.rl_bringGoodsMoney_changeVideo || id == R.id.iv_bringGoodsMoney_videoImg) {
            BringGoodsSelectVideoActivity.start(this);
        } else if (id == R.id.iv_bringGoodsMoney_img || id == R.id.rl_bringGoodsRoot) {
            if (productInfo != null) {
                TTConfig.openProductDetailPage(this, productInfo.mprodId, productInfo.productId, null);
            } else {
                if (serviceInfo != null) {
                    TTConfig.openWebView(BringGoodsMoneyActivity.this, TTNetWork.urlAddUserLoginInfo(serviceInfo.serviceUrl));
                }
            }
        } else if (id == R.id.tv_bringGoodsMoney_cutover || id == R.id.tv_bringGoodsMoney_cutoverNoData) {
            TTTMGoodsBean bean = null;
            if (productInfo != null) {
                bean = productInfo.toTMGood();
            } else if (serviceInfo != null) {
                bean = serviceInfo.toTMGood();
            }
            Map<String, String> map = new HashMap<>();
            map.put("userId", TTConfig.getUserId());
            map.put("loginToken", TTConfig.getUserLoginToken());
            if (bean != null) {
//                bean.resourceUrl = "https://mall-h5.dg-mall.com/mall-h5/product/detail?mproId=16438843&mskuId=16491757&agentcode=02000148";
                String json = JSON.toJSONString(bean);
                map.put("goods", Uri.encode(json));
//                map.put("goods",json);
            }
//            String url = TTNetWork.getToneMengHost()+TTConstant.TT_SWITCH_ARTICLE+"?"+"userId=" + TTConfig.getUserId()
//                    + "&loginToken=" + TTConfig.getUserLoginToken() + "&goods=" + JSON.toJSONString(productInfo);
//            WebActivity2.newInstanceResult(this, "文章详情", TTNetWork.getTongMengUrl(TTConstant.TT_SWITCH_ARTICLE, map));
            TTConfig.openWebView(this, TTNetWork.getTongMengUrl(TTConstant.TT_SWITCH_ARTICLE, map));
        } else if (id == R.id.tv_bringGoodsMoney_preview) {
            if (productInfo != null) {
                BringGoodsPreviewActivity.start(this, productInfo, videoItem.getVideoUrl(), videoItem.getVideoLogo());
            } else {
                if (serviceInfo != null) {
                    BringGoodsPreviewActivity.start(this, serviceInfo, videoItem.getVideoUrl(), videoItem.getVideoLogo());
                }
            }
        } else if (id == R.id.iv_bringGoodsMoney_gotoPublish) {
            TTVideoRecodeManage.getInstance().startRecordVideoPage(this, getSupportFragmentManager(), this);
        } else if (id == R.id.rl_bringGoodsMoney_change) {
            ProductAdditionActivity.intentStart(this);
        } else if (id == R.id.tv_bringGoodsMoney_editTitle) {
            if (productInfo != null) {
                ProductTitleEditingActivity.intentStart(this, productInfo);
            } else {
                ProductTitleEditingActivity.intentStart(this, serviceInfo);
            }
        } else if (id == R.id.tv_bringGoodsMoney_publish) {
            if (TTConfig.userAccount == null) {
                isStartSave = true;
                mBasePresenter.checkBlacklist(this, true);
            } else {
                mBasePresenter.isNeedMoreVideo(videoItem.getId());
            }
        } else if (id == R.id.iv_bringGoodsMoney_banner) {
            WebActivity2.newInstance(getContext(), "带货攻略", TTNetWork.getWebUrl(TTConstant.TT_TAKE_GOODS_PSP, null));
        } else if (id == R.id.ll_bringGoodsMoney_refresh) {
//            videoItem = null;
//            productInfo = null;
//            serviceInfo = null;
            mBasePresenter.getGoodsData(true, true, videoItem);
        }
    }

    /**
     * 字符Base64加密
     *
     * @param str
     * @return
     */
    public static String encodeToString(String str) {
        try {
            return Base64.encodeToString(str.getBytes("UTF-8"), Base64.DEFAULT);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return str;
    }

    /**
     * 保存
     */
    private void save() {
        if (TTConfig.userAccount != null && TTConfig.userAccount.getHasPriVideoRelProduct() == 1) {
            if (productInfo == null && serviceInfo == null) {
                ToastUtils.show(this, "商品信息或服务信息不能为空");
            } else if (videoItem == null) {
                ToastUtils.show(this, "视频信息不能为空");
            } else if (productInfo != null && productInfo.productId == 0) {
                ToastUtils.show(this, "商品SKUId为空");
            } else {
                if (productInfo != null) {
                    mBasePresenter.goodsPublish(videoItem.getId(), videoItem.getUserId(), Integer.valueOf(TTConfig.getUserId()),
                            videoItem.getRelResTyp(), productInfo.productId, productInfo.productShortTitle,
                            productInfo.productFullTitle, productInfo.viewProductUrl, productInfo.productMainImgUrl, 2);
                } else {
                    mBasePresenter.goodsPublish(videoItem.getId(), videoItem.getUserId(), Integer.valueOf(TTConfig.getUserId()),
                            videoItem.getRelResTyp(), serviceInfo.id, serviceInfo.productShortTitle,
                            serviceInfo.goodsName, serviceInfo.serviceUrl, serviceInfo.goodsImage, 3);
                }
            }
        } else {  //无商品添加权限
            TTUnableAddProductDialog addProductDialog = new TTUnableAddProductDialog();
            addProductDialog.show(getSupportFragmentManager(), "TTUnableAddProductDialog");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 10 && resultCode == RESULT_OK) {
            videoItem = (TTVideoInfo) data.getSerializableExtra("videoItem");
            updateVideo();
        } else if (requestCode == 20 && resultCode == RESULT_OK) {
            onBackPressed();
        } else if (requestCode == webViewRequestCode && resultCode == RESULT_OK) {

        }
    }

    @Override
    public void update(Observable o, Object data) {
        if (data instanceof ProductInfo) {
            productInfo = (ProductInfo) data;
            serviceInfo = null;
        } else if (data instanceof ServiceInfo) {
            serviceInfo = (ServiceInfo) data;
            productInfo = null;
        }
        MainHandler.runMainThread(new Runnable() {
            @Override
            public void run() {
                updateProduct();
                viewStatus();
            }
        });
    }

    private void updateVideo() {
        if (videoItem != null) {
            rlVideoData.setVisibility(View.VISIBLE);
            rlNoData.setVisibility(View.GONE);
            tvVideoContent.setText(videoItem.getVideoExplain());
            GlideUtils.loadRound(this, videoItem.getVideoLogo(), R.mipmap.ic_default_img, R.mipmap.ic_default_img, ivVideoImg);
        } else {
            rlVideoData.setVisibility(View.GONE);
            rlNoData.setVisibility(View.VISIBLE);
        }
    }

    private void updateProduct() {
        if (productInfo != null) {
            try {
                tvPrice.setText(productInfo.sellPrice.startsWith("¥") ? productInfo.sellPrice : ("¥" + df.format(Double.parseDouble(productInfo.sellPrice))));
            } catch (Exception e) {
                tvPrice.setText(productInfo.sellPrice.startsWith("¥") ? productInfo.sellPrice : ("¥" + productInfo.sellPrice));
            }
            tvChange.setText("更换商品");
            tvPredict.setText("预计赚¥" + df.format(productInfo.shareProfit));
            if (productInfo.productShortTitle != null && !TextUtils.isEmpty(productInfo.productShortTitle)) {
                tvTitle.setText(productInfo.productShortTitle);
            } else {
                tvTitle.setText(productInfo.productFullTitle);
            }
            ivService.setVisibility(View.GONE);
            GlideUtils.loadRound(this, productInfo.productMainImgUrl, R.mipmap.ic_default_img, R.mipmap.ic_default_img, ivCommodityImg);
        } else if (serviceInfo != null) {
            if (!TextUtils.isEmpty(serviceInfo.price)) {
                try {
                    tvPrice.setText(serviceInfo.price.startsWith("¥") ? serviceInfo.price : ("¥" + df.format(Double.parseDouble(serviceInfo.price))));
                } catch (Exception e) {
                    tvPrice.setText(serviceInfo.price.startsWith("¥") ? serviceInfo.price : ("¥" + serviceInfo.price));
                }
            }
            tvChange.setText("更换");
            tvPredict.setText("预计赚¥" + df.format(serviceInfo.pmdAmount));
            if (serviceInfo.productShortTitle != null && !TextUtils.isEmpty(serviceInfo.productShortTitle)) {
                tvTitle.setText(serviceInfo.productShortTitle);
            } else {
                tvTitle.setText(serviceInfo.goodsName);
            }
            ivService.setVisibility(View.VISIBLE);
            GlideUtils.loadRound(this, serviceInfo.goodsImage, R.mipmap.ic_default_img, R.mipmap.ic_default_img, ivCommodityImg);
        }
    }

    @Override
    public void goodsPublishSuccess() {
        ToastUtils.show(this, "发布成功");
        List<TTVideoInfo> ttVideoInfoList = new ArrayList<>();
        ttVideoInfoList.add(videoItem);
        if (!ttVideoInfoList.isEmpty()) {
            TTPlayVideoActivity.start(this, TTPlayVideoActivity.GOODS_PUBLISH_SUCCEED, ttVideoInfoList);
        }
        finish();
    }

    @Override
    public void getGoodsInfoSuccess(GoodsMoneyInfo goodsMoneyInfo, boolean isMore) {
        if (goodsMoneyInfo != null) {
            //代表是刷新换一批
            if (isMore) {
                if (goodsMoneyInfo.goods != null) {
                    productInfo = goodsMoneyInfo.goods;
                } else if (goodsMoneyInfo.service != null) {
                    serviceInfo = goodsMoneyInfo.service;
                }
                if (goodsMoneyInfo.video != null) {
                    videoItem = goodsMoneyInfo.video;
                }
            } else {
                if (productInfo == null) {
                    productInfo = goodsMoneyInfo.goods;
                } else if (serviceInfo == null) {
                    serviceInfo = goodsMoneyInfo.service;
                }
                if (videoItem == null) {
                    videoItem = goodsMoneyInfo.video;
                }
            }
        }
        viewStatus();
        updateProduct();
        updateVideo();
    }

    @Override
    public void getUserInfoSuccess() {
        if (isStartSave) {
            isStartSave = false;
            save();
        }
    }

    @Override
    public void checkProductPermissionSuccess(TTTakeGoodEntity entity) {
        if (entity != null) {
            if (entity.needMore > 0) {
                toast("带货视频不足，请去发布视频再进行带货");
            } else {
                save();
            }
        }
    }

    @Override
    public void getCollectListSuccess(BringGoodsVideoCollectInfo bringGoodsVideoCollectInfo, boolean isMore) {

    }

    @Override
    public void getMyVideoListSuccess(MyVideoBean myVideoBean, boolean isMore) {

    }


    @Subscribe
    public void onEvent(TXUGCPublishTypeDef.TXPublishParam event) {
        if (event.startClassName.equals(getClass().getName())
                && event.startClassHashcode == hashCode()) {
            TTProgressBarDialog dialog = new TTProgressBarDialog();
            dialog.show(getSupportFragmentManager(), this, new TTProgressBarDialog.OnPublishCompleteInterface() {
                @Override
                public void onStartPublish(TTVideoInfo info) {
                    uploadVideoInfo = info;
                }

                @Override
                public void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param) {

                }

                @Override
                public void onPublishServerComplete(int publishId, String videoUrl, String coverUrl, int videoId) {
                    if (uploadVideoInfo != null && uploadVideoInfo.getId() == publishId) {
                        uploadVideoInfo.setVideoUrl(videoUrl);
                        uploadVideoInfo.setVideoLogo(coverUrl);
                        uploadVideoInfo.setId(videoId);
                        videoItem = uploadVideoInfo;
                        uploadVideoInfo = null;
                        updateVideo();
                        viewStatus();
                    }
                }

                @Override
                public void onPublishFail(int publishId, String msg) {
                    uploadVideoInfo = null;
                }
            });
            dialog.uploadVideo2(event);
        }
    }
}
