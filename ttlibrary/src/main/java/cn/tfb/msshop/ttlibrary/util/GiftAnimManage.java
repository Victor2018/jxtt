package cn.tfb.msshop.ttlibrary.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Message;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.google.gson.Gson;
import com.opensource.svgaplayer.SVGACallback;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.entities.SVGAAudioEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteFrameEntity;
import com.opensource.svgaplayer.utils.SVGARect;



import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.UnclaimedGiftInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.subscriber.JavaRequestSubscriber;
import io.reactivex.disposables.Disposable;

/**
 * @author AJY
 * @date 2019/8/26
 * @description
 */
public class GiftAnimManage implements SVGACallback {

    private static final int STATUS_NONE = 0;
    private static final int STATUS_PREPARED = 1;
    private static final int STATUS_PLAYING = 2;
    private static final int STATUS_PAUSE = 3;
    private static final int STATUS_STOP = 4;

    private static final int MSG_LOAD_MORE = 0X01;
    private static final int MSG_PLAY_NEXT = 0X02;

    private static final String LABEL_IMG_KEY = "hf";
    private static final String USER_LOGO_IMG_KEY = "touxiang";
    private static final String LOCATION_BG_IMG_KEY = "dizhibg";
    private static final String AIRPLANE_IMG_KEY = "fj";
    private static final String DOWN_GIFT_IMG_KEY = "img_74";

    private static final String FLY_STYLE_NORMAL = "flyAnim2.svga";
    private static final String FLY_STYLE_NEW_YEAR = "flyAnim3.svga";

    private String nowAnimFlyStyle = FLY_STYLE_NORMAL;

    private boolean changeFlyStyle = false;

    private static GiftAnimManage instant;
    private HashMap<String, SquareConfigInfo> map;
    private WeakReference<SVGAImageView> mWeak;
    private WeakReference<View> mBgWeak;

    private List<UnclaimedGiftInfo> list = new ArrayList<>();
    private MyClickListener myClickListener = new MyClickListener();
    private OnAnimStateListener animStateListener;

    private int pageNo = 1;
    private SVGAVideoEntity mSvgaEntity;
    private SVGADynamicEntity mDynamicEntity;
    private TextView tv;

    private MySimpleTarget glideTarget;
    private MySimpleTarget giftTarget;

    private  boolean oneRoundAnim = false;

    private int status = 0;
    private boolean isPause;

    @Override
    public void onPause() {
    }

    @Override
    public void onFinished() {
        if (animStateListener!=null)
            animStateListener.onAnimStop();
        if (mBgWeak!=null && mBgWeak.get()!=null){
            View view = mBgWeak.get();
            view.setOnClickListener(null);
            view.setVisibility(View.GONE);
        }
        if (mWeak ==null || mWeak.get() == null) {
            return;
        }

        if (status == STATUS_STOP) {
            status = STATUS_NONE;
            return;
        }
        if (status == STATUS_PAUSE) return;
        if (list != null && list.size() > 0) {
            if (status != STATUS_PLAYING) return;
            SquareConfigInfo info = map.get(Constant.SquareConfig.SQUARE_GIFT_PLAIN_PLAY_INTERVAL);
            int interval = (info != null && !TextUtils.isEmpty(info.keyValue)) ? Integer.parseInt(info.keyValue) : 5;
            handler.sendMessageDelayed(handler.obtainMessage(MSG_PLAY_NEXT), interval * 1000L);
        } else {
            loadGiftNextList();
        }
    }

    @Override
    public void onRepeat() {

    }

    @Override
    public void onStep(int i, double v) {

    }

    private static class holder {
        private static GiftAnimManage getInstant = new GiftAnimManage();
    }

    public static GiftAnimManage instant() {
        if (instant == null)
            instant = holder.getInstant;
        return instant;
    }

    private GiftAnimManage() {
        pageNo = 1;
    }

    public void initSvgaImageView(SVGAImageView view, View bgView, OnAnimStateListener animStateListener) {
        oneRoundAnim = true;
        if (animStateListener!=null && oneRoundAnim) {
            oneRoundAnim = false;
            animStateListener.onAnimBoutComplete();
        }
        mWeak = new WeakReference<>(view);
        mBgWeak = new WeakReference<>(bgView);
        this.animStateListener = animStateListener;
        if (myClickListener == null) myClickListener = new MyClickListener();
        myClickListener.setListenerWeak(animStateListener);
        LogUtils.eTag("giftAnim","设置值："+myClickListener);
        pageNo = 1;
    }

    /**
     * 初始化，设置动画显示、间隔等信息
     *
     * @param map
     */
    public void initSetting(HashMap<String, SquareConfigInfo> map) {
        this.map = map;
        LogUtils.eTag("giftAnim","初始化设置");
    }

    /**
     * 插入一条信息
     *
     * @param giftInfo
     */
    public void insertGiftInfo(UnclaimedGiftInfo giftInfo) {
        LogUtils.eTag("insertGift",new Gson().toJson(giftInfo));
        list.add(0, giftInfo);
    }

    /**
     * 开始
     */
    public void start() {
        LogUtils.eTag("giftAnim","开始");
        oneRoundAnim = false;
        if (animStateListener!=null) {
            animStateListener.onAnimBoutComplete();
        }
        if (mWeak ==null || mWeak.get() == null || map == null) return;
        pageNo = 1;
        SquareConfigInfo info = map.get(Constant.SquareConfig.SQUARE_GIFT_PLAIN_SWITCH);
        if (info != null && "1".equals(info.keyValue) && (TTConfig.userAccount == null || (TTConfig.userAccount.getSetAircraftAnimation() == 1))){
            LogUtils.eTag("giftAnim","请求数据");
            getGiftList();
        }
    }

    /**
     * 暂停
     */
    public void pause() {
        isPause = true;
        if (glideTarget!=null) {
            Glide.clear(glideTarget);
        }
        if (status == STATUS_PLAYING)
            status = STATUS_PAUSE;
        if (mWeak !=null && mWeak.get() != null) {
            mWeak.get().stopAnimation(true);
            mWeak.get().setCallback(null);
        }
        LogUtils.eTag("giftAnim","停止播放本次");
        stopSound();
        handler.removeCallbacksAndMessages(null);
    }

    /**
     * 继续
     */
    public void resume() {
        if (map==null) return;
        SquareConfigInfo info = map.get(Constant.SquareConfig.SQUARE_GIFT_PLAIN_SWITCH);
        if (info == null || "0".equals(info.keyValue) || !(TTConfig.userAccount == null || (TTConfig.userAccount.getSetAircraftAnimation() == 1))){
            LogUtils.eTag("giftAnim","继续播放："+new Gson().toJson(list)+"  status:"+status+"  关闭播放开关。");
            if (status == STATUS_PAUSE)
                stop();
            return;
        }
        isPause = false;
        LogUtils.eTag("giftAnim","继续播放："+new Gson().toJson(list)+"  status:"+status);
        if (status == STATUS_PAUSE) {
            if (list.size() > 0) {
                status = STATUS_PLAYING;
                if (mWeak !=null && mWeak.get() != null)
                    mWeak.get().setCallback(null);
                LogUtils.eTag("giftAnim","播放下一个："+new Gson().toJson(list));
                initAnim();
            } else {
                status =  STATUS_PREPARED;
                loadGiftNextList();
            }
        } else if (status == STATUS_PREPARED) {
            loadGiftNextList();
        } else if (status == STATUS_STOP || status == STATUS_NONE){
            LogUtils.eTag("giftAnim","继续播放：重新开始");
            start();
        }
    }

    /**
     * 停止
     */
    public void stop() {
        if (glideTarget!=null) {
            Glide.clear(glideTarget);
        }
        status = STATUS_STOP;
        if (disposable != null)
            disposable.dispose();
        list.clear();
        if (mWeak !=null && mWeak.get() != null) {
            mWeak.get().stopAnimation(true);
            mWeak.get().setCallback(null);
        }
        stopSound();
        if (animStateListener!=null && oneRoundAnim) {
            oneRoundAnim = false;
            animStateListener.onAnimBoutComplete();
        }
        handler.removeCallbacksAndMessages(null);
    }

    private void stopSound() {
        LogUtils.eTag("GiftAnim","停止播放声音");
        if (mSvgaEntity == null) return;
        for (SVGAAudioEntity svgaAudioEntity : mSvgaEntity.getAudios$library_release()) {
            if (mSvgaEntity.getSoundPool$library_release() != null && svgaAudioEntity.getPlayID()!=null && svgaAudioEntity.getPlayID() != 0)
                mSvgaEntity.getSoundPool$library_release().stop(svgaAudioEntity.getPlayID());
        }
    }

    public void clear() {
        stop();
        mWeak = null;
        list.clear();
        pageNo = 1;
        tv = null;
        mSvgaEntity = null;
        mDynamicEntity = null;
        mBgWeak = null;
        myClickListener = null;
        animStateListener = null;
    }

    private Disposable disposable;

    private void loadGiftNextList(){

        if (animStateListener!=null && oneRoundAnim) {
            oneRoundAnim = false;
            animStateListener.onAnimBoutComplete();
        }
        if (map == null) return;
        SquareConfigInfo info = map.get(Constant.SquareConfig.SQUARE_GIFT_PLAIN_QUERY_INTERVAL);
        int interval = (info != null && !TextUtils.isEmpty(info.keyValue)) ? Integer.parseInt(info.keyValue) : 10 * 60;
        LogUtils.eTag("giftAnim","本轮播放结束,请求下一轮，间隔："+interval+"S");
        handler.sendMessageDelayed(handler.obtainMessage(MSG_LOAD_MORE), interval * 1000L);
    }


    /**
     * 获取未领取礼包列表
     */
    private void getGiftList() {
        status = STATUS_PREPARED;
        if (disposable!=null)
            disposable.dispose();
        Map param = new HashMap();
        param.put("pageNo", pageNo);
        param.put("userId",TTConfig.getUserId());
        LogUtils.eTag("giftAnim","获取数据，pageNo:"+pageNo);
        NetWorkRequest.getUnclaimedGiftList(TTConfig.getApplication(), param, new JavaRequestSubscriber<List<UnclaimedGiftInfo>>(mWeak.get().getContext(), false, new IResponseListener<List<UnclaimedGiftInfo>>() {
            @Override
            public void onSuccess(List<UnclaimedGiftInfo> unclaimedGiftInfos) {
//                if (unclaimedGiftInfos == null || unclaimedGiftInfos.size()<1){
//                    unclaimedGiftInfos = new ArrayList<>();
//                    UnclaimedGiftInfo info = new UnclaimedGiftInfo();
//                    info.nickName = (pageNo*2-1)+"";
//                    unclaimedGiftInfos.add(info);
//                    UnclaimedGiftInfo info2 = new UnclaimedGiftInfo();
//                    info2.nickName = (pageNo*2)+"";
//                    unclaimedGiftInfos.add(info2);
//                    if (mWeak!=null && mWeak.get()!=null){
//                        if (mWeak.get().isAnimating()) {
//                            LogUtils.eTag("giftAnim","获取到数据，动画运行中,本次数据忽略");
//                            return;
//                        }
//                    }
//                }
                if (unclaimedGiftInfos != null && unclaimedGiftInfos.size() > 0) {
                    pageNo++;
                    list.addAll(unclaimedGiftInfos);
                    LogUtils.eTag("giftAnim","获取到数据，准备加载动画");
                    initAnim();
                } else {
                    LogUtils.eTag("giftAnim","未获取到数据，等待重新获取");
                    pageNo = 1;
                    loadGiftNextList();
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                LogUtils.eTag("giftAnim","请求数据失败，等待重新获取");
                loadGiftNextList();
            }
        }) {

            @Override
            public void onSubscribe(Disposable d) {
                super.onSubscribe(d);
                disposable = d;
            }
        });
    }

    /**
     * 初始化动画
     */
    private void initAnim() {
        if (changeFlyStyle) {
            if (mSvgaEntity != null) {
                mSvgaEntity = null;
            }
            this.changeFlyStyle = false;
        }
        oneRoundAnim = true;
        LogUtils.eTag("giftAnim","初始化动画");
        if (mWeak == null || mWeak.get() == null) return;
        if (mSvgaEntity != null) {
            if (list != null && list.size() > 0) {
                LogUtils.eTag("giftAnim","动画已加载，开始设置头像等信息");
                startPlayAnim(list.get(0));
            }
        } else {
            LogUtils.eTag("giftAnim","加载动画");
            boolean newYearStyle = SharePreferencesUtil.getBoolean(mWeak.get().getContext(),Constant.SQUARE_FLY_NEW_YEAR_STYLE_KEY,false);
            nowAnimFlyStyle = newYearStyle?FLY_STYLE_NEW_YEAR:FLY_STYLE_NORMAL;
            SVGAParser svgaParser = new SVGAParser(mWeak.get().getContext());
            svgaParser.decodeFromAssets(nowAnimFlyStyle, new SVGAParser.ParseCompletion() {
                @Override
                public void onComplete(SVGAVideoEntity svgaVideoEntity) {
//                saveLog(new Gson().toJson(svgaVideoEntity));
                    LogUtils.eTag("giftAnimManage", "初始化动画成功");
                    mSvgaEntity = svgaVideoEntity;
                    if (list != null && list.size() > 0) {
                        startPlayAnim(list.get(0));
                    }else{
                        LogUtils.eTag("giftAnimManage", "无数据");
                    }
                }

                @Override
                public void onError() {
                    LogUtils.eTag("giftAnimManage", "初始化动画错误");
                }
            });
        }
    }

    public void changeFlyStyle(){
        this.changeFlyStyle = true;
    }


    /**
     * 获取头像信息
     *
     * @param info
     */
    private void startPlayAnim(final UnclaimedGiftInfo info) {
        if (isPause) return;
        LogUtils.eTag("GiftAnim","开始获取头像信息:"+new Gson().toJson(info));
        if (mWeak.get().isAnimating()) return;
        if (status == STATUS_PAUSE) return;
        if (glideTarget == null)
            glideTarget = new MySimpleTarget(0);
        glideTarget.setGiftInfo(info);
        Glide.with(mWeak.get().getContext()).load(info.logo)
                .asBitmap()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .transform(new GlideCircleTransform(mWeak.get().getContext()))
                .placeholder(R.mipmap.tt_icon_base_user_pic)
                .into(glideTarget);
    }

    /**
     * 准备初始化动画内容
     * @param info
     * @param bitmap
     */
    private void play(UnclaimedGiftInfo info, Bitmap bitmap) {
        if (mWeak !=null && mWeak.get() != null) {
            status = STATUS_PLAYING;
            if (mDynamicEntity == null)
                mDynamicEntity = new SVGADynamicEntity();
            TextPaint textPaint = new TextPaint();
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(48);
            if (info.giftAddress != null) {
                if (info.giftAddress.length() <= 4)
                    textPaint.setTextSize(48);
                else if (info.giftAddress.length() <= 8)
                    textPaint.setTextSize(46);
                else {
                    textPaint.setTextSize(36);
                }
            }
            mDynamicEntity.setDynamicImage(bitmap, USER_LOGO_IMG_KEY);
            Bitmap bit = mSvgaEntity.getImages$library_release().get(LOCATION_BG_IMG_KEY);
            if (TextUtils.isEmpty(info.giftAddress)){
                info.giftAddress = "位置地址";
            }
            mDynamicEntity.setDynamicText(new StaticLayout(info.giftAddress, textPaint, bit != null ? bit.getWidth() : 0, Layout.Alignment.ALIGN_CENTER, 1f, 0, false), LOCATION_BG_IMG_KEY);
            Bitmap newHengFu = getLabelBitmap(info);
            mDynamicEntity.setDynamicImage(newHengFu, LABEL_IMG_KEY);
            List<SVGAVideoSpriteEntity> list = mSvgaEntity.getSprites$library_release();
            for (SVGAVideoSpriteEntity it : list) {
                if (it.getImageKey().equals(LABEL_IMG_KEY)) {
                    for (SVGAVideoSpriteFrameEntity svgFrame : it.getFrames()) {
                        svgFrame.setLayout(new SVGARect(svgFrame.getLayout().getX(), svgFrame.getLayout().getY(), newHengFu.getWidth(), newHengFu.getHeight()));
                    }
                }
            }
            if (TextUtils.isEmpty(info.fallDownPicUrl)){
                LogUtils.eTag("GiftAnim","准备获取掉落礼包图片");
                mDynamicEntity.getDynamicImage$library_release().remove(DOWN_GIFT_IMG_KEY);
                animStartPlay(info);
            }else{
                getDownGiftImg(info);
            }
        } else {
            LogUtils.eTag("GiftAnim","目标View被销毁，等待下次启动");
            status = STATUS_NONE;
            if (disposable != null)
                disposable.dispose();
            handler.removeCallbacksAndMessages(null);
        }
    }

    private void getDownGiftImg(UnclaimedGiftInfo info){
        LogUtils.eTag("GiftAnim","获取礼包掉落图片");
        if (giftTarget==null)
            giftTarget = new MySimpleTarget(1);
        giftTarget.setGiftInfo(info);
        Glide.with(mWeak.get().getContext()).load(info.fallDownPicUrl)
                .asBitmap()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.tt_gift_down_pic)
                .into(giftTarget);
    }


    //设置掉落礼包图片
    private void setDownGiftImg(UnclaimedGiftInfo info,Bitmap bitmap){
        LogUtils.eTag("GiftAnim","设置礼包掉落图片");
        mDynamicEntity.setDynamicImage(bitmap, DOWN_GIFT_IMG_KEY);
        animStartPlay(info);
    }

    /**
     * 开始播放
     * @param info
     */
    private void animStartPlay(UnclaimedGiftInfo info){
        if (mWeak == null || mWeak.get() == null) return;
        boolean isPlaySound = (TTConfig.userAccount  == null || ( TTConfig.userAccount!=null && TTConfig.userAccount.getSetAircraftMusic() == 1));
        mWeak.get().setPlayVoice(isPlaySound);
        mWeak.get().setLoops(1);
        mWeak.get().setVideoItem(mSvgaEntity, mDynamicEntity);
        LogUtils.eTag("GiftAnim","开始播放,是否播放声音："+isPlaySound);
        mWeak.get().startAnimation();
        mWeak.get().setCallback(this);
        if (animStateListener!=null){
            animStateListener.onAnimStart();
        }
        myClickListener.setInfo(info);
        if (mBgWeak!=null && mBgWeak.get()!=null){
            View view = mBgWeak.get();
            view.setOnClickListener(myClickListener);
            view.setVisibility(View.VISIBLE);
        }
        if (info.plainRunTimes > 1) info.plainRunTimes--;
        else {
            GiftAnimManage.this.list.remove(info);
        }
        handler.removeMessages(MSG_PLAY_NEXT);
    }


    public boolean isOneRoundAnim() {
        return oneRoundAnim;
    }

    private Bitmap getLabelBitmap(UnclaimedGiftInfo info) {
        tv = new TextView(mWeak.get().getContext());
        tv.setBackgroundResource(R.drawable.tt_img_square_anim_label);

        tv.setTextColor(Color.WHITE);
        tv.setTextSize(16);
        Bitmap bit = mSvgaEntity.getImages$library_release().get(LABEL_IMG_KEY);
        tv.setMinWidth(bit == null ? 0 : bit.getWidth());
        tv.setGravity(Gravity.CENTER_VERTICAL);
//        tv.setPadding(0,ScreenUtil.dip2px(2),0,ScreenUtil.dip2px(2));
        String nikeName = "";
        if (!TextUtils.isEmpty(info.nickName)){
            nikeName = info.nickName;
        }
        String suffix = null;
        SquareConfigInfo configInfo = map.get(Constant.SquareConfig.SQUARE_GIFT_PLANE_PLAY_LEBEL_POSTFIX);
        if (configInfo!=null){
            suffix = configInfo.keyValue;
        }
        SpanUtils sp = new SpanUtils();
        sp.append(nikeName);
        if (!TextUtils.isEmpty(suffix)) {
            sp.append(suffix).setFontSize(12, true);
        }
        tv.setText(sp.create());
        tv.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        tv.layout(0, 0, tv.getMeasuredWidth(), tv.getMeasuredHeight());
        Bitmap b = Bitmap.createBitmap(tv.getMeasuredWidth(), tv.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        tv.draw(canvas);
        return b;
    }

    public static  Bitmap DrawableToBitmap(Drawable drawable) {

        // 获取 drawable 长宽
        int width = drawable.getIntrinsicWidth();
        int heigh = drawable.getIntrinsicHeight();

        drawable.setBounds(0, 0, width, heigh);

        // 获取drawable的颜色格式
        Bitmap.Config config = drawable.getOpacity() != PixelFormat.OPAQUE ? Bitmap.Config.ARGB_8888
                : Bitmap.Config.RGB_565;
        // 创建bitmap
        Bitmap bitmap = Bitmap.createBitmap(width, heigh, config);
        // 创建bitmap画布
        Canvas canvas = new Canvas(bitmap);
        // 将drawable 内容画到画布中
        drawable.draw(canvas);
        return bitmap;
    }

    private Handler handler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(Message msg) {
            if (msg.what == MSG_LOAD_MORE) {
                getGiftList();
            } else if (msg.what == MSG_PLAY_NEXT) {
                LogUtils.eTag("GiftAnim","接收到播放下一个消息");
                if (status == STATUS_STOP) {
                    status = STATUS_NONE;
                    return true;
                }
                if (list != null && list.size() > 0) {
                    initAnim();
                }
            }
            return true;
        }
    });



    private static class MySimpleTarget extends SimpleTarget<Bitmap>{
        WeakReference<UnclaimedGiftInfo> mWeak;
        int type;

        public MySimpleTarget(int type) {
            super();
            this.type = type;
        }

        public void setGiftInfo(UnclaimedGiftInfo info){
            mWeak = new WeakReference<>(info);
        }

        @Override
        public void onResourceReady(Bitmap resource, GlideAnimation<? super Bitmap> glideAnimation) {
            if (mWeak!=null && mWeak.get()!=null) {
                if (type == 0) {
                    LogUtils.eTag("GiftAnim", "获取头像成功，开始初始化动画");
                    GiftAnimManage.instant().play(mWeak.get(), resource);
                }else{
                    LogUtils.eTag("GiftAnim", "获取掉落礼物图片成功，开始播放步骤");
                    GiftAnimManage.instant().setDownGiftImg(mWeak.get(), resource);
                }
            }
        }

        @Override
        public void onLoadFailed(Exception e, Drawable errorDrawable) {
            if (mWeak!=null && mWeak.get()!=null) {
                if (type == 0) {
                    LogUtils.eTag("GiftAnim", "获取头像失败,使用默认图片:" + new Gson().toJson(mWeak.get()));
                    GiftAnimManage.instant().play(mWeak.get(), DrawableToBitmap(errorDrawable));
                }else{
                    LogUtils.eTag("GiftAnim", "获取掉落礼物图片失败，使用默认图片，开始播放步骤");
                    GiftAnimManage.instant().setDownGiftImg(mWeak.get(), DrawableToBitmap(errorDrawable));
                }
            }
        }
    }

    private static class MyClickListener implements View.OnClickListener {

        public UnclaimedGiftInfo info;
        private WeakReference<OnAnimStateListener> listenerWeak;

        public void setListenerWeak(OnAnimStateListener listener) {
            this.listenerWeak = new WeakReference<>(listener);
        }

        public void setInfo(UnclaimedGiftInfo info) {
            this.info = info;
        }

        @Override
        public void onClick(View v) {
        if (listenerWeak!=null && listenerWeak.get()!=null)
            listenerWeak.get().onClick(v,info);
        }
    }


    public interface OnAnimStateListener{
        /**
         * 动画开始
         */
        void onAnimStart();

        /**
         * 动画结束（本次）
         */
        void onAnimStop();

        /**
         * 本轮动画完成(等待加载下轮)
         */
        void onAnimBoutComplete();

        /**
         * 动画被点击
         * @param view
         * @param info
         */
        void onClick(View view,UnclaimedGiftInfo info);
    }
}
