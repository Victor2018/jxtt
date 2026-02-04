package cn.tfb.msshop.ttlibrary.util.points.entity;

import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;

/**
 * @author AJY
 * @date 2019/9/26
 * @description
 */
public class PPublishVideoBean extends BaseSensorsDataBean<String> {
    public String Video_Id;
    public String Video_Desc;
    public String Video_Tag;
    public String Video_Long;
    public String Music_Name;
    public String Music_Write;
    public String Video_Topic;
    public String Video_Address;
    public String Add_GoodsID;
    public int Allow_download; //是否允许下载  0允许 1不允许
    public int Save_local;      //0:不保存；1:保存到本地；



    public PPublishVideoBean(int videoId,TXUGCPublishTypeDef.TXPublishParam param) {
        super("Headline_Video_Release");
        if (param == null) return;
        this.Video_Id = videoId+"";
        this.Video_Desc = param.fileName;
        this.Video_Long = param.duration+"";
        if (param.musicInfo!=null) {
            this.Music_Name = param.musicInfo.getName();
            this.Music_Write = param.musicInfo.getWriter();
        }
        this.Video_Topic = param.topicId+"";
        this.Video_Address = param.address;
        if (param.productInfo!=null) {
            this.Add_GoodsID = param.productInfo.productId+"";
        }else if (param.serviceInfo!=null){
            this.Add_GoodsID = param.serviceInfo.id+"";
        }
        this.Allow_download = param.isDownload == 0?1:0;
        this.Save_local = param.hasSave?1:0;
    }
}
