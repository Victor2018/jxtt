package cn.tfb.msshop.ttlibrary.entity;

/**
 * @author AJY
 * @date 2019/11/4
 * @description
 */
public class TTVideoPasterInfo {
    public int id;
    public String name;
    public String pasterUrl;

    public String localPath;
    public int progress;
    public boolean hasDownload;
    public boolean isDownloading;

    public TTVideoPasterInfo(String path) {
        this.pasterUrl = path;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof TTVideoPasterInfo){
            if (this.pasterUrl.equals(((TTVideoPasterInfo) obj).pasterUrl) &&  this.id == ((TTVideoPasterInfo) obj).id){
                return true;
            }
        }
        return super.equals(obj);
    }
}
