package cn.tfb.msshop.ttlibrary.util.points.entity;

/**
 * @author AJY
 * @date 2019/10/29
 * @description
 */
public class PSquareActionDataBean<T> extends BaseSensorsDataBean<T> {
    public int Action_Kind;

    public PSquareActionDataBean(int action_kind,T t) {
        super("Headline_SquarePage_Click");
        this.Action_Kind = action_kind;
        this.Detail_Info = t;
    }
}
