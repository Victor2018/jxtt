package cn.tfb.msshop.ttlibrary.ucg;

import android.app.KeyguardManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.Layout;
import android.text.SpannableString;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.tencent.liteav.basic.log.TXCLog;

import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.FileUtils;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.common.view.VideoWorkProgressFragment;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.ugccommon.PlayState;
import cn.tfb.msshop.ttlibrary.ugccommon.TCEditerUtil;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.bgm.TCBGMSetting2Fragment;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCBubbleViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCWordEditActivity;
import cn.tfb.msshop.ttlibrary.videoediter.common.TCConfirmDialog;
import cn.tfb.msshop.ttlibrary.videoediter.common.TCToolsView;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressController;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressView;
import cn.tfb.msshop.ttlibrary.videoediter.filter.TCStaticFilterFragment;
import cn.tfb.msshop.ttlibrary.videoediter.motion.TCMotionFragment;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterActivity;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.time.TCTimeFragment;
import cn.tfb.msshop.ttlibrary.videoediter.transition.TCTransitionFragment;
import com.tencent.ugc.TXRecordCommon;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;
import com.tencent.ugc.TXVideoInfoReader;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.ucg.editer.TTCutterFragment;
import cn.tfb.msshop.ttlibrary.ui.TTPublishActivity;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;


/**
 * Created by hans on 2017/11/6.
 */

public class TTVideoEditerActivity extends FragmentActivity implements
        TCToolsView.OnItemClickListener,
        View.OnClickListener,
        TCVideoEditerWrapper.TXVideoPreviewListenerWrapper,
        TXVideoEditer.TXVideoGenerateListener {
    private static final String TAG = "TTVideoEditerActivity";

    private static final int REQUEST_COVER = 0x99;

    private TCVideoEditerWrapper mEditerWrapper;
    // 短视频SDK获取到的视频信息
    private TXVideoEditer mTXVideoEditer;                   // SDK接口类
    /**
     * 布局相关
     */
    private LinearLayout mLlBack;                           // 左上角返回
    private FrameLayout mVideoPlayerLayout;                 // 视频承载布局
    private ImageButton mIbPlay;                            // 播放按钮
    private TextView mTvDone;
    private TCToolsView mToolsView;                         // 底部工具栏

    private VideoWorkProgressFragment mWorkLoadingProgress; // 生成视频的等待框


    private Fragment mCurrentFragment,                      // 标记当前的Fragment
            mCutterFragment,                                // 裁剪的Fragment
            mTimeFragment,                                  // 时间特效的Fragment
            mStaticFilterFragment,                          // 静态滤镜的Fragment
            mMotionFragment,                                // 动态滤镜的Fragment
            mBGMSettingFragment,                            // BGM设置的Fragment
            mTransitionFragment;                            // 转场的Fragment

    private int mCurrentState = PlayState.STATE_NONE;       // 播放器当前状态

    private String mVideoOutputPath;                        // 视频输出路径
    private int mVideoResolution = -1;                      // 分辨率类型（如果是从录制过来的话才会有，这参数）

    private long mVideoDuration;                            // 视频的总时长
    private long mPreviewAtTime;                            // 当前单帧预览的时间

    private TXPhoneStateListener mPhoneListener;            // 电话监听

    private KeyguardManager mKeyguardManager;
    private int mVideoFrom;
    public boolean isPreviewFinish;

    // =========== 音乐设置项（在选择背景音乐的时候出现） ===========
    private RelativeLayout rlBGMSetting;
    public CheckBox cbBgmLoop;
    public CheckBox cbBgmFadeInOut;
    /**
     * 缩略图进度条相关
     */
    private VideoProgressView mVideoProgressView;
    private VideoProgressController mVideoProgressController;
    private VideoProgressController.VideoProgressSeekListener mVideoProgressSeekListener = new VideoProgressController.VideoProgressSeekListener() {
        @Override
        public void onVideoProgressSeek(long currentTimeMs) {
            TXCLog.i(TAG, "onVideoProgressSeek, currentTimeMs = " + currentTimeMs);

            previewAtTime(currentTimeMs);
        }

        @Override
        public void onVideoProgressSeekFinish(long currentTimeMs) {
            TXCLog.i(TAG, "onVideoProgressSeekFinish, currentTimeMs = " + currentTimeMs);

            previewAtTime(currentTimeMs);
        }
    };
    private String mRecordProcessedPath;
    private int mCustomBitrate;
    private int beautyLevel = 0;
    private int whiteLevel = 0;
    private boolean mIsPicCombine; // 图片合成
    private List<String> picPathList;
    private ArrayList<Bitmap> bitmapList;
    private boolean mNeedProcessVideo;
    private Handler mMainHandler;

    private boolean isFirstEditer = true;

    private RelativeLayout timerShaftLayout;
    private ConstraintLayout videoEditerLayout;
    private TextView videoEditerNextBtn2;
    private LinearLayout addBgmBtn;
    private LinearLayout setCoverBtn;

    private LinearLayout setVioceBtn;

    private LinearLayout bgmControlLayout;
    private ImageView btnBgmSave;
    private SeekBar seekBarMic;
    private SeekBar seekBarBgm;

    private String coverPath;

    private boolean isRecord;

    private boolean isEditer = false;
    private MusicEntity musicBean;

//    private boolean isBack = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tt_activity_video_editer);
        TTVideoActUtils.addTTActivity(this);
//        isBack = false;
        mMainHandler = new Handler(Looper.getMainLooper());
        mEditerWrapper = TCVideoEditerWrapper.getInstance();
        mEditerWrapper.addTXVideoPreviewListenerWrapper(this);

        mIsPicCombine = getIntent().getBooleanExtra(TCConstants.INTENT_KEY_MULTI_PIC_CHOOSE, false);
        mNeedProcessVideo = getIntent().getBooleanExtra(TCConstants.VIDEO_EDITER_IMPORT, false);
        isRecord = getIntent().getBooleanExtra(TTConstant.VIDEO_FROM_RECORD,false);
        if (mIsPicCombine) {
            picPathList = getIntent().getStringArrayListExtra(TCConstants.INTENT_KEY_MULTI_PIC_LIST);
            decodeFileToBitmap(picPathList);
            mTXVideoEditer = new TXVideoEditer(this);
            mEditerWrapper.setEditer(mTXVideoEditer);
            int result = mTXVideoEditer.setPictureList(bitmapList, 20);
            if (result == TXVideoEditConstants.PICTURE_TRANSITION_FAILED) {
                Toast.makeText(this, "图片设置异常，结束编辑", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            // 注意：
            // 1、接口调用顺序：setPictureList在前，setPicTransferType在后，必须顺序调用
            // 1、图片转视频的时长需要设置转场类型后获取，因为不同的转场类型时长会不一样
            // 2、宽高信息sdk内部会处理成9：16比例，上层只有在加片尾水印的时候算归一化坐标用到，所以这里可以设置成720P（720 * 1280）或者540P（540 * 960）来计算。注意最终视频的分辨率是按照生成时传的参数决定的。
            // （5.0以前版本是按照第一张图片的宽高来决定最终的宽高，导致的问题是如果第一张图片有一边比较短，后面的图片会以最短边等比例缩放，显示出来就小了）
            mVideoDuration = mTXVideoEditer.setPictureTransition(TXVideoEditConstants.TX_TRANSITION_TYPE_LEFT_RIGHT_SLIPPING);
            TXVideoEditConstants.TXVideoInfo txVideoInfo = new TXVideoEditConstants.TXVideoInfo();
            txVideoInfo.duration = mVideoDuration;
            txVideoInfo.width = 720;
            txVideoInfo.height = 1280;
            mEditerWrapper.setTXVideoInfo(txVideoInfo);
        } else {
            mTXVideoEditer = mEditerWrapper.getEditer();
            if (mTXVideoEditer == null || mEditerWrapper.getTXVideoInfo() == null) {
                Toast.makeText(this, "状态异常，结束编辑", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            mVideoDuration = mEditerWrapper.getTXVideoInfo().duration;
        }

        if (isRecord){
            mEditerWrapper.setCutterStartTime(0, mVideoDuration);
        }
        if (mVideoDuration>= TTConstant.MAX_RECORD_TIME) {
            mEditerWrapper.setCutterStartTime(0, TTConstant.MAX_RECORD_TIME);
        }else{
            mEditerWrapper.setCutterStartTime(0, mVideoDuration);
        }
        mVideoResolution = getIntent().getIntExtra(TCConstants.VIDEO_RECORD_RESOLUTION, -1);
        mCustomBitrate = getIntent().getIntExtra(TCConstants.RECORD_CONFIG_BITE_RATE, 0);

        mVideoFrom = getIntent().getIntExtra(TCConstants.VIDEO_RECORD_TYPE, TCConstants.VIDEO_RECORD_TYPE_EDIT);
        // 录制经过预处理的视频路径，在编辑后需要删掉录制源文件
        mRecordProcessedPath = getIntent().getStringExtra(TCConstants.VIDEO_EDITER_PATH);
//        addWaterMark();
        initViews();
        initPhoneListener();
        initVideoProgressLayout();
        prepareVideoView(); // 设置编辑预览参数
        mKeyguardManager = (KeyguardManager) getApplicationContext().getSystemService(Context.KEYGUARD_SERVICE);
        if (isRecord)
            onNext();
    }

    private void decodeFileToBitmap(List<String> picPathList) {
        if (picPathList == null) {
            return;
        }
        bitmapList = new ArrayList<>();
        for (int i = 0; i < picPathList.size(); i++) {
            String filePath = picPathList.get(i);
            Bitmap bitmap = TCEditerUtil.decodeSampledBitmapFromFile(filePath, 720, 1280);
            bitmapList.add(bitmap);
            TCVideoEditerWrapper.getInstance().addThumbnailBitmap(0, bitmap);
        }
    }

    private void initPhoneListener() {
        //设置电话监听
        if (mPhoneListener == null) {
            mPhoneListener = new TXPhoneStateListener(this);
            TelephonyManager tm = (TelephonyManager) this.getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
            tm.listen(mPhoneListener, PhoneStateListener.LISTEN_CALL_STATE);
        }
    }

    private void initViews() {
        mToolsView = (TCToolsView) findViewById(R.id.editer_tools_view);
        mToolsView.setOnItemClickListener(this);
        mLlBack = (LinearLayout) findViewById(R.id.editer_back_ll);
        mLlBack.setOnClickListener(this);
        mTvDone = (TextView) findViewById(R.id.editer_tv_done);
        mTvDone.setOnClickListener(this);
        mVideoPlayerLayout = (FrameLayout) findViewById(R.id.editer_fl_video);

        mIbPlay = (ImageButton) findViewById(R.id.editer_ib_play);
        mIbPlay.setOnClickListener(this);

        rlBGMSetting = (RelativeLayout) findViewById(R.id.rl_bgm_setting);
        cbBgmLoop = (CheckBox) findViewById(R.id.cb_bgm_loop);
        cbBgmFadeInOut = (CheckBox) findViewById(R.id.cb_bgm_fade);

        addBgmBtn = (LinearLayout) findViewById(R.id.btn_add_bgm);
        setCoverBtn = (LinearLayout) findViewById(R.id.btn_set_cover);
        videoEditerNextBtn2 = (TextView) findViewById(R.id.editer_next_btn2);
        videoEditerLayout = (ConstraintLayout) findViewById(R.id.video_editer_next);
        timerShaftLayout = (RelativeLayout) findViewById(R.id.editer_timer_shaft);

        setVioceBtn = findViewById(R.id.btn_set_voice);

        bgmControlLayout = (LinearLayout) findViewById(R.id.bgm_control_layout);
        btnBgmSave = (ImageView) findViewById(R.id.btn_bgm_save);
        seekBarMic = (SeekBar) findViewById(R.id.seek_bar_mic);
        seekBarBgm = (SeekBar) findViewById(R.id.seek_bar_bgm);

        btnBgmSave.setOnClickListener(this);
        setVioceBtn.setOnClickListener(this);
        addBgmBtn.setOnClickListener(this);
        setCoverBtn.setOnClickListener(this);
        videoEditerNextBtn2.setOnClickListener(this);

        seekBarBgm.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                isEditer = true;
                mTXVideoEditer.setBGMVolume((float) progress/100);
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
                mTXVideoEditer.setVideoVolume((float)progress/100);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
    }

    public void showBgmSetting(boolean isShow) {
        if (isShow) {
            rlBGMSetting.setVisibility(View.VISIBLE);
        } else if (rlBGMSetting.getVisibility() == View.VISIBLE) {
            rlBGMSetting.setVisibility(View.GONE);
        }
    }

    private long getCutterStartTime() {
        return mEditerWrapper.getCutterStartTime();
    }

    private long getCutterEndTime() {
        return mEditerWrapper.getCutterEndTime();
    }

    /**
     * ==========================================SDK播放器生命周期==========================================
     */

    private void prepareVideoView() {
        showCutterFragment();
        initPlayerLayout();         // 初始化预览视频布局
    }

    private void initVideoProgressLayout() {
        Point point = new Point();
        getWindowManager().getDefaultDisplay().getSize(point);
        int screenWidth = point.x;
        mVideoProgressView = (VideoProgressView) findViewById(R.id.editer_video_progress_view);
        mVideoProgressView.setViewWidth(screenWidth);
        if (!mIsPicCombine) {
            List<Bitmap> thumbnailList = TCVideoEditerWrapper.getInstance().getAllThumbnails();
            mVideoProgressView.setThumbnailData();
            if (thumbnailList != null || thumbnailList.size() > 0) {
                mVideoProgressView.addAllThumbnail(thumbnailList);
            }
        } else {
            if (bitmapList != null) {
                mVideoProgressView.setThumbnailData();
                mVideoProgressView.addAllThumbnail(bitmapList);
            }
        }
        mVideoProgressController = new VideoProgressController(mVideoDuration);
        mVideoProgressController.setVideoProgressView(mVideoProgressView);
        if (mIsPicCombine) {
            mVideoProgressController.setThumbnailPicListDisplayWidth(mVideoProgressView.getThumbnailCount());
        } else {
            if (mNeedProcessVideo) {
                mVideoProgressController.setThumbnailPicListDisplayWidth(mVideoProgressView.getThumbnailCount());
            } else {
                mVideoProgressController.setThumbnailPicListDisplayWidth(TCVideoEditerWrapper.mThumbnailCount);
                mTXVideoEditer.getThumbnail(TCVideoEditerWrapper.mThumbnailCount, 720, 1280, false, mThumbnailListener);
            }
        }
        mVideoProgressController.setVideoProgressSeekListener(mVideoProgressSeekListener);
        mVideoProgressController.setVideoProgressDisplayWidth(screenWidth);
    }

    private boolean mLoadThumbnailSucc = false;
    private TXVideoEditer.TXThumbnailListener mThumbnailListener = new TXVideoEditer.TXThumbnailListener() {
        @Override

        public void onThumbnail(final int index, long timeMs, final Bitmap bitmap) {
            Log.i(TAG, "onThumbnail: index = " + index + ",timeMs:" + timeMs);
            TCVideoEditerWrapper.getInstance().addThumbnailBitmap(timeMs, bitmap);

            mMainHandler.post(new Runnable() {
                @Override
                public void run() {
                    mVideoProgressView.addThumbnail(bitmap);
                }
            });
            if (index == TCVideoEditerWrapper.mThumbnailCount - 1) {
                mLoadThumbnailSucc = true;
            }
        }
    };

    private void initPlayerLayout() {
        TXVideoEditConstants.TXPreviewParam param = new TXVideoEditConstants.TXPreviewParam();
        param.videoView = mVideoPlayerLayout;
        param.renderMode = TXVideoEditConstants.PREVIEW_RENDER_MODE_FILL_EDGE;
        mTXVideoEditer.initWithPreview(param);
    }

    /**
     * 调用mTXVideoEditer.previewAtTime后，需要记录当前时间，下次播放时从当前时间开始
     * x
     *
     * @param timeMs
     */
    public void previewAtTime(long timeMs) {
        pausePlay();
        isPreviewFinish = false;
        mTXVideoEditer.previewAtTime(timeMs);
        mPreviewAtTime = timeMs;
        mCurrentState = PlayState.STATE_PREVIEW_AT_TIME;
    }

    /**
     * 给子Fragment调用 （子Fragment不在意Activity中对于播放器的生命周期）
     */
    public void restartPlay() {
        stopPlay();
        startPlay(getCutterStartTime(), getCutterEndTime());
    }

    public void startPlay(long startTime, long endTime) {
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP || mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            mTXVideoEditer.startPlayFromTime(startTime, endTime);
            mCurrentState = PlayState.STATE_PLAY;
            isPreviewFinish = false;
            mIbPlay.setImageResource(R.mipmap.tt_icon_pause);
        }
    }

    public void resumePlay() {
        if (mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.resumePlay();
            mCurrentState = PlayState.STATE_RESUME;
            mIbPlay.setImageResource(R.mipmap.tt_icon_pause);
        }
    }

    public void pausePlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            mTXVideoEditer.pausePlay();
            mCurrentState = PlayState.STATE_PAUSE;
            mIbPlay.setImageResource(R.mipmap.tt_icon_play);
        }
    }

    public void stopPlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY ||
                mCurrentState == PlayState.STATE_PREVIEW_AT_TIME || mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.stopPlay();
            mCurrentState = PlayState.STATE_STOP;
            mIbPlay.setImageResource(R.mipmap.tt_icon_play);
        }
    }

    /**
     * ==========================================activity生命周期==========================================
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        TXCLog.i(TAG, "onActivityResult, request code = " + requestCode);
        // 如果编辑视频的界面发生变化，需要重新调用initPlayerLayout
        if (requestCode == TCConstants.REQUEST_CODE_PASTER || requestCode == TCConstants.REQUEST_CODE_WORD) {
            initPlayerLayout();
        }

        if (requestCode == REQUEST_COVER && resultCode == RESULT_OK){
            if (data == null) return;
            coverPath = data.getStringExtra(TTSetCoverActivity.KEY_COVER);
        }

        if (requestCode == TTBGMNewActivity.KEY_SET_BGM && resultCode == RESULT_OK && mBGMSettingFragment != null && mBGMSettingFragment.isAdded()) {
            isEditer = true;
            MusicEntity entity = (MusicEntity) getIntent().getSerializableExtra("bean");
            if (entity!=null){
                this.musicBean = entity;
            }
            mBGMSettingFragment.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        TXCLog.i(TAG, "onResume");
        mEditerWrapper.addTXVideoPreviewListenerWrapper(this);
        mTXVideoEditer.setThumbnailListener(null);
        if (!mKeyguardManager.inKeyguardRestrictedInputMode()) { // 魅族此方法（mKeyguardManager.inKeyguardRestrictedInputMode()）返回true
//            playVideo(false);
            restartPlay();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        pausePlay();
        // 若当前处于生成状态，离开当前activity，直接停止生成
        if (mCurrentState == PlayState.STATE_GENERATE) {
            stopGenerate();
        }
        mEditerWrapper.removeTXVideoPreviewListenerWrapper(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mPhoneListener != null) {
            TelephonyManager tm = (TelephonyManager) this.getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
            tm.listen(mPhoneListener, PhoneStateListener.LISTEN_NONE);
        }

        if (mWorkLoadingProgress != null) {
            mWorkLoadingProgress.setOnClickStopListener(null);
        }

        if (!mNeedProcessVideo) {   //快速导入内存释放
            if (mTXVideoEditer != null) {
                // 注意释放，不然容易内存泄漏

                mTXVideoEditer.setVideoProcessListener(null);
//                if (isBack) {
                    mTXVideoEditer.cancel();
                    mTXVideoEditer.release();
                    mTXVideoEditer = null;
//                }
            }
        } else { //全功能导入内存
            if (mTXVideoEditer != null) {
                stopPlay();
                mTXVideoEditer.setVideoGenerateListener(null);
                //编辑完成后，销毁资源，避免影响处理下一个视频
//                if (isBack) {
                    mTXVideoEditer.release();
                    mTXVideoEditer = null;
//                }
            }
        }
        mEditerWrapper.removeTXVideoPreviewListenerWrapper(this);
//        if (isBack) {
            // 清空保存的气泡字幕参数 （避免下一个视频混入上一个视频的气泡设定
            TCBubbleViewInfoManager.getInstance().clear();
            // 清空保存的贴纸参数
            TCPasterViewInfoManager.getInstance().clear();
            // 清除对TXVideoEditer的引用以及相关配置
            mEditerWrapper.cleaThumbnails();
            mEditerWrapper.clear();
//        }
        if (mVideoFrom == TCConstants.VIDEO_RECORD_TYPE_UGC_RECORD) {
                    FileUtils.deleteFile(mRecordProcessedPath);//需要删掉
        }
        TTVideoActUtils.removeActivity(this);
    }

    /**
     * ==========================================SDK回调==========================================
     */
    @Override // 预览进度回调
    public void onPreviewProgressWrapper(final int timeMs) {
        // 视频的进度回调是异步的，如果不是处于播放状态，那么无需修改进度
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            mVideoProgressController.setCurrentTimeMs(timeMs);
        }
    }

    @Override // 预览完成回调
    public void onPreviewFinishedWrapper() {
        TXCLog.d(TAG, "---------------onPreviewFinished-----------------");
        isPreviewFinish = true;
        // 如果是在单帧预览条件下结束的，不要开始播放
        if (mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            return;
        }
        stopPlay();
        if ((mMotionFragment != null && mMotionFragment.isAdded() && !mMotionFragment.isHidden()) ||
                (mTimeFragment != null && mTimeFragment.isAdded() && !mTimeFragment.isHidden())) {
            // 处于动态滤镜或者时间特效界面,忽略 不做任何操作
        } else {
            // 如果当前不是动态滤镜界面或者时间特效界面，那么会自动开始重复播放;
            startPlay(getCutterStartTime(), getCutterEndTime());
        }
    }


    /**
     * 创建缩略图
     */

    private static class MyCoverAsync extends AsyncTask<String,String,String>{
        WeakReference<TTVideoEditerActivity> weak;

        public MyCoverAsync(TTVideoEditerActivity ttVideoEditerActivity){
            weak = new WeakReference<>(ttVideoEditerActivity);
        }

        @Override
        protected String doInBackground(String... s) {
            if (s.length<1) return null;
            File outputVideo = new File(s[0]);
            if (!outputVideo.exists())
                return null;
            Bitmap bitmap = TXVideoInfoReader.getInstance().getSampleImage(0, s[0]);
            if (bitmap == null)
                return null;
            String mediaFileName = outputVideo.getName();
            if (mediaFileName.lastIndexOf(".") != -1) {
                mediaFileName = mediaFileName.substring(0, mediaFileName.lastIndexOf("."));
            }
            String folder = TTConfig.SAVE_COVER_FOLDER;
            File appDir = new File(folder);
            if (!appDir.exists()) {
                appDir.mkdirs();
            }

            String fileName = mediaFileName+"_thumbnail" + ".jpg";
            File coverFile = new File(appDir, fileName);
            try {
                FileOutputStream fos = new FileOutputStream(coverFile);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                fos.flush();
                fos.close();
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return coverFile.getAbsolutePath();
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (weak != null && weak.get()!=null) {
                TTVideoEditerActivity editerActivity = weak.get();
                editerActivity.startPreviewActivity(s, editerActivity.isEditer);
            }
        }
    }

    /**
     * 跳转到发布页
     * @param thumbPath
     */
    private void startPreviewActivity(String thumbPath,boolean isEditer) {
        if (mVideoFrom == TCConstants.VIDEO_RECORD_TYPE_UGC_RECORD) {
//                    FileUtils.deleteFile(mRecordProcessedPath);//需要删掉
        }
        if (loadingDialog!=null) loadingDialog.dismiss();
        int type = 1;
        if (isRecord){
            type = 1;
        }else if (mIsPicCombine){
            type =3;
        }else{
            type = 2;
        }

        TTPublishActivity.start(this,mCustomBitrate,mVideoResolution,mVideoOutputPath,thumbPath,TTConstant.VideoFrom.RECODE,mVideoPlayerLayout.getWidth(),mVideoPlayerLayout.getHeight(),isEditer,musicBean,0);

    }

    /**
     * ==========================================工具栏的点击回调==========================================
     */

    private void showCutterFragment() {
        if (mCutterFragment == null) {
            mCutterFragment = new TTCutterFragment();
        }
        showFragment(mCutterFragment, "cutter_fragment");
    }

    @Override
    public void onClickTime() {
        if (mIsPicCombine) {
            showTransitionFragment();
        } else {
            showTimeFragment();
        }
    }

    @Override
    public void onClickCutter() {
        showCutterFragment();
    }

    private void showTimeFragment() {
        Bundle args = new Bundle();
        args.putBoolean("needProcessVideo", mNeedProcessVideo);

        if (mTimeFragment == null) {
            mTimeFragment = new TCTimeFragment();
            mTimeFragment.setArguments(args);
        }

        showFragment(mTimeFragment, "time_fragment");
    }

    private void showTransitionFragment() {
        if (mTransitionFragment == null) {
            mTransitionFragment = new TCTransitionFragment();
        }
        showFragment(mTransitionFragment, "transition_fragment");
    }

    @Override
    public void onClickStaticFilter() {
        if (mStaticFilterFragment == null) {
            mStaticFilterFragment = new TCStaticFilterFragment();
        }
        showFragment(mStaticFilterFragment, "static_filter_fragment");
    }

    @Override
    public void onClickMotionFilter() {
        if (mMotionFragment == null) {
            mMotionFragment = new TCMotionFragment();
        }
        showFragment(mMotionFragment, "motion_fragment");
    }

    @Override
    public void onClickBGM() {
        if (mBGMSettingFragment == null) {
            mBGMSettingFragment = new TCBGMSetting2Fragment();
        }
        showFragment(mBGMSettingFragment, "bgm_setting_fragment");
//        Intent intent = new Intent(this, TCVideoEffectActivity.class);
//        intent.putExtra(TCConstants.KEY_FRAGMENT, TCConstants.TYPE_EDITER_BGM);
//        startActivityForResult(intent, TCConstants.ACTIVITY_BGM_REQUEST_CODE);
    }

    @Override
    public void onClickPaster() {
        stopPlay();
        Intent intent = new Intent(this, TCPasterActivity.class);
        intent.putExtra(TCConstants.INTENT_KEY_MULTI_PIC_CHOOSE, mIsPicCombine);
        intent.putExtra(TCConstants.VIDEO_EDITER_IMPORT, mNeedProcessVideo);
        startActivityForResult(intent, TCConstants.REQUEST_CODE_PASTER);
    }

    @Override
    public void onClickBubbleWord() {
        stopPlay();
        Intent intent = new Intent(this, TCWordEditActivity.class);
        intent.putExtra(TCConstants.INTENT_KEY_MULTI_PIC_CHOOSE, mIsPicCombine);
        intent.putExtra(TCConstants.VIDEO_EDITER_IMPORT, mNeedProcessVideo);
        startActivityForResult(intent, TCConstants.REQUEST_CODE_WORD);
    }


    private void showFragment(Fragment fragment, String tag) {
        if (fragment == mCurrentFragment) return;
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        if (mCurrentFragment != null) {
            transaction.hide(mCurrentFragment);
        }
        if (!fragment.isAdded()) {
            transaction.add(R.id.editer_fl_container, fragment, tag);
        } else {
            transaction.show(fragment);
        }
        mCurrentFragment = fragment;
        transaction.commit();
    }

    @Override
    public void onClick(View v) {
        int i = v.getId();
        if (i == R.id.editer_back_ll) {
            back();
        } else if (i == R.id.editer_tv_done) {
            onNext();
        } else if (i == R.id.editer_ib_play) {
            playVideo(false);
        }else if (i == R.id.btn_set_cover){
            //设置封面
            if (mIsPicCombine){
                TTSetCoverActivity.start(this, getCutterStartTime(), getCutterEndTime(),true, (ArrayList<String>) picPathList, REQUEST_COVER);
            }else {
                TTSetCoverActivity.start(this, getCutterStartTime(), getCutterEndTime(),mRecordProcessedPath, REQUEST_COVER);
            }
        }else if (i == R.id.btn_add_bgm){
            //设置BGM
            TTBGMNewActivity.start(this);
        }else if (i == R.id.editer_next_btn2){
            startGenerateVideo();
        }else if (i == R.id.btn_set_voice){
            showBGMPanel();
        }else if (i == R.id.btn_bgm_save){
            onNext();
        }
    }

    private void onNext(){
        isFirstEditer = false;
        mTvDone.setVisibility(View.GONE);
        timerShaftLayout.setVisibility(View.GONE);
        bgmControlLayout.setVisibility(View.GONE);
        videoEditerLayout.setVisibility(View.VISIBLE);
        onClickBGM();
    }

    private void showBGMPanel(){
        bgmControlLayout.setVisibility(View.VISIBLE);
        videoEditerLayout.setVisibility(View.GONE);
    }

    /**
     * 如果是滤镜特效的界面调用：
     * 1、在播放状态下，按住滤镜不会停止播放
     * 2、播放到末尾了，按住时，不会重新播放
     *
     * @param isMotionFilter
     */
    public void playVideo(boolean isMotionFilter) {
        TXCLog.i(TAG, "editer_ib_play clicked, mCurrentState = " + mCurrentState);
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP) {
            startPlay(getCutterStartTime(), getCutterEndTime());
        } else if ((mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) && !isMotionFilter) {
            pausePlay();
        } else if (mCurrentState == PlayState.STATE_PAUSE) {
            resumePlay();
        } else if (mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            if ((mPreviewAtTime >= getCutterEndTime() || mPreviewAtTime <= getCutterStartTime()) && !isMotionFilter) {
                startPlay(getCutterStartTime(), getCutterEndTime());
            } else if (!TCVideoEditerWrapper.getInstance().isReverse()) {
                startPlay(mPreviewAtTime, getCutterEndTime());
            } else {
                startPlay(getCutterStartTime(), mPreviewAtTime);
            }
        }
    }

    /**
     * =========================================视频生成相关==========================================
     */


    /**
     * 生成编辑后输出视频路径
     *
     * @return
     */
    private String generateVideoPath() {
        String outputPath = TTConfig.GENERATE_VIDEO_DIR;
        File outputFolder = new File(outputPath);

        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }
        String current = String.valueOf(System.currentTimeMillis() / 1000);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String time = sdf.format(new Date(Long.valueOf(current + "000")));
        String saveFileName = String.format("TTVideo_%s.mp4", time);
        return outputFolder + "/" + saveFileName;
    }

    private void startGenerateVideo() {
        stopPlay(); // 停止播放
        mTXVideoEditer.cancel(); // 注意：生成时，停止输出缩略图

        // 防止
        mTvDone.setEnabled(false);
        mTvDone.setClickable(false);
        // 生成视频输出路径
        mVideoOutputPath = generateVideoPath();

        mIbPlay.setImageResource(R.mipmap.tt_icon_play);

        showLoadingDialog();
        mTXVideoEditer.setCutFromTime(getCutterStartTime(), getCutterEndTime());

//        if (!isEditer && getCutterStartTime()==0 && getCutterEndTime() == mVideoDuration && !isRecord && !mIsPicCombine){
//            mVideoOutputPath = mRecordProcessedPath;
//
//            if (!TextUtils.isEmpty(coverPath)){
//                File coverFile = new File(coverPath);
//                if (coverFile.exists()){
//                    startPreviewActivity(coverPath,isEditer);
//                }else{
//                    createThumbFile();
//                }
//            }else {
//                // 生成成功
//                createThumbFile();
//            }
//            return;
//        }
        isEditer = true;
        // 添加片尾水印
//        addTailWaterMark();

        // 处于生成状态
        mCurrentState = PlayState.STATE_GENERATE;
        mTXVideoEditer.setVideoGenerateListener(this);

        if (mCustomBitrate != 0) { // 是否自定义码率
            mTXVideoEditer.setVideoBitrate(mCustomBitrate);
        }
        if (mVideoResolution == -1) {// 默认情况下都将输出720的视频
            mTXVideoEditer.generateVideo(TXVideoEditConstants.VIDEO_COMPRESSED_720P, mVideoOutputPath);
        } else if (mVideoResolution == TXRecordCommon.VIDEO_RESOLUTION_360_640) {
            mTXVideoEditer.generateVideo(TXVideoEditConstants.VIDEO_COMPRESSED_360P, mVideoOutputPath);
        } else if (mVideoResolution == TXRecordCommon.VIDEO_RESOLUTION_540_960) {
            mTXVideoEditer.generateVideo(TXVideoEditConstants.VIDEO_COMPRESSED_540P, mVideoOutputPath);
        } else if (mVideoResolution == TXRecordCommon.VIDEO_RESOLUTION_720_1280) {
            mTXVideoEditer.generateVideo(TXVideoEditConstants.VIDEO_COMPRESSED_720P, mVideoOutputPath);
        }
    }

    /**
     * 创建视频缩略图
     */
    private void createThumbFile(){
        new MyCoverAsync(this).execute(mVideoOutputPath);
    }


    private LoadingDialog loadingDialog;

    private void showLoadingDialog(){
        if (loadingDialog == null){
            loadingDialog = new LoadingDialog(this);
            loadingDialog.setMessage("视频生成中");
        }
        loadingDialog.show();
    }

    private void stopGenerate() {
        if (mWorkLoadingProgress != null) {
            mWorkLoadingProgress.setProgress(0);
            mWorkLoadingProgress.dismiss();
        }
        if (loadingDialog !=null) loadingDialog.dismiss();
        if (mCurrentState == PlayState.STATE_GENERATE) {
            mTvDone.setEnabled(true);
            mTvDone.setClickable(true);
            Toast.makeText(TTVideoEditerActivity.this, "取消视频生成", Toast.LENGTH_SHORT).show();

            mCurrentState = PlayState.STATE_NONE;
            if (mTXVideoEditer != null) {
                mTXVideoEditer.cancel();
            }
        }
    }

    /**
     * 添加水印
     */
    private void addWaterMark() {
        TXVideoEditConstants.TXVideoInfo info = TCVideoEditerWrapper.getInstance().getTXVideoInfo();
        TXVideoEditConstants.TXRect txRect = new TXVideoEditConstants.TXRect();
        txRect.width = 0.25f; // 归一化的片尾水印，这里设置了一个固定值，水印占屏幕宽度的0.25。
        // 后面根据实际图片的宽高比，计算出对应缩放后的图片的宽度：txRect.width * videoInfo.width 和高度：txRect.width * videoInfo.width / widthHeightRatio，然后计算出水印放中间时的左上角位置
        txRect.x = 0;
        txRect.y = 0;
        mTXVideoEditer.setWaterMark(textAsBitmap(), txRect);
    }

    private Bitmap textAsBitmap() {
        TextPaint textPaint = new TextPaint();
        textPaint.setAntiAlias(true);//设置抗锯齿
        //设置字体颜色
        textPaint.setColor(getResources().getColor(R.color.white));
        textPaint.setTextSize(180);
        //设置字体加粗
        textPaint.setFakeBoldText(true);
        //斜体
        StaticLayout staticLayout = null;
        SpannableString spannableString = new SpannableString("家乡特产");
//        spannableString.setSpan(new StyleSpan(Typeface.ITALIC), 0, 4, Spannable.SPAN_EXCLUSIVE_INCLUSIVE);
        staticLayout = new StaticLayout(spannableString, textPaint, 750, Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, true);
        Bitmap bitmap = Bitmap.createBitmap(staticLayout.getWidth(),
                staticLayout.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(10, 10);
        staticLayout.draw(canvas);
        return bitmap;
    }

    @Override // 生成进度回调
    public void onGenerateProgress(final float progress) {
        if (mWorkLoadingProgress!=null)
        mWorkLoadingProgress.setProgress((int) (progress * 100));
    }

    @Override // 生成完成
    public void onGenerateComplete(final TXVideoEditConstants.TXGenerateResult result) {

        if (result.retCode == TXVideoEditConstants.GENERATE_RESULT_OK) {
            if (!TextUtils.isEmpty(coverPath)){
                File coverFile = new File(coverPath);
                if (coverFile.exists()){
                    startPreviewActivity( coverPath,isEditer);
                }else{
                    createThumbFile();
                }
            }else {
                // 生成成功
                createThumbFile();
            }
        } else {
//            mWorkLoadingProgress.dismiss();
            if (loadingDialog!=null) loadingDialog.dismiss();
            TCConfirmDialog confirmDialog = TCConfirmDialog.newInstance("错误", result.descMsg, false, "取消", "取消");
            confirmDialog.setCancelable(false);
            confirmDialog.setOnConfirmCallback(new TCConfirmDialog.OnConfirmCallback() {
                @Override
                public void onSureCallback() {
                    if (mWorkLoadingProgress != null) {
                        mWorkLoadingProgress.dismiss();
                    }
                    if (loadingDialog!=null) loadingDialog.dismiss();
                }

                @Override
                public void onCancelCallback() {
                }
            });
            confirmDialog.show(getSupportFragmentManager(), "confirm_dialog");
        }
        mTvDone.setEnabled(true);
        mTvDone.setClickable(true);
        mCurrentState = PlayState.STATE_NONE;
    }

    /**
     * ==========================================进度条==========================================
     */
    private void initWorkLoadingProgress() {
        if (mWorkLoadingProgress == null) {
            mWorkLoadingProgress = new VideoWorkProgressFragment();
            mWorkLoadingProgress.setOnClickStopListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    stopGenerate();

                    if (!mLoadThumbnailSucc) {
                        mVideoProgressController.setCurrentTimeMs(0);
                        reloadThumbnail();
                    }
                }
            });
        }
        mWorkLoadingProgress.setProgress(0);
    }

    private void reloadThumbnail() {
        if (mIsPicCombine) {
            return;
        }
        if (!mNeedProcessVideo) {
            mVideoProgressView.clearAll();
            TCVideoEditerWrapper.getInstance().cleaThumbnails();
            mVideoProgressController.setThumbnailPicListDisplayWidth(TCVideoEditerWrapper.mThumbnailCount/2);
            mTXVideoEditer.getThumbnail(TCVideoEditerWrapper.mThumbnailCount, 90, 160, false, mThumbnailListener);
        }
    }

    public VideoProgressController getVideoProgressViewController() {
        return mVideoProgressController;
    }


    /*********************************************监听电话状态**************************************************/
    static class TXPhoneStateListener extends PhoneStateListener {
        WeakReference<TTVideoEditerActivity> mEditer;

        public TXPhoneStateListener(TTVideoEditerActivity editer) {
            mEditer = new WeakReference<TTVideoEditerActivity>(editer);
        }

        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            super.onCallStateChanged(state, incomingNumber);
            TTVideoEditerActivity activity = mEditer.get();
            if (activity == null) return;
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:  //电话等待接听
                case TelephonyManager.CALL_STATE_OFFHOOK:  //电话接听
                    // 生成状态 取消生成
                    if (activity.mCurrentState == PlayState.STATE_GENERATE) {
                        activity.stopGenerate();
                    }
                    // 直接停止播放
                    activity.stopPlay();
                    break;
                //电话挂机
                case TelephonyManager.CALL_STATE_IDLE:
                    break;
            }
        }
    }

    private TTMsgDialog backDialog;

    private void back() {
        if (backDialog == null){
            backDialog = new TTMsgDialog();
            backDialog.setMsg("您确定要放弃当前编辑？ ");
            backDialog.setConfirmClick(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    backDialog.dismiss();
//                    isBack = true;
                    finish();
                }
            });
        }
        backDialog.show(getSupportFragmentManager(),"backDialog");
    }

    @Override
    public void onBackPressed() {
        back();
    }
}
