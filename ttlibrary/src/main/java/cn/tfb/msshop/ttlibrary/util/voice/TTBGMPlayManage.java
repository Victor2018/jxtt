package cn.tfb.msshop.ttlibrary.util.voice;

import android.media.MediaPlayer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.adapter.BgmAdapter;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;

public class TTBGMPlayManage {

    private MediaPlayer mMediaPlayer;

    public final int MEDIA_STATE_UNDEFINE = 200;
    public final int MEDIA_STATE_PLAY_STOP = 310;
    public final int MEDIA_STATE_PLAY_DOING = 320;
    public final int MEDIA_STATE_PLAY_PAUSE = 330;
    public final int MEDIA_STATE_PREPARE = 340;

    private int mDeviceState = MEDIA_STATE_UNDEFINE;

    private static class Holder {
        private static final TTBGMPlayManage instance = new TTBGMPlayManage();
    }

    public static TTBGMPlayManage instance() {
        return Holder.instance;
    }

    public int nowPlayHashcode;

    public MusicEntity nowPlayMusic;


    private List<BGMPlayCallBack> listenerList;


    public void play(BgmAdapter adapter, MusicEntity entity) {
        if (nowPlayMusic == null || nowPlayHashcode == 0){
            if (mMediaPlayer !=null){
                if (mMediaPlayer.isPlaying()) {
                    mMediaPlayer.stop();
                }
                mMediaPlayer.release();
                mMediaPlayer = null;
            }
            this.nowPlayHashcode = adapter.hashCode();
            this.nowPlayMusic = entity;
            prepare(nowPlayMusic.getLocalPath());
        }else {
            if (nowPlayHashcode == adapter.hashCode() && nowPlayMusic.getLocalPath().equals(entity.getLocalPath())) {
                if (mDeviceState == MEDIA_STATE_PLAY_PAUSE) {
                    resumeMedia();
                }else if (mDeviceState == MEDIA_STATE_PLAY_DOING) {
                    pauseMedia();
                }else if (mDeviceState == MEDIA_STATE_PLAY_STOP || mDeviceState == MEDIA_STATE_UNDEFINE){
                    prepare(nowPlayMusic.getLocalPath());
                }
            }else {
                stopMedia();
                this.nowPlayHashcode = adapter.hashCode();
                this.nowPlayMusic = entity;
                prepare(nowPlayMusic.getLocalPath());
            }
        }
    }

    public void stop(BgmAdapter adapter){
        if (nowPlayHashcode == adapter.hashCode()){
            if (mMediaPlayer!=null){
                mDeviceState = MEDIA_STATE_PLAY_STOP;
                mMediaPlayer.stop();
                mMediaPlayer.release();
                mMediaPlayer = null;
                if (listenerList != null) {
                    for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                        bgmPlayCallBack.playFinish(nowPlayHashcode,nowPlayMusic,true);
                    }
                }
                nowPlayHashcode = 0;
                nowPlayMusic = null;
            }
        }
    }

    public void stop(){
        if (mMediaPlayer!=null){
            mDeviceState = MEDIA_STATE_PLAY_STOP;
            mMediaPlayer.stop();
            mMediaPlayer.release();
            mMediaPlayer = null;
            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playFinish(nowPlayHashcode,nowPlayMusic,true);
                }
            }
            nowPlayHashcode = 0;
            nowPlayMusic = null;
        }
    }

    public void pauseBgm(BgmAdapter adapter){
        if (nowPlayHashcode == adapter.hashCode()){
            if (mMediaPlayer!=null){
                mDeviceState = MEDIA_STATE_PLAY_PAUSE;
                mMediaPlayer.pause();
                if (listenerList != null) {
                    for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                        bgmPlayCallBack.playPause(nowPlayHashcode,nowPlayMusic);
                    }
                }
            }
        }
    }



    /**
     * 准备播放
     * @param path
     */
    private void prepare(String path) {
        try {
            mMediaPlayer = new MediaPlayer();
            mMediaPlayer.setOnCompletionListener(mPlayCompetedListener);
            mMediaPlayer.setOnErrorListener(mPlayErrorListener);
            mDeviceState = MEDIA_STATE_PREPARE;
            mMediaPlayer.setDataSource(path);
            mMediaPlayer.prepareAsync();
            mMediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    if (mMediaPlayer != null) { //开始播放
                        mDeviceState = MEDIA_STATE_PLAY_DOING;
                        if (listenerList != null) {
                            for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                                bgmPlayCallBack.playStart(nowPlayHashcode,nowPlayMusic);
                            }
                        }
                        mMediaPlayer.start();
                        mMediaPlayer.setVolume(1.0f, 1.0f);
                    }
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
            mDeviceState = MEDIA_STATE_UNDEFINE;
            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playError(nowPlayHashcode,nowPlayMusic);
                }
            }
            if (mMediaPlayer !=null){
                mMediaPlayer.stop();
                mMediaPlayer.release();
                mMediaPlayer = null;
            }
            nowPlayHashcode = 0;
            nowPlayMusic = null;
        }
    }


    /**
     * 停止播放
     */
    private void stopMedia() {
        if (mMediaPlayer != null && mDeviceState == MEDIA_STATE_PLAY_DOING) {
            mMediaPlayer.stop();
            mMediaPlayer.release();
            mMediaPlayer = null;
            mDeviceState = MEDIA_STATE_PLAY_STOP;
            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playFinish(nowPlayHashcode,nowPlayMusic,true);
                }
            }

            nowPlayHashcode = 0;
            nowPlayMusic = null;
        }
    }

    /**
     * 暂停播放
     */
    private void pauseMedia() {
        if (mMediaPlayer != null && mDeviceState == MEDIA_STATE_PLAY_DOING) {
            mDeviceState = MEDIA_STATE_PLAY_PAUSE;
            mMediaPlayer.pause();
            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playPause(nowPlayHashcode,nowPlayMusic);
                }
            }
        }
    }

    /**
     * 继续播放
     */
    private void resumeMedia(){
        if (mMediaPlayer != null && mDeviceState == MEDIA_STATE_PLAY_PAUSE) {
            mDeviceState = MEDIA_STATE_PLAY_DOING;
            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playStart(nowPlayHashcode,nowPlayMusic);
                }
            }
            mMediaPlayer.start();
        }
    }

    /**
     * 播放器结束监听
     */
    private MediaPlayer.OnCompletionListener mPlayCompetedListener = new MediaPlayer.OnCompletionListener() {
        @Override
        public void onCompletion(MediaPlayer mp) {
            mDeviceState = MEDIA_STATE_UNDEFINE;
            if (mMediaPlayer!=null) {
                mMediaPlayer.stop();
                mMediaPlayer.release();
                mMediaPlayer = null;
            }

            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playFinish(nowPlayHashcode,nowPlayMusic,false);
                }
            }
            nowPlayHashcode = 0;
            nowPlayMusic = null;
        }
    };

    private MediaPlayer.OnErrorListener mPlayErrorListener = new MediaPlayer.OnErrorListener() {
        @Override
        public boolean onError(MediaPlayer mp, int what, int extra) {
            mDeviceState = MEDIA_STATE_PLAY_STOP;
            mMediaPlayer.release();
            if (listenerList != null) {
                for (BGMPlayCallBack bgmPlayCallBack : listenerList) {
                    bgmPlayCallBack.playError(nowPlayHashcode,nowPlayMusic);
                }
            }
            mMediaPlayer = null;
            nowPlayHashcode = 0;
            nowPlayMusic = null;
            return false;
        }
    };



    public void addBgmPlayCallBack(BGMPlayCallBack bgmPlayCallBack){
        if (listenerList == null) listenerList = new ArrayList<>();
        if (!listenerList.contains(bgmPlayCallBack))
            listenerList.add(bgmPlayCallBack);
    }

    public void removeBgmPlayCallBack(BGMPlayCallBack bgmPlayCallBack){
        if (listenerList!=null)
            listenerList.remove(bgmPlayCallBack);
    }

    /**
     * 播放录音回调监听
     */
    public interface BGMPlayCallBack {

        //播放暂停
        void playPause(int hashcode,MusicEntity entity);

        //播放开始
        void playStart(int hashcode,MusicEntity entity);

        //播放结束
        void playFinish(int hashcode,MusicEntity entity,boolean clear);

        //播放错误
        void playError(int hashcode,MusicEntity entity);
    }


}
