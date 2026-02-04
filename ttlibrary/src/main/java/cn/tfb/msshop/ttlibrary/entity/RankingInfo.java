package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/**
 * 更多榜单 实体
 */
public class RankingInfo implements Serializable {
    private int total;//话题id
    private int currentPageNo;//总投票数量
    private int currentReturnSize;//话题图片地址
    private List<MoreRankingInfo> data;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getCurrentPageNo() {
        return currentPageNo;
    }

    public void setCurrentPageNo(int currentPageNo) {
        this.currentPageNo = currentPageNo;
    }

    public int getCurrentReturnSize() {
        return currentReturnSize;
    }

    public void setCurrentReturnSize(int currentReturnSize) {
        this.currentReturnSize = currentReturnSize;
    }

    public List<MoreRankingInfo> getData() {
        return data;
    }

    public void setData(List<MoreRankingInfo> data) {
        this.data = data;
    }

    public RankingInfo() {
    }

}
