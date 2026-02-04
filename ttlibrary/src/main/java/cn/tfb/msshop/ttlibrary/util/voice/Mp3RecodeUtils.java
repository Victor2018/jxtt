package cn.tfb.msshop.ttlibrary.util.voice;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.os.Process;
import android.support.annotation.NonNull;

import com.BaseRecorder;
import com.czt.mp3recorder.DataEncodeThread;
import com.czt.mp3recorder.PCMFormat;
import com.czt.mp3recorder.util.LameUtil;

import java.io.File;
import java.io.IOException;

import cn.tfb.msshop.ttlibrary.TTConfig;
import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

/**
 * @author AJY
 * @date 2019/7/12
 * @description
 */
public class Mp3RecodeUtils extends BaseRecorder {
    //=======================AudioRecord Default Settings=======================
    private static final int DEFAULT_AUDIO_SOURCE = MediaRecorder.AudioSource.MIC;
    /**
     * 以下三项为默认配置参数。Google Android文档明确表明只有以下3个参数是可以在所有设备上保证支持的。
     */
    private static final int DEFAULT_SAMPLING_RATE = 44100;//模拟器仅支持从麦克风输入8kHz采样率
    private static final int DEFAULT_CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO;
    /**
     * 下面是对此的封装
     * private static final int DEFAULT_AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
     */
    private static final PCMFormat DEFAULT_AUDIO_FORMAT = PCMFormat.PCM_16BIT;

    //======================Lame Default Settings=====================
    private static final int DEFAULT_LAME_MP3_QUALITY = 7;
    /**
     * 与DEFAULT_CHANNEL_CONFIG相关，因为是mono单声，所以是1
     */
    private static final int DEFAULT_LAME_IN_CHANNEL = 1;
    /**
     * Encoded bit rate. MP3 file will be encoded with bit rate 32kbps
     */
    private static final int DEFAULT_LAME_MP3_BIT_RATE = 32;

    //==================================================================

    /**
     * 自定义 每160帧作为一个周期，通知一下需要进行编码
     */
    private static final int FRAME_COUNT = 160;
    public static final int ERROR_TYPE = 22;


    private AudioRecord mAudioRecord = null;
    private DataEncodeThread mEncodeThread;
    private File mRecordFile;
    private VoiceRecordCallBack callBack;


    private short[] mPCMBuffer;
    private boolean mIsRecording = false;
    private boolean mSendError;
    private boolean mPause;
    //缓冲数量
    private int mBufferSize;
    //最大数量
    private int mMaxSize;
    //波形速度
    private int mWaveSpeed = 300;

    private static volatile Mp3RecodeUtils mp3Recode;

    private Mp3RecodeUtils() { }
    /**
     * 获取单例
     * @return
     */
    public static Mp3RecodeUtils getInstance(){
        if(mp3Recode == null){
            synchronized(VoiceManager.class){
                if(mp3Recode == null){
                    mp3Recode = new Mp3RecodeUtils();
                }
            }
        }
        return mp3Recode;
    }

    /**
     * SD卡是否可用
     */
    public static boolean isSDCardAvailable() {
        return Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState());
    }

    public static File recAudioDir(String path) {
        File file = new File(path);
        if (file.getParentFile()!=null && !file.getParentFile().exists()){
            file.mkdirs();
        }
        return file;
    }

    /**
     * 录音文件位置
     * @return
     */
    private String getRecordVoiceFilePath(){
        return TTConfig.getApplication().getExternalFilesDir("voice") + File.separator+VoiceTimeUtils.getTime() + ".mp3";
    }

    /**
     * Start recording. Create an encoding thread. Start record from this
     * thread.
     *
     * @throws IOException initAudioRecorder throws
     */
    public void start() {
        if (mIsRecording) {
            return;
        }
        if (!isSDCardAvailable()) return ;
        mRecordFile =  recAudioDir(getRecordVoiceFilePath());
        if (callBack!=null) callBack.recStart(true);
        Observable.create(new ObservableOnSubscribe<Integer>() {

            @Override
            public void subscribe(ObservableEmitter<Integer> emitter) {
                boolean isError = false;
                abandon = false;
                mIsRecording = true; // 提早，防止init或startRecording被多次调用
                try {
                    initAudioRecorder();
                    mAudioRecord.startRecording();
                    timeHandler.sendEmptyMessage(1);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                //设置线程权限
                Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);
                while (mIsRecording) {
                    int readSize = mAudioRecord.read(mPCMBuffer, 0, mBufferSize);
                    if (readSize == AudioRecord.ERROR_INVALID_OPERATION ||
                            readSize == AudioRecord.ERROR_BAD_VALUE) {
                        if (!mSendError) {
                            mSendError = true;
                            mIsRecording = false;
                            isError = true;
                            emitter.onError(new Throwable("没有麦克风权限"));
                            break;
                        }
                    } else {
                        if (readSize > 0) {
                            if (mPause) {
                                continue;
                            }
                            mEncodeThread.addTask(mPCMBuffer, readSize);
                            calculateRealVolume(mPCMBuffer, readSize);
                            emitter.onNext(getVolume());
                        } else {
                            if (!mSendError) {
                                mSendError = true;
                                mIsRecording = false;
                                isError = true;
                                emitter.onError(new Throwable("没有麦克风权限"));
                                break;
                            }
                        }
                    }
                }
                try {
                    // release and finalize audioRecord
                    mAudioRecord.stop();
                    mAudioRecord.release();
                    mAudioRecord = null;
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                // stop the encoding thread and try to wait
                // until the thread finishes its job
                if (!isError) {
                    emitter.onComplete();
                }
            }
        }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Integer>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(Integer s) {
                        if (callBack !=null) callBack.recVoiceGrade(s);
                    }

                    @Override
                    public void onError(Throwable e) {
                        timeHandler.removeCallbacksAndMessages(null);
                        e.printStackTrace();
                        if (callBack!=null) callBack.recError(e.getMessage());
                    }

                    @Override
                    public void onComplete() {
                        timeHandler.sendEmptyMessage(5);
                    }
                });
    }

    /**
     * 获取真实的音量。 [算法来自三星]
     *
     * @return 真实音量
     */
    @Override
    public int getRealVolume() {
        return mVolume;
    }

    /**
     * 获取相对音量。 超过最大值时取最大值。
     *
     * @return 音量
     */
    public int getVolume() {
        if (mVolume >= MAX_VOLUME) {
            return MAX_VOLUME;
        }
        return mVolume;
    }

    private static final int MAX_VOLUME = 2000;

    /**
     * 根据资料假定的最大值。 实测时有时超过此值。
     *
     * @return 最大音量值。
     */
    public int getMaxVolume() {
        return MAX_VOLUME;
    }

    public void stop() {
        mPause = false;
        mIsRecording = false;
    }

    public boolean isRecording() {
        return mIsRecording;
    }

    /**
     * Initialize audio recorder
     */
    private void initAudioRecorder() throws IOException {
        mBufferSize = AudioRecord.getMinBufferSize(DEFAULT_SAMPLING_RATE,
                DEFAULT_CHANNEL_CONFIG, DEFAULT_AUDIO_FORMAT.getAudioFormat());

        int bytesPerFrame = DEFAULT_AUDIO_FORMAT.getBytesPerFrame();
        /* Get number of samples. Calculate the buffer size
         * (round up to the factor of given frame size)
         * 使能被整除，方便下面的周期性通知
         * */
        int frameSize = mBufferSize / bytesPerFrame;
        if (frameSize % FRAME_COUNT != 0) {
            frameSize += (FRAME_COUNT - frameSize % FRAME_COUNT);
            mBufferSize = frameSize * bytesPerFrame;
        }

        /* Setup audio recorder */
        mAudioRecord = new AudioRecord(DEFAULT_AUDIO_SOURCE,
                DEFAULT_SAMPLING_RATE, DEFAULT_CHANNEL_CONFIG, DEFAULT_AUDIO_FORMAT.getAudioFormat(),
                mBufferSize);

        mPCMBuffer = new short[mBufferSize];
        /*
         * Initialize lame buffer
         * mp3 sampling rate is the same as the recorded pcm sampling rate
         * The bit rate is 32kbps
         *
         */
        LameUtil.init(DEFAULT_SAMPLING_RATE, DEFAULT_LAME_IN_CHANNEL, DEFAULT_SAMPLING_RATE, DEFAULT_LAME_MP3_BIT_RATE, DEFAULT_LAME_MP3_QUALITY);
        // Create and run thread used to encode data
        // The thread will
        mEncodeThread = new DataEncodeThread(mRecordFile, mBufferSize);
        mEncodeThread.start();
        mAudioRecord.setRecordPositionUpdateListener(mEncodeThread, mEncodeThread.getHandler());
        mAudioRecord.setPositionNotificationPeriod(FRAME_COUNT);
    }


    private Handler timeHandler = new Handler(new Handler.Callback() {
        private long startTime;
        private long recTime;
        private long hasRecTime;
        @Override
        public boolean handleMessage(@NonNull Message message) {
            if (message.what == 1){
                hasRecTime = 0;
                startTime = System.currentTimeMillis();
                timeHandler.sendEmptyMessageDelayed(2,200);
            }else if (message.what == 2){
                if (startTime == 0) return true;
                recTime = System.currentTimeMillis()-startTime+hasRecTime;
                VoiceTimeUtils ts = VoiceTimeUtils.timeSpanSecond(recTime/1000);
                if (callBack!=null) callBack.recDoing(recTime/1000, String.format("%02d:%02d:%02d",
                        ts.mSpanHour, ts.mSpanMinute, ts.mSpanSecond));
                timeHandler.sendEmptyMessageDelayed(2,200);
            }else if (message.what == 3){
                timeHandler.removeMessages(2);
                hasRecTime = System.currentTimeMillis()-startTime+hasRecTime;
                startTime = 0;
            }else if (message.what == 4){
                startTime = System.currentTimeMillis();
                timeHandler.sendEmptyMessageDelayed(2,200);
            }else if (message.what == 5){
                timeHandler.removeMessages(2);
                recTime = System.currentTimeMillis()-startTime+hasRecTime;
                VoiceTimeUtils ts = VoiceTimeUtils.timeSpanSecond(recTime/1000);
                if (callBack!=null && !abandon){
                    callBack.recFinish(recTime/1000,String.format("%02d:%02d:%02d",
                            ts.mSpanHour, ts.mSpanMinute, ts.mSpanSecond),mRecordFile.getAbsolutePath());
                }
                hasRecTime = 0;
                startTime =0;
                abandon = false;
                if (abandon) mRecordFile.delete();
            }
            return true;
        }
    });



    public boolean isPause() {
        return mPause;
    }

    /**
     * 暂停或继续录音
     */
    public void pauseOrResumeRecode() {
        if (!isRecording()) return;
        if (mPause) {
            timeHandler.sendEmptyMessage(4);
            this.mPause = false;
            if (callBack!=null) callBack.recResume();
        }else{
            timeHandler.sendEmptyMessage(3);
            this.mPause = true;
            if (callBack!=null) callBack.recPause("");
        }
    }


    private boolean abandon;

    /**
     * 放弃录音
     */
    public void abandonVoice(){
        abandon = true;
        stop();
    }


    public int getWaveSpeed() {
        return mWaveSpeed;
    }

    /**
     * pcm数据的速度，默认300
     * 数据越大，速度越慢
     */
    public void setWaveSpeed(int waveSpeed) {
        if (mWaveSpeed <= 0) {
            return;
        }
        this.mWaveSpeed = waveSpeed;
    }


    public void setVoiceRecodeCallBack(VoiceRecordCallBack callBack) {
        this.callBack = callBack;
    }
}
