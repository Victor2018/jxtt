package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Observable;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.voice.Mp3RecodeUtils;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceRecordCallBack;
import cn.tfb.msshop.ttlibrary.widget.RateWaveView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 家乡音录制dialog
 * -----------------------------------------------------------------
 */

public class HomeToneRecordDialog extends AbsBottomDialog implements View.OnClickListener,
        MainHandler.OnMainHandlerImpl, Observer {
    private String TAG = "HomeToneRecordDialog";
    private static final int UPDATE_TIME = 0x601;
    public static final int PAUSE_PLAYER = 0x602;
    //语音波形数据
    public static String WaveData = "0.3,0.4,0.6,0.3,0.6,0.4," +
            "0.7,0.5,0.3,0.6,0.7,0.5,0.4,0.6,0.4,0.6,0.3,0.5,0.7,0.6,0.5,0.4," +
            "0.5,0.6,0.4,0.6,0.5,0.3,0.4,0.6,0.7,0.6,0.4,0.3,0.5,0.7,0.6,0.4," +
            "0.5,0.6,0.4,0.6,0.5,0.3,0.4,0.6,0.7,0.5,0.4,0.3,0.5,0.7,0.6,0.4," +
            "0.5,0.6,0.4,0.6,0.5,0.3,0.4,0.6,0.7,0.6,0.4,0.3,0.5,0.7,0.6,0.4," +
            "0.5,0.6,0.4,0.6,0.5,0.3,0.4,0.6,0.7,0.6,0.4,0.3,0.5,0.7,0.6,0.4," +
            "0.5,0.6,0.4,0.6,0.5,0.3,0.4,0.6,0.7,0.6,0.4,0.3,0.5,0.7,0.6,0.4," +
            "0.5,0.6,0.4,0.6,0.5,0.3,0.4,0.6,0.7,0.6,0.4,0.3,0.5,0.7,0.6,0.4";
    //语音频率
    public static float WaveRate = 0.55f;
    //语音长度
    public static String WaveTime= "30";

    private RateWaveView mRwvRecord;
    private ImageView mIvVoicePlayAnim;
//    private Indicator indicator;
    private TextView mTvTitle,mTvTime;
    private Button mBtnRecord;
    private ImageView mIvClose;
    private ImageView mIvPlayRecord;
    private TextView mTvRecordTip;
    private LinearLayout mLlRecordEnd,mLlPlay,mLlRerecord,mLlRecordConfirm;
    private OnHomeToneRecordListener mOnHomeToneRecordListener;
    private int time = 0;
    private String voicePath;
    private long voiceLength;
    private Player mPlayer;
    private AnimationDrawable mAnimPlayVoice;
    private int mDuration;

    public HomeToneRecordDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_home_tone_record;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initialize () {
        MainHandler.get().register(this);
        DataObservable.getInstance().addObserver(this);
        mPlayer = new Player(MainHandler.get());
        mRwvRecord = findViewById(R.id.rwv_record);
//        indicator = findViewById(R.id.indicator);
        mIvVoicePlayAnim = findViewById(R.id.iv_voice_play_anim);
        mTvTitle = findViewById(R.id.tv_title);
        mTvTime = findViewById(R.id.tv_time);
        mBtnRecord = findViewById(R.id.btn_record);
        mIvClose = findViewById(R.id.iv_close);
        mIvPlayRecord = findViewById(R.id.iv_play_record);
        mTvRecordTip = findViewById(R.id.tv_record_tip);
        mLlRecordEnd = findViewById(R.id.ll_record_end);
        mLlPlay = findViewById(R.id.ll_play);
        mLlRerecord = findViewById(R.id.ll_rerecord);
        mLlRecordConfirm = findViewById(R.id.ll_record_confirm);

        mAnimPlayVoice = (AnimationDrawable) mIvVoicePlayAnim.getBackground();

        mIvClose.setOnClickListener(this);
        mLlPlay.setOnClickListener(this);
        mLlRerecord.setOnClickListener(this);
        mLlRecordConfirm.setOnClickListener(this);

        mRwvRecord.start(WaveData);
        mRwvRecord.setBarDuration((int) (WaveRate * 1000));

        mBtnRecord.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {

                    Mp3RecodeUtils.getInstance().setVoiceRecodeCallBack(new VoiceRecordCallBack(){

                        @Override
                        public void recDoing(long time, String strTime) {

                        }

                        @Override
                        public void recVoiceGrade(int grade) {

                        }

                        @Override
                        public void recStart(boolean init) {

                        }

                        @Override
                        public void recPause(String str) {

                        }

                        @Override
                        public void recFinish(long length, String strLength, String path) {
                            voiceLength = length;
                            voicePath = path;
                            if (TextUtils.isEmpty(voicePath)) {
                                PromptHelper.showToast(mContext,mContext.getResources().getString(R.string.hometown_voice_record_fail));
                                return;
                            }
                            Mp3RecodeUtils.getInstance().setVoiceRecodeCallBack(null);
                        }

                        @Override
                        public void recError(String msg) {
                            PromptHelper.showToast(mContext,msg);
                        }

                        @Override
                        public void recResume() {

                        }
                    });
                    Mp3RecodeUtils.getInstance().start();
                    mLlRecordEnd.setVisibility(View.GONE);
                    mBtnRecord.setVisibility(View.VISIBLE);
                    mTvRecordTip.setVisibility(View.VISIBLE);
                    mTvRecordTip.setText(R.string.release_end_recording);
                    if (mRwvRecord.isPaused()) {
                        mRwvRecord.progress(1);
                    } else {
                        mRwvRecord.stop();
                        mRwvRecord.setBarDuration((int) (WaveRate * 1000));
                        mRwvRecord.progress(1);
                    }
                    MainHandler.get().sendEmptyMessageDelayed(UPDATE_TIME,1000);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    Mp3RecodeUtils.getInstance().stop();
                    MainHandler.get().removeMessages(UPDATE_TIME);
                    if (time < 10) {
                        mRwvRecord.stop();
                        mRwvRecord.setBarDuration((int) (WaveRate * 1000));
                        time = 0;
                        mTvTime.setText("00:00/00:30");
                        mTvRecordTip.setText(R.string.record_hometown_voice_tip);
                        ToastUtils.show(mContext,R.string.record_short);
                        return true;
                    }
                    mLlRecordEnd.setVisibility(View.VISIBLE);
                    mBtnRecord.setVisibility(View.GONE);
                    mTvRecordTip.setVisibility(View.GONE);
                    mRwvRecord.pause();
                    mTvTitle.setText(R.string.hometown_voice_record_success);
                    mTvTitle.setTextColor(mContext.getResources().getColor(R.color.color_333333));
                } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                    Log.e(TAG,"onTouch------>ACTION_CANCEL");
                    Mp3RecodeUtils.getInstance().stop();
                    MainHandler.get().removeMessages(UPDATE_TIME);
                    if (time < 10) {
                        mRwvRecord.stop();
                        mRwvRecord.setBarDuration((int) (WaveRate * 1000));
                        time = 0;
                        mTvTime.setText("00:00/00:30");
                        mTvRecordTip.setText(R.string.record_hometown_voice_tip);
                        ToastUtils.show(mContext,R.string.record_short);
                        return true;
                    }
                    mLlRecordEnd.setVisibility(View.VISIBLE);
                    mBtnRecord.setVisibility(View.GONE);
                    mTvRecordTip.setVisibility(View.GONE);
                    mRwvRecord.pause();
                    mTvTitle.setText(R.string.hometown_voice_record_success);
                    mTvTitle.setTextColor(mContext.getResources().getColor(R.color.color_333333));
                }
                return false;
            }
        });
    }

    public void setOnHomeToneRecordListener(OnHomeToneRecordListener listener) {
        mOnHomeToneRecordListener = listener;
    }

    @Override
    public void show() {
        super.show();
        Log.e(TAG,"show()......");

    }

    @Override
    public void dismiss() {
        super.dismiss();
        Log.e(TAG,"dismiss()......");
        if (mRwvRecord != null) {
            mRwvRecord.stop();
        }
        if (mPlayer != null) {
            if (mPlayer.isPlaying()){
                mPlayer.close();
                mPlayer = null;
            }
        }
//        mOnHomeToneRecordListener = null;
        MainHandler.get().removeMessages(UPDATE_TIME);
//        MainHandler.get().unregister(this);
        DataObservable.getInstance().deleteObserver(this);

    }

    @Override
    public void onDestroy() {
        Log.e(TAG,"onDestroy()......");
        if (mPlayer != null) {
            if (mPlayer.isPlaying()){
                mPlayer.close();
                mPlayer = null;
            }
        }
        mOnHomeToneRecordListener = null;
        MainHandler.get().removeMessages(UPDATE_TIME);
        MainHandler.get().unregister(this);
        DataObservable.getInstance().deleteObserver(this);
    }



    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close) {
            dismiss();
        } else if (id == R.id.ll_play) {
            if (mPlayer != null) {
                if (mPlayer.isPlaying()){
                    mPlayer.pause();
                    mAnimPlayVoice.stop();
//                    indicator.setPause(true);
                    mIvPlayRecord.setImageResource(R.mipmap.ic_reord_play);
                } else {
                    mRwvRecord.setVisibility(View.GONE);
//                    indicator.setVisibility(View.VISIBLE);
                    mIvVoicePlayAnim.setVisibility(View.VISIBLE);
                    mIvPlayRecord.setImageResource(R.mipmap.ic_reord_pause);
//                    indicator.setPause(false);
//                    indicator.start();
                    mAnimPlayVoice.start();
                    if (!TextUtils.isEmpty(mPlayer.getLastPlayUrl())) {
                        if (mPlayer.getLastPlayUrl().equals(voicePath)) {
                            //如果没有播放完则继续播放，播放完毕就重新播放
                            if (mPlayer.getCurrentPosition() < mPlayer.getDuration()) {
                                mPlayer.resume();
                                return;
                            }
                        }
                    }
                    mPlayer.playUrl(voicePath,false);
                }
            }
        } else if (id == R.id.ll_rerecord) {
//            indicator.setVisibility(View.GONE);
            mIvVoicePlayAnim.setVisibility(View.GONE);
            mRwvRecord.setVisibility(View.VISIBLE);
            mLlRecordEnd.setVisibility(View.GONE);
            mBtnRecord.setVisibility(View.VISIBLE);
            mTvRecordTip.setVisibility(View.VISIBLE);

            mTvRecordTip.setText(R.string.record_hometown_voice_tip);
            mTvTime.setText("00:00/00:30");
            time = 0;
            mRwvRecord.stop();
            mTvTitle.setText(R.string.record_hometown_voice_time_limit);
            mTvTitle.setTextColor(mContext.getResources().getColor(R.color.color_999999));

            if (mPlayer != null) {
                if (mPlayer.isPlaying()){
                    mPlayer.pause();
                    mIvPlayRecord.setImageResource(R.mipmap.ic_reord_play);
                }
            }
        } else if (id == R.id.ll_record_confirm) {
            if (TextUtils.isEmpty(voicePath)) {
                PromptHelper.showToast(mContext,mContext.getResources().getString(R.string.hometown_voice_record_fail));
                return;
            }
            if (mOnHomeToneRecordListener != null) {
                Log.e(TAG,"voicePath = " + voicePath);
                mOnHomeToneRecordListener.OnHomeToneRecord(voicePath,time > 30 ? 30 : time);
            }
            dismiss();
        }
    }

    private void onPause () {
        Log.e(TAG,"onPause()......");
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.pause();
            }
        }
        if (mAnimPlayVoice != null) {
            mAnimPlayVoice.stop();
        }
        if (mIvPlayRecord != null) {
            mIvPlayRecord.setImageResource(R.mipmap.ic_reord_play);
        }
    }

    @Override
    public void handleMainMessage(Message message) {
        if (!isShowing()) return;
        switch (message.what) {
            case UPDATE_TIME:
                time++;
                if (time <= 30) {
                    mTvTime.setText(String.format("00:%02d/00:30",time));
                    MainHandler.get().sendEmptyMessageDelayed(UPDATE_TIME,1000);
                } else {
                    Mp3RecodeUtils.getInstance().stop();
                    MainHandler.get().removeMessages(UPDATE_TIME);
                    mLlRecordEnd.setVisibility(View.VISIBLE);
                    mBtnRecord.setVisibility(View.GONE);
                    mTvRecordTip.setVisibility(View.GONE);
                    mRwvRecord.pause();
                    mTvTitle.setText(R.string.hometown_voice_record_success);
                    mTvTitle.setTextColor(mContext.getResources().getColor(R.color.color_333333));
                }
                break;
            case Player.PLAYER_PREPARING:
                break;
            case Player.PLAYER_BUFFERING_START:
                break;
            case Player.PLAYER_BUFFERING_END:
                break;
            case Player.PLAYER_PREPARED:
                if (mPlayer != null) {
                    mDuration = mPlayer.getDuration();
                }
                break;
            case Player.PLAYER_PROGRESS_INFO:
                if (mPlayer != null) {
                    int current = mPlayer.getCurrentPosition();
                    if (mDuration > 0) {
                        int duration = mDuration/1000;
                        mTvTime.setText(String.format("00:%02d/00:%02d",current/1000,duration > 30 ? 30 : duration));
                    }
                }
                break;
            case Player.PLAYER_COMPLETE:
                mIvPlayRecord.setImageResource(R.mipmap.ic_reord_play);
//                indicator.setPause(true);
                mAnimPlayVoice.stop();
                break;
            case Player.PLAYER_ERROR:
                break;
            case Player.PLAYER_SEEK_END:
                break;
        }
    }

    @Override
    public void update(Observable observable, Object data) {
        if (data instanceof Integer) {
            int action = (int) data;
            if (action == PAUSE_PLAYER) {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        onPause();
                    }
                });
            }
        }
    }

    public interface OnHomeToneRecordListener {
        void OnHomeToneRecord(String voicePath,int time);
    }
}
