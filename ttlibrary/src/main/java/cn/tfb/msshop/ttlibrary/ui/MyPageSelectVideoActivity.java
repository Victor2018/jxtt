package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v7.widget.GridLayoutManager;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyPageSelectVideoAdapter;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.GrantGiftParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.GrantGiftPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTUCGVideoRecordActivity;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.GrantGiftView;
import cn.tfb.msshop.ttlibrary.view.MyVideoView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.NoTownDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAgreementDialog;
import cn.tfb.msshop.ttlibrary.widget.TTNoRealNameDialog;

public class MyPageSelectVideoActivity extends BaseActivity<BasePresenter> implements
        AdapterView.OnItemClickListener, MyVideoView<MyVideoReq>, GrantGiftView<BaseReq> {
    private static final int GIFG_GIVIING_REQUEST_CODE = 66;
    private String TAG = "MyFansActivity";
    private ImageView mIvBack;
    private SmartRefreshLayout mSrlRefresh;
    private LMRecyclerView mRvVideo;
    private MyPageSelectVideoAdapter myPageSelectVideoAdapter;
    private GridLayoutManager gridLayoutManager;
    private MyVideoPresenterImpl myVideoPresenter;
    private GrantGiftPresenterImpl grantGiftPresenter;
    private int currentPage = 1;
    private LoadingDialog mLoadingDialog;
    private LinearLayout mLlNoVideoTip;
    private TextView mTvMyVideoCount;
    private TextView mTvPublic;
    private TTVideoInfo mTTVideoInfo;
    private String giftId;
    private String giftUrl;
    private String type;// 0-直接送礼 1-组团抢礼
    private double giftPackMoney;
    private int sendUserId;
    private String giftPic;//礼品主图
    private String giftTitle;//礼品标题
    private int groupNum;//组团人数
    private String reciveObject;//0-送给所有用户 1-送给未注册的用户 2-送给指定的用户 3-送给未领取过点购礼品的用户

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, MyPageSelectVideoActivity.class);
//        intent.putExtra(TOPIC_ID_KEY,topicId);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_page_select_video;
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

        mLoadingDialog = new LoadingDialog(this);
        myVideoPresenter = new MyVideoPresenterImpl(this);
        grantGiftPresenter = new GrantGiftPresenterImpl(this);

        mIvBack = findViewById(R.id.iv_back);
        mSrlRefresh = findViewById(R.id.srl_refresh);
        mRvVideo = findViewById(R.id.rv_video);
        mLlNoVideoTip = findViewById(R.id.ll_no_vodeo_tip);
        mTvMyVideoCount = findViewById(R.id.tv_my_video_count);
        mTvPublic = findViewById(R.id.tv_public);

        gridLayoutManager = new GridLayoutManager(this, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (myPageSelectVideoAdapter.isHeaderView(position) || myPageSelectVideoAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvVideo.setLayoutManager(gridLayoutManager);

        myPageSelectVideoAdapter = new MyPageSelectVideoAdapter(this,this);
        myPageSelectVideoAdapter.setHeaderVisible(false);
        myPageSelectVideoAdapter.setFooterVisible(false);
        myPageSelectVideoAdapter.setEndTextColor(R.color.color_BDBDBD);
        mRvVideo.setAdapter(myPageSelectVideoAdapter);

        mIvBack.setOnClickListener(this);
        mTvPublic.setOnClickListener(this);

        mRvVideo.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendMyVideoRequest(false);
            }
        });

        mSrlRefresh.setOnMultiPurposeListener(new SimpleMultiPurposeListener(){
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                currentPage = 1;
                mRvVideo.setHasMore(true);
                myPageSelectVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                sendMyVideoRequest(false);
            }
        });
    }

    private void initDatas () {
        currentPage = 1;
        sendMyVideoRequest(true);
    }

    private void sendMyVideoRequest (boolean showLoading) {
        if (myVideoPresenter == null) return;
        MyVideoParm parm = new MyVideoParm();
        parm.type = 3;
        parm.pageNo = currentPage;
        parm.pageSize = WebConfig.PERSONAL_VIDEO_PAGE_SIZE;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_VIDEO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (showLoading) {
            mLoadingDialog.setMessage(getString(R.string.loading));
            mLoadingDialog.show();
        }
    }

    private void showMyVideoData (MyVideoReq data,String msg) {
        if (data == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(getApplicationContext(),msg);
            return;
        }
        if (data.result == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(getApplicationContext(),msg);
            return;
        }
        mTvMyVideoCount.setText("(" + data.result.videoNum + ")");

        if (data.result.data == null) {
            if (currentPage == 1) {
                mLlNoVideoTip.setVisibility(View.VISIBLE);
                mRvVideo.setVisibility(View.INVISIBLE);
                myPageSelectVideoAdapter.clear();
                myPageSelectVideoAdapter.notifyDataSetChanged();
            } else {
                mRvVideo.setHasMore(false);
                myPageSelectVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            myPageSelectVideoAdapter.clear();
            mLlNoVideoTip.setVisibility(data.result.data.size() == 0? View.VISIBLE : View.GONE);
            mRvVideo.setVisibility(data.result.data.size() == 0? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvVideo.setVisibility(View.VISIBLE);
        }

        myPageSelectVideoAdapter.setFooterVisible(true);
        myPageSelectVideoAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PERSONAL_VIDEO_PAGE_SIZE) {
            mRvVideo.setHasMore(false);
            myPageSelectVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvVideo.setHasMore(true);
            myPageSelectVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        myPageSelectVideoAdapter.notifyDataSetChanged();
    }

    private void sendGrantGiftRequest () {
        if (grantGiftPresenter == null) return;

        if (TTConfig.userAccount == null) {
            ToastUtils.show(this,R.string.log_first);
            return;
        }

        GrantGiftParm parm = new GrantGiftParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
//        parm.radius = String.format("%.2f",(calculatingRadius() / 1000f));
//        parm.latitude = TTConfig.userAccount.getLatitude();
//        parm.longitude = TTConfig.userAccount.getLongitude();
        parm.gift_type = "1".equals(type) ? 4 : 2;
        parm.giftUrl = giftUrl;
        parm.gift_ids = giftId;
        parm.gift_total_amt = giftPackMoney;

        if (mTTVideoInfo != null) {
            parm.video_id = mTTVideoInfo.getId();
        }

        parm.groupNum = groupNum;
        parm.recipient_type = reciveObject;
        parm.gift_name = giftTitle;
        parm.gift_pic_url = giftPic;

        grantGiftPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.GRANT_GIFT_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (mLoadingDialog != null) {
            mLoadingDialog.show();
        }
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
        } else if (id == R.id.tv_public) {
            TTVideoRecodeManage.getInstance().startRecordVideoPage(this,getSupportFragmentManager());
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, final int position, long id) {
        mTTVideoInfo = myPageSelectVideoAdapter.getItem(position);

        if (mTTVideoInfo == null) return;

        int isCheck = mTTVideoInfo.getIsCheck();
        if (isCheck == 2) {//视频审核不通过
            ToastUtils.show(this,R.string.video_audit_failed);
            return;
        }

        int isShelf = mTTVideoInfo.getIsShelf();
        if (isShelf == 0) {//视频下架
            ToastUtils.show(this,R.string.video_offset);
            return;
        }

        TTConfig.goGiftLibrary(this,1,mTTVideoInfo.getId(),"",GIFG_GIVIING_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GIFG_GIVIING_REQUEST_CODE) {
            if (resultCode == RESULT_OK && data != null) {
                giftUrl = data.getStringExtra("returnData");
                giftId = data.getStringExtra("returnGiftIds");
                type = data.getStringExtra("type");
                giftPackMoney = data.getDoubleExtra("giftPackMoney",0.0);
                sendUserId = data.getIntExtra("sendUserId",0);

                giftPic = data.getStringExtra("giftPic");
                giftTitle = data.getStringExtra("giftTitle");
                groupNum = data.getIntExtra("groupNum",0);
                reciveObject = data.getStringExtra("reciveObject");

                Log.e(TAG,"giftUrl = " + giftUrl);
                Log.e(TAG,"giftId = " + giftId);
                Log.e(TAG,"type = " + type);
                Log.e(TAG,"giftPackMoney = " + giftPackMoney);
                Log.e(TAG,"sendUserId = " + sendUserId);
                Log.e(TAG,"giftPic = " + giftPic);
                Log.e(TAG,"giftTitle = " + giftTitle);
                Log.e(TAG,"groupNum = " + groupNum);
                Log.e(TAG,"reciveObject = " + reciveObject);

                sendGrantGiftRequest();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (myVideoPresenter != null) {
            myVideoPresenter.detachView();
            myVideoPresenter = null;
        }
        if (grantGiftPresenter != null) {
            grantGiftPresenter.detachView();
            grantGiftPresenter = null;
        }
    }

    @Override
    public void OnMyVideo(MyVideoReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        showMyVideoData(data,msg);
    }



    @Override
    public void OnGrantGift(BaseReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(this,msg);
            return;
        }
//        ToastUtils.show(this,R.string.gift_giving_success);
        List<TTVideoInfo> videoList = new ArrayList<>();
        if (mTTVideoInfo != null) {
            mTTVideoInfo.setGiftId(giftId);
            mTTVideoInfo.setGiftUrl(giftUrl);
            mTTVideoInfo.setGitfStatus(1);
            mTTVideoInfo.setGiftType("1".equals(type)?4:2);
            videoList.add(mTTVideoInfo);
            //todo 视频送礼埋点
            TTPlayVideoActivity.start(this,TTPlayVideoActivity.TYPE_SEND_GIFT_SUCCEED,videoList);
            finish();
        }
    }
}
