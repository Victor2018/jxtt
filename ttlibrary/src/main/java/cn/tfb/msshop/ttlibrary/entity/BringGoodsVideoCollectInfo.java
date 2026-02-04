package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

public class BringGoodsVideoCollectInfo implements Serializable {

    public int areaNum;
    public int areaTotalNum;
    public String backgroundPic;
    public int collectionNum;
    public int countNum;
    public int currDays;
    public List<TTVideoInfo> data;
}
