package cn.tfb.msshop.ttlibrary.entity;

/**
 * @author AJY
 * @date 2019/11/4
 * @description
 */
public class FilterInfo {
    public String name;
    public int imgRes;
    public int filterImgRes;
    public int defLevel = 5;

    public FilterInfo(String name, int imgRes, int filterImgRes, int defLevel) {
        this.name = name;
        this.imgRes = imgRes;
        this.filterImgRes = filterImgRes;
        this.defLevel = defLevel;
    }

    public FilterInfo(String name, int imgRes, int filterImgRes) {
        this.name = name;
        this.imgRes = imgRes;
        this.filterImgRes = filterImgRes;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof FilterInfo){
            if (this.name.equals(((FilterInfo) obj).name) && filterImgRes == ((FilterInfo) obj).filterImgRes){
                return true;
            }
        }
        return super.equals(obj);
    }
}
