package cn.tfb.msshop.ttlibrary.util.points.entity;

/**
 * @author AJY
 * @date 2019/9/26
 * @description
 */
public class PSquareLoginDataBean<T> extends BaseSensorsDataBean<T>{

    public int Square_Enter;//1：进入广场 0：退出广场(只有从广场页离开才算)

    public PSquareLoginDataBean(int login,T details_info) {
        super("Headline_Square_Enter");
        this.Square_Enter = login;
        this.Detail_Info = details_info;
    }
}
