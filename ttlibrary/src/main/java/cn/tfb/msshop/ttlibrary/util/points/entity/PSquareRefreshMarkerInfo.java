package cn.tfb.msshop.ttlibrary.util.points.entity;

/**
 * @author AJY
 * @date 2019/10/29
 * @description
 */
public class PSquareRefreshMarkerInfo {
    public int SharkType; //1/2/3 点击摇一摇刷新/物理摇一摇刷新/滑动页面刷新

    public PSquareRefreshMarkerInfo(int sharkType) {
        SharkType = sharkType;
    }
}
