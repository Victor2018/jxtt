package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.app.KeyguardManager;
import android.app.Service;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.Layout;
import android.text.SpannableString;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.mvp.base.presenter.BasePresenterImpl;
import com.tencent.liteav.basic.log.TXCLog;
import cn.tfb.msshop.ttlibrary.common.utils.FileUtils;
import cn.tfb.msshop.ttlibrary.ugccommon.DialogUtil;
import cn.tfb.msshop.ttlibrary.ugccommon.PlayState;
import cn.tfb.msshop.ttlibrary.ugccommon.TCEditerUtil;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCBubbleViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.ColorfulProgress;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.videotimeline.VideoProgressController;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;
import com.tencent.ugc.TXVideoInfoReader;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import cn.tfb.msshop.ttlibrary.presenter.IVideoEditerPresenter;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.view.IVideoEditerView;

public class VideoEditerPresenterImpl extends BasePresenterImpl<IVideoEditerView> implements IVideoEditerPresenter,TXVideoEditer.TXVideoProcessListener,TCVideoEditerWrapper.TXVideoPreviewListenerWrapper {

    private boolean isAll = false;
    private ArrayList<String> picList;
    private int type;
    private String videoPath;
    private String coverPath;
    private int videoResolution;
    private int videoBitrate;
    private boolean isPicList;


    private static AtomicBoolean isCancel;
    private TXVideoEditer mTXVideoEditer;
    private VideoMainHandler mVideoMainHandler;
    private boolean mGenerateSuccess;
    private Thread mLoadBackgroundThread;

    //视频编辑相关
    private Handler mMainHandler;
    private TCVideoEditerWrapper mEditerWrapper;
    private ArrayList<Bitmap> bitmapList;
    private long mVideoDuration;
    private KeyguardManager mKeyguardManager;
    /**
     * 缩略图进度条相关
     */
    private VideoProgressController mVideoProgressController;
    private VideoProgressController.VideoProgressSeekListener mVideoProgressSeekListener = new VideoProgressController.VideoProgressSeekListener() {
        @Override
        public void onVideoProgressSeek(long currentTimeMs) {
            Log.e("pregress", "onVideoProgressSeek, currentTimeMs = " + currentTimeMs);

            previewAtTime(currentTimeMs);
        }

        @Override
        public void onVideoProgressSeekFinish(long currentTimeMs) {
            Log.e("pregress","onVideoProgressSeekFinish, currentTimeMs = " + currentTimeMs);

            previewAtTime(currentTimeMs);
        }
    };
    private int mCurrentState;
    private long mPreviewAtTime;
    private boolean isPreviewFinish;

    public VideoEditerPresenterImpl(IVideoEditerView view) {
        super(view);
        mMainHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void init(boolean isPicList, ArrayList<String> picList, boolean isAll, int type, int bitrate, int resolution, String videoPath, String coverPath) {
        this.isAll = isAll;
        this.picList = picList;
        this.isPicList = isPicList;
        this.type = type;
        this.videoBitrate = bitrate;
        this.videoResolution = resolution;
        this.videoPath = videoPath;
        this.coverPath = coverPath;

        if (type == 3){
            precessRecord();
        }else{
            if (isPicList){

            }else{

            }
        }
        initPhoneListener();
    }

    private void precessRecord() {
        if (TextUtils.isEmpty(videoPath)) {
            mView.showError( "发生未知错误,路径不能为空",true);
        }

        isCancel = new AtomicBoolean(false);

        mTXVideoEditer = new TXVideoEditer(mView.getContext());
        int ret = mTXVideoEditer.setVideoPath(videoPath);
        if (ret != 0) {
            if (ret == TXVideoEditConstants.ERR_SOURCE_NO_TRACK) {
                DialogUtil.showDialog(mView.getContext(), "视频预处理失败", "不支持的视频格式", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
//                        finish();
                    }
                });
            } else if (ret == TXVideoEditConstants.ERR_UNSUPPORT_AUDIO_FORMAT) {
                DialogUtil.showDialog(mView.getContext(), "视频预处理失败", "暂不支持非单双声道的视频格式", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
//                        finish();
                    }
                });
            }
            return;
        }

        TCVideoEditerWrapper wrapper = TCVideoEditerWrapper.getInstance();
        wrapper.setEditer(mTXVideoEditer);

        // 开始加载视频信息
        mVideoMainHandler = new VideoMainHandler(this);
        mLoadBackgroundThread = new Thread(new LoadVideoRunnable(this));
        mLoadBackgroundThread.start();
    }


    private void initEditer(){
        mEditerWrapper = TCVideoEditerWrapper.getInstance();
        mEditerWrapper.addTXVideoPreviewListenerWrapper(this);

        if (isPicList) {
            decodeFileToBitmap(picList);
            mTXVideoEditer = new TXVideoEditer(mView.getContext());
            mEditerWrapper.setEditer(mTXVideoEditer);
            int result = mTXVideoEditer.setPictureList(bitmapList, 20);
            if (result == TXVideoEditConstants.PICTURE_TRANSITION_FAILED) {
                mView.showError("图片设置异常，结束编辑",true);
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
                mView.showError("状态异常，结束编辑",true);
                return;
            }
            mVideoDuration = mEditerWrapper.getTXVideoInfo().duration;
        }
        mEditerWrapper.setCutterStartTime(0, mVideoDuration);
        addWaterMark();
        initVideoProgressLayout();
        prepareVideoView(); // 设置编辑预览参数
        mKeyguardManager = (KeyguardManager) mView.getContext().getApplicationContext().getSystemService(Context.KEYGUARD_SERVICE);
    }


    private void prepareVideoView() {
        initPlayerLayout();         // 初始化预览视频布局
    }

    private void initVideoProgressLayout() {
        Point point = new Point();
        mView.getWindowManager().getDefaultDisplay().getSize(point);
        int screenWidth = point.x;
        mView.getProgressView().setViewWidth(screenWidth);
        if (!isPicList) {
            List<Bitmap> thumbnailList = TCVideoEditerWrapper.getInstance().getAllThumbnails();
            mView.getProgressView().setThumbnailData();
            if (thumbnailList != null || thumbnailList.size() > 0) {
                mView.getProgressView().addAllThumbnail(thumbnailList);
            }
        } else {
            if (bitmapList != null) {
                mView.getProgressView().setThumbnailData();
                mView.getProgressView().addAllThumbnail(bitmapList);
            }
        }
        mVideoProgressController = new VideoProgressController(mVideoDuration);
        mVideoProgressController.setVideoProgressView(mView.getProgressView());
        if (isPicList) {
            mVideoProgressController.setThumbnailPicListDisplayWidth(mView.getProgressView().getThumbnailCount());
        } else {
            if (isAll) {
                mVideoProgressController.setThumbnailPicListDisplayWidth(mView.getProgressView().getThumbnailCount());
            } else {
                mVideoProgressController.setThumbnailPicListDisplayWidth(TCVideoEditerWrapper.mThumbnailCount);
                mTXVideoEditer.getThumbnail(TCVideoEditerWrapper.mThumbnailCount, 100, 100, false, mThumbnailListener);
            }
        }
        mVideoProgressController.setVideoProgressSeekListener(mVideoProgressSeekListener);
        mVideoProgressController.setVideoProgressDisplayWidth(screenWidth);
        ColorfulProgress mColorfulProgress = new ColorfulProgress(mView.getContext());
        mColorfulProgress.setWidthHeight(mVideoProgressController.mThumbnailPicListDisplayWidth, ScreenUtil.dp2px(mView.getContext(),50));
        mVideoProgressController.addColorfulProgress(mColorfulProgress);
    }

    private void initPlayerLayout() {
        TXVideoEditConstants.TXPreviewParam param = new TXVideoEditConstants.TXPreviewParam();
        param.videoView = mView.getPlayerLayout();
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


    public void startPlay(long startTime, long endTime) {
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP || mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            mTXVideoEditer.startPlayFromTime(startTime, endTime);
            mCurrentState = PlayState.STATE_PLAY;
            isPreviewFinish = false;
        }
    }

    public void resumePlay() {
        if (mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.resumePlay();
            mCurrentState = PlayState.STATE_RESUME;
        }
    }

    public void pausePlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            mTXVideoEditer.pausePlay();
            mCurrentState = PlayState.STATE_PAUSE;
        }
    }

    public void stopPlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY ||
                mCurrentState == PlayState.STATE_PREVIEW_AT_TIME || mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.stopPlay();
            mCurrentState = PlayState.STATE_STOP;
        }
    }

    /**
     * 如果是滤镜特效的界面调用：
     * 1、在播放状态下，按住滤镜不会停止播放
     * 2、播放到末尾了，按住时，不会重新播放
     *
     * @param isMotionFilter
     */
    public void playVideo(boolean isMotionFilter) {
        TXCLog.i("playVideo", "editer_ib_play clicked, mCurrentState = " + mCurrentState);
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

    private long getCutterStartTime() {
        return mEditerWrapper.getCutterStartTime();
    }

    private long getCutterEndTime() {
        return mEditerWrapper.getCutterEndTime();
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
        textPaint.setColor(getView().getContext().getResources().getColor(cn.tfb.msshop.ttlibrary.R.color.white));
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

    @Override
    public void preprocessVideo(boolean isAll) {

    }

    @Override
    public void next() {

    }

    @Override
    public void onResume() {

    }

    @Override
    public void onPreviewProgressWrapper(int time) {

    }

    @Override
    public void onPreviewFinishedWrapper() {

    }

    /**
     * ===========================================加载视频相关 ===========================================
     */

    /**
     * 加在视频信息的runnable
     */
    private static class LoadVideoRunnable implements Runnable {
        private WeakReference<VideoEditerPresenterImpl> mWekActivity;

        LoadVideoRunnable(VideoEditerPresenterImpl activity) {
            mWekActivity = new WeakReference<VideoEditerPresenterImpl>(activity);
        }

        @Override
        public void run() {
            if (mWekActivity == null || mWekActivity.get() == null) {
                return;
            }
            VideoEditerPresenterImpl presenter = mWekActivity.get();
            if (presenter == null) return;
            TXVideoEditConstants.TXVideoInfo info = TXVideoInfoReader.getInstance().getVideoFileInfo(presenter.videoPath);
            if (isCancel.get()) {
                return;
            }
            if (info == null) {// error 发生错误
                presenter.mVideoMainHandler.sendEmptyMessage(VideoMainHandler.LOAD_VIDEO_ERROR);
            } else {
                TCVideoEditerWrapper.getInstance().setTXVideoInfo(info);
                presenter.mVideoMainHandler.sendEmptyMessage(VideoMainHandler.LOAD_VIDEO_SUCCESS);
            }
        }
    }



    /**
     * 主线程的Handler 用于处理load 视频信息的完后的动作
     */
    public static class VideoMainHandler extends Handler {
        static final int LOAD_VIDEO_SUCCESS = 0;
        static final int LOAD_VIDEO_ERROR = -1;
        private WeakReference<VideoEditerPresenterImpl> mWefActivity;


        VideoMainHandler(VideoEditerPresenterImpl presenter) {
            mWefActivity = new WeakReference<VideoEditerPresenterImpl>(presenter);
        }

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            VideoEditerPresenterImpl presenter = mWefActivity.get();
            if (presenter == null) return;
            switch (msg.what) {
                case LOAD_VIDEO_ERROR:
                    presenter.loadVideoFail();
                    break;
                case LOAD_VIDEO_SUCCESS:
                    presenter.loadVideoSuccess();
                    break;
            }
        }
    }

    private void loadVideoSuccess() {
        startProcess();
    }

    private void loadVideoFail() {
        DialogUtil.showDialog(mView.getContext(), "编辑失败", "暂不支持Android 4.3以下的系统", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                finish();
            }
        });
    }

    /**
     * ===========================================开始预处理相关 ===========================================
     */
    private void startProcess() {
        if (!isAll) {
//            startEditActivity();
            type = 1;
            mView.processComplete();
            initEditer();
            //不处理
        } else {
            mView.showProgress(0);
            mTXVideoEditer.setVideoProcessListener(this);
            int thumbnailCount = (int) TCVideoEditerWrapper.getInstance().getTXVideoInfo().duration / 1000;

            TXVideoEditConstants.TXThumbnail thumbnail = new TXVideoEditConstants.TXThumbnail();
            thumbnail.count = thumbnailCount;
            thumbnail.width = 100;
            thumbnail.height = 100;

            mTXVideoEditer.setThumbnail(thumbnail);
            mTXVideoEditer.setThumbnailListener(mThumbnailListener);

            mTXVideoEditer.processVideo();
        }
    }

    private boolean mLoadThumbnailSucc = false;
    private TXVideoEditer.TXThumbnailListener mThumbnailListener = new TXVideoEditer.TXThumbnailListener() {
        @Override
        public void onThumbnail(int index, long timeMs, final Bitmap bitmap) {
            Log.i("editPresenter", "onThumbnail: index = " + index + ",timeMs:" + timeMs);
            TCVideoEditerWrapper.getInstance().addThumbnailBitmap(timeMs, bitmap);

            mMainHandler.post(new Runnable() {
                @Override
                public void run() {
                    VideoEditerPresenterImpl.this.mView.getProgressView().setThumbnailData();
                    VideoEditerPresenterImpl.this.mView.getProgressView().addThumbnail(bitmap);
                }
            });
            if (index == TCVideoEditerWrapper.mThumbnailCount - 1) {
                mLoadThumbnailSucc = true;
            }
        }
    };

    @Override
    public void onProcessProgress(final float progress) {
        mView.showProgress((int) (progress * 100));
    }

    @Override
    public void onProcessComplete(final TXVideoEditConstants.TXGenerateResult result) {
        mView.dismissProgress();
        if (result.retCode == TXVideoEditConstants.GENERATE_RESULT_OK) {
            FileUtils.deleteFile(coverPath);
            mView.processComplete();
            type =1;
//            startEditActivity();
            //预处理完成
            mGenerateSuccess = true;
            initEditer();
        } else {
            mView.showError(result.descMsg,true);
        }
    }

    /*********************************************监听电话状态**************************************************/
    private void initPhoneListener() {
        //设置电话监听
        if (mPhoneListener == null) {
            mPhoneListener = new TTPhoneStateListener(this);
            TelephonyManager tm = (TelephonyManager) mView.getContext().getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
            if (tm!=null)
                tm.listen(mPhoneListener, PhoneStateListener.LISTEN_CALL_STATE);
        }
    }

    private TTPhoneStateListener mPhoneListener;

    static class TTPhoneStateListener extends PhoneStateListener {
        WeakReference<VideoEditerPresenterImpl> mWefActivity;

        public TTPhoneStateListener(VideoEditerPresenterImpl activity) {
            mWefActivity = new WeakReference<VideoEditerPresenterImpl>(activity);
        }

        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            super.onCallStateChanged(state, incomingNumber);
            VideoEditerPresenterImpl presenter = mWefActivity.get();
            if (presenter == null) return;
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:  //电话等待接听
                case TelephonyManager.CALL_STATE_OFFHOOK:  //电话接听
                    // 直接停止播放
                    presenter.cancelProcessVideo();
                    break;
                //电话挂机
                case TelephonyManager.CALL_STATE_IDLE:
                    break;
            }
        }
    }


    /**
     * 取消预处理视频
     */
    private void cancelProcessVideo() {
        if (!mGenerateSuccess) {
            mView.dismissProgress();
            if (mTXVideoEditer != null) {
                isCancel.set(true);
                if (isAll) {
                    mTXVideoEditer.cancel();
                    //取消后，销毁资源，避免影响处理下一个视频
                    TCVideoEditerWrapper.getInstance().clear();
                    mTXVideoEditer.release();
                }
            }
            mView.showError(null,true);
        }
    }

    @Override
    public void onDestroy() {
        if (mPhoneListener != null) {
            TelephonyManager tm = (TelephonyManager) mView.getContext().getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
            if (tm!=null)
            tm.listen(mPhoneListener, PhoneStateListener.LISTEN_NONE);
        }
        if (mLoadBackgroundThread != null && !mLoadBackgroundThread.isInterrupted() && mLoadBackgroundThread.isAlive()) {
            mLoadBackgroundThread.interrupt();
            mLoadBackgroundThread = null;
        }

        if (mTXVideoEditer != null) {
            // 注意释放，不然容易内存泄漏
            if (isAll) {
                mTXVideoEditer.setThumbnailListener(null);
                mTXVideoEditer.setVideoProcessListener(null);
            }
        }
        mTXVideoEditer = null;

        // 清空保存的气泡字幕参数 （避免下一个视频混入上一个视频的气泡设定
        TCBubbleViewInfoManager.getInstance().clear();
        // 清空保存的贴纸参数
        TCPasterViewInfoManager.getInstance().clear();

        if (!isAll) {   //快速导入内存释放
            if (mTXVideoEditer != null) {
                // 注意释放，不然容易内存泄漏
                mTXVideoEditer.setThumbnailListener(null);
                mTXVideoEditer.setVideoProcessListener(null);
                mTXVideoEditer.cancel();
                mTXVideoEditer.release();
                mTXVideoEditer = null;
            }
        } else { //全功能导入内存
            if (mTXVideoEditer != null) {
                stopPlay();
                mTXVideoEditer.setVideoGenerateListener(null);
                //编辑完成后，销毁资源，避免影响处理下一个视频
                mTXVideoEditer.release();
                mTXVideoEditer = null;
            }
        }
        // 清除对TXVideoEditer的引用以及相关配置
        mEditerWrapper.removeTXVideoPreviewListenerWrapper(this);
        mEditerWrapper.cleaThumbnails();
        mEditerWrapper.clear();
        super.onDestroy();
    }
}
