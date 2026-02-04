package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.Manifest;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.v4.content.ContextCompat;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.iflytek.cloud.ErrorCode;
import com.iflytek.cloud.InitListener;
import com.iflytek.cloud.RecognizerListener;
import com.iflytek.cloud.RecognizerResult;
import com.iflytek.cloud.SpeechConstant;
import com.iflytek.cloud.SpeechError;
import com.iflytek.cloud.SpeechRecognizer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.SquareSearchVoiceInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareSearchVoiceReq;
import cn.tfb.msshop.ttlibrary.entity.SquareVoiceParm;
import cn.tfb.msshop.ttlibrary.presenter.impl.SquareSearchVoicePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.JsonParser;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.SquareSearchVoiceView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: VoiceSearchDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 语音搜索dialog
 * -----------------------------------------------------------------
 */

public class VoiceSearchDialog extends AbsDialogFragment implements View.OnClickListener,
        RecognizerListener, MainHandler.OnMainHandlerImpl, SquareSearchVoiceView<SquareSearchVoiceReq> {
    private String TAG = "VoiceSearchDialog";
    private static final int ACCESS_RECORD_AUDIO_CODE = 10;
    private static final int SHOW_VOICE_TEXT = 0x701;//显示搜索文本
    private static final int PLAY_VOICE_SEARCH_START_TIP = 0x702;//播放搜索开始语音
    private static final int PLAY_VOICE_SEARCHING_TIP = 0x703;//播放正在搜索语音
    private static final int VOICE_SEARCH_COMPLETE = 0x704;//语音输入完毕
    private static final int PLAY_VOICE_SEARCH_CLOSE_TIP = 0x705;//播放关闭搜索语音
    private static final int CLOSE_VOICE_SEARCH = 0x706;//关闭语音搜索
    private Activity mActivity;
    private RelativeLayout mRlVoiceSearch;
    private ImageView mIvClose, mIvVoiceSearchIcon;
    private TextView mTvVoiceSearchTip, mTvVoiceSearchKeyword;
    private View mViewBottom;
    private Animation mAnimShow, mAnimHide;
    public OnVoiceSearchDismissListener mOnVoiceSearchDismissListener;
    private int gravity = Gravity.CENTER;
    private SpeechRecognizer mIat;
    private OnVoiceCompleteListener mOnVoiceCompleteListener;
    private Player mPlayer;

    private SquareSearchVoicePresenterImpl squareSearchVoicePresenter;

    private String voiceText = "";
    private String currentPlayVoice;
    private String searchTipVoiceUrl = "";
    private String searchTipVoiceContent = "";

    private int voiceType = 1;
    private List<SquareSearchVoiceInfo> searchVoiceInfos = new ArrayList<>();
    private List<SquareSearchVoiceInfo> searchVoiceClickInfos = new ArrayList<>();

    private OnShowAnimEndListener onShowAnimEndListener;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_voice_search;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mActivity = getActivity();
        getDialog().setCancelable(false);
        getDialog().setCanceledOnTouchOutside(false);

        initData();
    }

    @Override
    protected void handleWindow(Window window) {
        //底部弹出
        window.setGravity(gravity);
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = (int) (DeviceUtils.getDisplayMetrics(mContext).widthPixels * 0.75);
        wlp.height = (int) (DeviceUtils.getDisplayMetrics(mContext).heightPixels * 0.3);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);
        MainHandler.get().register(this);
        mPlayer = new Player(MainHandler.get());

        squareSearchVoicePresenter = new SquareSearchVoicePresenterImpl(this);

        mRlVoiceSearch = rootView.findViewById(R.id.rl_voice_search);
        mIvClose = rootView.findViewById(R.id.iv_close);
        mIvVoiceSearchIcon = rootView.findViewById(R.id.iv_voice_search_icon);
        mTvVoiceSearchTip = rootView.findViewById(R.id.tv_search_tip);
        mTvVoiceSearchKeyword = rootView.findViewById(R.id.iv_voice_search_keyword);
        mViewBottom = rootView.findViewById(R.id.view_bottom);

        mIvClose.setOnClickListener(this);

        Glide.with(mContext).load(R.mipmap.gif_voice_search).asGif().diskCacheStrategy(DiskCacheStrategy.SOURCE).into(mIvVoiceSearchIcon);

        mAnimShow = AnimationUtils.loadAnimation(mContext, R.anim.anim_voice_search_dlg_show);
        mAnimShow.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                if (onShowAnimEndListener!=null)
                    onShowAnimEndListener.onShowAnimEnd();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        mAnimShow.setFillAfter(true);
        mAnimHide = AnimationUtils.loadAnimation(mContext, R.anim.anim_voice_search_dlg_hide);
        mAnimHide.setFillAfter(true);

        mRlVoiceSearch.setVisibility(View.VISIBLE);
        mRlVoiceSearch.clearAnimation();
        mRlVoiceSearch.startAnimation(mAnimShow);

        if (!TextUtils.isEmpty(searchTipVoiceContent)) {
            mTvVoiceSearchKeyword.setText(searchTipVoiceContent);
        }

        if (!hasPermission(Manifest.permission.RECORD_AUDIO)) {
            requestPermission(new String[]{Manifest.permission.RECORD_AUDIO}, ACCESS_RECORD_AUDIO_CODE);
        }
    }

    private void initData () {
        sendSquareSearchVoiceRequest();
    }

    private void sendSquareSearchVoiceRequest() {
        if (mActivity == null) return;
        if (squareSearchVoicePresenter == null) return;

        squareSearchVoicePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.SQUARE_SEARCH_VOICE_URL),
                WebConfig.getHttpHeaderParm(mActivity), null);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            if (mPlayer != null) {
                mPlayer.stop();
                mPlayer = null;
            }
            mIvClose.setEnabled(false);
            if (mIat != null) {
                mIat.cancel();
            }
            voiceText = "";

            MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_CLOSE_TIP);
            MainHandler.get().sendEmptyMessage(PLAY_VOICE_SEARCH_CLOSE_TIP);
        }
    }

    @Override
    public void onVolumeChanged(int i, byte[] bytes) {
    }

    @Override
    public void onBeginOfSpeech() {
        Loger.e(TAG, "onBeginOfSpeech()...");
    }

    @Override
    public void onEndOfSpeech() {
        Loger.e(TAG, "onEndOfSpeech()...");
    }

    @Override
    public void onResult(RecognizerResult recognizerResult, boolean isLast) {
        Loger.e(TAG, "onResult()-isLast = " + isLast);
        Loger.e(TAG, "onResult()-recognizerResult.getResultString()= " + recognizerResult.getResultString());
        voiceText += JsonParser.parseIatResult(recognizerResult.getResultString());
        Loger.e(TAG, "onResult()-voiceText = " + voiceText);
        if (!TextUtils.isEmpty(voiceText)) {
            mTvVoiceSearchKeyword.setText(voiceText);
            if (isLast) {
                MainHandler.get().removeMessages(SHOW_VOICE_TEXT);
                MainHandler.get().sendEmptyMessage(SHOW_VOICE_TEXT);
            }
        } else {
//            playVoiceTip("voice_error.mp3");
        }

        if (isLast) {
            setKeDaXunFeiParms();
        }

    }

    @Override
    public void onError(SpeechError speechError) {
        Loger.e(TAG, "onError()......");
        if (speechError.getErrorCode() == 14002) {
            ToastUtils.show(mContext, speechError.getPlainDescription(true) + "\n请确认是否已开通翻译功能");
        } else {
            ToastUtils.show(mContext, speechError.getPlainDescription(true));
        }
    }

    @Override
    public void onEvent(int i, int i1, int i2, Bundle bundle) {
        Loger.e(TAG, "onEvent()......");
    }

    @Override
    public void handleMainMessage(Message message) {
        switch (message.what) {
            case PLAY_VOICE_SEARCH_START_TIP:
                if (!TextUtils.isEmpty(searchTipVoiceUrl)) {
                    if (mPlayer != null) {
                        mPlayer.playUrl(searchTipVoiceUrl, false);
                    }
                } else {
                    playVoiceTip("open_voice_search_tip.mp3");
                }
                MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_CLOSE_TIP);
                MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCH_CLOSE_TIP, 10000);
                break;
            case SHOW_VOICE_TEXT:
                if (TextUtils.isEmpty(voiceText)) {
                    MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_CLOSE_TIP);
                    MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCH_CLOSE_TIP, 1000);
                    return;
                }
                MainHandler.get().removeMessages(PLAY_VOICE_SEARCHING_TIP);
                MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCHING_TIP, 500);
                break;
            case PLAY_VOICE_SEARCHING_TIP:
                if (mIat != null) {
                    mIat.cancel();
                }
                mTvVoiceSearchTip.setText("好的");
                mTvVoiceSearchKeyword.setText("正在为您展示搜索结果");
                playVoiceTip("voice_searching_tip.mp3");
                MainHandler.get().removeMessages(VOICE_SEARCH_COMPLETE);
                MainHandler.get().sendEmptyMessageDelayed(VOICE_SEARCH_COMPLETE, 4000);

                MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_CLOSE_TIP);
                MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCH_CLOSE_TIP, 10000);
                break;
            case VOICE_SEARCH_COMPLETE:
                MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_CLOSE_TIP);
                MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCH_CLOSE_TIP, 1000);
                break;
            case PLAY_VOICE_SEARCH_CLOSE_TIP:
                playVoiceTip("close_voice_search_tip.mp3");

                mRlVoiceSearch.clearAnimation();
                mRlVoiceSearch.startAnimation(mAnimHide);
                mRlVoiceSearch.setVisibility(View.GONE);

                MainHandler.get().removeMessages(CLOSE_VOICE_SEARCH);
                MainHandler.get().sendEmptyMessageDelayed(CLOSE_VOICE_SEARCH, 1000);
                break;
            case CLOSE_VOICE_SEARCH:
                if (mPlayer != null) {
                    mPlayer.pause();
                }
                if (mOnVoiceCompleteListener != null) {
                    if (!TextUtils.isEmpty(voiceText)) {
                        mOnVoiceCompleteListener.OnVoiceComplete(voiceText);
                    }
                }
                if (mOnVoiceSearchDismissListener != null) {
                    mOnVoiceSearchDismissListener.OnVoiceSearchDismiss();
                }
                dismiss();
                break;
            case Player.PLAYER_ERROR:
                if (!TextUtils.isEmpty(searchTipVoiceUrl)) {
                    if (searchTipVoiceUrl.equals(currentPlayVoice)) {
                        mPlayer.playUrl(searchTipVoiceUrl,false);
                    }
                }
                break;
            case Player.PLAYER_COMPLETE:
                Log.e(TAG,"handleMainMessage-PLAYER_COMPLETE......");
                //提示音播放完毕10s后关闭语音搜索
                if ("open_voice_search_tip.mp3".equals(currentPlayVoice) || !TextUtils.isEmpty(searchTipVoiceUrl)) {
                    if (isAdded()) {
                        setKeDaXunFeiParms();
                        MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_CLOSE_TIP);
                        MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCH_CLOSE_TIP, 10000);
                    }
                }
                break;
        }
    }

    public interface OnVoiceSearchDismissListener {
        void OnVoiceSearchDismiss();
    }

    public interface OnShowAnimEndListener{
        void onShowAnimEnd();
    }

    public void setOnShowAnimEndListener(OnShowAnimEndListener listener){
        this.onShowAnimEndListener = listener;
    }

    public void setOnVoiceSearchDismissListener(OnVoiceSearchDismissListener listener) {
        mOnVoiceSearchDismissListener = listener;
    }

    public void setGravity(int gravity) {
        this.gravity = gravity;
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mPlayer != null) {
            mPlayer.pause();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        MainHandler.get().unregister(this);
        if (null != mIat) {
            // 退出时释放连接
            mIat.cancel();
            mIat.destroy();
        }
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer = null;
        }
        if (squareSearchVoicePresenter != null) {
            squareSearchVoicePresenter.detachView();
            squareSearchVoicePresenter = null;
        }
    }

    private void setKeDaXunFeiParms() {
        mIat = getIat();
        //初始化识别无UI识别对象
        //使用SpeechRecognizer对象，可根据回调消息自定义界面；
        //设置语法ID和 SUBJECT 为空，以免因之前有语法调用而设置了此参数；或直接清空所有参数，具体可参考 DEMO 的示例。
        mIat.setParameter(SpeechConstant.CLOUD_GRAMMAR, null);
        mIat.setParameter(SpeechConstant.SUBJECT, null);
        //设置返回结果格式，目前支持json,xml以及plain 三种格式，其中plain为纯听写文本内容
        mIat.setParameter(SpeechConstant.RESULT_TYPE, "json");
        //此处engineType为“cloud”
        mIat.setParameter(SpeechConstant.ENGINE_TYPE, SpeechConstant.TYPE_CLOUD);
        //设置语音输入语言，zh_cn为简体中文
        mIat.setParameter(SpeechConstant.LANGUAGE, "zh_cn");
        //设置结果返回语言
        mIat.setParameter(SpeechConstant.ACCENT, "mandarin");
        // 设置语音前端点:静音超时时间，单位ms，即用户多长时间不说话则当做超时处理
        //取值范围{1000～10000}
        mIat.setParameter(SpeechConstant.VAD_BOS, "3000");
        //设置语音后端点:后端点静音检测时间，单位ms，即用户停止说话多长时间内即认为不再输入，
        //自动停止录音，范围{0~10000}
        mIat.setParameter(SpeechConstant.VAD_EOS, "3000");
        //设置标点符号,设置为"0"返回结果无标点,设置为"1"返回结果有标点
        mIat.setParameter(SpeechConstant.ASR_PTT, "0");
        //开始识别，并设置监听器


        if (mIat != null) {
            mIat.startListening(this);
        }
    }

    private void playVoiceTip(String fileName) {
        Loger.e(TAG, "playVoiceTip()-fileName = " + fileName);
        if (mActivity == null) {
            Loger.e(TAG, "playVoiceTip()-mActivity == null");
            return;
        }
        if (mPlayer == null) {
            Loger.e(TAG, "playVoiceTip()-mPlayer == null");
            return;
        }

        if (!TextUtils.isEmpty(currentPlayVoice)) {
            if (currentPlayVoice.equals(fileName)) {
                Loger.e(TAG, "playVoiceTip()-currentPlayVoice" + currentPlayVoice);
                return;
            }
        }
        try {
            AssetFileDescriptor fd = mActivity.getAssets().openFd(fileName);
            mPlayer.playUrl(fd, false);
        } catch (IOException e) {
            e.printStackTrace();
        }
        currentPlayVoice = fileName;
    }

    /**
     * 权限检测
     *
     * @param permission
     * @return
     */
    private boolean hasPermission(String permission) {
        if (TextUtils.isEmpty(permission)) return false;
        if (mContext == null) return false;
        boolean hasPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(mContext, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                hasPermission = false;
            }
        }
        return hasPermission;
    }

    private void requestPermission(String[] permissions, int requestCode) {
        if (mContext == null) return;
        requestPermissions(permissions, requestCode);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (mActivity == null) return;
        if (!isAdded()) return;
        if (requestCode == ACCESS_RECORD_AUDIO_CODE) {
            if (!hasPermission(Manifest.permission.RECORD_AUDIO)) {
                ToastUtils.show(mContext, "请打开录音权限！");
                dismiss();
                return;
            }
            setKeDaXunFeiParms();
        }
    }

    /**
     * 初始化监听器。
     */
    private InitListener mInitListener = new InitListener() {

        @Override
        public void onInit(int code) {
            Loger.e(TAG, "SpeechRecognizer init() code = " + code);
            if (code != ErrorCode.SUCCESS) {
                Loger.e(TAG, "onInit()-初始化失败，错误码：" + code + ",请点击网址https://www.xfyun.cn/document/error-code查询解决方案");
            }
        }
    };

    public SpeechRecognizer getIat() {
        if (mIat == null) {
            mIat = SpeechRecognizer.createRecognizer(mContext, mInitListener);
        }
        return mIat;
    }

    public void setIat(SpeechRecognizer mIat) {
        this.mIat = mIat;
    }

    public void setSearchTipVoiceUrl(String searchTipVoiceUrl) {
        this.searchTipVoiceUrl = searchTipVoiceUrl;
    }
    public void setSearchTipVoiceContent(String searchTipVoiceContent) {
        this.searchTipVoiceContent = searchTipVoiceContent;
    }

    public void setVoiceType (int voiceType) {
        this.voiceType = voiceType;
    }

    public int getVoiceType() {
        return voiceType;
    }

    public interface OnVoiceCompleteListener {
        void OnVoiceComplete(String voiceText);
    }

    public void setOnVoiceCompleteListener(OnVoiceCompleteListener listener) {
        mOnVoiceCompleteListener = listener;
    }

    private SquareSearchVoiceInfo getVoiceSearchTipInfo () {

        SquareSearchVoiceInfo squareSearchVoiceInfo = null;
        if (voiceType == 1) {
            if (searchVoiceInfos != null && searchVoiceInfos.size() > 0) {
                Random random = new Random();
                int index = random.nextInt(searchVoiceInfos.size());
                if (index < searchVoiceInfos.size()) {
                    squareSearchVoiceInfo = searchVoiceInfos.get(index);
                }

            }
        } else if (voiceType == 2) {
            if (searchVoiceClickInfos != null && searchVoiceClickInfos.size() > 0) {
                Random random = new Random();
                int index = random.nextInt(searchVoiceClickInfos.size());
                if (index < searchVoiceClickInfos.size()) {
                    squareSearchVoiceInfo = searchVoiceClickInfos.get(index);
                }

            }
        }

        return squareSearchVoiceInfo;
    }

    @Override
    public void OnSquareSearchVoice(SquareSearchVoiceReq data, String msg) {
        Loger.e(TAG,"OnSquareSearchVoice()......voiceType = " + voiceType);
        if (data != null) {
            if (data.result != null) {
                if (data.result.data != null && data.result.data.size() > 0) {

                    searchVoiceInfos.clear();
                    searchVoiceClickInfos.clear();

                    for (SquareSearchVoiceInfo item : data.result.data) {
                        if (item.voiceType == 1) {
                            searchVoiceInfos.add(item);
                        }

                        if (item.voiceType == 2) {
                            searchVoiceClickInfos.add(item);
                        }
                    }

                    SquareSearchVoiceInfo info = getVoiceSearchTipInfo();
                    if (info != null) {
                        searchTipVoiceUrl = info.voiceUrl;
                        searchTipVoiceContent = info.voiceContent;
                        mTvVoiceSearchKeyword.setText(searchTipVoiceContent);
                    }
                }
            }
        }

        MainHandler.get().removeMessages(PLAY_VOICE_SEARCH_START_TIP);
        MainHandler.get().sendEmptyMessageDelayed(PLAY_VOICE_SEARCH_START_TIP, 500);
    }

    @Override
    public void dismiss() {
        onShowAnimEndListener = null;
        super.dismiss();
    }
}
