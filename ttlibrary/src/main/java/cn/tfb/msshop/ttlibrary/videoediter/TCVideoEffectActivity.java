package cn.tfb.msshop.ttlibrary.videoediter;

import android.app.KeyguardManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.tencent.liteav.basic.log.TXCLog;
import cn.tfb.msshop.ttlibrary.common.utils.TCConstants;
import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.ugccommon.PlayState;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;

import java.lang.ref.WeakReference;

import cn.tfb.msshop.ttlibrary.videoediter.bgm.TCBGMSetting2Fragment;
import cn.tfb.msshop.ttlibrary.videoediter.bgm.utils.DraftEditer;
import cn.tfb.msshop.ttlibrary.videoediter.bgm.utils.EffectEditer;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressController;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressView;


/**
 * Created by hans on 2017/11/6.
 */

public class TCVideoEffectActivity extends FragmentActivity implements
        View.OnClickListener,
        TCVideoEditerWrapper.TXVideoPreviewListenerWrapper {
    private static final String TAG = "TCVideoEffectActivity";

    private TCVideoEditerWrapper mEditerWrapper;
    private TXVideoEditer mTXVideoEditer;                   // SDK接口类
    /**
     * 布局相关
     */
    private ImageView mLlBack;                              // 左上角返回
    private FrameLayout mVideoPlayerLayout;                 // 视频承载布局
    private ImageView mIvPlay;                              // 播放按钮
    private Button mTvDone;
    private TextView mTvCurrent;

    private BaseEditFragment mCurrentFragment,              // 标记当前的Fragment
            mBGMSettingFragment;                            // BGM设置的Fragment
    private int mCurrentState = PlayState.STATE_NONE;       // 播放器当前状态

    private long mVideoDuration;                            // 视频的总时长
    private long mPreviewAtTime;                            // 当前单帧预览的时间

    private TXPhoneStateListener mPhoneListener;            // 电话监听

    private KeyguardManager mKeyguardManager;
    private int mFragmentType;

    public boolean isPreviewFinish;

    private DraftEditer mDraftEditer;
    private EffectEditer mEffectEditer;

    /**
     * 缩略图进度条相关
     */
    private VideoProgressView mVideoProgressView;
    public VideoProgressController mVideoProgressController;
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

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(cn.tfb.msshop.ttlibrary.R.layout.ugc_activity_video_effect);
        mEditerWrapper = TCVideoEditerWrapper.getInstance();
        mEditerWrapper.addTXVideoPreviewListenerWrapper(this);

        mTXVideoEditer = mEditerWrapper.getEditer();
        if (mTXVideoEditer == null || mEditerWrapper.getTXVideoInfo() == null) {
            Toast.makeText(this,
                    getResources().getString(cn.tfb.msshop.ttlibrary.R.string.ugc_tc_video_effect_activity_status_is_abnormal_finish_editing),
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        long cutterStartTime = mEditerWrapper.getCutterStartTime();
        long cutterEndTime = mEditerWrapper.getCutterEndTime();
        if (cutterEndTime - cutterStartTime != 0) {
            mVideoDuration = cutterEndTime - cutterStartTime;
        } else {
            mVideoDuration = mEditerWrapper.getTXVideoInfo().duration;
        }
        TCVideoEditerWrapper.getInstance().setCutterStartTime(0, mVideoDuration);

        mFragmentType = getIntent().getIntExtra(TCConstants.KEY_FRAGMENT, 0);

        loadConfigToDraft();

        initViews();
        initPhoneListener();
        initVideoProgressLayout();
        previewVideo();// 开始预览视频
        mKeyguardManager = (KeyguardManager) getApplicationContext().getSystemService(Context.KEYGUARD_SERVICE);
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
        mLlBack = (ImageView) findViewById(cn.tfb.msshop.ttlibrary.R.id.editer_back_ll);
        mLlBack.setOnClickListener(this);
        mTvDone = (Button) findViewById(cn.tfb.msshop.ttlibrary.R.id.editer_tv_done);
        mTvDone.setOnClickListener(this);
        mVideoPlayerLayout = (FrameLayout) findViewById(cn.tfb.msshop.ttlibrary.R.id.editer_fl_video);

        mIvPlay = (ImageView) findViewById(cn.tfb.msshop.ttlibrary.R.id.iv_play);
        mIvPlay.setOnClickListener(this);

        mTvCurrent = (TextView) findViewById(cn.tfb.msshop.ttlibrary.R.id.tv_current);
    }

    /**
     * ==========================================SDK播放器生命周期==========================================
     */
    private void previewVideo() {
        showFragmentByType(mFragmentType);
        initVideoProgressLayout();  // 初始化进度布局
        initPlayerLayout();         // 初始化预览视频布局
        startPlay(0, mVideoDuration);  // 开始播放
    }

    private void showFragmentByType(int type) {
        switch (type) {
            case TCConstants.TYPE_EDITER_BGM:
                showBGMFragment();
                break;
//            case TCConstants.TYPE_EDITER_MOTION:
//                showMotionFragment();
//                break;
//            case TCConstants.TYPE_EDITER_SPEED:
//                showTimeFragment();
//                break;
//            case TCConstants.TYPE_EDITER_FILTER:
//                showFilterFragment();
//                break;
//            case TCConstants.TYPE_EDITER_PASTER:
//                showPasterFragment();
//                break;
//            case TCConstants.TYPE_EDITER_SUBTITLE:
//                showBubbleFragment();
//                break;
        }
    }

    private void initVideoProgressLayout() {
        Point point = new Point();
        getWindowManager().getDefaultDisplay().getSize(point);
        int screenWidth = point.x;
        mVideoProgressView = (VideoProgressView) findViewById(cn.tfb.msshop.ttlibrary.R.id.editer_video_progress_view);
        mVideoProgressView.setViewWidth(screenWidth);
        mVideoProgressView.setThumbnailData();
//        mVideoProgressView.addAllThumbnail(mThumbnailList);

        mVideoProgressController = new VideoProgressController(mVideoDuration);
        mVideoProgressController.setVideoProgressView(mVideoProgressView);
        mVideoProgressController.setVideoProgressSeekListener(mVideoProgressSeekListener);
        mVideoProgressController.setVideoProgressDisplayWidth(screenWidth);
    }

    private void initPlayerLayout() {
        TXVideoEditConstants.TXPreviewParam param = new TXVideoEditConstants.TXPreviewParam();
        param.videoView = mVideoPlayerLayout;
        param.renderMode = TXVideoEditConstants.PREVIEW_RENDER_MODE_FILL_EDGE;
        mTXVideoEditer.initWithPreview(param);
    }

    /**
     * 调用mTXVideoEditer.previewAtTime后，需要记录当前时间，下次播放时从当前时间开始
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
     * 如果是滤镜特效的界面调用：
     * 1、在播放状态下，按住滤镜不会停止播放
     * 2、播放到末尾了，按住时，不会重新播放
     *
     * @param isMotionFilter
     */
    public void playVideo(boolean isMotionFilter) {
        TXCLog.i(TAG, "editer_ib_play clicked, mCurrentState = " + mCurrentState);
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP) {
            startPlay(mEditerWrapper.getCutterStartTime(), mEditerWrapper.getCutterEndTime());
        } else if ((mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) && !isMotionFilter) {
            pausePlay();
        } else if (mCurrentState == PlayState.STATE_PAUSE) {
            resumePlay();
        } else if (mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            if ((mPreviewAtTime >= mEditerWrapper.getCutterEndTime() || mPreviewAtTime <= mEditerWrapper.getCutterStartTime()) && !isMotionFilter) {
                startPlay(mEditerWrapper.getCutterStartTime(), mEditerWrapper.getCutterEndTime());
            } else if (!TCVideoEditerWrapper.getInstance().isReverse()) {
                startPlay(mPreviewAtTime, mEditerWrapper.getCutterEndTime());
            } else {
                startPlay(mEditerWrapper.getCutterStartTime(), mPreviewAtTime);
            }
        }
    }

    /**
     * 给子Fragment调用 （子Fragment不在意Activity中对于播放器的生命周期）
     */
    public void restartPlay() {
        stopPlay();
        startPlay(0, mVideoDuration);
    }

    public void startPlay(long startTime, long endTime) {
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP || mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            mTXVideoEditer.startPlayFromTime(startTime, endTime);
            mCurrentState = PlayState.STATE_PLAY;
            isPreviewFinish = false;
            mIvPlay.setImageResource(cn.tfb.msshop.ttlibrary.R.drawable.ugc_ic_pause);
        }
    }


    public void resumePlay() {
        if (mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.resumePlay();
            mCurrentState = PlayState.STATE_RESUME;
            mIvPlay.setImageResource(cn.tfb.msshop.ttlibrary.R.drawable.ugc_ic_pause);
        }
    }

    public void pausePlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            mTXVideoEditer.pausePlay();
            mCurrentState = PlayState.STATE_PAUSE;
            mIvPlay.setImageResource(cn.tfb.msshop.ttlibrary.R.drawable.ugc_ic_play);
        }
    }

    public void stopPlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY ||
                mCurrentState == PlayState.STATE_PREVIEW_AT_TIME || mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.stopPlay();
            mCurrentState = PlayState.STATE_STOP;
            mIvPlay.setImageResource(cn.tfb.msshop.ttlibrary.R.drawable.ugc_ic_play);
        }
    }

    /**
     * ==========================================activity生命周期==========================================
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (!mKeyguardManager.inKeyguardRestrictedInputMode()) {
            restartPlay();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        pausePlay();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (mBGMSettingFragment != null && mBGMSettingFragment.isAdded()) {
            mBGMSettingFragment.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mPhoneListener != null) {
            TelephonyManager tm = (TelephonyManager) this.getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
            tm.listen(mPhoneListener, PhoneStateListener.LISTEN_NONE);
        }

        if (mTXVideoEditer != null) {
            // 注意释放，不然容易内存泄漏
            mTXVideoEditer.setThumbnailListener(null);
            mTXVideoEditer.setVideoProcessListener(null);
            mTXVideoEditer.cancel();
            mTXVideoEditer.release();
            mTXVideoEditer = null;
        }
        TCVideoEditerWrapper.getInstance().removeTXVideoPreviewListenerWrapper(this);
        // 清除对TXVideoEditer的引用以及相关配置
        mEditerWrapper.removeTXVideoPreviewListenerWrapper(this);
        mEditerWrapper.cleaThumbnails();
        mEditerWrapper.clear();
    }

    /**
     * ==========================================SDK回调==========================================
     */
    @Override // 预览进度回调
    public void onPreviewProgressWrapper(final int timeMs) {
        // 视频的进度回调是异步的，如果不是处于播放状态，那么无需修改进度
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    mVideoProgressController.setCurrentTimeMs(timeMs);
                    mTvCurrent.setText(TCUtils.duration(timeMs));
                }
            });
        }
    }

    @Override // 预览完成回调
    public void onPreviewFinishedWrapper() {
        TXCLog.d(TAG, "---------------onPreviewFinished-----------------");
        isPreviewFinish = true;
        stopPlay();
        // 如果当前不是动态滤镜界面或者时间特效界面，那么会自动开始重复播放
        startPlay(0, mVideoDuration);
    }

    /**
     * ==========================================工具栏的点击回调==========================================
     */

    private void showBGMFragment() {
        if (mBGMSettingFragment == null) {
            mBGMSettingFragment = new TCBGMSetting2Fragment();
        }
        showFragment(mBGMSettingFragment, "bgm_setting_fragment");
    }

    private void showFragment(BaseEditFragment fragment, String tag) {
        if (fragment == mCurrentFragment) return;
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        if (mCurrentFragment != null) {
            transaction.hide(mCurrentFragment);
        }
        if (!fragment.isAdded()) {
            transaction.add(cn.tfb.msshop.ttlibrary.R.id.editer_fl_container, fragment, tag);
        } else {
            transaction.show(fragment);
        }
        mCurrentFragment = fragment;
        if (mCurrentFragment == mBGMSettingFragment) {
            mIvPlay.setVisibility(View.GONE);
            mVideoProgressView.setVisibility(View.GONE);
        } else {
            mIvPlay.setVisibility(View.VISIBLE);
            mVideoProgressView.setVisibility(View.VISIBLE);
        }
        transaction.commit();
    }

    @Override
    public void onClick(View v) {
        int i = v.getId();// 返回
        // 保存修改的配置
        // 播放
        if (i == cn.tfb.msshop.ttlibrary.R.id.editer_back_ll) {
            clickBack();

        } else if (i == cn.tfb.msshop.ttlibrary.R.id.editer_tv_done) {
            saveConfigFromDraft();
            // 退出界面必须要调stopPlay()
            stopPlay();
            finish();

        } else if (i == cn.tfb.msshop.ttlibrary.R.id.iv_play) {
            TXCLog.i(TAG, "editer_ib_play clicked, mCurrentState = " + mCurrentState);
            playVideo(false);
        }
    }

    @Override
    public void onBackPressed() {
        clickBack();
    }

    private void clickBack() {
        // 退出界面必须要调stopPlay()
        stopPlay();
        DraftEditer.getInstance().clear();
        mTXVideoEditer.setBGM(mEffectEditer.getBgmPath());
        finish();
    }

    //将配置加载到草稿箱
    private void loadConfigToDraft() {
        mDraftEditer = DraftEditer.getInstance();
        mEffectEditer = EffectEditer.getInstance();

        mDraftEditer.setBgmPath(mEffectEditer.getBgmPath());
        mDraftEditer.setBgmPos(mEffectEditer.getBgmPos());
        mDraftEditer.setBgmVolume(mEffectEditer.getBgmVolume());
        mDraftEditer.setVideoVolume(mEffectEditer.getVideoVolume());
        mDraftEditer.setBgmStartTime(mEffectEditer.getBgmStartTime());
        mDraftEditer.setBgmEndTime(mEffectEditer.getBgmEndTime());
        mDraftEditer.setBgmDuration(mEffectEditer.getBgmDuration());
    }

    //将草稿箱变更的配置保存
    private void saveConfigFromDraft() {
        mEffectEditer.setBgmPath(mDraftEditer.getBgmPath());
        mEffectEditer.setBgmPos(mDraftEditer.getBgmPos());
        mEffectEditer.setBgmVolume(mDraftEditer.getBgmVolume());
        mEffectEditer.setVideoVolume(mDraftEditer.getVideoVolume());
        mEffectEditer.setBgmStartTime(mDraftEditer.getBgmStartTime());
        mEffectEditer.setBgmEndTime(mDraftEditer.getBgmEndTime());
        mEffectEditer.setBgmDuration(mDraftEditer.getBgmDuration());
    }

    /**
     * ==========================================进度条==========================================
     */
    public VideoProgressController getVideoProgressViewController() {
        return mVideoProgressController;
    }

    /*********************************************监听电话状态**************************************************/
    static class TXPhoneStateListener extends PhoneStateListener {
        WeakReference<TCVideoEffectActivity> mEditer;

        public TXPhoneStateListener(TCVideoEffectActivity editer) {
            mEditer = new WeakReference<>(editer);
        }

        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            super.onCallStateChanged(state, incomingNumber);
            TCVideoEffectActivity activity = mEditer.get();
            if (activity == null) return;
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:  //电话等待接听
                case TelephonyManager.CALL_STATE_OFFHOOK:  //电话接听
                    // 直接停止播放
                    activity.stopPlay();
                    break;
                //电话挂机
                case TelephonyManager.CALL_STATE_IDLE:
                    // 重新开始播放
                    activity.restartPlay();
                    break;
            }
        }
    }
}
