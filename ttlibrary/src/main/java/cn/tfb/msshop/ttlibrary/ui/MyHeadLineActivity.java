package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.activity.BaseActivity.OnReceiverCallbackListener;
import com.mvp.base.widget.ToolBarView;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.TTMyVideoAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyHeadLinePresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTUCGVideoRecordActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.view.IMyHeadLineView;
import cn.tfb.msshop.ttlibrary.widget.NoTownDialog;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;
import cn.tfb.msshop.ttlibrary.widget.TTAgreementDialog;
import cn.tfb.msshop.ttlibrary.widget.TTApplyDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTPromptDialog;

public class MyHeadLineActivity extends BaseActivity<MyHeadLinePresenterImpl> implements IMyHeadLineView, OnReceiverCallbackListener,
        PlayVideoEvent.OnVideoMsgListener {
    ToolBarView toolBarView;
    TextView putNumTv;
    TextView townNumTv;
    TextView headlineNumTv;
    TextView addressTv;
    TextView setAddressTv;

    TextView labelTv;

    LinearLayout applyBtn;
    LinearLayout accreditBtn;
    LinearLayout submitBtn;

    LinearLayout menuLayout;
    TextView videoNumTv;
    RecyclerView recyclerView;
    ProgressActivity progressLayout;
    SmartRefreshLayout refreshLayout;

    private TTMyVideoAdapter mAdapter = new TTMyVideoAdapter();

    private boolean isRefreshing;

    private int delVideoId;

    private int videoNum;

    public static void start(Context context) {
        Intent starter = new Intent(context, MyHeadLineActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_tt_my_head_line_layout;
    }

    @Override
    protected void initView() {
        toolBarView = findViewById(R.id.toolBarView);
        putNumTv = findViewById(R.id.put_num_tv);
        townNumTv = findViewById(R.id.town_num_tv);
        headlineNumTv = findViewById(R.id.headline_num_tv);
        addressTv = findViewById(R.id.address_tv);
        setAddressTv = findViewById(R.id.set_address_tv);
        applyBtn = findViewById(R.id.apply_btn);
        accreditBtn = findViewById(R.id.accredit_btn);
        submitBtn = findViewById(R.id.submit_btn);
        videoNumTv = findViewById(R.id.video_num_tv);
        recyclerView = findViewById(R.id.recycler_view);
        progressLayout = findViewById(R.id.progress_layout);
        refreshLayout = findViewById(R.id.refresh_layout);
        menuLayout = findViewById(R.id.layout3);
        labelTv = findViewById(R.id.tv_label);

        setAddressTv.setOnClickListener(this);
        applyBtn.setOnClickListener(this);
        accreditBtn.setOnClickListener(this);
        labelTv.setOnClickListener(this);
        findViewById(R.id.submit_btn).setOnClickListener(this);
        findViewById(R.id.layout2).setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        refreshStatus();
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                isRefreshing = true;
                mBasePresenter.checkBlacklist();
                mBasePresenter.getMyVideo(false, false);
            }
        });
        mAdapter.setEnableLoadMore(true);
        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getMyVideo(true, false);
            }
        }, recyclerView);
        mAdapter.setOnAdapterListener(new TTMyVideoAdapter.OnAdapterListener() {
            @SuppressLint("WrongConstant")
            @Override
            public void onOpenVideo(final int position, List<TTVideoInfo> info) {
                //打开
                PermissionUtils.permission(Manifest.permission.READ_PHONE_STATE,PermissionConstants.STORAGE)
                        .callback(new PermissionUtils.SimpleCallback() {
                            @Override
                            public void onGranted() {
                                TTPlayVideoActivity.start(MyHeadLineActivity.this, TTPlayVideoActivity.TYPE_MY_VIDEO, mBasePresenter.getPageNo(), mBasePresenter.getPageSize(),mAdapter.getData(), position);
                            }

                            @Override
                            public void onDenied() {
                                TTPlayVideoActivity.start(MyHeadLineActivity.this, TTPlayVideoActivity.TYPE_MY_VIDEO, mBasePresenter.getPageNo(), mBasePresenter.getPageSize(),mAdapter.getData(), position);
                            }
                        }).request();

            }

            @Override
            public void onDelVideo(TTVideoInfo info) {
                //删除
                delVideoId = info.getId();
                showDelDialog();
            }
        });
        RvUtils.with(this).adapter(mAdapter).into(recyclerView);
        progressLayout.showLoading();
        mBasePresenter.getMyVideo(false, true);
        mBasePresenter.getHomeAddress();
    }

    private void refreshStatus(){
        if (TTConfig.userAccount!=null){
            if (TTConfig.userAccount.getRole() == 1 || TTConfig.userAccount.getRole() == 3){
                //站长
                menuLayout.setVisibility(View.VISIBLE);
                applyBtn.setVisibility(View.GONE);
                accreditBtn.setVisibility(View.VISIBLE);
                setAddressTv.setVisibility(View.GONE);
                labelTv.setVisibility(View.VISIBLE);
                labelTv.setText("我是站长");
            }else if (TTConfig.userAccount.getRole() == 2){
                //记录员
                menuLayout.setVisibility(View.GONE);
                setAddressTv.setVisibility(View.GONE);
                labelTv.setVisibility(View.VISIBLE);
                labelTv.setText("我是记录员");
            }else if (TTConfig.userAccount.getRole() == 4){
                menuLayout.setVisibility(View.GONE);
                setAddressTv.setVisibility(View.GONE);
                accreditBtn.setVisibility(View.GONE);
                setAddressTv.setVisibility(View.GONE);
                labelTv.setVisibility(View.VISIBLE);
                labelTv.setText("预备站长");
            }else{
                //普通用户
                menuLayout.setVisibility(View.VISIBLE);
                labelTv.setVisibility(View.GONE);
                applyBtn.setVisibility(View.VISIBLE);
                accreditBtn.setVisibility(View.GONE);
                setAddressTv.setVisibility(View.VISIBLE);
                labelTv.setText("");
            }

            if (TTConfig.getUserHomeTown() != null) {
                AddressInfo info = TTConfig.getUserHomeTown();
                String homeAddress = info.province + info.city + info.area + info.town;
                if (TextUtils.isEmpty(homeAddress)) {
                    TTConfig.setUserHomeTown(null);
                    TTConfig.userAccount.setIsSetAddress(0);
                    homeAddress = "未设置";
                }
                addressTv.setText(String.format("我的家乡：%s", homeAddress));
            }
        }
    }

    @Override
    protected void registerListener() {
        registerBoradcastReceiver(BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS);
        setReceiverListener(this);
        PlayVideoEvent.getInstance().addListener(this);
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void getMyVideoSuccess(MineVideoEntity entity, boolean isMore) {
        if (!isMore) {
            townNumTv.setText(String.valueOf(entity.homePeopleCount));
            videoNum = entity.videoNum;
            putNumTv.setText(String.valueOf(entity.videoNum));
            headlineNumTv.setText(String.valueOf(entity.headlineCount));
            videoNumTv.setText(String.format("视频(%d)", entity.videoNum));
            if (isRefreshing) {
                isRefreshing = false;
                refreshLayout.finishRefresh(true);
            }
        }
        if (entity.data == null || entity.data.size() < 1) {
            if (!isMore)
                progressLayout.showEmpty(null, "去发布你的第一个作品吧！", "");
            else {
                mAdapter.loadMoreEnd();
            }
        } else {
            BrvahUtils.setData(mAdapter, entity.data, isMore,10);
            progressLayout.showContent();
        }
    }

    @Override
    public void getMyVideoFail(Boolean isMore) {
        if (isMore) {
            mAdapter.loadMoreFail();
        } else {
            progressLayout.showError(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mBasePresenter.checkBlacklist();
                    progressLayout.showLoading();
                    mBasePresenter.getMyVideo(false, true);
                }
            });
            if (isRefreshing) {
                isRefreshing = false;
                refreshLayout.finishRefresh(false);
            }
        }
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void delVideoSuccess(int videoId) {
        mAdapter.setDelId(videoId);
        putNumTv.setText(String.valueOf(videoNum - 1));
        videoNumTv.setText(String.format("视频(%d)", videoNum - 1));
        mBasePresenter.getMyVideo(false, false);
    }

    @Override
    public void getHomeAddressSuccess(AddressInfo info) {
        if (info != null && info.isSet == 0) {
            TTConfig.setUserHomeTown(info);
            String homeAddress = info.province + info.city + info.area + info.town;
            if (TextUtils.isEmpty(homeAddress)) {
                TTConfig.setUserHomeTown(null);
                TTConfig.userAccount.setIsSetAddress(0);
                homeAddress = "未设置";
            }

            addressTv.setText(String.format("我的家乡：%s", homeAddress));
        }
    }

    @Override
    public void getHomeAddressFailed(String rstMsg) {
    }

    @Override
    public void getHasStation(String status) {
        if ("1".equals(status)){
            toast("该镇已有站长，无法申请");
        }else if("2".equals(status)){
            toast("站长申请中，请您耐心等待");
        }else if("3".equals(status)){
            toast("您已经成为站长");
            if (TTConfig.userAccount!=null) {
                TTConfig.userAccount.setRole(1);
            }
            if (setAddressTv!=null)
                setAddressTv.setVisibility(View.GONE);
        }else{
                showApplyDialog();
        }
    }

    @Override
    public void checkBlacklistSuccess(TTUserAccount entity) {
        TTConfig.userAccount = entity;
        TTConfig.setUserHomeTown(entity.getHeadlineHomeAddress());
        refreshStatus();
        sendBroadcast(TTConstant.USER_ACCOUNT_CHANGE);
    }

    @Override
    protected MyHeadLinePresenterImpl createPresenter() {
        return new MyHeadLinePresenterImpl(this);
    }

    @Override
    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.set_address_tv||i == R.id.layout2 || i == R.id.tv_label) {
            if (TTConfig.userAccount!=null && TTConfig.userAccount.getRole() !=0 && TTConfig.userAccount.getRole() != 4) {
                new TTPromptDialog().setMsg("你已是站长或记录员，不可修改家乡地址。可以联系我们客服人员，先后台取消站长或记录员身份才可再次修改。")
                        .setBtnText("关闭")
                        .show(getSupportFragmentManager(), "ttPromptDialog");

            }else {
                TTHomeTownSettingActivity.start(this);
            }
        } else if (i == R.id.apply_btn) {
//            TTApplyActivity.start(this);
            if (TTConfig.userAccount == null || TTConfig.userAccount.getIscheck() != 1){
                PromptHelper.showToast(this,"尚未完成实名认证！");
                return;
            }
            if (TTConfig.userAccount.getRole() == 1){
                PromptHelper.showToast(this,"你已经是站长！");
                return;
            }
            if (TTConfig.getUserHomeTown() == null || TextUtils.isEmpty(TTConfig.getUserHomeTown().province+TTConfig.getUserHomeTown().city+TTConfig.getUserHomeTown().area+TTConfig.getUserHomeTown().town)){
                PromptHelper.showToast(this,"尚未设置家乡地址！");
                return;
            }
            mBasePresenter.getMyStatus();
//            showApplyDialog();
        } else if (i == R.id.accredit_btn) {
            if (TTConfig.userAccount == null || (TTConfig.userAccount.getRole()!=1&&TTConfig.userAccount.getRole() !=3)){
               PromptHelper.showToast(this,"你不是站长，无法授权记录员");
            }else {
                TTScorerActivity.start(this);
            }
        } else if (i == R.id.submit_btn) {
            if (TTConfig.userAccount ==null || TTConfig.userAccount.getIscheck() != 1){
                PromptHelper.showToast(this,"请先实名认证");
                return;
            }
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown()==null){
                showNoSetTownDialog();
                return;
            }
            if (TTConfig.userAccount.getIsRead() != 1){
                showAgreementDialog();
                return;
            }
            startVideoRecordActivity();
        }
    }

    private void showNoSetTownDialog(){
        final NoTownDialog dialog = new NoTownDialog();
        dialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTHomeTownSettingActivity.start(MyHeadLineActivity.this);
                dialog.dismiss();
            }
        });
    }


    private TTApplyDialog applyDialog;
    private void showApplyDialog() {
        if (applyDialog == null){
            applyDialog = new TTApplyDialog();
        }
        applyDialog.show(getSupportFragmentManager(),"applyDialog");
    }

    private TTAgreementDialog agreementDialog;
    private void showAgreementDialog(){
        if (agreementDialog == null) {
            agreementDialog = new TTAgreementDialog();
            agreementDialog.setListener(new TTAgreementDialog.OnAgreeListener() {
                @Override
                public void agree() {
                    startVideoRecordActivity();
                }
            });
        }
        agreementDialog.show(getSupportFragmentManager(),"agreementDialog");
    }

    private void startVideoRecordActivity() {
        PermissionUtils.permission(
                PermissionConstants.STORAGE,
                PermissionConstants.CAMERA, PermissionConstants.MICROPHONE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @SuppressLint("MissingPermission")
                    @Override
                    public void onGranted() {
                        Log.e("permission", "授予了权限:");
                        TTUCGVideoRecordActivity.start(MyHeadLineActivity.this);
                    }

                    @Override
                    public void onDenied() {
                        toast("发布视频需要拍摄、录音、存储权限，请给予权限");
                    }

                })
                .request();
    }

    @Override
    public void receiverUpdate(Intent intent) {
        if (BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS.equals(intent.getAction())) {
            if (TTConfig.getUserHomeTown() != null) {
                AddressInfo info = TTConfig.getUserHomeTown();
                String homeAddress = info.province + info.city + info.area + info.town;
                if (TextUtils.isEmpty(homeAddress)) {
                    TTConfig.setUserHomeTown(null);
                    TTConfig.userAccount.setIsSetAddress(0);
                    homeAddress = "未设置";
                }
                addressTv.setText(String.format("我的家乡：%s", homeAddress));
                mBasePresenter.getHomeAddress();
            }
        }
    }

    private TTMsgDialog delDialog;

    private void showDelDialog() {
        if (delDialog == null) {
            delDialog = new TTMsgDialog().setMsg("确定删除本条视频吗？").setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    delDialog.dismiss();
                    mBasePresenter.delVideo(delVideoId);
                }
            });
        }
        delDialog.show(getSupportFragmentManager(), "delDialog");
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
                if (msg.what != TTPlayVideoActivity.TYPE_NEARBY) return;
                if (mAdapter != null) {
                    if (msg.list != null)
                        mAdapter.addData(msg.list);
                    if (msg.isNoMore)
                        mAdapter.loadMoreEnd();
                    if (msg.pageNo != 0 && mBasePresenter != null) {
                        mBasePresenter.pageNo = msg.pageNo;
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                if (msg.what != TTPlayVideoActivity.TYPE_MY_VIDEO) return;
                if (recyclerView != null && msg.position > -1) {
                    recyclerView.scrollToPosition(msg.position);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                if (mAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MY_VIDEO) {
                    mAdapter.notifyItemChanged(msg.position);
                } else {
                    mAdapter.setLike(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                if (mAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MY_VIDEO) {
                    mAdapter.notifyItemChanged(msg.position);
                } else {
                    mAdapter.updataData(msg.videoId, msg.details);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                if (mAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MY_VIDEO) {
                    mAdapter.notifyItemChanged(msg.position);
                } else {
                    mAdapter.addComment(msg.videoId);
                }
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        PlayVideoEvent.getInstance().removeListener(this);
    }
}
