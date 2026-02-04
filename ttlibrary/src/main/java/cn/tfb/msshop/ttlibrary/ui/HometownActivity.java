package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.HometownerAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TurnUpHometownerAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.FollowParm;
import cn.tfb.msshop.ttlibrary.entity.HometownParm;
import cn.tfb.msshop.ttlibrary.entity.HometownReq;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.entity.MyFollowParm;
import cn.tfb.msshop.ttlibrary.entity.MyFollowReq;
import cn.tfb.msshop.ttlibrary.holder.HometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.presenter.impl.FollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.HometownPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyFollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UnFollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserPageInteractiveDataBean;
import cn.tfb.msshop.ttlibrary.view.FollowView;
import cn.tfb.msshop.ttlibrary.view.HometownView;
import cn.tfb.msshop.ttlibrary.view.MyFollowView;
import cn.tfb.msshop.ttlibrary.view.UnFollowView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;

public class HometownActivity extends BaseActivity<BasePresenter> implements
        AdapterView.OnItemClickListener, HometownView<HometownReq> {
    private String TAG = "HometownActivity";
    private static final String IS_NEARBY_HOMETOWN_KEY = "IS_NEARBY_HOMETOWN_KEY";
    private ImageView mIvBack;
    private TextView mTvTitle;
    private SmartRefreshLayout mSrlRefresh;
    private LMRecyclerView mRvHometowm;
    private LinearLayout mLlNoData;
    private HometownerAdapter mHometownerAdapter;
    private HometownPresenterImpl hometownPresenter;
    private int currentPage = 1;
    private boolean isNearbyHometown;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_turnup_hometown;
    }

    public static void intentStart(Activity act,boolean isNearbyHometown) {
        if (act == null) return;
        Intent intent = new Intent(act, HometownActivity.class);
        intent.putExtra(IS_NEARBY_HOMETOWN_KEY,isNearbyHometown);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_turnup_hometown);
        initialize();
        initDatas();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        isNearbyHometown = getIntent().getBooleanExtra(IS_NEARBY_HOMETOWN_KEY,false);

        hometownPresenter = new HometownPresenterImpl(this);

        mIvBack = findViewById(R.id.iv_back);
        mTvTitle = findViewById(R.id.tv_title);
        mSrlRefresh = findViewById(R.id.srl_refresh);
        mRvHometowm = findViewById(R.id.rv_hometown);
        mLlNoData = findViewById(R.id.ll_no_data);

        mHometownerAdapter = new HometownerAdapter(this,this);
        mHometownerAdapter.setHeaderVisible(false);
        mHometownerAdapter.setFooterVisible(false);
        mHometownerAdapter.setEndTextColor(R.color.color_BDBDBD);
        mHometownerAdapter.setIsNearbyHometown(isNearbyHometown);
        mRvHometowm.setAdapter(mHometownerAdapter);

        mIvBack.setOnClickListener(this);

        mRvHometowm.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendHometownRequest(false);
            }
        });

        mSrlRefresh.setOnMultiPurposeListener(new SimpleMultiPurposeListener(){
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                currentPage = 1;
                mRvHometowm.setHasMore(true);
                mHometownerAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                sendHometownRequest(false);
            }
        });

        mTvTitle.setText(isNearbyHometown ? R.string.nearby_hometown_people : R.string.arrived_hometowner);

    }

    private void initDatas () {
        currentPage = 1;
        sendHometownRequest(true);
    }

    private void sendHometownRequest (boolean showLoading) {
        if (hometownPresenter == null) return;
        HometownParm parm = new HometownParm();
        parm.pageNo = currentPage;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.type = isNearbyHometown ? 1 : 2;
        parm.loginToken = TTConfig.getUserLoginToken();
        if (isNearbyHometown) {
            AMapLocation location = LocationUtil.getInstance().getLocation();
            if (location != null) {
                parm.longitude = location.getLongitude();
                parm.latitude = location.getLatitude();
            }
        }
        hometownPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.HOMETOWN_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (showLoading) {
            PromptHelper.showLoadingDialog(this, getString(R.string.loading));
        }
    }

    private void showHometownData (HometownReq data, String msg) {
        if (data == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        if (data.result == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        if (data.result.data == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            mHometownerAdapter.clear();
            mHometownerAdapter.notifyDataSetChanged();
            return;
        }

        if (currentPage == 1) {
            mHometownerAdapter.clear();
            mLlNoData.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
        }
        mHometownerAdapter.setFooterVisible(true);
        mHometownerAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PAGE_SIZE) {
            mRvHometowm.setHasMore(false);
            mHometownerAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvHometowm.setHasMore(true);
            mHometownerAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        mHometownerAdapter.notifyDataSetChanged();
    }


    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back) {
            finish();
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {
        if (id == R.id.iv_hometowner_avatar) {
            OtherPageActivity.intentStart(this,mHometownerAdapter.getItem(position).userId,isNearbyHometown?OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER:OtherPageActivity.SOURCE_HOME_TOWN_USER);
        } else if (id == R.id.tv_hometowner_phone) {
            OtherPageActivity.intentStart(this,mHometownerAdapter.getItem(position).userId,isNearbyHometown?OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER:OtherPageActivity.SOURCE_HOME_TOWN_USER);
        } else if (id == HometownerContentViewHolder.ONITM_CLICK) {
//            TTConfig.intentImAct(this, mHometownerAdapter.getItem(position).
//                            mbphn, mHometownerAdapter.getItem(position).realName,
//                    mHometownerAdapter.getItem(position).headportrait);
            OtherPageActivity.intentStart(this,mHometownerAdapter.getItem(position).userId,isNearbyHometown?OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER:OtherPageActivity.SOURCE_HOME_TOWN_USER);
        }else if (id == R.id.iv_turnup_private_letter){
            int imType = mHometownerAdapter.getItem(position).imType;
            HometownerInfo info = mHometownerAdapter.getItem(position);
            if (imType !=1 && imType != 4) {
                TTConfig.intentImAct(this, info.mbphn, info.realName, info.headportrait);
            }else if (imType == 1){
                showLoading();
                TTConfig.addFriends(info.userId, info.mbphn, new TTIMListener() {
                    @Override
                    public void onImResult(boolean bool, int i, String msg) {
                        dismissLoading();
                        if (bool || i == 4) {
                            ToastUtils.show(mContext,"好友申请发送成功");
                            mHometownerAdapter.getItem(position).imType = 4;
                            mHometownerAdapter.notifyItemChanged(position);
                        }else if (i == 2){
                            TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                            dialog.show(getSupportFragmentManager(),"TTAddFriendFullDialog");
                        }else{
                            ToastUtils.show(mContext,msg);
                        }
                    }
                });
            }
        }
    }

    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (hometownPresenter != null) {
            hometownPresenter.detachView();
            hometownPresenter = null;
        }
        LocationUtils.getInstance(this).removeLocationUpdatesListener();
    }

    @Override
    public void OnHometown(HometownReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showHometownData(data,msg);
    }
}
