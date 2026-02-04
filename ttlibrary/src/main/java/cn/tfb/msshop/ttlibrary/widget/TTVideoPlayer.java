package cn.tfb.msshop.ttlibrary.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.SeekBar;
import android.widget.TextView;


import com.danikula.videocache.HttpProxyCacheServer;

import cn.jzvd.JZMediaManager;
import cn.jzvd.JZUtils;
import cn.jzvd.Jzvd;
import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.AESCryptUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

public class TTVideoPlayer extends JzvdStd {
//    private RelativeLayout rl_touch_help;
//    private View iv_play;

    private boolean closeAutoPlay = false;

    private Handler handler;

    private long lookTime;

    private long mDuration;

    private boolean pausePlay;
    private boolean pause;

    private boolean enabledLimitSize;
    private float maxWidth;
    private float maxHeight;

    private TTVideoSeekBar seekBar;
    private TextView seekTimeTV;

    private boolean canSeek;


    public TTVideoPlayer(Context context) {
        super(context);
        initAttrs(context.obtainStyledAttributes(R.styleable.TTVideoPlayer));
    }



    public TTVideoPlayer(Context context, AttributeSet attrs) {
        super(context, attrs);
        initAttrs(context.obtainStyledAttributes(attrs,R.styleable.TTVideoPlayer));
    }


    /**
     * 初始化属性
     * @param ta
     */
    private void initAttrs(TypedArray ta) {
        enabledLimitSize = ta.getBoolean(R.styleable.TTVideoPlayer_ttplayer_enabledLimitSize,false);
        maxWidth = ta.getFloat(R.styleable.TTVideoPlayer_ttplayer_maxWidth,0F)*ScreenUtil.getScreenWidth();
        maxHeight = ta.getFloat(R.styleable.TTVideoPlayer_ttplayer_maxHeight,0F)*ScreenUtil.getScreenHeight();
        ta.recycle();
    }


    /**
     * 自定义jzvd布局
     * @return
     */
    @Override
    public int getLayoutId() {
        return R.layout.tt_jz_layout_std;
    }

    @Override
    public void onAutoCompletion() {
        thumbImageView.setVisibility(View.GONE);
//        iv_play.setVisibility(View.VISIBLE);
//        if (currentScreen == SCREEN_WINDOW_FULLSCREEN) {
//            onStateAutoComplete();
//            setUp((String) getCurrentUrl(), Jzvd.SCREEN_WINDOW_FULLSCREEN);
//        } else {
        if (mDuration==0) {
            lookTime = mDuration;
        }
            super.onAutoCompletion();
//            setUp((String) getCurrentUrl(), "",Jzvd.SCREEN_WINDOW_FULLSCREEN);
//        }
        if (onPlayerStatusListener!=null)
            onPlayerStatusListener.onStatusComplete(getDuration());
        lookTime += getDuration();
        if (handler == null) handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    //循环播放
                    if (!pausePlay) {
                        startVideo();
                    }
                }
            },2000);
    }


    /**
     * 获取视频宽高回调
     */
    @Override
    public void onVideoSizeChanged() {
        super.onVideoSizeChanged();
        if (!enabledLimitSize || (maxWidth==0 && maxHeight == 0)) return;
        double w = JZMediaManager.instance().currentVideoWidth;
        double h = JZMediaManager.instance().currentVideoHeight;
        double zoomW = maxWidth/w;
        double zoomH = maxHeight/h;

        double zoom = zoomH>zoomW?zoomW:zoomH;

        double fw = zoom*w;
        double fh = zoom*h;

        ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp == null) return;
        lp.width = (int) fw;
        lp.height = (int) fh;
        setLayoutParams(lp);
    }

    @Override
    public void setUp(String url, String title, int screen) {
        if (TextUtils.isEmpty(url)){
//            PromptHelper.showToast(getContext(),"视频地址异常");
            super.setUp("",title,screen);
            return;
        }

        String desUrl = url;
        if (!url.startsWith("http")){
            desUrl = AESCryptUtil.aesDecryptByBytes(url);
        }
        HttpProxyCacheServer proxy = TTConfig.getProxy();
        String proxyUrl = proxy.getProxyUrl(desUrl);
        super.setUp(proxyUrl, title, screen);
            lookTime = 0;
    }


    public double[] getVideolookTime(){
        return new double[]{getLookTime()/(double)1000,mDuration == 0?(getDuration()/(double)1000):(mDuration/(double)1000)};
    }

    private long getLookTime(){
        if (currentState == Jzvd.CURRENT_STATE_AUTO_COMPLETE){
        }else{
            lookTime+=getCurrentPositionWhenPlaying();
        }
        return lookTime;
    }

    @Override
    public void init(final Context context) {
        super.init(context);
//        rl_touch_help = findViewById(R.id.rl_touch_help);
//        iv_play = findViewById(R.id.iv_play);
//        rl_touch_help.setOnClickListener(new OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (isPlay()) {
//                    closeAutoPlay = true;
//                    onVideoPause();
//                } else {
//                    closeAutoPlay = false;
//                    onVideoResume();
//                }
//            }
//        });
        seekTimeTV = findViewById(R.id.video_seek_progress_time_tv);
        seekBar = findViewById(R.id.bottom_progress);
        seekBar.setOnSeekBarChangeListener(this);
        seekBar.setEnable(canSeek);
        handler = new Handler(Looper.getMainLooper());
    }

    public void setEnabledSeek(boolean enable){
        canSeek = enable;
        if (seekBar!=null)
            seekBar.setEnable(canSeek);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == cn.jzvd.R.id.start){
            if (currentState == CURRENT_STATE_PAUSE) {
                pause = false;
                closeAutoPlay = false;
            }
        }
        super.onClick(v);

    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (v.getId() == R.id.surface_container) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    break;
                case MotionEvent.ACTION_MOVE:
                    break;
                case MotionEvent.ACTION_UP:
                    if (isPlay()){
                        closeAutoPlay = true;
                        onVideoPause();
                    }else{
                        closeAutoPlay = false;
                        onVideoResume();
                    }
                    break;
            }
        }
        return true;
    }


    @Override
    public void onStateError() {
        super.onStateError();
        loadingProgressBar.setVisibility(INVISIBLE);
        isShow = false;
    }

    @Override
    public void onError(int what, int extra) {
        super.onError(what, extra);
    }

    @Override
    public void startVideo() {

        if (jzDataSource!=null && jzDataSource.getCurrentUrl()!=null && !jzDataSource.getCurrentUrl().toString().startsWith("file") && !
                jzDataSource.getCurrentUrl().toString().startsWith("/") &&
                !JZUtils.isWifiConnected(getContext()) && !WIFI_TIP_DIALOG_SHOWED) {
            showWifiDialog();
            return;
        }

        closeAutoPlay = false;
        if (currentScreen == SCREEN_WINDOW_FULLSCREEN) {
            initTextureView();
            addTextureView();
            AudioManager mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            mAudioManager.requestAudioFocus(onAudioFocusChangeListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            JZUtils.scanForActivity(getContext()).getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

            JZMediaManager.setDataSource(JZMediaManager.getDataSource());
            JZMediaManager.instance().positionInList = positionInList;
            onStatePreparing();
        } else {
            super.startVideo();
        }
//        iv_play.setVisibility(GONE);
    }

    public void startVideo(boolean refreshTime){
        lookTime = 0;
        startVideo();
    }


    @Override
    public void showWifiDialog() {
        if (wifiTip!=null){
            wifiTip.onShowWifiTip(this);
        }else{
            super.showWifiDialog();
        }
    }

    @Override
    public void startWindowTiny() {
    }

    /**
     * 是否播放
     *
     * @return
     */
    public boolean isPlay() {
        if (currentState == CURRENT_STATE_PREPARING || currentState == CURRENT_STATE_PLAYING || currentState == -1) {
            return true;
        }
        return false;
    }

    @Override
    public void onStatePreparing() {
        super.onStatePreparing();
        isShow = true;
        loadingProgressBar.setVisibility(INVISIBLE);
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isShow){
                    loadingProgressBar.setVisibility(VISIBLE);
                }
            }
        },1500);
    }

    boolean isShow = true;

    @Override
    public void onStatePlaying() {
        super.onStatePlaying();
        mDuration = getDuration();
        isShow = false;
        if (pausePlay){
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                        onVideoPause();
                }
            },100);
            return;
        }

        if (pause){
            onVideoPause();
            return;
        }

        if (onPlayerStatusListener!=null)
            onPlayerStatusListener.onStatusStart();
    }

    @Override
    public void onStatePause() {
//        super.onStatePause();
        currentState = CURRENT_STATE_PAUSE;
        startButton.setVisibility(VISIBLE);
        if (onPlayerStatusListener!=null)
            onPlayerStatusListener.onStatusPause();
    }



    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        super.onStartTrackingTouch(seekBar);
        seekTimeTV.setVisibility(View.VISIBLE);
        if (onPlayerStatusListener!=null)
            onPlayerStatusListener.onSeekStatusChange(true);
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        super.onStopTrackingTouch(seekBar);
        seekTimeTV.setVisibility(View.GONE);
        if (onPlayerStatusListener!=null)
            onPlayerStatusListener.onSeekStatusChange(false);
    }



    @SuppressLint("StringFormatMatches")
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        super.onProgressChanged(seekBar, progress, fromUser);
        if (!fromUser) {

        }
        if (fromUser){
            long duration = getDuration();
            seekTimeTV.setText(String.format(getContext().getString(R.string.tt_video_play_seek_time_string),JZUtils.stringForTime(progress * duration / 100),JZUtils.stringForTime(duration)));
        }
    }

    @Override
    public void onProgress(int progress, long position, long duration) {
        super.onProgress(progress, position, duration);
        if (onPlayerStatusListener != null)
            onPlayerStatusListener.onPlayProgress(position,duration);
    }

    public void onVideoPause() {
        pause = true;
        if (currentState == Jzvd.CURRENT_STATE_PLAYING) {
            goOnPlayOnPause();
            startButton.setVisibility(View.VISIBLE);
        }else if (currentScreen == Jzvd.CURRENT_STATE_AUTO_COMPLETE){
            pausePlay = true;
            handler.removeCallbacksAndMessages(null);
        }
    }

    public void onVideoResume() {
        pause = false;
        //暂停
        if (currentState == Jzvd.CURRENT_STATE_PAUSE) {
            goOnPlayOnResume();
        } else {
            startVideo();
        }
        pausePlay = false;
        startButton.setVisibility(View.GONE);
    }


    public void onVideoResume(boolean isRestPlay){
        if (closeAutoPlay) return;
        pause = false;
        //暂停
        if (currentState == Jzvd.CURRENT_STATE_PAUSE) {
            goOnPlayOnResume();
            startButton.setVisibility(View.GONE);
        } else {
            if (isRestPlay) {
                startVideo();
                startButton.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public void release() {
        pause = false;
        closeAutoPlay = false;
        pausePlay = false;
        wifiTip = null;
        onPlayerStatusListener = null;
        super.release();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (handler!=null) {
            handler.removeCallbacksAndMessages(null);
            handler = null;
        }
    }

    public WifiTip wifiTip;

    public void setWifiTip(WifiTip wifiTip) {
        this.wifiTip = wifiTip;
    }

    public interface WifiTip{
        boolean onShowWifiTip (JzvdStd jzvdStd);
    }

    public OnPlayerStatusListener onPlayerStatusListener;

    public void setOnPlayerStatusListener(OnPlayerStatusListener onPlayerStatusListener) {
        this.onPlayerStatusListener = onPlayerStatusListener;
    }

    public interface OnPlayerStatusListener{
        void onStatusStart();
        void onStatusPause();
        void onStatusComplete(long duration);
        void onPlayProgress(long position, long duration);
        void onSeekStatusChange(boolean seeking);
    }

}
