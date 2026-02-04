package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.support.constraint.Group;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.amap.api.maps.AMap;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.VisibleRegion;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.mvp.base.util.SystemBarTintManager;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SquareBottomSheetStoreAdapter;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.MarkerInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailParm;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailReq;
import cn.tfb.msshop.ttlibrary.entity.ShopProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareShopParm;
import cn.tfb.msshop.ttlibrary.entity.SquareShopReq;
import cn.tfb.msshop.ttlibrary.entity.UserInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.ShopDetailPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.SquareShopPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.ShopCheckInPeopleAct;
import cn.tfb.msshop.ttlibrary.ui.ShopCheckInRecordingAct;
import cn.tfb.msshop.ttlibrary.util.AppUtil;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserPageInteractiveDataBean;
import cn.tfb.msshop.ttlibrary.util.square.Cluster;
import cn.tfb.msshop.ttlibrary.view.ShopDetailView;
import cn.tfb.msshop.ttlibrary.view.SquareShopView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.SquareBottomSheetLayout;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.TTChannelShopSignSuccessDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUserCardInfoDialog;

import static com.mvp.base.util.StatusBarUtils.transparencyBar;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareStoreInfoDialog.java
 * Author: Victor
 * Date: 2019/10/18 15:05
 * Description: 分销网店 dialog
 * -----------------------------------------------------------------
 */
public class SquareShopBottomSheetDialog extends AbsCommonDialog implements View.OnClickListener,
        SquareBottomSheetLayout.OnProgressListener, AdapterView.OnItemClickListener,
        SquareShopView<SquareShopReq>,LMRecyclerView.OnLoadMoreListener,ShopDetailView<ShopDetailReq> {

    private String TAG = "SquareShopBottomSheetDialog";

    private RelativeLayout mRlMain;
    private SquareBottomSheetLayout mSquareBottomSheetLayout;
    private LinearLayout mLlBottomSheetTitle;
    private ImageView mIvBack,mIvSearch;
    private TextView mTvBottomSheetHeader;
    private View mLineBottomSheetHeader;
    private LMRecyclerView mRvStore;

    private SquareShopPresenterImpl squareShopPresenter;
    private SquareBottomSheetStoreAdapter mSquareBottomSheetStoreAdapter;
    private AMap aMap;

    private int currentPage = 1;

    private OnShopItemClickListener mOnShopItemClickListener;
    private ShopDetailPresenterImpl shopDetailPresenter;
    private LoadingDialog mLoadingDialog;

    public SquareShopBottomSheetDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_shop_bottom_sheet;
    }


    @Override
    protected void handleWindow(Window window) {
        //底部弹出
//        window.setGravity(Gravity.BOTTOM);//这里不能设置Gravity.BOTTOM 会导致title无法填充状态栏
        window.setGravity(Gravity.TOP | Gravity.RIGHT);

        window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_PANEL);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels;
        wlp.height = DeviceUtils.getDisplayMetrics(mContext).heightPixels;
        wlp.windowAnimations = R.style.BottomDialogAnimShow;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
        initData();
    }

    private void initialize () {
        squareShopPresenter = new SquareShopPresenterImpl(this);
        shopDetailPresenter = new ShopDetailPresenterImpl(this);

        mLoadingDialog = new LoadingDialog(mContext);

        mRlMain = findViewById(R.id.rl_bottom_sheet_main);
        mSquareBottomSheetLayout = findViewById(R.id.square_bottom_sheet);
        mLlBottomSheetTitle = findViewById(R.id.ll_bottom_sheet_title);
        mIvBack = findViewById(R.id.iv_bottom_sheet_back);
        mIvSearch = findViewById(R.id.iv_bottom_sheet_search);
        mTvBottomSheetHeader = findViewById(R.id.tv_bottom_sheet_header);
        mLineBottomSheetHeader = findViewById(R.id.line_bottom_sheet_header);
        mRvStore = findViewById(R.id.rv_square_bottom_sheet_store);

        mSquareBottomSheetLayout.setOnProgressListener(this);
        mSquareBottomSheetLayout.setRecyclerView(mRvStore);

        mRlMain.setOnClickListener(this);
        mIvBack.setOnClickListener(this);
        mIvSearch.setOnClickListener(this);

        mSquareBottomSheetStoreAdapter = new SquareBottomSheetStoreAdapter(mContext,this);
        mSquareBottomSheetStoreAdapter.setSearchStr("美食");
        mSquareBottomSheetStoreAdapter.setHeaderVisible(false);
        mSquareBottomSheetStoreAdapter.setFooterVisible(false);
        mSquareBottomSheetStoreAdapter.setEndTextColor(R.color.color_BDBDBD);
        mRvStore.setAdapter(mSquareBottomSheetStoreAdapter);

        mRvStore.setLoadMoreListener(this);

    }

    private void initData () {
        sendSquareShopRequest();
    }

    public void sendSquareShopRequest() {
        Loger.e(TAG, "sendSquareShopRequest()......");
        if (squareShopPresenter == null) return;

        SquareShopParm parm = new SquareShopParm();
        parm.pageNo = currentPage;
        parm.dataType = 6;
        VisibleRegion region = getVisiblePoint();
        if (region != null) {
            parm.alati = region.farLeft.latitude;
            parm.alongt = region.farLeft.longitude;
            parm.blati = region.farRight.latitude;
            parm.blongt = region.farRight.longitude;
            parm.clati = region.nearLeft.latitude;
            parm.clongt = region.nearLeft.longitude;
        }
        squareShopPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SQUARE_SHOP_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
    }

    @Override
    public void OnSquareShop(SquareShopReq data, String msg) {
        showSquareShopData(data,msg);
    }

    @Override
    public void OnLoadMore() {
        currentPage++;
        sendSquareShopRequest();
    }

    private void showSquareShopData (SquareShopReq data, String msg) {
        Loger.e(TAG,"showSquareShopData()......");

        if (data == null) {
//            mLlNoData.setVisibility(View.VISIBLE);
            ToastUtils.show(mContext,msg);
            return;
        }
        if (data.result == null) {
//            mLlNoData.setVisibility(View.VISIBLE);
            ToastUtils.show(mContext,msg);
            return;
        }
        if (data.result.distributionPointList == null) {
//            mLlNoData.setVisibility(View.VISIBLE);
            mSquareBottomSheetStoreAdapter.clear();
            mSquareBottomSheetStoreAdapter.notifyDataSetChanged();
            return;
        }

        if (currentPage == 1) {
            mSquareBottomSheetStoreAdapter.clear();
//            mLlNoData.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
        }
        mSquareBottomSheetStoreAdapter.setFooterVisible(true);
        mSquareBottomSheetStoreAdapter.add(data.result.distributionPointList);
        if (data.result.distributionPointList.size() < WebConfig.PAGE_SIZE) {
            mRvStore.setHasMore(false);
            mSquareBottomSheetStoreAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvStore.setHasMore(true);
            mSquareBottomSheetStoreAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        mSquareBottomSheetStoreAdapter.notifyDataSetChanged();
    }

    private void sendShopDetailRequest (String shopId) {
        Loger.e(TAG,"sendShopDetailRequest()......");
        if (mContext == null) return;
        if (shopDetailPresenter == null) return;
        final ShopDetailParm parm = new ShopDetailParm();
        parm.shopId = shopId;
        parm.dataType = 1;
        parm.userId = TTConfig.getUserIdInt();
        parm.loginToken = TTConfig.getUserLoginToken();


        AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();
        if (aMapLocation != null) {
            parm.longitude = aMapLocation.getLongitude();
            parm.latitude = aMapLocation.getLatitude();
            shopDetailPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SHOP_DETAIL_URL),
                    WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
            if (mLoadingDialog != null) {
                mLoadingDialog.show();
            }
        } else {
            LocationUtil.getInstance().getLocation(new LocationUtil.LocationListener() {
                @Override
                public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
                    if (aMapLocation != null) {
                        parm.longitude = aMapLocation.getLongitude();
                        parm.latitude = aMapLocation.getLatitude();
                        shopDetailPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SHOP_DETAIL_URL),
                                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
                        if (mLoadingDialog != null) {
                            mLoadingDialog.show();
                        }
                    }
                }

                @Override
                public void onLocationDisable(boolean hasHistory) {

                }
            });
        }
    }

    private VisibleRegion getVisiblePoint() {
        if (aMap == null) return null;
        VisibleRegion visibleRegion = aMap.getProjection().getVisibleRegion();
        if (visibleRegion == null) return null;
        return visibleRegion;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_bottom_sheet_back) {
            if (mSquareBottomSheetLayout.isExpended()) {
                mSquareBottomSheetLayout.collapse();
            }
        } else if (id == R.id.iv_bottom_sheet_search) {
            SearchActivity2.startAct(AppUtil.findActivity(mContext), SearchActivity2.SEARCH_TYPE_SQUARE);
        } else if (id == R.id.rl_bottom_sheet_main) {
            if (!mSquareBottomSheetLayout.isExpended()) {
                dismiss();
            }
        }
    }


    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        sendShopDetailRequest(mSquareBottomSheetStoreAdapter.getItem(position).shopId);
    }

    @Override
    public void onProgress(float progress) {
//        Loger.e(TAG,"onProgress()......progress = " + progress);
        mLlBottomSheetTitle.setAlpha(progress < 0.9f ? 0f : progress);
        mLineBottomSheetHeader.setVisibility(progress > 0.9f ? View.VISIBLE : View.GONE);
        mTvBottomSheetHeader.setVisibility(progress > 0.9f ? View.GONE : View.VISIBLE);
        mIvBack.setEnabled(progress == 1f);
        mIvSearch.setEnabled(progress == 1f);

        StatusBarUtil.translucentStatusBar(AppUtil.findActivity(mContext), true, progress > 0.9f);

    }

    public void setAMap(AMap aMap) {
        this.aMap = aMap;
    }

    @Override
    public void onDestroy() {
        if (squareShopPresenter != null) {
            squareShopPresenter.detachView();
            squareShopPresenter = null;
        }
        if (shopDetailPresenter != null) {
            shopDetailPresenter.detachView();
            shopDetailPresenter = null;
        }
    }

    public void setOnShopItemClickListener(OnShopItemClickListener listener) {
        mOnShopItemClickListener = listener;
    }

    @Override
    public void OnShopDetail(ShopDetailReq data, String msg) {
        Loger.e(TAG,"OnShopDetail()......");
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.show(mContext,msg);
            return;
        }
        if (mOnShopItemClickListener != null) {
            mOnShopItemClickListener.OnShopItemClick(data.result);
        }
    }

    public interface OnShopItemClickListener {
        void OnShopItemClick(ShopDetailData data);
    }

}
