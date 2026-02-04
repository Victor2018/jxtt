package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.widget.Toast;

import com.mvp.base.presenter.BasePresenterImpl;
import com.tencent.liteav.basic.log.TXCLog;
import com.tencent.rtmp.TXLiveConstants;
import com.tencent.ugc.TXRecordCommon;
import com.tencent.ugc.TXUGCRecord;

import org.greenrobot.eventbus.Subscribe;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.entity.FilterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoBeautyInfo;
import cn.tfb.msshop.ttlibrary.presenter.IUCGVideoRecordPersenter;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.TTUCGRecodeHelper;
import cn.tfb.msshop.ttlibrary.view.IUCGVideoRecordView;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;


public class UCGVideoRecordPresenterImpl extends BasePresenterImpl<IUCGVideoRecordView> implements IUCGVideoRecordPersenter, TXRecordCommon.ITXVideoRecordListener {

    private TXUGCRecord mTXCameraRecord;
    private boolean mStartPreview;

    private long mLastClickTime;

    private boolean mRecording; //是否录制中

    private boolean mPause; //是否暂停

    private boolean frontCamera = false;// 是否前置摄像头，不使用
    private boolean touchFocus = false; // 手动对焦和自动对焦切换需要重新开启预览
    private boolean needEdit = true; //是否启用编辑

    private boolean isBack = false;  //是否是返回的操作

    private boolean mEnableStop;
    private TTConstant.VideoFrom videoFrom;

    private AudioManager mAudioManager;
    private AudioManager.OnAudioFocusChangeListener mOnAudioFocusListener;
    private CompositeDisposable disposables;

    public UCGVideoRecordPresenterImpl(IUCGVideoRecordView view, boolean isBack, TTConstant.VideoFrom videoFrom) {
        super(view);
        mTXCameraRecord = TXUGCRecord.getInstance(mView.getContext().getApplicationContext());
        this.isBack = isBack;
        this.videoFrom = videoFrom;
        if (!this.isBack){
            mTXCameraRecord.getPartsManager().deleteAllParts();
            TTUCGRecodeHelper.getInstance().clear();
        }
        disposables = new CompositeDisposable();
    }

    @Override
    public void onResume() {

    }

    public void setFilter(FilterInfo info){
        if (mTXCameraRecord!=null){
            mTXCameraRecord.setFilter(decodeResource(getView().getContext().getResources(), info == null?0:info.filterImgRes));
            mTXCameraRecord.setSpecialRatio(info == null?0:(info.defLevel / 10f));
            TTUCGRecodeHelper.getInstance().filterInfo = info;
        }
    }

    public void setBeauty(){
        if (mTXCameraRecord == null) return;
        mTXCameraRecord.setBeautyDepth(TTUCGRecodeHelper.getInstance().beautyStyle,
                (int) TTUCGRecodeHelper.getInstance().beautyBuffing,
                (int) TTUCGRecodeHelper.getInstance().beautyWhite,
                (int) TTUCGRecodeHelper.getInstance().beautyRuddy); // 设置美颜
    }

    private Bitmap decodeResource(Resources resources, int id) {
        if (id == 0) return null;
        TypedValue value = new TypedValue();
        resources.openRawResource(id, value);
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inTargetDensity = value.density;
        return BitmapFactory.decodeResource(resources, id, opts);
    }

    @Override
    public void startCameraPreview() {
        if (mStartPreview) return;
        mStartPreview = true;
        mTXCameraRecord.setVideoRecordListener(this);
        mTXCameraRecord.setHomeOrientation(TXLiveConstants.VIDEO_ANGLE_HOME_DOWN);//垂直
        mTXCameraRecord.setRenderRotation(TXLiveConstants.RENDER_ROTATION_PORTRAIT);//不旋转
        // 推荐配置
        TXRecordCommon.TXUGCCustomConfig simpleConfig = new TXRecordCommon.TXUGCCustomConfig();
        simpleConfig.videoResolution = TXRecordCommon.VIDEO_RESOLUTION_720_1280;//720p
        simpleConfig.minDuration = TTConstant.MIN_RECORD_TIME;// 视频录制的最小时长ms
        simpleConfig.maxDuration = videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE ? TTConstant.MAX_RECORD_GIFT_VIDEO_TIME: TTConstant.MAX_RECORD_TIME;// 视频录制的最大时长ms
        simpleConfig.isFront = frontCamera;
        simpleConfig.touchFocus = touchFocus;
        simpleConfig.needEdit = needEdit;
        simpleConfig.videoFps = 30;
        simpleConfig.videoBitrate = TTConstant.RECORD_VIDEO_BITRATE;
        mTXCameraRecord.setRecordSpeed(TXRecordCommon.RECORD_SPEED_NORMAL);//模式
        mTXCameraRecord.startCameraCustomPreview(simpleConfig, mView.getVideoView());
        mTXCameraRecord.setAspectRatio(TXRecordCommon.VIDEO_ASPECT_RATIO_9_16);//设置视频比例
//        // 切换视频录制分辨率到540p
        mTXCameraRecord.setVideoResolution(videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE ?TXRecordCommon.VIDEO_RESOLUTION_360_640:TXRecordCommon.VIDEO_RESOLUTION_720_1280);

        // 切换视频录制码率到9600Kbps
        mTXCameraRecord.setVideoBitrate(videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE ? TTConstant.RECORD_GIFT_VIDEO_BITRATE: TTConstant.RECORD_VIDEO_BITRATE);
        setBeauty();
        setFilter(TTUCGRecodeHelper.getInstance().filterInfo);
//        mTXCameraRecord.setFaceScaleLevel(mBeautyParams.mFaceSlimLevel);
//        mTXCameraRecord.setEyeScaleLevel(mBeautyParams.mBigEyeLevel);
//        mTXCameraRecord.setSpecialRatio(mBeautyParams.mFilterMixLevel / 10.0f);
//        mTXCameraRecord.setFilter(mBeautyParams.mFilterBmp);
//        mTXCameraRecord.setGreenScreenFile(mBeautyParams.mGreenFile, true);
//        mTXCameraRecord.setMotionTmpl(mBeautyParams.mMotionTmplPath);
//        mTXCameraRecord.setFaceShortLevel(mBeautyParams.mFaceShortLevel);
//        mTXCameraRecord.setFaceVLevel(mBeautyParams.mFaceVLevel);
//        mTXCameraRecord.setChinLevel(mBeautyParams.mChinSlimLevel);
//        mTXCameraRecord.setNoseSlimLevel(mBeautyParams.mNoseScaleLevel);
    }

    @Override
    public void stopCameraPreview() {
        Disposable disposable = Observable.fromCallable(new Callable<Boolean>() {
            @Override
            public Boolean call() {
                if (mTXCameraRecord != null) {
                    mTXCameraRecord.setVideoProcessListener(null); // 这里要取消监听，否则在上面的回调中又会重新开启预览
                    mTXCameraRecord.stopCameraPreview();
                    mStartPreview = false;
                    // 设置闪光灯的状态为关闭
//            if (mIsTorchOpen) {
//                mIsTorchOpen = false;
//                if (mFront) {
//                    mIvTorch.setImageResource(cn.tfb.msshop.ttlibrary.cn.tfb.msshop.ttlibrary.R.drawable.ugc_torch_disable);
//                    mIvTorch.setEnabled(false);
//                } else {
//                    mIvTorch.setImageResource(cn.tfb.msshop.ttlibrary.cn.tfb.msshop.ttlibrary.R.drawable.ugc_selector_torch_close);
//                    mIvTorch.setEnabled(true);
//                }
//            }
                }
                return true;
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean aBoolean){

                    }
                });
        disposables.add(disposable);

//        if (mRecording && !mPause) {
//            pauseRecord();
//        }
    }

    @Override
    public void switchRecord() {
        long currentClickTime = System.currentTimeMillis();
        if (currentClickTime - mLastClickTime < 200) {
            return;
        }

        if (mRecording) { //判断是否录制流程中
            if (mPause) { //判断状态
                if (mTXCameraRecord.getPartsManager().getPartsPathList().size() == 0) { //如果没有录制片段，则是第一次录制
                    startRecord();//开始录制
                } else {
                    if (mTXCameraRecord.getPartsManager().getDuration()>(videoFrom == TTConstant.VideoFrom.SEND_GIFT_RECODE ? TTConstant.MAX_RECORD_GIFT_VIDEO_TIME: TTConstant.MAX_RECORD_TIME)){
                        if (getView() !=null) {
                            getView().recordTooLarge();
                        }
                    }else {
                        resumeRecord();//继续录制
                    }
                }
            } else { //录制中
                if (!mEnableStop && currentClickTime - mLastClickTime < TTConstant.MIN_RECORD_TIME) {
                    getView().toast("别着急，还没有录制数据");
                    return;
                }
                //暂停录制
                pauseRecord();
            }
        } else {
            startRecord();
        }
        mLastClickTime = currentClickTime;
    }

    private Observable<Integer> startRecordObservable;


    public void startRecord() {
        if (startRecordObservable == null){
            startRecordObservable = Observable.fromCallable(new Callable<Integer>() {
                @Override
                public Integer call() {
                    if (mTXCameraRecord == null) {
                        mTXCameraRecord = TXUGCRecord.getInstance(mView.getContext().getApplicationContext());
                    }
                    String customVideoPath = getCustomVideoOutputPath();
                    String customCoverPath = customVideoPath.replace(".mp4", ".jpg");
                    String customPartFolder = getCustomVideoPartFolder();
                    int result = mTXCameraRecord.startRecord(customVideoPath, customPartFolder, customCoverPath);
                    return result;
                }
            });
        }
        Disposable disposable = startRecordObservable
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Integer>() {
                    @Override
                    public void accept(Integer result) {
                        if (getView() == null) return;
                        if (result != TXRecordCommon.START_RECORD_OK) {
                            if (result == TXRecordCommon.START_RECORD_ERR_NOT_INIT) {
                                getView().toast( "别着急，画面还没出来");
                            } else if (result == TXRecordCommon.START_RECORD_ERR_IS_IN_RECORDING) {
                                getView().toast("还有录制的任务没有结束");
                            } else if (result == TXRecordCommon.START_RECORD_ERR_VIDEO_PATH_IS_EMPTY) {
                                getView().toast( "传入的视频路径为空");
                            } else if (result == TXRecordCommon.START_RECORD_ERR_API_IS_LOWER_THAN_18) {
                                getView().toast( "版本太低");
                            }
                            // 增加了TXUgcSDK.licence校验的返回错误码
                            else if (result == TXRecordCommon.START_RECORD_ERR_LICENCE_VERIFICATION_FAILED) {
                                getView().toast( "licence校验失败");
                            }
                            return;
                        }
                        mView.onRecording();
                        mRecording = true;
                        mPause = false;
                        requestAudioFocus();
                        mEnableStop = false;
                    }
                });
        disposables.add(disposable);

        //配乐
//        if (!TextUtils.isEmpty(mBGMPath)) {
//            mBGMDuration = mTXCameraRecord.setBGM(mBGMPath);
//            mTXCameraRecord.playBGMFromTime(0, mBGMDuration);
//            mBGMPlayingPath = mBGMPath;
//            TXCLog.i(TAG, "music duration = " + mTXCameraRecord.getMusicDuration(mBGMPath));
//        }

    }

    private void requestAudioFocus() {
        if (null == mAudioManager) {
            mAudioManager = (AudioManager) mView.getContext().getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        }

        if (null == mOnAudioFocusListener) {
            mOnAudioFocusListener = new AudioManager.OnAudioFocusChangeListener() {

                @Override
                public void onAudioFocusChange(int focusChange) {
                    try {
                        TXCLog.e("onAudio", "requestAudioFocus, onAudioFocusChange focusChange = " + focusChange);

                        if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
                            pauseRecord();
                        } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                            pauseRecord();
                        } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {

                        } else {
                            pauseRecord();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
        }
        try {
            mAudioManager.requestAudioFocus(mOnAudioFocusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abandonAudioFocus() {
        try {
            if (null != mAudioManager && null != mOnAudioFocusListener) {
                mAudioManager.abandonAudioFocus(mOnAudioFocusListener);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    //自定义分段视频存储目录
    private String getCustomVideoPartFolder() {
        String outputDir = TTConfig.RECORD_DIR;
        return outputDir;
    }

    private String getCustomVideoOutputPath() {
        long currentTime = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmssSSS");
        String time = sdf.format(new Date(currentTime));
        String outputDir = TTConfig.RECORD_OVER_DIR;
        File outputFolder = new File(outputDir);
        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }
        return outputDir + File.separator + "TTUGC_" + time + ".mp4";
    }

    private void resumeRecord() {
        if (mTXCameraRecord == null) {
            return;
        }
        Disposable disposable = Observable.fromCallable(new Callable<Integer>() {
            @Override
            public Integer call() {
                return mTXCameraRecord.resumeRecord();
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Integer>() {
                    @Override
                    public void accept(Integer startResult) {
                        if (startResult != TXRecordCommon.START_RECORD_OK) {
                            TXCLog.e("resumeRecord", "resumeRecord, startResult = " + startResult);
                            if (startResult == TXRecordCommon.START_RECORD_ERR_NOT_INIT) {
                                Toast.makeText(mView.getContext().getApplicationContext(), "别着急，画面还没出来", Toast.LENGTH_SHORT).show();
                            } else if (startResult == TXRecordCommon.START_RECORD_ERR_IS_IN_RECORDING) {
                                Toast.makeText(mView.getContext().getApplicationContext(), "还有录制的任务没有结束", Toast.LENGTH_SHORT).show();
                            }
                            return;
                        }
                        mView.onRecording();
                        mPause = false;
                        requestAudioFocus();
                        mEnableStop = false;
                    }
                });
        disposables.add(disposable);

//        mTXCameraRecord.resumeBGM();
        //配乐
//        if (!TextUtils.isEmpty(mBGMPath)) {
//            if (mBGMPlayingPath == null || !mBGMPath.equals(mBGMPlayingPath)) {
//                mTXCameraRecord.setBGM(mBGMPath);
//                mTXCameraRecord.playBGMFromTime(0, mBGMDuration);
//                mBGMPlayingPath = mBGMPath;
//            } else {
//                mTXCameraRecord.resumeBGM();
//            }
//        }

    }

    @Override
    public void pauseRecord() {
        Disposable disposable = Observable.fromCallable(new Callable<Boolean>() {
            @Override
            public Boolean call() throws Exception {
                if (mTXCameraRecord != null && mRecording && !mPause) {
                    mPause = true;
                    //配乐
//            mTXCameraRecord.pauseBGM();
                    mTXCameraRecord.pauseRecord();
                }
                abandonAudioFocus();
                return mPause;
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean aBoolean) throws Exception {
                        if (getView()!=null && mPause) {
                            getView().onRecordPause();
                        }
                    }
                });
        disposables.add(disposable);
    }

    @Override
    public void stopRecord() {
        mRecording = false;
        mPause = false;
        if (mTXCameraRecord != null) {
            if (getView()!=null) {
                getView().beforComplete();
            }
//            mTXCameraRecord.stopBGM();
            mTXCameraRecord.stopRecord();
        }

        abandonAudioFocus();
    }

    @Override
    public void delVideo() {
        int timeSecond = mTXCameraRecord.getPartsManager().getDuration();
        if (timeSecond <= 0) {
            return;
        }
        deleteLastPart();
    }

    @Override
    public void setVideoParts(List<Integer> list) {
        if (mTXCameraRecord.getPartsManager().getPartsPathList().size()>0){
            for (int i = 0; i < mTXCameraRecord.getPartsManager().getPartsPathList().size(); i++) {
                mView.recordProgress(list.get(i));
                mView.onProgressClip();
            }
            mRecording = true;
            mPause = true;
            mView.onRecordPause();
        }
    }

    @Override
    public void recordCompate() {
        if (mTXCameraRecord.getPartsManager().getDuration()>3*1000)
        stopRecord();
        else{
            if (getView()!=null) {
                getView().recordTooSmall();
            }
        }
    }

    @Override
    public void switchCamera() {
        frontCamera = ! frontCamera;
        mTXCameraRecord.switchCamera(frontCamera);
    }

    @Override
    public void recover() {
        if (mTXCameraRecord != null) {
            mTXCameraRecord.getPartsManager().deleteAllParts();
        }
        mView.setRecordTime(0);
        mView.onRecordReset();
    }

    @Override
    public void onRecordEvent(int i, Bundle bundle) {
        TXCLog.d("RecordEvent", "onRecordEvent event id = " + i);
        if (i == TXRecordCommon.EVT_ID_PAUSE) {
//            mRecordProgressView.clipComplete();
            Log.e("RecordEvent","暂停录制");
            TTUCGRecodeHelper.getInstance().videoPauseMake.add(mTXCameraRecord.getPartsManager().getDuration());
            if (mPause) {
                mView.onRecordPause();
            }
            mView.onProgressClip();
        } else if (i == TXRecordCommon.EVT_CAMERA_CANNOT_USE) {
            Toast.makeText(mView.getContext(), "摄像头打开失败，请检查权限", Toast.LENGTH_SHORT).show();
        } else if (i == TXRecordCommon.EVT_MIC_CANNOT_USE) {
            Toast.makeText(mView.getContext(), "麦克风打开失败，请检查权限", Toast.LENGTH_SHORT).show();
        } else if (i == TXRecordCommon.EVT_ID_RESUME) {
            Log.e("RecordEvent","继续录制");
//            mView.onRecording();
        }
    }

    @Override
    public void onRecordProgress(long l) {
        TXCLog.i("RecordProgress", "onRecordProgress, mRecordProgressView = " + l);
        mEnableStop = true;
        mView.recordProgress(l);
    }

    private TXRecordCommon.TXRecordResult mTXRecordResult;

    @Override
    public void onRecordComplete(TXRecordCommon.TXRecordResult txRecordResult) {
        mTXRecordResult  = txRecordResult;
        mView.onRecordPause();
        LogUtils.e("RecordComplete", "onRecordComplete, result retCode = " + txRecordResult.retCode + ", descMsg = " + txRecordResult.descMsg + ", videoPath = " + txRecordResult.videoPath + ", coverPath = " + txRecordResult.coverPath);
        if (mTXRecordResult.retCode < 0) {
            mRecording = false;
            if (mTXCameraRecord != null) {
                mView.setRecordTime(mTXCameraRecord.getPartsManager().getDuration() / 1000);
            }
//            Toast.makeText(mView.getContext().getApplicationContext(), "录制失败，原因：" + mTXRecordResult.descMsg, Toast.LENGTH_SHORT).show();
            mView.recordCompleteError();
        } else {
//            if (mTXCameraRecord != null) {
//                mTXCameraRecord.getPartsManager().deleteAllParts();
//            }
            Log.e("record","录制成功");
            mPause = true;
            if (TTUCGRecodeHelper.getInstance().videoPauseMake.size()>0){
                if (mTXCameraRecord!=null && mTXCameraRecord.getPartsManager()!=null && TTUCGRecodeHelper.getInstance().videoPauseMake.get(0) != mTXCameraRecord.getPartsManager().getDuration()) {
                    TTUCGRecodeHelper.getInstance().videoPauseMake.add(mTXCameraRecord.getPartsManager().getDuration());
                }
            }
            if (mView!=null) {
                mView.recordComplete(txRecordResult);
            }
        }
    }

    private void deleteLastPart() {
        if (mRecording && !mPause) {
            return;
        }
        mView.progressDelLast();
        mTXCameraRecord.getPartsManager().deleteLastPart();
        mView.setRecordTime(mTXCameraRecord.getPartsManager().getDuration() / 1000);
//            mProgressTime.setText(String.format(Locale.CHINA, "00:%02d", timeSecond));
            if (mTXCameraRecord.getPartsManager().getPartsPathList().size() == 0) {
                //没有录制视频
                mView.onRecordReset();
            }
        }



    @Override
    public void releaseRecord() {
//        Disposable disposable = Observable.fromCallable(new Callable<Boolean>() {
//            @Override
//            public Boolean call() throws Exception {
                if (mTXCameraRecord != null) {
//            mTXCameraRecord.stopBGM();
                    mTXCameraRecord.stopCameraPreview();
//            mTXCameraRecord.getPartsManager().deleteAllParts();
                    mTXCameraRecord.setVideoRecordListener(null);
                    mTXCameraRecord.release();
                    mTXCameraRecord = null;
                    mStartPreview = false;
                }
                abandonAudioFocus();
//                return true;
//            }
//        }).subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(new Consumer<Boolean>() {
//                    @Override
//                    public void accept(Boolean aBoolean) throws Exception {
                        if (getView() != null)
                            getView().progressRest();
//                    }
//                });
//        disposables.add(disposable);
    }

    @Override
    public void backPressed() {
        if (!mRecording) {
//            releaseRecord();
            if (getView()!=null) {
                getView().showCloseDialog();
            }
            return;
        }
        if (mPause) {
            if (getView()!=null) {
                getView().showCloseDialog();
            }
        } else {
            pauseRecord();
        }
    }

    @Override
    public void back() {
        if (mTXCameraRecord != null) {
            mTXCameraRecord.getPartsManager().deleteAllParts();
        }
        TTUCGRecodeHelper.getInstance().clear();
        releaseRecord();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (disposables!=null)
        disposables.dispose();
    }
}
