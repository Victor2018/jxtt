package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;


public class MusicRootEntity implements Serializable {

//    private List<MusicEntity> hots;
    private List<MusicEntity> recs;
    private List<MusicEntity> others;

//    public List<MusicEntity> getHots() {
//        return hots;
//    }

//    public void setHots(List<MusicEntity> hots) {
//        this.hots = hots;
//    }

    public List<MusicEntity> getRecs() {
        return recs;
    }

    public void setRecs(List<MusicEntity> recs) {
        this.recs = recs;
    }

    public List<MusicEntity> getOthers() {
        return others;
    }

    public void setOthers(List<MusicEntity> others) {
        this.others = others;
    }
}
