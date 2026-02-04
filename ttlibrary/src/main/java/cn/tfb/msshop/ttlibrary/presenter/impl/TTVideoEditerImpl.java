package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.mvp.base.presenter.BasePresenterImpl;
import com.tencent.liteav.basic.log.TXCLog;
import com.tencent.ugc.TXRecordCommon;
import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;
import com.tencent.ugc.TXVideoInfoReader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.common.utils.FileUtils;
import cn.tfb.msshop.ttlibrary.entity.FilterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTEditerPersenter2;
import cn.tfb.msshop.ttlibrary.ugccommon.PlayState;
import cn.tfb.msshop.ttlibrary.ugccommon.TCEditerUtil;
import cn.tfb.msshop.ttlibrary.videoediter.TCVideoEditerWrapper;
import cn.tfb.msshop.ttlibrary.videoediter.bubble.TCBubbleViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.common.TCConfirmDialog;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.layer.TCLayerViewGroup;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfo;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import cn.tfb.msshop.ttlibrary.videoediter.paster.view.PasterOperationView;
import cn.tfb.msshop.ttlibrary.videoediter.paster.view.TCPasterOperationViewFactory;
import cn.tfb.msshop.ttlibrary.view.ITTVideoEditerView2;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

public class TTVideoEditerImpl extends BasePresenterImpl<ITTVideoEditerView2> implements ITTEditerPersenter2, TCVideoEditerWrapper.TXVideoPreviewListenerWrapper, TXVideoEditer.TXVideoGenerateListener {

    private TXVideoEditer mTXVideoEditer;                       // SDK接口类
    private TCVideoEditerWrapper wrapper;                       //SDK辅助类
    private String mInVideoPath;                                // 编辑的视频源路径
    private String mCoverPath;                                  //视频封面地址
    private int mVideoResolution = -1;                          // 视频分辨率相关（从录制过来的这个参数才有效） -1说明不是从录制过来的
    private TTConstant.VideoFrom videoFrom;                                           //来源
    private int mCustomBitrate = -1;                            //比特率
    private List<String> picList;                               //图片合成列表

    private static ArrayList<Bitmap> bitmapList;
    private long mVideoDuration;                                //视频时长

    private long mPreviewAtTime;                                //移动后开始播放的时间节点

    private int mCurrentState = PlayState.STATE_NONE;           //视频播放状态

    private boolean isAutoPlay = true;

    private boolean isEditer = false;

    private boolean isSetBgm = false;

    private boolean isCutter = false;

    private String mVideoOutputPath;                            //生成视频的位置

    private boolean hasLoadThumbnail = false;

    private CompositeDisposable disposables;

    private long previewTime;       //视频当前停留位置


    public TTVideoEditerImpl(ITTVideoEditerView2 view) {
        super(view);
        disposables = new CompositeDisposable();
    }

    /**
     * 编辑新视频调用
     * @param videoFrom
     * @param mResolution
     * @param mBitrate
     * @param videoPath
     * @param coverPath
     * @param picList
     */
    public void init(TTConstant.VideoFrom videoFrom, int mResolution, int mBitrate, String videoPath, String coverPath, List<String> picList) {
        this.videoFrom = videoFrom;
        this.mVideoResolution = mResolution;
        this.mCustomBitrate = mBitrate;
        this.mInVideoPath = videoPath;
        this.mCoverPath = coverPath;
        this.picList = picList;

        if (getView()!=null)
            getView().showLoadDialog("视频处理中...");

        hasLoadThumbnail = false;
        wrapper = TCVideoEditerWrapper.getInstance();
        clearData();
        mTXVideoEditer = new TXVideoEditer(getView().getContext());
        wrapper.setEditer(mTXVideoEditer);
        wrapper.setVideoData(this.videoFrom,this.mInVideoPath,this.mCoverPath,this.mVideoResolution,this.mCustomBitrate,this.picList);
        wrapper.addTXVideoPreviewListenerWrapper(this);

        if (videoFrom == TTConstant.VideoFrom.IMG_LIST||videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG) {
            if (picList == null || picList.size() == 0) {
                if (getView() != null)
                    getView().showToast("图片不可为空");
                return;
            }
            picListToVideo();
        } else {
            preprocess();
        }
    }

    /**
     * 有缓存数据的时候调用
     */
    public void init(){
        hasLoadThumbnail = true;
        wrapper = TCVideoEditerWrapper.getInstance();
        wrapper.addTXVideoPreviewListenerWrapper(this);
        mTXVideoEditer = TCVideoEditerWrapper.getInstance().getEditer();

        videoFrom = wrapper.getVideoFrom();
        mVideoResolution = wrapper.getVideoResolution();
        mCustomBitrate = wrapper.getCustomBitrate();
        mInVideoPath = wrapper.getInVideoPath();
        mCoverPath = wrapper.getCoverPath();
        picList = wrapper.getPicList();

        if (videoFrom == TTConstant.VideoFrom.IMG_LIST||videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG) {
            if (picList == null || picList.size() == 0) {
                if (getView() != null)
                    getView().showToast("图片不可为空");
                return;
            }
        }
        initPlayerLayout();

        if (getView() != null) {
            getView().onThumbnail(wrapper.getAllThumbnails());
            getView().setCutterViewData(wrapper.getTXVideoInfo().duration, wrapper.getAllThumbnails().size(), wrapper.getCutterStartTime(), wrapper.getCutterEndTime());
        }
    }

    /**     --------------------------------------预处理相关-------------------------------*/

    /**
     * 准备预处理视频
     */
    public void preprocess() {
        Log.e("editer","开始预处理视频");
        final int ret = mTXVideoEditer.setVideoPath(mInVideoPath);
        if (ret != 0) {
            Log.e("editer","设置视频失败:"+ret);
            if (ret == TXVideoEditConstants.ERR_SOURCE_NO_TRACK) {
                Log.e("editer","预处理失败,不支持的格式");
                processError("编辑失败,不支持的视频格式");
            } else if (ret == TXVideoEditConstants.ERR_UNSUPPORT_AUDIO_FORMAT) {
                Log.e("editer","预处理成功,不支持非单双声道视频");
                processError("编辑失败,暂不支持非单双声道的视频格式");
            }
            return;
        }

//        initPhoneListener();
        // 开始加载视频信息

        Observable<Boolean> observable = Observable.just(mInVideoPath)
                .map(new Function<String, Boolean>() {
                    @Override
                    public Boolean apply(String s) throws Exception {
                        //获取视频信息
                        TXVideoEditConstants.TXVideoInfo info = TXVideoInfoReader.getInstance().getVideoFileInfo(s);

                        if (info == null) {// error 发生错误
                            return false;
                        } else {//success 保存视频信息
                            TCVideoEditerWrapper.getInstance().setTXVideoInfo(info);
                            return true;
                        }
                    }
                });

        Consumer<Boolean> consumer = new Consumer<Boolean>() {
            @Override
            public void accept(Boolean b) throws Exception {
                if (b){
                    Log.e("editer","预处理成功");
                    initVideoEditer();
                }else{
                    Log.e("editer","预处理失败");
                    processError("编辑失败,暂不支持Android 4.3以下的系统");
                }
            }
        };

        Disposable disposable = observable.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(consumer);
        //添加到管理，统一销毁
        disposables.add(disposable);
    }

    /**
     * 获取视频信息失败或系统版本低
     */
    private void processError(String msg) {
        if (getView() != null) {
            getView().dismissLoadDialog();
            getView().processVideoError(msg);
        }
    }

    /**
     * 开始预处理视频
     */
    private void startPreprocess() {
        mTXVideoEditer.setVideoProcessListener(processListener);
        int thumbnailCount = getThumbnailCount((int) TCVideoEditerWrapper.getInstance().getTXVideoInfo().duration / 1000);

        TXVideoEditConstants.TXThumbnail thumbnail = new TXVideoEditConstants.TXThumbnail();
        thumbnail.count = 1;
        thumbnail.width = 90;
        thumbnail.height = 160;
//
        mTXVideoEditer.setThumbnail(thumbnail);
        mTXVideoEditer.setThumbnailListener(mThumbnailListener);
        mTXVideoEditer.processVideo();
    }

    private TXVideoEditer.TXThumbnailListener mThumbnailListener2 = new TXVideoEditer.TXThumbnailListener() {
        @Override
        public void onThumbnail(int index, long timeMs, Bitmap bitmap) {
            wrapper.addThumbnailBitmap(timeMs, bitmap);
            Log.e("图片", "获取到缩略图:" + timeMs);
            if (getView() != null)
                getView().onThumbnail(bitmap);
        }
    };




    private TXVideoEditer.TXVideoProcessListener processListener = new TXVideoEditer.TXVideoProcessListener() {
        @Override
        public void onProcessProgress(float v) {
            Log.e("processProgress", "预处理进度:" + v);
        }

        @Override
        public void onProcessComplete(TXVideoEditConstants.TXGenerateResult result) {
            if (result.retCode == TXVideoEditConstants.GENERATE_RESULT_OK) {
                if (getView() != null) {
                    getView().dismissLoadDialog();
                    getView().processVideoSuccess();
                }
                initVideoEditer();
//                mTXVideoEditer.stopPlay();
//                initPlayerLayout();
                Log.e("processSucess", "预处理成功");
            } else {
                Log.e("processError", "预处理错误：" + result.descMsg);
                TCConfirmDialog confirmDialog = TCConfirmDialog.newInstance("错误", result.descMsg, false, "取消", "取消");
                confirmDialog.setCancelable(false);
                confirmDialog.setOnConfirmCallback(new TCConfirmDialog.OnConfirmCallback() {
                    @Override
                    public void onSureCallback() {
                    }

                    @Override
                    public void onCancelCallback() {
                    }
                });
//                confirmDialog.show(getSupportFragmentManager(), "confirm_dialog");
            }
        }
    };

    private int getThumbnailCount(int s) {
        if (s > 30) return 30;
        else return s;
    }


    /**--------------------------------- 预处理结束 --------------------------------------------*/


    /**--------------------------------- 视频编辑  START-----------------------------------------*/

    /**
     * 初始化编辑
     */
    public void initVideoEditer() {
            mVideoDuration = wrapper.getTXVideoInfo().duration;
        Log.e("editer","视频长度："+mVideoDuration);
        if (videoFrom == TTConstant.VideoFrom.RECODE) {
            wrapper.setCutterStartTime(0, mVideoDuration);
        }else{
            int maxTime = ((videoFrom == TTConstant.VideoFrom.SEND_GIFT_IMG || videoFrom == TTConstant.VideoFrom.SEND_GIFT_VIDEO)?TTConstant.MAX_RECORD_GIFT_VIDEO_TIME:TTConstant.MAX_RECORD_TIME);
            if (mVideoDuration >= maxTime) {
                wrapper.setCutterStartTime(0, maxTime);
            } else {
                wrapper.setCutterStartTime(0, mVideoDuration);
            }
        }
        initPlayerLayout();

        if (getView()!=null) getView().dismissLoadDialog();

        int thumbnailCount = getCount((int) (wrapper.getTXVideoInfo().duration / 1000));
        if (wrapper.getAllThumbnails() == null || wrapper.getAllThumbnails().size() < 1) {
//            startPreprocess();
            if (getView() != null) {
                getView().setCutterViewData(wrapper.getTXVideoInfo().duration, thumbnailCount, wrapper.getCutterStartTime(), wrapper.getCutterEndTime());
            }
//            if (videoFrom != 1) {
                if (!hasLoadThumbnail) {
                    mTXVideoEditer.getThumbnail(thumbnailCount, 90, 160, false, mThumbnailListener);
                }
//            }else{
//                mTXVideoEditer.getThumbnail(1,90,160,false,mThumbnailListener);
//            }
        } else {
            if (getView() != null) {
                getView().onThumbnail(wrapper.getAllThumbnails());
                getView().setCutterViewData(wrapper.getTXVideoInfo().duration, wrapper.getAllThumbnails().size(), wrapper.getCutterStartTime(), wrapper.getCutterEndTime());
            }
        }
        if (getView() != null) {
            getView().showCutterMsg(getCutterStartTime(), getCutterEndTime());
        }
    }

    /**
     * 设置合成图片
     */
    private void picListToVideo(){
        Observable<TXVideoEditConstants.TXVideoInfo> ob = Observable.just(picList)
                .map(new Function<List<String>, TXVideoEditConstants.TXVideoInfo>() {
                    @Override
                    public TXVideoEditConstants.TXVideoInfo apply(List<String> strings) {
                        try {
                            decodeFileToBitmap(strings);
                            int result = mTXVideoEditer.setPictureList(bitmapList, 20);
                            if (result == TXVideoEditConstants.PICTURE_TRANSITION_FAILED) {
                                return null;
                            }
                            // 注意：
                            // 1、接口调用顺序：setPictureList在前，setPicTransferType在后，必须顺序调用
                            // 1、图片转视频的时长需要设置转场类型后获取，因为不同的转场类型时长会不一样
                            // 2、宽高信息sdk内部会处理成9：16比例，上层只有在加片尾水印的时候算归一化坐标用到，所以这里可以设置成720P（720 * 1280）或者540P（540 * 960）来计算。注意最终视频的分辨率是按照生成时传的参数决定的。
                            // （5.0以前版本是按照第一张图片的宽高来决定最终的宽高，导致的问题是如果第一张图片有一边比较短，后面的图片会以最短边等比例缩放，显示出来就小了）
                            long duration = mTXVideoEditer.setPictureTransition(TXVideoEditConstants.TX_TRANSITION_TYPE_LEFT_RIGHT_SLIPPING);
                            TXVideoEditConstants.TXVideoInfo txVideoInfo = new TXVideoEditConstants.TXVideoInfo();
                            txVideoInfo.duration = duration;
                            txVideoInfo.width = 720;
                            txVideoInfo.height = 1280;
                            txVideoInfo.bitrate = TTConstant.SAVE_VIDEO_BITRATE;
                            return txVideoInfo;
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                        return new TXVideoEditConstants.TXVideoInfo();
                    }
                });

        Consumer<TXVideoEditConstants.TXVideoInfo> consumer = new Consumer<TXVideoEditConstants.TXVideoInfo>() {
            @Override
            public void accept(TXVideoEditConstants.TXVideoInfo txVideoInfo) throws Exception {
                if (txVideoInfo == null||txVideoInfo.duration == 0){
                    if (getView()!=null) {
                        getView().processVideoError("图片设置异常，结束编辑");
                    }
                }else{
                    if (wrapper!=null) {
                        wrapper.setTXVideoInfo(txVideoInfo);
                        initVideoEditer();
                    }
                }
            }
        };

        Disposable dis = ob.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(consumer);

        disposables.add(dis);
    }


    private TXVideoEditer.TXThumbnailListener mThumbnailListener = new TXVideoEditer.TXThumbnailListener() {
        @Override
        public void onThumbnail(int index, long timeMs, Bitmap bitmap) {
            wrapper.addThumbnailBitmap(timeMs, bitmap);
            Log.e("图片", "获取到缩略图:" + timeMs);
            if (getView() != null)
                getView().onThumbnail(bitmap);
        }
    };

    public List<Bitmap> getAllThumbnai(){
        return wrapper.getAllThumbnails();
    }

    /**
     * 视频缩略图张数
     *
     * @param s
     * @return
     */
    private int getCount(int s) {
        if (s > 30) return 30;
        else return s;
    }

    /**
     * 处理图片
     *
     * @param picPathList
     */
    private void decodeFileToBitmap(List<String> picPathList) {
        try {
            if (picPathList == null) {
                return;
            }
            bitmapList = new ArrayList<>();
            for (int i = 0; i < picPathList.size(); i++) {
                String filePath = picPathList.get(i);
                Bitmap bitmap = TCEditerUtil.decodeSampledBitmapFromFile(filePath, 720, 1280);
                bitmapList.add(bitmap);

                wrapper.addThumbnailBitmap(0, bitmap);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 初始化预览参数
     */
    private void initPlayerLayout() {
        Log.e("editer","开始预览视频");
        TXVideoEditConstants.TXPreviewParam param = new TXVideoEditConstants.TXPreviewParam();
        if (getView() != null)
            param.videoView = getView().showPlayerLayout();
        param.renderMode = TXVideoEditConstants.PREVIEW_RENDER_MODE_FILL_EDGE;
        mTXVideoEditer.initWithPreview(param);
        if (wrapper.getFilterInfo()!=null) {
            mTXVideoEditer.setFilter(decodeResource(getView().getContext().getResources(), wrapper.getFilterInfo().filterImgRes));
            mTXVideoEditer.setSpecialRatio(wrapper.getFilterInfo().defLevel / 10f);
        }
        startPlay(wrapper.getCutterStartTime(), wrapper.getCutterEndTime());
        recoverFromManager();
    }


    public void setVideoCutter(long startTime, long endTime) {
        isEditer = true;
        wrapper.setCutterStartTime(startTime, endTime);
    }

    public long getCutterStartTime() {
        return wrapper.getCutterStartTime();
    }

    public long getCutterEndTime() {
        return wrapper.getCutterEndTime();
    }

    /**
     * 视频播放回调
     *
     * @param time
     */
    @Override
    public void onPreviewProgressWrapper(int time) {
        previewTime = time;
        if (time == 0 || getView() != null)
            getView().dismissLoadDialog();
// 视频的进度回调是异步的，如果不是处于播放状态，那么无需修改进度
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            if (getView() != null) getView().videoPlayProgress(time);
        }
//        Log.e("播放进度","time:"+time);
    }

    /**
     * 视频播放结束
     */
    @Override
    public void onPreviewFinishedWrapper() {
//        TXCLog.d(TAG, "---------------onPreviewFinished-----------------");
//        isPreviewFinish = true;
        // 如果是在单帧预览条件下结束的，不要开始播放
        if (getView() != null) getView().videoPlayProgress(wrapper.getCutterEndTime());
        if (mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            return;
        }
        stopPlay();
//        if ((mMotionFragment != null && mMotionFragment.isAdded() && !mMotionFragment.isHidden()) ||
//                (mTimeFragment != null && mTimeFragment.isAdded() && !mTimeFragment.isHidden())) {
//            // 处于动态滤镜或者时间特效界面,忽略 不做任何操作
//        } else {
//            // 如果当前不是动态滤镜界面或者时间特效界面，那么会自动开始重复播放;
        startPlay(wrapper.getCutterStartTime(), wrapper.getCutterEndTime());
//        }
    }


    /**--------------------------  视频编辑 END ---------------------------- */

    /** -------------------------  视频控制 -------------------------------- */

    /**
     * 调用mTXVideoEditer.previewAtTime后，需要记录当前时间，下次播放时从当前时间开始
     * x
     *
     * @param timeMs
     */
    public void previewAtTime(long timeMs) {
        if (mTXVideoEditer == null) return;
        pausePlay(false);
//        isPreviewFinish = false;
        mTXVideoEditer.previewAtTime(timeMs);
        mPreviewAtTime = timeMs;
        mCurrentState = PlayState.STATE_PREVIEW_AT_TIME;
    }

    /**
     * 给子Fragment调用 （子Fragment不在意Activity中对于播放器的生命周期）
     */
    public void restartPlay() {
        stopPlay();
        startPlay(wrapper.getCutterStartTime(), wrapper.getCutterEndTime());
    }

    public void startPlay(long startTime, long endTime) {
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP || mCurrentState == PlayState.STATE_PREVIEW_AT_TIME) {
            mTXVideoEditer.startPlayFromTime(startTime, endTime);
            mCurrentState = PlayState.STATE_PLAY;
//            isPreviewFinish = false;
            if (getView() != null) {
                getView().videoPlayProgress(startTime);
                getView().setIsPlaying(true);
            }
        }
    }

    public void resumePlay() {
        if (mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.resumePlay();
            mCurrentState = PlayState.STATE_RESUME;
            if (getView() != null) getView().setIsPlaying(true);
        }
    }

    public void pausePlay(Boolean isAutoPlay) {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) {
            this.isAutoPlay = isAutoPlay;
            mTXVideoEditer.pausePlay();
            mCurrentState = PlayState.STATE_PAUSE;
            if (getView() != null) getView().setIsPlaying(false);
        }
    }

    public void stopPlay() {
        if (mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY ||
                mCurrentState == PlayState.STATE_PREVIEW_AT_TIME || mCurrentState == PlayState.STATE_PAUSE) {
            mTXVideoEditer.stopPlay();
            mCurrentState = PlayState.STATE_STOP;
            if (getView() != null) getView().setIsPlaying(false);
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
        if (mCurrentState == PlayState.STATE_NONE || mCurrentState == PlayState.STATE_STOP) {
            startPlay(getCutterStartTime(), getCutterEndTime());
        } else if ((mCurrentState == PlayState.STATE_RESUME || mCurrentState == PlayState.STATE_PLAY) && !isMotionFilter) {
            pausePlay(false);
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

    public long getPreviewTime(){
        return previewTime;
    }

    /** -------------------------  视频控制 END ----------------------------- */


    /** -------------------------  视频美颜相关 START ------------------------- */

    /**
     * 设置滤镜
     */
    public void setFilter(FilterInfo info){
        if (mTXVideoEditer!=null) {
            mTXVideoEditer.setFilter(decodeResource(getView().getContext().getResources(), info == null?0:info.filterImgRes));
            mTXVideoEditer.setSpecialRatio(info == null?0:(info.defLevel / 10f));
            wrapper.setFilterInfo(info);
        }
    }

    private Bitmap decodeResource(Resources resources, int id) {
        if (id == 0) return null;
        TypedValue value = new TypedValue();
        resources.openRawResource(id, value);
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inTargetDensity = value.density;
        return BitmapFactory.decodeResource(resources, id, opts);
    }


    public void addPasterListVideo(TCLayerViewGroup pasterLayout) {
        List<TXVideoEditConstants.TXAnimatedPaster> animatedPasterList = new ArrayList<>();
        List<TXVideoEditConstants.TXPaster> pasterList = new ArrayList<>();
        if (pasterLayout !=null) {
            for (int i = 0; i < pasterLayout.getChildCount(); i++) {
                PasterOperationView view = (PasterOperationView) pasterLayout.getOperationView(i);
                TXVideoEditConstants.TXRect rect = new TXVideoEditConstants.TXRect();
                rect.x = view.getImageX();
                rect.y = view.getImageY();
                rect.width = view.getImageWidth();

                int childType = view.getChildType();
                if (childType == PasterOperationView.TYPE_CHILD_VIEW_ANIMATED_PASTER) {
                    TXVideoEditConstants.TXAnimatedPaster txAnimatedPaster = new TXVideoEditConstants.TXAnimatedPaster();
//                txAnimatedPaster.animatedPasterPathFolder = mAnimatedPasterSDcardFolder + view.getPasterName() + File.separator;
                    txAnimatedPaster.startTime = view.getStartTime();
                    txAnimatedPaster.endTime = view.getEndTime();
                    txAnimatedPaster.frame = rect;
                    txAnimatedPaster.rotation = view.getImageRotate();
                    animatedPasterList.add(txAnimatedPaster);
                } else if (childType == PasterOperationView.TYPE_CHILD_VIEW_PASTER) {
                    TXVideoEditConstants.TXPaster txPaster = new TXVideoEditConstants.TXPaster();
                    txPaster.pasterImage = view.getRotateBitmap();
                    txPaster.startTime = view.getStartTime();
                    txPaster.endTime = view.getEndTime();
                    txPaster.frame = rect;
                    pasterList.add(txPaster);
                }
            }
        }
        mTXVideoEditer.setAnimatedPasterList(animatedPasterList);
        mTXVideoEditer.setPasterList(pasterList);
    }



    /** -------------------------  视频美颜相关 END ------------------------- */


    /**
     * -------------------------  配乐相关 START -----------------------------
     */
    /**
     * 设置配乐
     * @param bgmPath
     */
    public void setVideoBgm(String bgmPath) {
        int bgmDuration = 0;
        if (TextUtils.isEmpty(bgmPath)) {
            return;
        }
        int result = mTXVideoEditer.setBGM(bgmPath);
        if (result != 0) {
            getView().toast("添加背景音乐视频，仅支持MP3或M4A格式");
            return;
        }
        isEditer = true;
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(bgmPath);
            mediaPlayer.prepare();
            bgmDuration = mediaPlayer.getDuration();
            Log.e("addBgm", "bgmDuration:" + bgmDuration);
            mediaPlayer.release();
        } catch (IOException e) {
            e.printStackTrace();
        }
        mTXVideoEditer.setBGMStartTime(0, bgmDuration);
        mTXVideoEditer.setBGMAtVideoTime(getCutterStartTime());

        setBgmVol(getView().getBgmVol()/100f);
        setMicVol(getView().getVideoVol()/100f);
        restartPlay();
    }

    /**
     * 设置背景音乐大小
     * @param volume
     */
    public void setBgmVol(float volume) {
        isEditer = true;
        mTXVideoEditer.setBGMVolume(volume);
        wrapper.setBgmVol(volume);
    }

    /**
     * 设置视频原声大小
     * @param volume
     */
    public void setMicVol(float volume) {
        isEditer = true;
        mTXVideoEditer.setVideoVolume(volume);
        wrapper.setVoiceVol(volume);
    }

    /** ------------------------- 配乐相关 END --------------------------------*/


    /**
     * ------------------------- 生成视频 START ------------------------------
     */

    public void generateVideo() {
        Disposable dis = Observable.fromCallable(new Callable<Boolean>() {
            @Override
            public Boolean call() throws Exception {
                mTXVideoEditer.stopPlay();
                mTXVideoEditer.cancel(); // 注意：生成时，停止输出缩略图
                mCurrentState = PlayState.STATE_STOP;
                return true;
            }
        }).observeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean aBoolean) throws Exception {
                        if (getView() != null) getView().setIsPlaying(false);
                        mVideoOutputPath = generateVideoPath();
                        mTXVideoEditer.setCutFromTime(getCutterStartTime(), getCutterEndTime());

                        isEditer = true;
                        // 添加片尾水印
//        addTailWaterMark();

                        getView().showLoadDialog("视频处理中...");

                        // 处于生成状态
                        mCurrentState = PlayState.STATE_GENERATE;
                        mTXVideoEditer.setVideoGenerateListener(TTVideoEditerImpl.this);

                        if (videoFrom != TTConstant.VideoFrom.IMG_LIST && videoFrom != TTConstant.VideoFrom.SEND_GIFT_IMG) {
                            int bitrate = wrapper.getTXVideoInfo().bitrate;
                            if (bitrate>= TTConstant.SAVE_VIDEO_BITRATE){
                                bitrate = TTConstant.SAVE_VIDEO_BITRATE;
                            }
//                            else if (bitrate*2< TTConstant.SAVE_VIDEO_BITRATE){
//                                bitrate = bitrate*2;
//                            }
                            mTXVideoEditer.setVideoBitrate(bitrate);
                        }

//                        if (mCustomBitrate != 0) { // 是否自定义码率
//                            mTXVideoEditer.setVideoBitrate(mCustomBitrate);
//                        }
                        
                        if (videoFrom == TTConstant.VideoFrom.VIDEO_LIST || videoFrom == TTConstant.VideoFrom.CLOUD_VIDEO || videoFrom == TTConstant.VideoFrom.CLOUD_VIDEO || videoFrom == TTConstant.VideoFrom.SEND_GIFT_VIDEO){
                            int resolution;
                            if (wrapper.getTXVideoInfo().width<=360 && wrapper.getTXVideoInfo().height<=480){
                                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_360P;
                            }else if (wrapper.getTXVideoInfo().width<=480 && wrapper.getTXVideoInfo().height<=640){
                                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_480P;
                            }else if (wrapper.getTXVideoInfo().width<=540 && wrapper.getTXVideoInfo().height<=960){
                                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_540P;
                            }else{
                                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_720P;
                            }

                            mTXVideoEditer.generateVideo(resolution, mVideoOutputPath);
                            return;
                        }
//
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
                });

        if (disposables != null)
            disposables.add(dis);
    }


    @Override
    public void onGenerateProgress(float v) {
        //生成进度
    }

    @Override
    public void onGenerateComplete(TXVideoEditConstants.TXGenerateResult result) {

        if (result.retCode == TXVideoEditConstants.GENERATE_RESULT_OK) {
            if (getView() != null) getView().onGenerateVideoSuccess();
            if (!TextUtils.isEmpty(mCoverPath)) {
                File coverFile = new File(mCoverPath);
                if (coverFile.exists()) {
//                    startPreviewActivity( mCoverPath,isEditer);
                    if (getView() != null)
                        getView().goToPublish(mVideoOutputPath, mCoverPath, isEditer);
                } else {
                    getVideoThumb(mVideoOutputPath);
                }
            } else {
                // 生成成功
                getVideoThumb(mVideoOutputPath);
            }
        } else {
            if (getView() != null) {
                getView().onGenerateVideoError(result.descMsg);
            }
        }
        mCurrentState = PlayState.STATE_NONE;
    }

    public void stopGenerate() {
        if (mCurrentState == PlayState.STATE_GENERATE) {
            if (getView() != null) getView().toast("取消生成视频");
            mCurrentState = PlayState.STATE_NONE;
            if (mTXVideoEditer != null) {
                mTXVideoEditer.cancel();
            }
        }
    }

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

    /**
     * 视频封面图
     * @param path
     */
    private void getVideoThumb(String path) {
        Disposable observable = Observable.just(path)
                .map(new Function<String, String>() {
                    @Override
                    public String apply(String s) {
                        FileOutputStream fos;
                        File outputVideo = new File(s);
                        if (!outputVideo.exists())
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
                        String fileName = mediaFileName + "_thumbnail" + ".jpg";
                        File coverFile = new File(appDir, fileName);
                        try {
                            Bitmap bitmap = TXVideoInfoReader.getInstance().getSampleImage(0, s);
                            if (bitmap == null)
                                return null;
                            fos= new FileOutputStream(coverFile);
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                            fos.flush();
                            fos.close();
                            return coverFile.getAbsolutePath();
                        }catch (Exception e){
                            e.printStackTrace();
                            return null;
                        }
                    }
                }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<String>() {
                    @Override
                    public void accept(String s){
                        wrapper.setCoverPath(s);
                        if (getView() != null) {
                            getView().goToPublish(mVideoOutputPath, s, true);
                        }
                    }
                });
        if (disposables != null)
            disposables.add(observable);

    }

    /**
     * 设置视频封面
     * @param cover
     */
    public void setVideoCover(String cover){
        this.mCoverPath = cover;
        wrapper.setCoverPath(cover);
    }

    /** ------------------------- 生成视频 END ------------------------------ */

    /**
     * -------------------------  生命周期 ---------------------------------
     */
    @Override
    public void onResume() {
        if (wrapper!=null)
        wrapper.addTXVideoPreviewListenerWrapper(this);
//        mTXVideoEditer.setThumbnailListener(null);
//        if (!mKeyguardManager.inKeyguardRestrictedInputMode()) { // 魅族此方法（mKeyguardManager.inKeyguardRestrictedInputMode()）返回true
//            playVideo(false);
//            restartPlay();
        if (isAutoPlay)
            resumePlay();
//        }
    }

    public void onPause() {
        pausePlay(true);
        // 若当前处于生成状态，离开当前activity，直接停止生成
        if (mCurrentState == PlayState.STATE_GENERATE) {
//            stopGenerate();
        }
        if (wrapper!=null)
        wrapper.removeTXVideoPreviewListenerWrapper(this);
    }

    /**
     * 清除视频编辑监听事件
     */
    public void onDestroy() {
        if (mTXVideoEditer != null) {
            stopPlay();
            mTXVideoEditer.setThumbnailListener(null);
            mTXVideoEditer.setVideoProcessListener(null);
            mTXVideoEditer.setVideoGenerateListener(null);
        }
        if (wrapper != null) {
            wrapper.removeTXVideoPreviewListenerWrapper(this);
        }
        if (disposables != null)
            disposables.dispose();
    }

    /**
     * 清理视频编辑的缓存
     */
    public void clearData() {
        //        if (mPhoneListener != null) {
//            TelephonyManager tm = (TelephonyManager) this.getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
//            tm.listen(mPhoneListener, PhoneStateListener.LISTEN_NONE);
//        }

        if (mTXVideoEditer != null) {
            stopPlay();
            mTXVideoEditer.setThumbnailListener(null);
            mTXVideoEditer.setVideoProcessListener(null);
            mTXVideoEditer.setVideoGenerateListener(null);
            //编辑完成后，销毁资源，避免影响处理下一个视频
//                if (isBack) {
            mTXVideoEditer.cancel();
            mTXVideoEditer.release();
            mTXVideoEditer = null;
//                }
        }

        if (wrapper != null) {

            if (videoFrom == TTConstant.VideoFrom.RECODE) {
                FileUtils.deleteFile(wrapper.getInVideoPath());//删掉录制生成的视频
            }
            if (!TextUtils.isEmpty(mCoverPath)){
                FileUtils.deleteFile(wrapper.getCoverPath());
            }

            wrapper.removeTXVideoPreviewListenerWrapper(this);
            // 清空保存的气泡字幕参数 （避免下一个视频混入上一个视频的气泡设定
            TCBubbleViewInfoManager.getInstance().clear();
            // 清空保存的贴纸参数
            TCPasterViewInfoManager.getInstance().clear();
            // 清除对TXVideoEditer的引用以及相关配置
            wrapper.cleaThumbnails();
            wrapper.clear();
//        }
        }
    }

    /**
     * ===========================将贴纸控件参数保存到Manager中去=================================
     * <p>
     * 将贴纸控件的相关参数保存到Manager中去，方便出去之后可以重新进来再次编辑贴纸
     */
    public void saveIntoManager() {
        TCPasterViewInfoManager manager = TCPasterViewInfoManager.getInstance();
        manager.clear();
        getView().savePasterToManager(manager);
    }

    /**
     * 将贴纸控件的相关参数从Manager中重新恢复出来，恢复贴纸编辑的场景。 以便继续编辑
     */
    private void recoverFromManager() {
        TCPasterViewInfoManager manager = TCPasterViewInfoManager.getInstance();
        if (manager.getSize()>0){
            getView().recoverPasterFromManager(manager);
        }
    }

    /**
     * -------------------------------- 生命周期 end --------------------------
     */


    /** ------------------------------- 贴纸请求网络数据 ----------------------*/


    public void getPasterList(){
        Map map = new HashMap();
        map.put("type",1);
        NetWorkRequest.getPasterList(getView().getContext(), map, new IResponseListener<ListEntity<TTVideoPasterInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoPasterInfo> entity) {
                if (entity!=null && entity.data!=null){
                    if (getView() == null) return;
                    getView().onPasterListResult(entity.data);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
            }
        });
    }



}
