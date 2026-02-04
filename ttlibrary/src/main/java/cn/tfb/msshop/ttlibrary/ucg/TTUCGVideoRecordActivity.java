package cn.tfb.msshop.ttlibrary.ucg;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.constraint.ConstraintLayout;
import android.support.constraint.Group;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.StatusBarUtils;

import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.TTVideoBeautyAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TTVideoFilterAdapter;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.ui.GiftGivingPublishActivity;
import cn.tfb.msshop.ttlibrary.ui.VideoLibActivity;
import cn.tfb.msshop.ttlibrary.util.GridSameItemDecoration;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTUCGRecodeHelper;
import cn.tfb.msshop.ttlibrary.videorecord.view.RecordProgressView;

import com.tencent.rtmp.ui.TXCloudVideoView;
import com.tencent.ugc.TXRecordCommon;

import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.presenter.impl.UCGVideoRecordPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.IUCGVideoRecordView;
import cn.tfb.msshop.ttlibrary.widget.DividerBaseItemDecoration;
import cn.tfb.msshop.ttlibrary.widget.TTLoadDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTRecordButton;
import cn.tfb.msshop.ttlibrary.widget.TopValueSeekBar;

public class TTUCGVideoRecordActivity extends BaseActivity<UCGVideoRecordPresenterImpl> implements IUCGVideoRecordView {

    private static final int BEAUTY_FILTER = 0x05;
    private static final int BEAUTY_FACE = 0x06;

    TXCloudVideoView mVideoView;
    View statusbar;
    RecordProgressView recordProgressView;
    TextView recordTimeTv;
    ImageView closeBtn;
    ImageView switchCameraBtn;
    Group titleBar,faceGroup;
    TTRecordButton recordBtn;
    TextView recordBtnTv;
    LinearLayout picBtn;
    LinearLayout completeBtn;
    LinearLayout delBtn;
    LinearLayout getVideoBtn;
    RecyclerView filterRecyclerView;
    View guideLayout;
    ConstraintLayout beautyLayout;
    private View getVideoGuideIv;
    ViewStub stub;
    TopValueSeekBar beautySeekBar;
    TextView beautyResetBtn;

    ConstraintLayout topLayout;

    ConstraintLayout menuLayout;

    private boolean isBack;

//    private boolean isGiftGiving;//是否是送礼说跳转过来的，如果是不需要显示视频库


    private TTConstant.VideoFrom videoFrom;


    private boolean isRecording = false;

    private boolean isRecordOver = false;

    private boolean isStartEditer = false;

    TXRecordCommon.TXRecordResult result;

    private boolean isCreated = false;

    private boolean isJump = false;


    public static void start(Context context) {
        Intent starter = new Intent(context, TTUCGVideoRecordActivity.class);
        starter.putExtra(TTConstant.EDITER_VIDEO_TYPE, TTConstant.VideoFrom.RECODE);
        context.startActivity(starter);
    }

    //送禮說跳轉的不需要顯示視頻庫
    public static void startRecording(Context context,TTConstant.VideoFrom videoFrom) {
        Intent starter = new Intent(context, TTUCGVideoRecordActivity.class);
        starter.putExtra(TTConstant.EDITER_VIDEO_TYPE, videoFrom);
        context.startActivity(starter);
    }

    public static void backTo(Context context, TTConstant.VideoFrom videoFrom) {
        Intent starter = new Intent(context, TTUCGVideoRecordActivity.class);
        starter.putExtra("isBack", true);
        starter.putExtra(TTConstant.EDITER_VIDEO_TYPE, videoFrom);
        context.startActivity(starter);
        ((Activity) context).overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_ucg_video_record_layout;
    }

    @Override
    protected void initView() {
        mVideoView = findViewById(R.id.video_view);
        statusbar = findViewById(R.id.statusbar);
        recordProgressView = findViewById(R.id.record_progress_view);
        recordTimeTv = findViewById(R.id.record_time_tv);
        closeBtn = findViewById(R.id.close_btn);
        switchCameraBtn = findViewById(R.id.switch_camera_btn);
        titleBar = findViewById(R.id.title_bar);
        recordBtn = findViewById(R.id.record_btn);
        recordBtnTv = findViewById(R.id.record_btn_tv);
        picBtn = findViewById(R.id.pic_btn);
        completeBtn = findViewById(R.id.complete_btn);
        delBtn = findViewById(R.id.del_btn);
        getVideoBtn = findViewById(R.id.ll_get_video);
        stub = findViewById(R.id.stub);
        filterRecyclerView = findViewById(R.id.filter_recycler_view);
        beautyLayout = findViewById(R.id.beauty_layout);
        topLayout = findViewById(R.id.top_layout);
        menuLayout = findViewById(R.id.menu_layout);
        faceGroup = findViewById(R.id.face_group);
        beautySeekBar = findViewById(R.id.seek_bar_beauty_level);
        beautyResetBtn = findViewById(R.id.btn_beauty_reset);

        isBack = getIntent().getBooleanExtra("isBack", false);
        videoFrom = (TTConstant.VideoFrom) getIntent().getSerializableExtra(TTConstant.EDITER_VIDEO_TYPE);
        if (videoFrom==null){
            finish();
            return;
        }
        Log.e("videoFrom",videoFrom.getExplain());
        findViewById(R.id.close_btn).setOnClickListener(this);
        findViewById(R.id.switch_camera_btn).setOnClickListener(this);
        findViewById(R.id.record_btn).setOnClickListener(this);
        findViewById(R.id.pic_btn).setOnClickListener(this);
        findViewById(R.id.complete_btn).setOnClickListener(this);
        findViewById(R.id.del_btn).setOnClickListener(this);
        findViewById(R.id.set_filter_btn).setOnClickListener(this);
        findViewById(R.id.set_beauty_btn).setOnClickListener(this);
        findViewById(R.id.space_beauty).setOnClickListener(this);
        beautyLayout.setOnClickListener(this);
        beautyResetBtn.setOnClickListener(this);
        TTVideoActUtils.addTTActivity(this);
        picBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTVideoChooseActivity.start(TTUCGVideoRecordActivity.this,videoFrom);
                finish();
            }
        });
        getVideoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(TTUCGVideoRecordActivity.this, VideoLibActivity.class);
            }
        });
        if (TTConfig.userAccount != null) {
            if (videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE) {
                return;
            }
            getVideoBtn.setVisibility(TTConfig.userAccount.getVedioLibSwitch() == 1 ? View.VISIBLE : View.GONE);
            if (TTConfig.userAccount.getVedioLibSwitch() == 1) {
                if (SharePreferenceManager.getInstance().getFirstReadRecordGuide()) {
                    try {
                        guideLayout = stub.inflate();
                        guideLayout.setOnClickListener(this);
                        guideLayout.setVisibility(View.VISIBLE);
                        getVideoGuideIv = guideLayout.findViewById(R.id.guide_get_video_iv);
                        if (getVideoGuideIv!=null) {
                            Animation anim = AnimationUtils.loadAnimation(this, R.anim.tt_get_video_guide_anim);
                            getVideoGuideIv.startAnimation(anim);
                        }
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected UCGVideoRecordPresenterImpl createPresenter() {
        return new UCGVideoRecordPresenterImpl(this, isBack, videoFrom);
    }

    @Override
    protected void initData() {
        isCreated = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ViewGroup.LayoutParams lp = statusbar.getLayoutParams();
            lp.height = StatusBarUtils.getStatusBarHeight(this);
            statusbar.setLayoutParams(lp);
            statusbar.setVisibility(View.VISIBLE);
        }
        if (videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE) {
            recordProgressView.setMaxDuration(TTConstant.MAX_RECORD_GIFT_VIDEO_TIME);
        } else {
            recordProgressView.setMaxDuration(TTConstant.MAX_RECORD_TIME);
        }
        recordProgressView.setMinDuration(TTConstant.MIN_RECORD_TIME);

        if (TTUCGRecodeHelper.getInstance().videoPauseMake != null) {
            mBasePresenter.setVideoParts(TTUCGRecodeHelper.getInstance().videoPauseMake);
        }

        beautySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    if (beautyAdapter != null) {
                        beautyAdapter.setValue(progress);
                        if (beautyAdapter.getSelectIndex() == 0) {
                            TTUCGRecodeHelper.getInstance().beautyBuffing = progress / 10F;
                        } else if (beautyAdapter.getSelectIndex() == 1) {
                            TTUCGRecodeHelper.getInstance().beautyWhite = progress / 10F;
                        } else if (beautyAdapter.getSelectIndex() == 2) {
                            TTUCGRecodeHelper.getInstance().beautyRuddy = progress / 10F;
                        }
                    }
                    if (mBasePresenter != null)
                        mBasePresenter.setBeauty();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        recordProgressView.postDelayed(new Runnable() {
            @Override
            public void run() {
                requestPermission();
            }
        }, 100);
    }

    @Override
    protected void registerListener() {

    }

    private void requestPermission() {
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
                    @Override
                    public void onGranted() {
                        mBasePresenter.startCameraPreview();
                    }

                    @Override
                    public void onDenied() {
                        finish();
                    }
                })
                .request();
    }

    @Override
    protected void onResume() {
        if (recordProgressView != null && isCreated) {
            recordProgressView.postDelayed(new Runnable() {
                @Override
                public void run() {
                    requestPermission();
                }
            }, 100);
        }
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mBasePresenter.stopCameraPreview();
        mBasePresenter.pauseRecord();
    }

    @Override
    protected void initToolBar() {

    }

    private long lastClickTime;

    @Override
    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.close_btn) {
            mBasePresenter.backPressed();
        } else if (i == R.id.switch_camera_btn) {
            mBasePresenter.switchCamera();
        } else if (i == R.id.record_btn) {
            if (!isRecording) {
//                recordBtn.startAnim();
                mBasePresenter.switchRecord();
            } else {
//                recordBtn.stopAnim();
                mBasePresenter.pauseRecord();
            }
        } else if (i == R.id.pic_btn) {
            isJump = true;
            TTVideoChooseActivity.start(this,videoFrom);
            finish();
        } else if (i == R.id.complete_btn) {
            completeBtn.setEnabled(false);
            isStartEditer = true;
            if (isRecordOver && result != null) {
                beforComplete();
                completeBtn.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dismissLoadDialog();
                        startEditer();
                    }
                }, 1000);

            } else {
                mBasePresenter.recordCompate();
            }
        } else if (i == R.id.del_btn) {
            showDelDialog();
        } else if (i == R.id.guide_layout) {
            if (guideLayout!=null)
            guideLayout.setVisibility(View.GONE);
            if (getVideoGuideIv!=null) {
                getVideoGuideIv.clearAnimation();
            }
            SharePreferenceManager.getInstance().setReadRecordGuide();
        }else if (i == R.id.set_filter_btn){
            showBeautyLayout(BEAUTY_FILTER);
        }else if (i == R.id.beauty_layout){
            hideBeautyLayout();
        }else if (i == R.id.set_beauty_btn){
            showBeautyLayout(BEAUTY_FACE);
        }else if (i == R.id.btn_beauty_reset){
            //重置美颜
            TTUCGRecodeHelper.getInstance().resetBeauty();
            if (beautyAdapter!=null){
                beautyAdapter.reset();
                beautySeekBar.setProgress(beautyAdapter.getSelect().defLevel);
            }
            if (mBasePresenter!=null)
            mBasePresenter.setBeauty();
        }
    }

    /**
     * 显示滤镜列表
     */
    TTVideoFilterAdapter filterAdapter;
    TTVideoBeautyAdapter beautyAdapter;

    private void showBeautyLayout(final int beautyType){
        try {
            RecyclerView.ItemDecoration it = filterRecyclerView.getItemDecorationAt(0);
            if (it !=null)
            filterRecyclerView.removeItemDecoration(it);
        }catch (Exception e){e.printStackTrace();}
        if (beautyType == BEAUTY_FILTER ) {
            if (filterAdapter == null) {
                filterAdapter = new TTVideoFilterAdapter();
                filterAdapter.setSelectFilter(TTUCGRecodeHelper.getInstance().filterInfo);
                filterAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                        filterAdapter.selectFilter(position);
                        mBasePresenter.setFilter(filterAdapter.getData().get(position));
                    }
                });
            }
            RvUtils.with(this).oriention(RvUtils.HORIZONTAL_LIST)
                    .itemDecoration(new DividerBaseItemDecoration(this, DividerBaseItemDecoration.HORIZONTAL_LIST, ScreenUtil.dip2px(14), ContextCompat.getColor(this, R.color.transparent)))
                    .adapter(filterAdapter)
                    .into(filterRecyclerView);
        }else if (beautyType == BEAUTY_FACE){
            if (beautyAdapter == null){
                beautyAdapter = new TTVideoBeautyAdapter();
                beautyAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                        if (view.getId() == R.id.ll_content){
                            beautyAdapter.select(position);
                            beautySeekBar.setProgress(beautyAdapter.getSelect().defLevel);
                        }
                    }
                });
            }

            RvUtils.with(this).gridLayout(3)
                    .adapter(beautyAdapter)
                    .into(filterRecyclerView);
            beautySeekBar.setProgress(beautyAdapter.getSelect().defLevel);
        }
        ((SimpleItemAnimator) filterRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);

        faceGroup.setVisibility(beautyType == BEAUTY_FACE?View.VISIBLE:View.GONE);
        filterRecyclerView.setVisibility(View.VISIBLE);
        beautyLayout.setVisibility(View.VISIBLE);
        topLayout.setVisibility(View.GONE);
        menuLayout.setVisibility(View.GONE);
    }

    private void hideBeautyLayout(){
        filterRecyclerView.setVisibility(View.GONE);
        beautyLayout.setVisibility(View.GONE);
        topLayout.setVisibility(View.VISIBLE);
        menuLayout.setVisibility(View.VISIBLE);
        faceGroup.setVisibility(View.GONE);
    }

    private TTMsgDialog delDialog;

    private void showDelDialog() {
        if (delDialog == null) {
            delDialog = new TTMsgDialog();
            delDialog.setMsg("确定删除上段视频吗").setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mBasePresenter.delVideo();
                    isRecordOver = false;
                    delDialog.dismiss();
                }
            });
        }
        delDialog.show(getSupportFragmentManager(), "delDialog");
    }

    @Override
    public void recordProgress(long l) {
        recordProgressView.setProgress((int) l);
        setRecordTime(l / 1000);
    }

    @Override
    public void setRecordTime(long l) {
        recordTimeTv.setText(String.format(Locale.CHINA, "00:%02d", l));
    }

    @Override
    public void onRecording() {
        Log.e("recode","录制中");
        isRecording = true;
        recordBtn.setSelected(true);
        recordBtn.startAnim();
        recordBtnTv.setVisibility(View.INVISIBLE);
        picBtn.setVisibility(View.GONE);
        getVideoBtn.setVisibility(View.GONE);
        completeBtn.setVisibility(View.GONE);
        delBtn.setVisibility(View.GONE);
        titleBar.setVisibility(View.GONE);
        recordProgressView.setVisibility(View.VISIBLE);
        recordTimeTv.setVisibility(View.VISIBLE);

    }

    @Override
    public void onRecordPause() {
        Log.e("recode","暂停录制");
        isRecording = false;
        if (!isJump) {
            recordBtnTv.setVisibility(View.INVISIBLE);
            picBtn.setVisibility(View.GONE);
            getVideoBtn.setVisibility(View.GONE);
            recordProgressView.setVisibility(View.VISIBLE);
            recordTimeTv.setVisibility(View.VISIBLE);
            recordBtn.setSelected(false);
            recordBtn.stopAnim();
            completeBtn.setVisibility(View.VISIBLE);
            delBtn.setVisibility(View.VISIBLE);
            titleBar.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onProgressClip() {
        recordProgressView.clipComplete();
    }

    @Override
    public void recordComplete(TXRecordCommon.TXRecordResult result) {
        isRecordOver = true;
        dismissLoadDialog();
        this.result = result;
        Log.e("editer", "录制完成:" + result.videoPath);
        if (isStartEditer) {
            Log.e("editer", "录制完成,跳转编辑页面");
            startEditer();
            isStartEditer = false;
        }
    }

    private void startEditer() {
        mBasePresenter.stopCameraPreview();
        if (videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE) {
            GiftGivingPublishActivity.startAct(this, result.coverPath, result.videoPath, 1,0,0);
        } else {
            Intent intent = new Intent(this, TTVideoEditerAct.class);
            intent.putExtra(TCConstants.VIDEO_RECORD_RESOLUTION, TXRecordCommon.VIDEO_RESOLUTION_720_1280);
            intent.putExtra(TCConstants.RECORD_CONFIG_BITE_RATE, TTConstant.RECORD_VIDEO_BITRATE);
            intent.putExtra(TCConstants.VIDEO_RECORD_TYPE, TCConstants.VIDEO_RECORD_TYPE_UGC_RECORD);
            intent.putExtra(TCConstants.VIDEO_EDITER_PATH, result.videoPath);
            intent.putExtra(TCConstants.VIDEO_RECORD_COVERPATH, result.coverPath);
            intent.putExtra(TTConstant.VIDEO_FROM_RECORD, true);
            intent.putExtra(TTConstant.EDITER_VIDEO_TYPE, videoFrom);
            startActivity(intent);
        }
        //录制完成
        isRecordOver = false;
        finish();
    }

    @Override
    public void onRecordReset() {
        picBtn.setVisibility(View.VISIBLE);
        if (TTConfig.userAccount != null && TTConfig.userAccount.getVedioLibSwitch() == 1 && videoFrom != TTConstant.VideoFrom.SEND_GIFT_RECODE) {
            getVideoBtn.setVisibility(View.VISIBLE);
        } else {
            getVideoBtn.setVisibility(View.GONE);
        }
        completeBtn.setVisibility(View.GONE);
        delBtn.setVisibility(View.GONE);
        recordBtn.setSelected(false);
        titleBar.setVisibility(View.VISIBLE);
        recordProgressView.setVisibility(View.GONE);
        recordTimeTv.setVisibility(View.GONE);
        recordBtnTv.setVisibility(View.VISIBLE);
    }

    @Override
    public void progressDelLast() {
        recordProgressView.deleteLast();
    }

    @Override
    public void progressRest() {
        recordProgressView.deleteAll();
    }

    @Override
    public TXCloudVideoView getVideoView() {
        return mVideoView;
    }

    @Override
    public void recordTooSmall() {
        isStartEditer = false;
        PromptHelper.showToast(this, "视频太短，再拍一段吧！");
        completeBtn.setEnabled(true);
    }

    @Override
    public void recordTooLarge() {
        PromptHelper.showToast(this, "最多拍摄30秒");
    }

    @Override
    public void beforComplete() {
        showLoadDialog("视频处理中...");
    }

    @Override
    public void recordCompleteError() {
        dismissLoadDialog();
        completeBtn.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        mBasePresenter.releaseRecord();
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    private TTLoadDialog loadDialog;

    public void showLoadDialog(String msg) {
        if (loadDialog == null) {
            loadDialog = new TTLoadDialog();
            loadDialog.setCanCancel(false);
        }
        loadDialog.setMsg(msg);
        loadDialog.show(getSupportFragmentManager(), "loadDialog");
    }

    public void dismissLoadDialog() {
        if (loadDialog != null)
            loadDialog.dismiss();
    }


    @Override
    public void onBackPressed() {
        if (beautyLayout.getVisibility() == View.VISIBLE){
            hideBeautyLayout();
            return;
        }
        mBasePresenter.backPressed();
    }

    private TTMsgDialog closeDialog;

    public void showCloseDialog() {
        if (closeDialog == null) {
            closeDialog = new TTMsgDialog().setMsg("退出此次拍摄？").setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mBasePresenter.back();
                    finish();
                }
            });
        }
        closeDialog.show(getSupportFragmentManager(), "closeDialog");
    }
}
