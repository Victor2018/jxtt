package cn.tfb.msshop.ttlibrary.entity;

/**
 * @author AJY
 * @date 2019/11/4
 * @description
 */
public class TTVideoBeautyInfo {
    public String name;
    public int imgRes;
    public int defLevel;

    public TTVideoBeautyInfo(String name, int imgRes, int defLevel) {
        this.name = name;
        this.imgRes = imgRes;
        this.defLevel = defLevel;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof TTVideoBeautyInfo){
            if (this.name.equals(((TTVideoBeautyInfo) obj).name)){
                return true;
            }
        }
        return super.equals(obj);
    }
}
