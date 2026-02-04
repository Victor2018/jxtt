package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 搜索列表视频info
 * @params
 */

public class SearchVideoInfo implements Serializable {

    public SearchVideoInfo() {
    }

    private int videoNum;
    private int countNum;
    private List<TTVideoInfo> data;

    public int getVideoNum() {
        return videoNum;
    }

    public void setVideoNum(int videoNum) {
        this.videoNum = videoNum;
    }

    public int getCountNum() {
        return countNum;
    }

    public void setCountNum(int countNum) {
        this.countNum = countNum;
    }

    public List<TTVideoInfo> getData() {
        return data;
    }

    public void setData(List<TTVideoInfo> data) {
        this.data = data;
    }
}
