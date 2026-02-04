package cn.tfb.msshop.ttlibrary.ucg;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.support.constraint.ConstraintLayout;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnticipateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.StatusBarUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.TTVideoFilterAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TTVideoPasterAdapter;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTVideoEditerImpl;
import cn.tfb.msshop.ttlibrary.ui.GiftGivingPublishActivity;
import cn.tfb.msshop.ttlibrary.ui.TTPublishActivity;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.layer.TCLayerOperationView;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.layer.TCLayerOperationView.IOperationViewClickListener;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.layer.TCLayerViewGroup;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfo;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.paster.view.PasterOperationView;
import cn.tfb.msshop.ttlibrary.videoediter.paster.view.TCPasterOperationViewFactory;
import cn.tfb.msshop.ttlibrary.view.ITTVideoEditerView2;
import cn.tfb.msshop.ttlibrary.widget.ControlDrawableTextView;
import cn.tfb.msshop.ttlibrary.widget.DividerBaseItemDecoration;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTCutterVideoView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

public class TTVideoEditerAct extends BaseActivity<TTVideoEditerImpl> implements ITTVideoEditerView2,IOperationViewClickListener,TCLayerViewGroup.OnItemClickListener {
    public static final String KEY_IS_BACK = "key_is_back";
    private static final int REQUEST_COVER = 0x99;

    private boolean isBack;                                     //是否返回操作

    private String mInVideoPath;                                // 编辑的视频源路径
    private String mCoverPath;                                  //封面地址
    private List<String> piclist;
    private TTConstant.VideoFrom videoFrom;
    private int mVideoResolution = -1;                          // 视频分辨率相关（从录制过来的这个参数才有效） -1说明不是从录制过来的
    private int mCustomBitrate;                                 //比特率
    private int collectVideoId;  //视频库里的视频id
    private FrameLayout playerVideoLayout;
    private LoadingDialog dialog;

    private TTCutterVideoView cutterVideoView;
    private TextView durationTv;
    private ImageView playBtn;

    private ImageView ivBack;
    private View statusBar;
    private TextView editerTvDone;
    private RelativeLayout cutterLayout;
    private ConstraintLayout videoEditerNext;
    private ControlDrawableTextView btnSetVoice;
    private ControlDrawableTextView btnAddBgm;
    private ControlDrawableTextView btnSetCover;
    private ControlDrawableTextView btnSetFilter;
    private TextView editerNextBtn2;
    private LinearLayout bgmControlLayout;
    private ImageView btnBgmSave;
    private SeekBar seekBarMic;
    private SeekBar seekBarBgm;
    private RelativeLayout editLayout;
    private LinearLayout titleLayout;

    private RelativeLayout beautyLayout;
    private RecyclerView filterRecyclerView;

    private TCLayerViewGroup pasterLayout;
    private ConstraintLayout pasterCutterLayout;
    private TextView tvPasterTime;
    private TTCutterVideoView mPasterCutView;

    private TextView mTvPasterTip;

    private MusicEntity musicBean;

    private float bgmVol = -1;
    private float videoVol = -1;

    private boolean backAffirm = false;

    private int mSelectPesenter;//当前选中的贴图position
    private TCLayerOperationView nowEditPasterView;//当前编辑的贴纸
    private ImageView mIvPasterPlayBtn;

    public static void start(Context context) {
        Intent starter = new Intent(context, TTVideoEditerAct.class);
        starter.putExtra(KEY_IS_BACK, true);
        context.startActivity(starter);
        ((Activity) context).overridePendingTransition(android.R.anim.slide_in_left,android.R.anim.slide_out_right);
    }

    @Override
    protected TTVideoEditerImpl createPresenter() {
        return new TTVideoEditerImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_video_editer_two;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        isBack = getIntent().getBooleanExtra(KEY_IS_BACK, false);
        if (isBack) {
            mInVideoPath = TCVideoEditerWrapper.getInstance().getInVideoPath();
            videoFrom = TCVideoEditerWrapper.getInstance().getVideoFrom();
            mVideoResolution = TCVideoEditerWrapper.getInstance().getVideoResolution();
            mCustomBitrate = TCVideoEditerWrapper.getInstance().getCustomBitrate();
            mInVideoPath = TCVideoEditerWrapper.getInstance().getInVideoPath();
            mCoverPath = TCVideoEditerWrapper.getInstance().getCoverPath();
            piclist = TCVideoEditerWrapper.getInstance().getPicList();
            videoVol = TCVideoEditerWrapper.getInstance().getVoiceVol();
            bgmVol = TCVideoEditerWrapper.getInstance().getBgmVol();
        } else {
            collectVideoId = getIntent().getIntExtra(TCConstants.CollectVideoId,0);
            mInVideoPath = getIntent().getStringExtra(TCConstants.VIDEO_EDITER_PATH);
            mCoverPath = getIntent().getStringExtra(TCConstants.VIDEO_RECORD_COVERPATH);
            mVideoResolution = getIntent().getIntExtra(TCConstants.VIDEO_RECORD_RESOLUTION, -1);
            mCustomBitrate = getIntent().getIntExtra(TCConstants.RECORD_CONFIG_BITE_RATE, 0);
            videoFrom = (TTConstant.VideoFrom) getIntent().getSerializableExtra(TTConstant.EDITER_VIDEO_TYPE);
            piclist = getIntent().getStringArrayListExtra(TCConstants.INTENT_KEY_MULTI_PIC_LIST);
        }

        if (videoFrom==null) {
            finish();
            return;
        }
        Log.e("videoFrom",videoFrom.getExplain());

        if ((videoFrom == TTConstant.VideoFrom.IMG_LIST||videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG) && (piclist == null || piclist.size() == 0)) {
            finish();
            return;
        } else if ((videoFrom != TTConstant.VideoFrom.IMG_LIST && videoFrom != TTConstant.VideoFrom.SEND_GIFT_IMG) &&  TextUtils.isEmpty(mInVideoPath)) {
            Toast.makeText(this, "视频路径不能为空", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        ivBack = findViewById(R.id.iv_back);
        playerVideoLayout = (FrameLayout) findViewById(R.id.player_video_layout);
        statusBar = findViewById(R.id.status_bar);
        editerTvDone = (TextView) findViewById(R.id.editer_tv_done);
        cutterLayout = (RelativeLayout) findViewById(R.id.cutter_layout);
        videoEditerNext = (ConstraintLayout) findViewById(R.id.video_editer_next);
        btnSetVoice = (ControlDrawableTextView) findViewById(R.id.btn_set_voice);
        btnAddBgm = (ControlDrawableTextView) findViewById(R.id.btn_add_bgm);
        btnSetCover = (ControlDrawableTextView) findViewById(R.id.btn_set_cover);
        btnSetFilter = findViewById(R.id.btn_set_filter);
        editerNextBtn2 = (TextView) findViewById(R.id.editer_next_btn2);
        bgmControlLayout = (LinearLayout) findViewById(R.id.bgm_control_layout);
        btnBgmSave = (ImageView) findViewById(R.id.btn_bgm_save);
        seekBarMic = (SeekBar) findViewById(R.id.seek_bar_mic);
        seekBarBgm = (SeekBar) findViewById(R.id.seek_bar_bgm);
        cutterVideoView = findViewById(R.id.cutter_view);
        durationTv = findViewById(R.id.select_duration_tv);
        playBtn = findViewById(R.id.btn_play);
        editLayout = findViewById(R.id.edit_layout);
        titleLayout = findViewById(R.id.editer_back_ll);

        filterRecyclerView = findViewById(R.id.filter_recycler_view);
        beautyLayout = findViewById(R.id.beauty_layout);

        pasterLayout = findViewById(R.id.tclvg_layout);

        pasterCutterLayout = findViewById(R.id.paster_layout);
        tvPasterTime = findViewById(R.id.paster_cutter_tv);
        mPasterCutView = findViewById(R.id.paster_cutter_view);
        mIvPasterPlayBtn = findViewById(R.id.iv_paster_play);
        mTvPasterTip = findViewById(R.id.tv_paster_tip);

        pasterLayout.setOnItemClickListener(this);
        pasterLayout.setOnClickListener(this);

        ivBack.setOnClickListener(this);
        btnSetCover.setOnClickListener(this);
        btnAddBgm.setOnClickListener(this);
        btnSetVoice.setOnClickListener(this);
        editerNextBtn2.setOnClickListener(this);
        btnBgmSave.setOnClickListener(this);
        editerTvDone.setOnClickListener(this);
        playBtn.setOnClickListener(this);
        beautyLayout.setOnClickListener(this);
        btnSetFilter.setOnClickListener(this);

        findViewById(R.id.btn_set_paster).setOnClickListener(this);
        findViewById(R.id.tv_paster_cancel).setOnClickListener(this);
        findViewById(R.id.iv_paster_play).setOnClickListener(this);
        findViewById(R.id.tv_paster_save).setOnClickListener(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ViewGroup.LayoutParams lp = statusBar.getLayoutParams();
            lp.height = StatusBarUtils.getStatusBarHeight(this);
            statusBar.setLayoutParams(lp);
            statusBar.setVisibility(View.VISIBLE);
        }
        durationTv.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ", String.valueOf(formatVideoLength(0)), formatDuration(0), formatDuration(0)));
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

        if (videoFrom == TTConstant.VideoFrom.SEND_GIFT_VIDEO || videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG){
            cutterVideoView.setVideoTimeConfine(TTConstant.MIN_RECORD_TIME,TTConstant.MAX_RECORD_GIFT_VIDEO_TIME);
        }
        seekBarMic.setProgress((int) ((videoVol>=0?videoVol:0.5)*100));
        seekBarBgm.setProgress((int) ((bgmVol>=0?bgmVol:0.5)*100));

        cutterVideoView.setOnTimeSeek(new TTCutterVideoView.onTimeSeek() {
            @Override
            public void onDownSeek() {
                if (mBasePresenter != null) {
                    mBasePresenter.pausePlay(false);
                }
            }

            @Override
            public void onTimeSeek(long time) {
                if (mBasePresenter != null)
                    mBasePresenter.previewAtTime(time);
            }

            @Override
            public void onStartCutter(long time) {
                long a = cutterVideoView.getEndCutterTime() - cutterVideoView.getStartCutterTime();
                durationTv.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ", String.valueOf(formatVideoLength(a)), formatDuration(cutterVideoView.getStartCutterTime()), formatDuration(cutterVideoView.getEndCutterTime())));
            }

            @Override
            public void onEndCutter(long time) {
                long a = cutterVideoView.getEndCutterTime() - cutterVideoView.getStartCutterTime();
                durationTv.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ", String.valueOf(formatVideoLength(a)), formatDuration(cutterVideoView.getStartCutterTime()), formatDuration(cutterVideoView.getEndCutterTime())));
            }

            @Override
            public void onSeekComplete(long time) {
                if (mBasePresenter != null) {
                    mBasePresenter.previewAtTime(time);
                    mBasePresenter.setVideoCutter(cutterVideoView.getStartCutterTime(), cutterVideoView.getEndCutterTime());
                }
                long a = cutterVideoView.getEndCutterTime() - cutterVideoView.getStartCutterTime();
                durationTv.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ", String.valueOf(formatVideoLength(a)), formatDuration(cutterVideoView.getStartCutterTime()), formatDuration(cutterVideoView.getEndCutterTime())));
            }
        });

        mPasterCutView.setOnTimeSeek(new TTCutterVideoView.onTimeSeek() {
            @Override
            public void onDownSeek() {
                if (mBasePresenter != null) {
                    mBasePresenter.pausePlay(false);
                }
            }

            @Override
            public void onTimeSeek(long time) {
                if (mBasePresenter != null)
                    mBasePresenter.previewAtTime(time);
            }

            @Override
            public void onStartCutter(long time) {
                int a = (int) ((mPasterCutView.getEndCutterTime() - mPasterCutView.getStartCutterTime())/1000);
                tvPasterTime.setText(String.format(getString(R.string.string_tt_video_paster_time),a));
            }

            @Override
            public void onEndCutter(long time) {
                int a = (int) ((mPasterCutView.getEndCutterTime() - mPasterCutView.getStartCutterTime())/1000);
                tvPasterTime.setText(String.format(getString(R.string.string_tt_video_paster_time),a));
            }

            @Override
            public void onSeekComplete(long time) {
                if (mBasePresenter != null) {
                    mBasePresenter.previewAtTime(time);
                    pasterLayout.getSelectedLayerOperationView().setStartTime(mPasterCutView.getStartCutterTime(),mPasterCutView.getEndCutterTime());
                    savePasterToVideo();
                }
                int a = (int) ((mPasterCutView.getEndCutterTime() - mPasterCutView.getStartCutterTime())/1000);
                tvPasterTime.setText(String.format(getString(R.string.string_tt_video_paster_time),a));
            }
        });

        seekBarBgm.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                mBasePresenter.setBgmVol((float) progress / 100);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        seekBarMic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                mBasePresenter.setMicVol((float) progress / 100);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        if (isBack|| videoFrom == TTConstant.VideoFrom.RECODE) showMenuLayout();

        playerVideoLayout.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isBack) {
                    mBasePresenter.init();
                } else {
                    mBasePresenter.init(videoFrom, mVideoResolution, mCustomBitrate, mInVideoPath, mCoverPath, piclist);
                }
            }
        },100);

        mBasePresenter.getPasterList();
    }


    private String formatDuration(long durationMs) {
        if (durationMs % 1000 > 500) durationMs += 500;
        return TCUtils.duration(durationMs);
    }

    private int formatVideoLength(long ms) {
        if (ms % 1000 > 500) return (int) (ms / 1000) + 1;
        return (int) (ms / 1000);
    }


    @Override
    protected void registerListener() {

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_play) {
            mBasePresenter.playVideo(false);
        } else if (id == R.id.iv_back) {
            back();
        } else if (id == R.id.btn_set_cover) {
            if (videoFrom == TTConstant.VideoFrom.IMG_LIST || videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG) {
                TTSetCoverActivity.start(this, mBasePresenter.getCutterStartTime(), mBasePresenter.getCutterEndTime(), true, (ArrayList<String>) piclist, REQUEST_COVER);
            } else {
                TTSetCoverActivity.start(this, mBasePresenter.getCutterStartTime(), mBasePresenter.getCutterEndTime(), mInVideoPath, REQUEST_COVER);
            }
        } else if (id == R.id.btn_add_bgm) {
            TTBGMNewActivity.start(this);
        } else if (id == R.id.btn_set_voice) {
            showBgmPanel();
        } else if (id == R.id.btn_bgm_save) {
            showMenuLayout();
        } else if (id == R.id.editer_next_btn2) {
            showLoadDialog("视频处理中...");
            playerVideoLayout.postDelayed(new Runnable() {
                @Override
                public void run() {
                    mBasePresenter.generateVideo();
                }
            },500);

        } else if (id == R.id.editer_tv_done) {
            showMenuLayout();
        }else if (id == R.id.beauty_layout){
            hideFilterLayout();
        }else if (id == R.id.btn_set_filter){
            showBeautyLayout(0);
        }else if (id == R.id.btn_set_paster){
            showBeautyLayout(1);
        }else if (id == R.id.tclvg_layout){
//            pasterLayout.unSelectOperationView(mSelectPesenter);
            if (!isShowPasterTimeLayout)
            mBasePresenter.playVideo(false);
        }else if (id == R.id.tv_paster_cancel){
            nowEditPasterView.setStartTime(nowEditPasterView.getOldStartTime(),nowEditPasterView.getOldEndTime());
            savePasterToVideo();
            hidePasterTimeLayout();
        }else if (id == R.id.tv_paster_save){
            hidePasterTimeLayout();
        }else if (id == R.id.iv_paster_play){
            if (mBasePresenter!=null) {
                mBasePresenter.playVideo(false);
            }
        }
    }

    /**
     * 显示滤镜列表
     */
    TTVideoFilterAdapter filterAdapter;
    /**
     * 贴纸列表
     */
    TTVideoPasterAdapter pasterAdapter;

    private void showBeautyLayout(int type){
        try{
           RecyclerView.ItemDecoration itemDecoration = filterRecyclerView.getItemDecorationAt(0);
           if (itemDecoration!=null)
               filterRecyclerView.removeItemDecoration(itemDecoration);
        }catch (Exception e){
            e.printStackTrace();
        }
        if (type == 0) {
            if (filterAdapter == null) {
                filterAdapter = new TTVideoFilterAdapter();
                filterAdapter.setSelectFilter(TCVideoEditerWrapper.getInstance().getFilterInfo());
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
        }else if (type == 1){
            mBasePresenter.pausePlay(false);
            if (pasterAdapter == null){
                createPasterAdapter();
            }
            RvUtils.with(this).oriention(RvUtils.HORIZONTAL_LIST)
                    .adapter(pasterAdapter)
                    .into(filterRecyclerView);
        }
        ((SimpleItemAnimator) filterRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        filterRecyclerView.setVisibility(View.VISIBLE);
        beautyLayout.setVisibility(View.VISIBLE);
//        topLayout.setVisibility(View.GONE);
//        menuLayout.setVisibility(View.GONE);
    }

    private void createPasterAdapter(){
        pasterAdapter = new TTVideoPasterAdapter();
        pasterAdapter.setOnDownloadSuccessListener(new TTVideoPasterAdapter.OnDownloadSuccessListener() {
            @Override
            public void onDownloadSuccess(TTVideoPasterInfo info) {
                addPasterToView(new File(info.localPath));
            }
        });
        pasterAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int id = view.getId();
                if (id == R.id.img ){
                    TTVideoPasterInfo info = pasterAdapter.getItem(position);
                    if (info.isDownloading)return;
                    if (!info.hasDownload || TextUtils.isEmpty(info.localPath)){
                        pasterAdapter.download(position);
                    }else {
                        addPasterToView(new File(info.localPath));
                    }
                }
            }
        });
    }

    private void hideFilterLayout(){
        filterRecyclerView.setVisibility(View.GONE);
        beautyLayout.setVisibility(View.GONE);
//        topLayout.setVisibility(View.VISIBLE);
//        menuLayout.setVisibility(View.VISIBLE);
    }

    private void showMenuLayout() {
        backAffirm = true;
        cutterLayout.setVisibility(View.GONE);
        videoEditerNext.setVisibility(View.VISIBLE);
        bgmControlLayout.setVisibility(View.GONE);
        editerTvDone.setVisibility(View.GONE);
        beautyLayout.setVisibility(View.GONE);
        filterRecyclerView.setVisibility(View.GONE);
    }

    private void showBgmPanel() {
        cutterLayout.setVisibility(View.GONE);
        videoEditerNext.setVisibility(View.GONE);
        bgmControlLayout.setVisibility(View.VISIBLE);
    }


    @Override
    public void showToast(String msg) {
        toast(msg);
    }

    @Override
    public void showLoadDialog(String msg) {
        if (loadDialog==null){
            loadDialog = new LoadingDialog(this);
        }
        loadDialog.setMessage(msg);
        loadDialog.show();
    }

    @Override
    public void dismissLoadDialog() {
        if (loadDialog!=null)
            loadDialog.dismiss();
    }

    @Override
    public void processVideoSuccess() {

    }

    @Override
    public void processVideoError(String msg) {
        toast(msg);
        dismissLoadDialog();
        finish();
    }

    @Override
    public void showCutterMsg(long startTimeMs, long endTimeMs) {
        long a = endTimeMs - startTimeMs;
        durationTv.setText(String.format("已选择%s秒\n 开始时间 : %s, 结束时间 : %s ", String.valueOf(formatVideoLength(a)), formatDuration(startTimeMs), formatDuration(endTimeMs)));
    }

    @Override
    public void setCutterViewData(long duration, int imgSize, long startTime, long endTime) {
        cutterVideoView.loadViewoInfo(duration, imgSize, startTime, endTime);
        mPasterCutView.setVideoTimeConfine(500,duration);
        mPasterCutView.loadViewoInfo(duration,imgSize,startTime,endTime);
    }

    @Override
    public void onThumbnail(final Bitmap bitmap) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                cutterVideoView.addThumbnail(bitmap);
            }
        });
    }

    @Override
    public void onThumbnail(List<Bitmap> list) {
        cutterVideoView.setNewThumbnailList(list);
    }

    @Override
    public FrameLayout showPlayerLayout() {
        return playerVideoLayout;
    }

    @Override
    public void videoPlayProgress(long timeMs) {
        if (isShowPasterTimeLayout){
            mPasterCutView.setTime(timeMs);
        }
        cutterVideoView.setTime(timeMs);
    }

    boolean isPlaying;

    @Override
    public void setIsPlaying(boolean isPlaying) {
        this.isPlaying = isPlaying;
        if (isPlaying){
            pasterLayout.setVisibility(View.INVISIBLE);
            playBtn.setVisibility(isShowPasterTimeLayout?View.GONE:View.VISIBLE);
        }else{
            if (pasterLayout.getChildCount()>0) {
                pasterLayout.setVisibility(View.VISIBLE);
                playBtn.setVisibility(View.GONE);
            }
        }
        playBtn.setSelected(!isPlaying);
        mIvPasterPlayBtn.setSelected(!isPlaying);
    }

    @Override
    public void onGenerateVideoSuccess() {
        hideProgress();
    }

    @Override
    public void onGenerateVideoError(String result) {
//        dismissLoadDialog();
        hideProgress();
        toast(result);
    }

    @Override
    public void goToPublish(String videoPath, String coverPath, boolean isEditer) {
        dismissLoadDialog();
        mBasePresenter.saveIntoManager();
        if (videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG || videoFrom == TTConstant.VideoFrom.SEND_GIFT_VIDEO){
            //进入富信发布页
            GiftGivingPublishActivity.startAct(this,coverPath,videoPath,1,0,1);
        }else {
            TTPublishActivity.start(this, mCustomBitrate, mVideoResolution, videoPath, coverPath, videoFrom, playerVideoLayout.getWidth(),
                    playerVideoLayout.getHeight(), isEditer, musicBean, collectVideoId);
        }
        finish();
    }

    @Override
    public int getVideoVol() {
        return seekBarMic.getProgress();
    }

    @Override
    public int getBgmVol() {
        return seekBarBgm.getProgress();
    }


    @Override
    public void addPasterToView(File file){
        pasterLayout.setVisibility(View.VISIBLE);
        playBtn.setVisibility(View.GONE);
        mTvPasterTip.setVisibility(View.VISIBLE);
        PasterOperationView pasterOperationView = TCPasterOperationViewFactory.newOperationView(this);
        pasterOperationView.setPasterPath(file.getAbsolutePath());
        pasterOperationView.setChildType(PasterOperationView.TYPE_CHILD_VIEW_PASTER);
        pasterOperationView.setImageBitamp(BitmapFactory.decodeFile(file.getAbsolutePath()));
        pasterOperationView.setCenterX(pasterLayout.getWidth() / 2);
        pasterOperationView.setCenterY(pasterLayout.getHeight() / 2);
        pasterOperationView.setStartTime(mBasePresenter.getCutterStartTime(), mBasePresenter.getCutterEndTime());
        pasterOperationView.setIOperationViewClickListener(this);
        pasterOperationView.setPasterName("");
        pasterLayout.addOperationView(pasterOperationView);
        pasterLayout.post(new Runnable() {
            @Override
            public void run() {
                savePasterToVideo();
            }
        });
        mSelectPesenter = pasterLayout.getSelectedViewIndex();
        nowEditPasterView = pasterLayout.getSelectedLayerOperationView();
        hideFilterLayout();
    }

    @Override
    public void savePasterToManager(TCPasterViewInfoManager manager) {
        if (pasterLayout == null || manager == null) return;
        for (int i = 0; i < pasterLayout.getChildCount(); i++) {
            PasterOperationView view = (PasterOperationView) pasterLayout.getOperationView(i);
            TCPasterViewInfo info = new TCPasterViewInfo();
            info.setViewCenterX(view.getCenterX());
            info.setViewCenterY(view.getCenterY());
            info.setRotation(view.getImageRotate());
            info.setImageScale(view.getImageScale());
            info.setPasterPath(view.getPasterPath());
            info.setStartTime(view.getStartTime());
            info.setEndTime(view.getEndTime());
            info.setName(view.getPasterName());
            info.setViewType(view.getChildType());
            manager.add(info);
        }
    }

    @Override
    public void recoverPasterFromManager(TCPasterViewInfoManager manager) {
        for (int i = 0; i < manager.getSize(); i++) {
            TCPasterViewInfo info = manager.get(i);
            Bitmap pasterBitmap = BitmapFactory.decodeFile(info.getPasterPath());
            if (pasterBitmap == null) {
                continue;
            }
            PasterOperationView view = TCPasterOperationViewFactory.newOperationView(this);
            view.setImageBitamp(pasterBitmap);
            view.setChildType(info.getViewType());
            view.setCenterX(info.getViewCenterX());
            view.setCenterY(info.getViewCenterY());
            view.setImageRotate(info.getRotation());
            view.setImageScale(info.getImageScale());
            view.setPasterPath(info.getPasterPath());
            view.setPasterName(info.getName());
            view.setIOperationViewClickListener(this);

            // 恢复时间的时候，需要检查一下是否符合这一次区间的startTime和endTime
            long viewStartTime = info.getStartTime();
            long viewEndTime = info.getEndTime();
            view.setStartTime(viewStartTime, viewEndTime);

            pasterLayout.addOperationView(view);// 添加到Group中去管理
        }
        mSelectPesenter = manager.getSize() - 1;
    }

    @Override
    public void onPasterListResult(List<TTVideoPasterInfo> list) {
        if (pasterAdapter == null){
            createPasterAdapter();
        }
        pasterAdapter.setNewData(list);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_COVER && resultCode == RESULT_OK) {
            if (data == null) return;
            mCoverPath = data.getStringExtra(TTSetCoverActivity.KEY_COVER);
            mBasePresenter.setVideoCover(mCoverPath);
        }
        if (requestCode == TTBGMNewActivity.KEY_SET_BGM && resultCode == RESULT_OK) {
            if (data == null) return;
            MusicEntity entity = (MusicEntity) data.getSerializableExtra("bean");
            if (entity!=null){
                this.musicBean = entity;
            }
            String path = data.getStringExtra("path");
            //返回获取的音乐信息
            mBasePresenter.setVideoBgm(path);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mBasePresenter != null)
            mBasePresenter.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mBasePresenter != null)
            mBasePresenter.onResume();
    }

    @Override
    protected void onDestroy() {
        if (cutterVideoView!=null) {
//            cutterVideoView.clear();
        }
        super.onDestroy();
        if (mBasePresenter != null) mBasePresenter.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }


    private void savePasterToVideo(){
        if (mBasePresenter!=null)
            mBasePresenter.addPasterListVideo(pasterLayout);
    }

    private LoadingDialog loadDialog;

    private TTMsgDialog backDialog;

    private void back() {

        if (!backAffirm){
            quit();
            return;
        }
        if (backDialog == null) {
            backDialog = new TTMsgDialog();
            backDialog.setMsg("您确定要放弃当前编辑？ ");
            backDialog.setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    backDialog.dismiss();
                    quit();
                }
            });
        }
        backDialog.show(getSupportFragmentManager(), "backDialog");
    }


    private void quit(){
//                    isBack = true;
        mBasePresenter.clearData();
        if (videoFrom == TTConstant.VideoFrom.RECODE || videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE) {
            TTUCGVideoRecordActivity.backTo(TTVideoEditerAct.this,videoFrom);
        }
        finish();
    }

    @Override
    public void onBackPressed() {
        if (filterRecyclerView.getVisibility() == View.VISIBLE){
            hideFilterLayout();
            return;
        }
        if (bgmControlLayout.getVisibility() == View.VISIBLE){
            showMenuLayout();
        }
        back();
    }

    @Override
    public void onDeleteClick() {
        PasterOperationView view = (PasterOperationView) pasterLayout.getSelectedLayerOperationView();
        if (view != null) {
            pasterLayout.removeOperationView(view);
        }
        savePasterToVideo();
        if (isShowPasterTimeLayout){
            hidePasterTimeLayout();
        }
        if (pasterLayout.getChildCount()<1){
            mTvPasterTip.setVisibility(View.GONE);
            playBtn.setVisibility(View.VISIBLE);
            pasterLayout.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditClick() {
        setTimeSelectedPaster();
    }

    @Override
    public void onRotateClick() {
        savePasterToVideo();
    }

    @Override
    public void onLayerOperationViewItemClick(TCLayerOperationView view, int lastSelectedPos, int currentSelectedPos) {
        mBasePresenter.pausePlay(false);
        mSelectPesenter = currentSelectedPos;
        if (isShowPasterTimeLayout){
//            nowEditPasterView.setStartTime(nowEditPasterView.getOldStartTime(),nowEditPasterView.getOldEndTime());
//            nowEditPasterView = view;
//            setTimeSelectedPaster();
        }else {
            nowEditPasterView = view;
        }
    }

    private void setTimeSelectedPaster(){
        mBasePresenter.pausePlay(false);
        TCLayerOperationView ov = nowEditPasterView;
        ov.setOldTime(ov.getStartTime(),ov.getEndTime());
        int time = (int) ((ov.getEndTime() - ov.getStartTime())/1000);
        tvPasterTime.setText(String.format(getString(R.string.string_tt_video_paster_time),time));
        if (mPasterCutView.getThumbnailSize() == 0){
            mPasterCutView.setNewThumbnailList(mBasePresenter.getAllThumbnai());
        }
        mPasterCutView.setCutterTime(ov.getStartTime(),ov.getEndTime());
        showPasterTimeLayout();
    }

    private boolean isShowPasterTimeLayout;

    private void showPasterTimeLayout(){
        if (isShowPasterTimeLayout) return;
        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator animator = ObjectAnimator.ofFloat(pasterCutterLayout,"translationY",pasterCutterLayout.getHeight(),0);

        float scan = (editLayout.getHeight()-pasterCutterLayout.getHeight())/(float)editLayout.getHeight();
        float tranY = (editLayout.getHeight() - scan * editLayout.getHeight()) / 2;

        ObjectAnimator animator1 = ObjectAnimator.ofFloat(editLayout,"scaleX",editLayout.getScaleX(),(editLayout.getHeight()-pasterCutterLayout.getHeight())/(float)editLayout.getHeight());
        ObjectAnimator animator2 = ObjectAnimator.ofFloat(editLayout,"scaleY",editLayout.getScaleY(),(editLayout.getHeight()-pasterCutterLayout.getHeight())/(float)editLayout.getHeight());
        ObjectAnimator animator3 = ObjectAnimator.ofFloat(editLayout,"translationY",editLayout.getTranslationY(),-tranY);
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new LinearInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                super.onAnimationStart(animation);
                hideOtherPaster(false);
                pasterLayout.getSelectedLayerOperationView().setShowEditableDrawable(false);
                videoEditerNext.setVisibility(View.GONE);
                titleLayout.setVisibility(View.GONE);
//                playBtn.setVisibility(View.GONE);
                pasterCutterLayout.setVisibility(View.VISIBLE);
                isShowPasterTimeLayout = true;
            }
        });
        animatorSet.playTogether(animator,animator1,animator2,animator3);
        animatorSet.start();
    }

    private void hidePasterTimeLayout(){
        mBasePresenter.pausePlay(false);
        if (!isShowPasterTimeLayout) return;
        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator animator = ObjectAnimator.ofFloat(pasterCutterLayout,"translationY",0,pasterCutterLayout.getHeight());
        ObjectAnimator animator1 = ObjectAnimator.ofFloat(editLayout,"scaleX",editLayout.getScaleX(),1);
        ObjectAnimator animator2 = ObjectAnimator.ofFloat(editLayout,"scaleY",editLayout.getScaleY(),1);
        ObjectAnimator animator3 = ObjectAnimator.ofFloat(editLayout,"translationY",editLayout.getTranslationY(),0);
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new LinearInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() {

            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                hideOtherPaster(true);
                pasterLayout.getSelectedLayerOperationView().setShowEditableDrawable(true);
                videoEditerNext.setVisibility(View.VISIBLE);
                titleLayout.setVisibility(View.VISIBLE);
//                playBtn.setVisibility(View.VISIBLE);
                pasterCutterLayout.setVisibility(View.GONE);
                isShowPasterTimeLayout = false;
            }
        });
        animatorSet.playTogether(animator,animator1,animator2,animator3);
        animatorSet.start();
    }

    private void hideOtherPaster(boolean visibility){
        int i = pasterLayout.getSelectedViewIndex();
        for (int i1 = 0; i1 < pasterLayout.getChildCount(); i1++) {
            if (i1 != i){
                pasterLayout.getChildAt(i1).setVisibility(visibility?View.VISIBLE:View.GONE);
            }
        }
    }
}
