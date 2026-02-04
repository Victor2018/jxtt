package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyFollowAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.FollowParm;
import cn.tfb.msshop.ttlibrary.entity.FollowReq;
import cn.tfb.msshop.ttlibrary.entity.MyFollowParm;
import cn.tfb.msshop.ttlibrary.entity.MyFollowReq;
import cn.tfb.msshop.ttlibrary.holder.MyFollowContentViewHolder;
import cn.tfb.msshop.ttlibrary.presenter.impl.FollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyFollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UnFollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.dialog.UnFollowConfirmDialog;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.FollowView;
import cn.tfb.msshop.ttlibrary.view.MyFollowView;
import cn.tfb.msshop.ttlibrary.view.UnFollowView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

public class MyFollowActivity extends TTBaseActivity<BasePresenter> implements
        AdapterView.OnItemClickListener, MyFollowView<MyFollowReq>, FollowView<FollowReq>,
        UnFollowView<BaseReq> {
    private String TAG = "MyFollowActivity";
    private ImageView mIvBack;
    private SmartRefreshLayout mSrlRefresh;
    private LMRecyclerView mRvMyFollow;
    private LinearLayout mLlNoData;
    private MyFollowAdapter mMyFollowAdapter;
    private MyFollowPresenterImpl myFollowPresenter;
    private FollowPresenterImpl followPresenter;
    private UnFollowPresenterImpl unFollowPresenter;
    private int currentPage = 1;
    private int currentPosition;

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act,MyFollowActivity.class);
//        intent.putExtra(TOPIC_ID_KEY,topicId);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_follow;
    }


    @Override
    public String getPAGE() {
        return PointConstant.MyAttentionPage.PAGE;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_my_follow);
        initialize();
    }

    @Override
    protected void onResume() {
        super.onResume();
        initDatas();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        myFollowPresenter = new MyFollowPresenterImpl(this);
        followPresenter = new FollowPresenterImpl(this);
        unFollowPresenter = new UnFollowPresenterImpl(this);

        mIvBack = findViewById(R.id.iv_my_follow_back);
        mSrlRefresh = findViewById(R.id.srl_refresh);
        mRvMyFollow = findViewById(R.id.rv_my_follow);
        mLlNoData = findViewById(R.id.ll_no_data);

        mMyFollowAdapter = new MyFollowAdapter(this,this);
        mMyFollowAdapter.setHeaderVisible(false);
        mMyFollowAdapter.setFooterVisible(false);
        mMyFollowAdapter.setEndTextColor(R.color.color_BDBDBD);
        mRvMyFollow.setAdapter(mMyFollowAdapter);

        mIvBack.setOnClickListener(this);

        mRvMyFollow.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendMyFollowRequest(false);
            }
        });

        mSrlRefresh.setOnMultiPurposeListener(new SimpleMultiPurposeListener(){
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                currentPage = 1;
                mRvMyFollow.setHasMore(true);
                mMyFollowAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                sendMyFollowRequest(false);
            }
        });
    }

    private void initDatas () {
        currentPage = 1;
        sendMyFollowRequest(true);
    }

    private void sendMyFollowRequest (boolean showLoading) {
        if (myFollowPresenter == null) return;
        MyFollowParm parm = new MyFollowParm();
        parm.pageNo = currentPage;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
//        parm.userId = 3092547;
        myFollowPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_FOLLOW_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (showLoading) {
            PromptHelper.showLoadingDialog(this, getString(R.string.loading));
        }
    }

    private void showMyFollowData (MyFollowReq data,String msg) {
        if (data == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            PromptHelper.showToast(getApplicationContext(),msg);
            return;
        }
        if (data.result == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            PromptHelper.showToast(getApplicationContext(),msg);
            return;
        }
        if (data.result.data == null) {
            mLlNoData.setVisibility(View.VISIBLE);
            mMyFollowAdapter.clear();
            mMyFollowAdapter.notifyDataSetChanged();
            return;
        }

        if (currentPage == 1) {
            mMyFollowAdapter.clear();
            mLlNoData.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
        }
        mMyFollowAdapter.setFooterVisible(true);
        mMyFollowAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PAGE_SIZE) {
            mRvMyFollow.setHasMore(false);
            mMyFollowAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvMyFollow.setHasMore(true);
            mMyFollowAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        mMyFollowAdapter.notifyDataSetChanged();
    }

    private void sendFollowRequest (int followUserId) {
        if (followPresenter == null) return;
        FollowParm parm = new FollowParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;

        followPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.FOLLOW_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));

        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
    }
    private void sendUnFollowRequest (int followUserId) {
        if (unFollowPresenter == null) return;
        FollowParm parm = new FollowParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;

        unFollowPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.UNFOLLOW_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));

        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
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
        if (id == R.id.iv_my_follow_back) {
            finish();
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {
//        OtherPageActivity.intentStart(this,mMyFollowAdapter.getItem(position).followUserId);
        if (id == MyFollowContentViewHolder.ONITEM_CLICK) {
            PointPathListManage.setClickName(PointConstant.MyAttentionPage.CLICK_USER);
            if (mMyFollowAdapter.getItem(position).setPrivacy == 1) {
                ToastUtils.show(this,getString(R.string.user_turned_on_privacy_settings));
                return;
            }
            OtherPageActivity.intentStart(this,mMyFollowAdapter.getItem(position).followUserId,OtherPageActivity.SOURCE_MY_ATTENTOPN_USER);
        } else if (id == MyFollowContentViewHolder.ONITEM_FOLLOW_CLICK) {//关注
            if (mMyFollowAdapter.getItem(position).setPrivacy == 1) {
                ToastUtils.show(this,getString(R.string.user_turned_on_privacy_settings));
                return;
            }
            currentPosition = position;
            sendFollowRequest(mMyFollowAdapter.getItem(position).followUserId);
        } else if (id == MyFollowContentViewHolder.ONITEM_UNFOLLOW_CLICK) {//取消关注
            showUnFollowDialog(position);
        }
    }


    TTMsgDialog unFollowConfirmDialog;
    private void showUnFollowDialog(final int position){
         unFollowConfirmDialog = new TTMsgDialog()
                .setMsg(getString(R.string.unfollow_tip));
        unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentPosition = position;
                sendUnFollowRequest(mMyFollowAdapter.getItem(position).followUserId);
                unFollowConfirmDialog.dismiss();
            }
        });
        unFollowConfirmDialog.show(getSupportFragmentManager(),"UnFollowConfirmDialog");
    }



    @Override
    public void OnMyFollow(MyFollowReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showMyFollowData(data,msg);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (myFollowPresenter != null) {
            myFollowPresenter.detachView();
            myFollowPresenter = null;
        }
        if (followPresenter != null) {
            followPresenter.detachView();
            followPresenter = null;
        }
        if (unFollowPresenter != null) {
            unFollowPresenter.detachView();
            unFollowPresenter = null;
        }
    }

    @Override
    public void OnFollow(FollowReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            PromptHelper.showToast(getApplicationContext(),msg);
            return;
        }
        mMyFollowAdapter.getItem(currentPosition).followStatus = data.result;
        mMyFollowAdapter.notifyItemChanged(currentPosition);
    }
    @Override
    public void OnUnFollow(BaseReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            PromptHelper.showToast(getApplicationContext(),msg);
            return;
        }
//        mMyFollowAdapter.getItem(currentPosition).followStatus = 0;
        mMyFollowAdapter.removeItem(currentPosition);
        mMyFollowAdapter.notifyDataSetChanged();
    }
}
