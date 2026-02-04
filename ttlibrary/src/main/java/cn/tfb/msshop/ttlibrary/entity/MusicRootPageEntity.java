package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

public class MusicRootPageEntity implements Serializable {

    private int pageNo;
    private int pageSize;
    private int listSts;

    public MusicRootPageEntity() {
    }

    public MusicRootPageEntity(int pageNo, int pageSize, int listSts) {
        this.pageNo = pageNo;
        this.pageSize = pageSize;
        this.listSts = listSts;
    }

    public MusicRootPageEntity(int pageNo, int pageSize) {
        this.pageNo = pageNo;
        this.pageSize = pageSize;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getListSts() {
        return listSts;
    }

    public void setListSts(int listSts) {
        this.listSts = listSts;
    }
}
