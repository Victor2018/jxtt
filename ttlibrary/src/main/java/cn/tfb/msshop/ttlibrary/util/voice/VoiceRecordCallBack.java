package cn.tfb.msshop.ttlibrary.util.voice;

/**
 * @author AJY
 * @date 2019/7/15
 * @description  录音回调监听
 */
public interface VoiceRecordCallBack {
    //录音中
    void recDoing(long time, String strTime);
    //录音中的声音频率等级
    void recVoiceGrade(int grade);
    //录音开始
    void recStart(boolean init);
    //录音暂停
    void recPause(String str);
    //录音结束
    void recFinish(long length, String strLength, String path);
    //暂停录制
    void recError(String msg);
    //继续录制
    void recResume();
}
