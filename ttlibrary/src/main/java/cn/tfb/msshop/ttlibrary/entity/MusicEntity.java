package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/5)
 */
public class MusicEntity implements Serializable {

    private int id;
    private String name;
    private String writer;
    private String musicUrl;
    private String musicLogo;
    private String duration;
    private int progress;
    private String localPath;
    public int status = STATE_UNDOWNLOAD;
    private int delFlag;
    private boolean isNewRecord;
    private int isDel;
    private String createTime;
    private int useNum;
    private int listSts;
    private boolean isPlaying;
    public String createDate;
    public String remarks;

    //收藏和取消收藏才用的
    public String collectId;
    public String musicId;
    public String opType;
    public String userId;
    //
    public static final int STATE_UNDOWNLOAD = 1;
    public static final int STATE_DOWNLOADING = 2;
    public static final int STATE_DOWNLOADED = 3;
    public static final int STATE_PLAY = 4;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWriter() {
        return writer;
    }

    public void setWriter(String writer) {
        this.writer = writer;
    }

    public String getMusicUrl() {
        return musicUrl;
    }

    public void setMusicUrl(String musicUrl) {
        this.musicUrl = musicUrl;
    }

    public String getMusicLogo() {
        return musicLogo;
    }

    public void setMusicLogo(String musicLogo) {
        this.musicLogo = musicLogo;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void setPlaying(boolean playing) {
        isPlaying = playing;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(int delFlag) {
        this.delFlag = delFlag;
    }

    public boolean isNewRecord() {
        return isNewRecord;
    }

    public void setNewRecord(boolean newRecord) {
        isNewRecord = newRecord;
    }

    public int getIsDel() {
        return isDel;
    }

    public void setIsDel(int isDel) {
        this.isDel = isDel;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public int getUseNum() {
        return useNum;
    }

    public void setUseNum(int useNum) {
        this.useNum = useNum;
    }

    public int getListSts() {
        return listSts;
    }

    public void setListSts(int listSts) {
        this.listSts = listSts;
    }
}
