package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.design.widget.AppBarLayout;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.HometownNumberAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.entity.BindHometownNumberParm;
import cn.tfb.msshop.ttlibrary.entity.BindHometownNumberReq;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberBean;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberParm;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberReq;
import cn.tfb.msshop.ttlibrary.presenter.impl.BindHometownNumberPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.HometownNumberPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.dialog.GrabHometownNumberSuccessDialog;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.BindHometownNumberView;
import cn.tfb.msshop.ttlibrary.view.HometownNumberView;
import cn.tfb.msshop.ttlibrary.widget.AppBarStateChangeListener;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;

public class GrabHometownNumberActivity extends BaseActivity<BasePresenter>
        implements AdapterView.OnItemClickListener, HometownNumberView<HometownNumberReq>,
        BindHometownNumberView<BindHometownNumberReq> {

    private SmartRefreshLayout mSrlRefresh;
    private AppBarLayout mAppBarLayout;
    private ImageView mIvBack;
    private LMRecyclerView mRvHometownNumber;
    private Button mBtnReShake,mBtnImmediateSquatting;

    private HometownNumberAdapter mHometownNumberAdapter;
    private HometownNumberPresenterImpl hometownNumberPresenter;
    private BindHometownNumberPresenterImpl bindHometownNumberPresenter;
    private int currentPage = 1;
    private HometownNumberBean mHometownNumberBean;

    public static void intentStart(Activity act,int requestCode) {
        if (act == null) return;
        Intent intent = new Intent(act,GrabHometownNumberActivity.class);
//        intent.putExtra(TOPIC_ID_KEY,topicId);
        act.startActivityForResult(intent,requestCode);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_grab_hometown_number;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_grab_hometown_number);
        initialize();
        initDatas();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        hometownNumberPresenter = new HometownNumberPresenterImpl(this);
        bindHometownNumberPresenter = new BindHometownNumberPresenterImpl(this);

        mAppBarLayout = findViewById(R.id.appbar_layout);
        mSrlRefresh = findViewById(R.id.srl_refresh);
        mIvBack = findViewById(R.id.iv_grab_hometown_number_back);
        mRvHometownNumber = findViewById(R.id.rv_hometown_num);
        mBtnReShake = findViewById(R.id.btn_re_shake);
        mBtnImmediateSquatting = findViewById(R.id.btn_immediate_squatting);

        mHometownNumberAdapter = new HometownNumberAdapter(this,this);
        mHometownNumberAdapter.setHeaderVisible(false);
        mHometownNumberAdapter.setFooterVisible(false);
        mRvHometownNumber.setAdapter(mHometownNumberAdapter);

        mIvBack.setOnClickListener(this);
        mBtnReShake.setOnClickListener(this);
        mBtnImmediateSquatting.setOnClickListener(this);

        mAppBarLayout.addOnOffsetChangedListener(new AppBarStateChangeListener() {
            @Override
            public void onStateChanged(AppBarLayout appBarLayout, State state) {
                if (mSrlRefresh == null) return;
                if(state == State.COLLAPSED){
                    //折叠状态
                    mSrlRefresh.setEnabled(false);
                    mIvBack.setImageResource(R.mipmap.ic_back_black);
                    StatusBarUtil.translucentStatusBar(GrabHometownNumberActivity.this,true,true);
                } else if (state == State.EXPANDED) {
                    mSrlRefresh.setEnabled(true);
                    mIvBack.setImageResource(R.mipmap.tt_icon_back_white);
                    StatusBarUtil.translucentStatusBar(GrabHometownNumberActivity.this,true,false);
                } else if (state == State.IDLE) {
                    mSrlRefresh.setEnabled(false);
                }
            }
        });

        mSrlRefresh.setOnMultiPurposeListener(new SimpleMultiPurposeListener(){
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                currentPage = 1;
                mRvHometownNumber.setHasMore(true);
                mHometownNumberAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                sendHometownNumberReuqeust(false);
            }
        });

       /* mRvHometownNumber.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendHometownNumberReuqeust(false);
            }
        });*/
    }

    private void initDatas () {
        sendHometownNumberReuqeust(true);
    }

    private void sendHometownNumberReuqeust (boolean showLoading) {
        if (hometownNumberPresenter == null) return;
        HometownNumberParm parm = new HometownNumberParm();
        parm.userId = TTConfig.getUserId();
        parm.pageNo = currentPage;
        parm.pageSize = WebConfig.SHAKE_NUMBER_PAGE_SIZE;
        hometownNumberPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.HOMETOWN_BUMBER_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (showLoading) {
            PromptHelper.showLoadingDialog(this, getString(R.string.loading));
        }
    }

    private void sendBindHometownNumberReuqeust () {
        if (hometownNumberPresenter == null) return;
        if (mHometownNumberBean == null) {
            PromptHelper.showToast(this,getString(R.string.select_hometown_num_tip));
            return;
        }
        BindHometownNumberParm parm = new BindHometownNumberParm();
        parm.userId = TTConfig.getUserId();
        parm.id = mHometownNumberBean.id;
        parm.rNum = mHometownNumberBean.rNum;
        bindHometownNumberPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.BIND_HOMETOWN_BUMBER_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
    }

    private void showHometownNumberDatas (HometownNumberReq data,String msg) {
        if (data == null) {
            PromptHelper.showToast(getApplicationContext(),getString(R.string.no_hometown_num_tip));
            return;
        }
        if (data.result == null) {
            PromptHelper.showToast(getApplicationContext(),getString(R.string.no_hometown_num_tip));
            return;
        }
        if (data.result.data == null) {
            mHometownNumberAdapter.clear();
            mHometownNumberAdapter.notifyDataSetChanged();
            return;
        }
        mHometownNumberAdapter.clear();
        mHometownNumberAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.SHAKE_NUMBER_PAGE_SIZE) {
            mRvHometownNumber.setHasMore(false);
            mHometownNumberAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        }
        mHometownNumberAdapter.notifyDataSetChanged();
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
        if (id == R.id.iv_grab_hometown_number_back) {
            finish();
        } else if (id == R.id.btn_re_shake) {
            currentPage++;
            sendHometownNumberReuqeust(true);
        } else if (id == R.id.btn_immediate_squatting) {
            sendBindHometownNumberReuqeust();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (hometownNumberPresenter != null) {
            hometownNumberPresenter.detachView();
            hometownNumberPresenter = null;
        }
        if (bindHometownNumberPresenter != null) {
            bindHometownNumberPresenter.detachView();
            bindHometownNumberPresenter = null;
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        mHometownNumberAdapter.setCurrentPosition(position);
        mHometownNumberBean = mHometownNumberAdapter.getItem(position);
    }

    @Override
    public void OnHometownNumber(HometownNumberReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showHometownNumberDatas(data,msg);
    }


    @Override
    public void OnBindHometownNumber(BindHometownNumberReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        if ("0".equals(data.result)) {
            DataObservable.getInstance().setData(Constant.Action.SEND_CHECK_BLACK_REQUEST);

            final GrabHometownNumberSuccessDialog grabHometownNumberSuccessDialog = new GrabHometownNumberSuccessDialog();
            grabHometownNumberSuccessDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    grabHometownNumberSuccessDialog.dismiss();
                    setResultData();
                }
            });
            grabHometownNumberSuccessDialog.show(getSupportFragmentManager(),"GrabHometownNumberSuccessDialog");
        } else if ("1".equals(data.result)) {
            PromptHelper.showToast(this,getString(R.string.user_has_hometown_num));
        } else if ("2".equals(data.result)) {
            PromptHelper.showToast(this,getString(R.string.user_not_exist));
        } else if ("3".equals(data.result)) {
            PromptHelper.showToast(this,getString(R.string.hometown_num_squatted));
        }
    }

    private void setResultData(){
        Intent in = new Intent();
        in.putExtra("homeTownNum",mHometownNumberBean.rNum);
        setResult(RESULT_OK,in);
        finish();
    }

}
