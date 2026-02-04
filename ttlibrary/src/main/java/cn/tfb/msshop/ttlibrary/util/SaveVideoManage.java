package cn.tfb.msshop.ttlibrary.util;

import android.annotation.SuppressLint;
import android.app.Service;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Environment;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tencent.ugc.TXVideoEditConstants;
import com.tencent.ugc.TXVideoEditer;
import com.tencent.ugc.TXVideoInfoReader;
import com.tencent.ugc.TXVideoJoiner;

import java.io.File;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.videoediter.paster.TCPasterViewInfoManager;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Consumer;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;

/**
 * @author AJY
 * @date 2019/7/19
 * @description
 */
public class SaveVideoManage implements TXVideoEditer.TXVideoGenerateListener {

    public static final int TYPE_DOWNLOAD = 1;
    public static final int TYPE_PUBLISH = 2;


    private static AtomicBoolean isCancel;
    private TXVideoEditer mTXVideoEditer;
    private String savePath;
    private TXVideoInfoReader reader;
    private TXVideoEditConstants.TXVideoInfo afterVideoInfo;
    private TXVideoEditConstants.TXVideoInfo videoInfo;
    private TXVideoEditConstants.TXVideoInfo endMarkVideoInfo;
    private String videoPath;
    private String afterVideoPath;

    private String homeTownNUm;
    private String city;
    private String town;

    private int type;


    private static class Holder{
        static SaveVideoManage instant = new SaveVideoManage();
    }

    public static SaveVideoManage getInstant(){return Holder.instant;}


    private SaveVideoManage(){ }

    @SuppressLint("SimpleDateFormat")
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");

    private boolean isVertical = true;

    private FrameLayout videoLayout;

    private boolean isSetAnim = false;

    private int level = 1;//视频速度  1正常  2快速  3极快

    private CompositeDisposable disposable;

    public void init(String path,int type,int speedLevel,FrameLayout videoLayout,String homeTownNUm,String city,String town,OnSaveVideoListener onSaveVideoListener){
        videoPath = path;
        this.type = type;
        this.level = speedLevel;
        this.videoLayout = videoLayout;
        this.homeTownNUm = homeTownNUm;
        this.city = city;
        this.town = town;
        this.isSetAnim = false;
        reader = TXVideoInfoReader.getInstance();
        disposable = new CompositeDisposable();
        this.onSaveVideoListener = onSaveVideoListener;
        initPhoneListener();
        addEndVideo(videoPath);
    }

    @SuppressLint("CheckResult")
    private void loadVideo() {
        // 开始加载视频信息
        isCancel = new AtomicBoolean(false);
        //sourcePath为视频源路径
        Disposable dis = Observable.fromCallable(new Callable<TXVideoEditConstants.TXVideoInfo>() {
            @Override
            public TXVideoEditConstants.TXVideoInfo call() {
                return reader.getVideoFileInfo(afterVideoPath);
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<TXVideoEditConstants.TXVideoInfo>() {
                    @Override
                    public void accept(TXVideoEditConstants.TXVideoInfo txVideoInfo) throws Exception {
                        if (txVideoInfo != null) {
                            afterVideoInfo = txVideoInfo;
                            initVideo();
                        } else {
                            FileUtils.del(afterVideoPath);
                            if (onSaveVideoListener!=null) {
                                onSaveVideoListener.onSaveFail();
                                clearData();
                            }
                        }
                    }
                });
        if (disposable!=null)
            disposable.add(dis);
    }

    private void initVideo() {
        isVertical = afterVideoInfo.width <= afterVideoInfo.height;
        mTXVideoEditer = new TXVideoEditer(TTConfig.getApplication());
        mTXVideoEditer.setVideoPath(afterVideoPath);
        initPlayLayout();
    }

    private void initPlayLayout() {
        videoLayout.setAlpha(0);
        TXVideoEditConstants.TXPreviewParam param = new TXVideoEditConstants.TXPreviewParam();
        param.videoView = videoLayout;
//        param.videoView = null;
        param.renderMode = TXVideoEditConstants.PREVIEW_RENDER_MODE_FILL_EDGE;
        mTXVideoEditer.initWithPreview(param);
        mTXVideoEditer.setTXVideoPreviewListener(new TXVideoEditer.TXVideoPreviewListener() {
            @Override
            public void onPreviewProgress(int i) {
                mTXVideoEditer.stopPlay();

                if (!isSetAnim) {
                    isSetAnim = true;
                    Log.e("开始添加水印", "开始");
                    videoLayout.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            addAnimWaterMark();
                        }
                    }, 200);
                }
            }

            @Override
            public void onPreviewFinished() {

            }
        });
        mTXVideoEditer.setVideoVolume(0);
        mTXVideoEditer.startPlayFromTime(0, afterVideoInfo.duration);
    }

    private void startSave() {
        mTXVideoEditer.setVideoGenerateListener(this);
        savePath = generateafterVideoPath();
        mTXVideoEditer.setVideoVolume(1);
        TXVideoEditConstants.TXSpeed speed = new TXVideoEditConstants.TXSpeed();
        speed.startTime = 0;
        speed.endTime = afterVideoInfo.duration;

        if (level == 1){
            speed.speedLevel = TXVideoEditConstants.SPEED_LEVEL_NORMAL;
        }else if (level == 2){
            speed.speedLevel = TXVideoEditConstants.SPEED_LEVEL_FAST;
        }else if (level == 3){
            speed.speedLevel = TXVideoEditConstants.SPEED_LEVEL_FASTEST;
        }
        Log.e("TTVideoSpeed","level:"+level+"  speed:"+speed.speedLevel);
        List<TXVideoEditConstants.TXSpeed> list = new ArrayList<>();
        list.add(speed);
        mTXVideoEditer.setSpeedList(list);
        int bitrate = afterVideoInfo.bitrate;
        if (bitrate>TTConstant.SAVE_VIDEO_BITRATE){
            bitrate = TTConstant.SAVE_VIDEO_BITRATE;
        }
        mTXVideoEditer.setVideoBitrate(bitrate);
        int resolution;
        if (isVertical) {
            if (afterVideoInfo.width<480){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_360P;
            }else if (afterVideoInfo.width<540){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_480P;
            }else if (afterVideoInfo.width<720){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_540P;
            }else{
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_720P;
            }
        }else{
            if (afterVideoInfo.width<640){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_360P;
            }else if (afterVideoInfo.width<960){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_480P;
            }else if (afterVideoInfo.width<1280){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_540P;
            }else{
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_720P;
            }
        }
        mTXVideoEditer.generateVideo(resolution, savePath);
    }

    /**
     * 生成编辑后输出视频路径
     *
     * @return
     */
    private String generateafterVideoPath() {
        String outputPath = Environment.getExternalStorageDirectory() + File.separator + "JXTT";
        File outputFolder = new File(outputPath);

        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }
        String current = String.valueOf(System.currentTimeMillis() / 1000);

        String time = sdf.format(new Date(Long.valueOf(current + "000")));
        String saveFileName = String.format("JXTT_%s.mp4", time);
        return outputPath + "/" + saveFileName;
    }

    /**
     * 添加水印
     */
    private void addWaterMark() {

        if (TextUtils.isEmpty(city) && TextUtils.isEmpty(town)) return;

        LinearLayout ll = new LinearLayout(TTConfig.getApplication());
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setGravity(Gravity.RIGHT);
        int maxWidth = 0;
        int addressHeight = 0;
        boolean isAddNum = false;

        if (!TextUtils.isEmpty(homeTownNUm) && !"null".equals(homeTownNUm)) {
            TextView t = new TextView(TTConfig.getApplication());
            t.setTextColor(Color.WHITE);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP,14);
            t.setText(String.format("家乡号：%s",homeTownNUm));
            t.setSingleLine(true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0,0,ScreenUtil.dip2px(5),0);
            t.setLayoutParams(lp);
            t.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            maxWidth = t.getMeasuredWidth();
            isAddNum = true;
            ll.addView(t);
        }

        TextView tv = new TextView(TTConfig.getApplication());
        tv.setText(String.format("%s %s", city, town));
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setBackgroundResource(R.drawable.tt_location_water_mark_bg);
        tv.setPadding(ScreenUtil.dip2px(15), ScreenUtil.dip2px(6), ScreenUtil.dip2px(15), ScreenUtil.dip2px(6));
        tv.setCompoundDrawablePadding(ScreenUtil.dip2px(8));
        Drawable drawable = TTConfig.getApplication().getResources().getDrawable(R.mipmap.tt_icon_water_mark_location);
        double zoom = (double) drawable.getIntrinsicWidth() / drawable.getIntrinsicHeight();
        int h = 42;
        int w = (int) (42 * zoom);
        drawable.setBounds(0, 0, w, h);
        tv.setCompoundDrawables(drawable, null, null, null);
        tv.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        addressHeight = tv.getMeasuredHeight();
        maxWidth = maxWidth>tv.getMeasuredWidth()?maxWidth:tv.getMeasuredWidth();
        ll.addView(tv);

        ll.setDrawingCacheEnabled(true);
        ll.measure(View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        ll.layout(0, 0, ll.getMeasuredWidth(), ll.getMeasuredHeight());
        Bitmap b = Bitmap.createBitmap(ll.getMeasuredWidth(), ll.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        ll.draw(canvas);

        //开始添加贴纸

        TXVideoEditConstants.TXRect txRect = new TXVideoEditConstants.TXRect();
        int[] videoRect = getVideoRect();

        float baseH = 0.08F;
        if (isAddNum){
            baseH = (float) ((double)b.getHeight()/addressHeight)*baseH;
        }
        float baseW = (float) ((double) b.getWidth() / b.getHeight()) * baseH;
        txRect.width = baseW*(videoRect[2]-videoRect[0]);
        // 后面根据实际图片的宽高比，计算出对应缩放后的图片的宽度：txRect.width * videoInfo.width 和高度：txRect.width * videoInfo.width / widthHeightRatio，然后计算出水印放中间时的左上角位置
        txRect.x = (1 - 0.05F - baseW)*(videoRect[2]-videoRect[0])+videoRect[0];
        txRect.y = (1 - (isVertical ? 0.02F : 0.07F) - baseH)*(videoRect[3]-videoRect[1])+videoRect[1];
//        mTXVideoEditer.setWaterMark(b, txRect);
        List<TXVideoEditConstants.TXPaster> pasterList = new ArrayList<TXVideoEditConstants.TXPaster>();
        TXVideoEditConstants.TXPaster txPaster = new TXVideoEditConstants.TXPaster();
        txPaster.pasterImage = b;
        txPaster.startTime = 0;
        txPaster.endTime = afterVideoInfo.duration-endMarkVideoInfo.duration;
        txPaster.frame = txRect;
        pasterList.add(txPaster);
        mTXVideoEditer.setPasterList(pasterList);
    }

    /**
     * 添加动态水印
     */
    private void addAnimWaterMark() {
        Disposable dis = Observable.just(TTConfig.getWaterMarkFolder())
                .map(new Function<String, Boolean>() {

                    @Override
                    public Boolean apply(String s) {

                        if (!FileUtils.compareFolderAndAssetsFolder(TTConfig.getApplication(),TTConfig.getWaterMarkFolder(),"tt_file/waterAnimated")) {
                            File file = new File(TTConfig.getWaterMarkFolder());
                            if (FileUtils.copyFile(file, "tt_file/waterAnimated")) {
                                return true;
                            } else {
                                return false;
                            }
                        }
                        return true;
                    }
                }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<Boolean>() {
                    @Override
                    public void accept(Boolean aBoolean) throws Exception {
                        if (aBoolean){
                            int[] videoRect = getVideoRect();
                            addWaterMark();
                            double zoom = ((double) videoLayout.getWidth() / 720);
                            List<TXVideoEditConstants.TXAnimatedPaster> animatedPasterList = new ArrayList<>();
                            TXVideoEditConstants.TXRect rect = new TXVideoEditConstants.TXRect();
                            rect.x = (float) (videoRect[0] + 16 * zoom);
                            rect.y = (float) (videoRect[1] + 16 * zoom);
                            rect.width = (float) (272*zoom);
                            Log.e("waterAnimated", "addPasterListVideo, adjustPasterRect, paster x y = " + rect.x + "," + rect.y + " width:" + rect.width);

                            TXVideoEditConstants.TXAnimatedPaster txAnimatedPaster = new TXVideoEditConstants.TXAnimatedPaster();
                            txAnimatedPaster.animatedPasterPathFolder = TTConfig.getWaterMarkFolder() + File.separator;
                            txAnimatedPaster.startTime = 100;
                            txAnimatedPaster.endTime = afterVideoInfo.duration-endMarkVideoInfo.duration;
                            txAnimatedPaster.frame = rect;
                            txAnimatedPaster.rotation = 0;
                            animatedPasterList.add(txAnimatedPaster);

                            mTXVideoEditer.setAnimatedPasterList(animatedPasterList);
                            startSave();
                        }else{
                            FileUtils.del(afterVideoPath);
                            if (onSaveVideoListener!=null) {
                                onSaveVideoListener.onSaveFail();
                                clearData();
                            }
                        }
                    }
                });
        disposable.add(dis);
    }


    private int[] getVideoRect() {

        int fw = videoInfo.width;//源视频
        int fh = videoInfo.height;

        int w = afterVideoInfo.width;//合成片尾后视频
        int h = afterVideoInfo.height;



        int left, top, right, bottom;

        double zoomW = videoLayout.getWidth() / (double) w;
        double zoomH = videoLayout.getHeight() / (double) h;
        double zoom;

        if (zoomW > zoomH) {
            zoom = zoomH;
        } else {
            zoom = zoomW;
        }

        w = (int) (w * zoom);
        h = (int) (h * zoom);
        left = (videoLayout.getWidth() - w) / 2;
        right = left + w;
        top = (videoLayout.getHeight() - h) / 2;
        bottom = top + h;


        double fZoomW = w/(double)fw;
        double fZoomH = h/(double)fh;
        double fZoom = fZoomW>fZoomH?fZoomH:fZoomW;

        int ow = (int) (fw*fZoom);
        int oh = (int) (fh*fZoom);

        int ol = (int) ((w-ow)/2.0)+left;
        int ot = (int) ((h-oh)/2.0)+top;
        int or = ol+ow;
        int ob = ot+oh;
        return new int[]{ol,ot,or,ob};
    }



    private void initPhoneListener() {
        //设置电话监听
        if (mPhoneListener == null) {
            mPhoneListener = new TXPhoneStateListener(this);
            TelephonyManager tm = (TelephonyManager)TTConfig.getApplication().getApplicationContext().getSystemService(Service.TELEPHONY_SERVICE);
            if (tm!=null)
                tm.listen(mPhoneListener, PhoneStateListener.LISTEN_CALL_STATE);
        }
    }

    @Override
    public void onGenerateProgress(float v) {
//        LogUtils.e("保存比例:"+v);
//        proView.setProgress((int) (67+(v/3)*100));
        if (onSaveVideoListener!=null)
            onSaveVideoListener.onSaveProgress((int) (50+(v*100)/2));
    }

    @Override
    public void onGenerateComplete(TXVideoEditConstants.TXGenerateResult result) {
        Log.e("save", result.retCode + "   " + result.descMsg);
        FileUtils.del(afterVideoPath);
//        dismiss();
        if (result.retCode == TXVideoEditConstants.GENERATE_RESULT_OK) {
            // 生成成功
            Log.e("save", "保存成功:"+savePath);
            if (onSaveVideoListener!=null) {
                onSaveVideoListener.onSaveSuccess(savePath);
                clearData();
            }
        } else {
            FileUtils.del(savePath);
            if (onSaveVideoListener!=null){
                onSaveVideoListener.onSaveFail();
                clearData();
            }
        }
    }

    @SuppressLint("DefaultLocale")
    private void addEndVideo(String path){
        Disposable ob = Observable.just(path)
                .map(new Function<String, String>() {
                    @Override
                    public String apply(String s) throws Exception {
                        TXVideoEditConstants.TXVideoInfo vInfo = reader.getVideoFileInfo(s);
                        if (vInfo == null){
                            return null;
                        }
                        videoInfo = vInfo;
                        boolean aBoolean =  vInfo.height > vInfo.width;

                        String path = "tt_file/"+ (aBoolean? TTConstant.PORTRAIT_VIDEO: TTConstant.LANDSCAPE_VIDEO);

                        File file = new File(TTConfig.getEndWaterFolder(aBoolean));
                        if (file.exists() && file.isDirectory() && file.listFiles().length > 0) {
                            if (FileUtils.getFileMD5(file).equals(FileUtils.getAsstesFileMD5(TTConfig.getApplication(),path))) {
                                endMarkVideoInfo = reader.getVideoFileInfo(file.getAbsolutePath());
                                return file.getAbsolutePath();
                            }
                        }

                        if (FileUtils.copyFile(file, path)) {
                            if (FileUtils.getFileMD5(file).equals(FileUtils.getAsstesFileMD5(TTConfig.getApplication(),path))) {
                                endMarkVideoInfo = reader.getVideoFileInfo(file.getAbsolutePath());
                                return file.getAbsolutePath();
                            }
                        }
                        return null;
                    }
                }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<String>() {
                    @Override
                    public void accept(final String s) throws Exception {
                        if (!TextUtils.isEmpty(s)){
//                            clearData();
                            videoLayout.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    startAdd(s);
                                }
                            }, 200);
                        }else{
                            if (type == TYPE_DOWNLOAD)
                                FileUtils.del(videoPath);
                            if (onSaveVideoListener!=null){
                                onSaveVideoListener.onSaveFail();
                                clearData();
                            }
                        }
                    }
                });
        disposable.add(ob);
    }

    TXVideoJoiner joiner;
    private void startAdd(final String path){
        if (joiner==null)
            joiner = new TXVideoJoiner(TTConfig.getApplication());
        joiner.setVideoPathList(Arrays.asList(videoPath,path));
        joiner.setVideoJoinerListener(new TXVideoJoiner.TXVideoJoinerListener() {
            @Override
            public void onJoinProgress(float v) {
                if (onSaveVideoListener!=null)
                    onSaveVideoListener.onSaveProgress((int) ((v*100)/2));
            }

            @Override
            public void onJoinComplete(TXVideoEditConstants.TXJoinerResult result) {
                Log.e("save",result.retCode+"   "+result.descMsg);
                if (type == TYPE_DOWNLOAD)
                    FileUtils.del(videoPath);
                if (result.retCode == TXVideoEditConstants.JOIN_RESULT_OK) {
                    // 生成成功
                    loadVideo();
                } else {
                    Log.e("join","保存出错");
                    FileUtils.del(afterVideoPath);
                    if (onSaveVideoListener!=null){
                        onSaveVideoListener.onSaveFail();
                        clearData();
                    }
                }
                if (joiner!=null) {
                    joiner.setVideoJoinerListener(null);
                    joiner.cancel();
                    joiner = null;
                }
            }
        });
        afterVideoPath = generateafterVideoPath();
        int resolution;
        isVertical = videoInfo.width <= videoInfo.height;
        if (isVertical) {
            if (videoInfo.width<480){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_360P;
            }else if (videoInfo.width<540){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_480P;
            }else if (videoInfo.width<720){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_540P;
            }else{
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_720P;
            }
        }else{
            if (videoInfo.width<640){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_360P;
            }else if (videoInfo.width<960){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_480P;
            }else if (videoInfo.width<1280){
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_540P;
            }
            else{
                resolution = TXVideoEditConstants.VIDEO_COMPRESSED_720P;
            }
        }
        joiner.joinVideo(resolution, afterVideoPath);
    }

    public void clearData() {
        disposable.dispose();
        // 清除对TXVideoEditer的引用以及相关配置
        TXVideoInfoReader.getInstance().cancel();
        TCPasterViewInfoManager.getInstance().clear();
        if (type == TYPE_DOWNLOAD)
        FileUtils.del(videoPath);
        if (afterVideoInfo != null) {
            afterVideoInfo = null;
        }
        if (mTXVideoEditer != null) {
            mTXVideoEditer.stopPlay();
            mTXVideoEditer.setVideoProcessListener(null);
            mTXVideoEditer.setVideoGenerateListener(null);
            mTXVideoEditer.cancel();
            mTXVideoEditer.release();
            mTXVideoEditer = null;
        }
        if (joiner!=null){
            joiner.setVideoJoinerListener(null);
            joiner.cancel();
            joiner = null;
        }
        savePath = null;
        reader = null;
        afterVideoInfo = null;
        videoInfo = null;
        endMarkVideoInfo = null;
        videoPath = null;
        afterVideoPath = null;
        homeTownNUm = null;
        city = null;
        town = null;
        onSaveVideoListener = null;
        mPhoneListener = null;
        isSetAnim = false;
        isVertical = true;
    }

    /**
     * 取消预处理视频
     */
    private void cancelProcessVideo() {
//        if (!mGenerateSuccess) {
//            if (mWorkProgressFragment != null)
//                mWorkProgressFragment.dismiss();
        if (mTXVideoEditer != null) {
            isCancel.set(true);
            mTXVideoEditer.cancel();
            //取消后，销毁资源，避免影响处理下一个视频
            mTXVideoEditer.release();
        }
        if (onSaveVideoListener!=null) onSaveVideoListener.onSaveFail();
        clearData();
//            finish();
//        }
    }

    private TXPhoneStateListener mPhoneListener;

    static class TXPhoneStateListener extends PhoneStateListener {
        WeakReference<SaveVideoManage> presenterWeak;

        TXPhoneStateListener(SaveVideoManage presenter) {
            this.presenterWeak = new WeakReference<>(presenter);
        }

        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            super.onCallStateChanged(state, incomingNumber);
            SaveVideoManage presenter = presenterWeak.get();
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

    private OnSaveVideoListener onSaveVideoListener;

    public void setOnSaveVideoListener(OnSaveVideoListener onSaveVideoListener) {
        this.onSaveVideoListener = onSaveVideoListener;
    }

    public interface OnSaveVideoListener{
        void onSaveProgress(int progress);
        void onSaveSuccess(String path);
        void onSaveFail();
    }

}
