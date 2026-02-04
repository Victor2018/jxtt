package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.DividerItemDecoration;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.widget.LinearLayout;

import cn.tfb.msshop.ttlibrary.widget.DividerBaseItemDecoration;


/**
 * 设置RecyclerView属性工具类
 * 需要搭配万能RecyclerView分割线类 {@link DividerBaseItemDecoration} 使用
 * Created by ajy on 2017/6/30.
 *
 */

public class RvUtils {


    //水平
    public static final int HORIZONTAL_LIST = RecyclerView.HORIZONTAL;
    //垂直
    public static final int VERTICAL_LIST = RecyclerView.VERTICAL;
    //水平+垂直
    public static final int BOTH_SET = 2;

    //上下文
    private final Context context;
    //布局管理器
    private RecyclerView.LayoutManager layoutManager;
    //分割线
    private RecyclerView.ItemDecoration itemDecoration;
    //是否绘制分割线
    private boolean isDrawDivider;
    //是否绘制最后一列 行分割线  默认绘制
    private boolean isDrawLast = true;
    //分隔线图片ID
    private int drawableId;
    //分隔线图片高度
    private int dividerHeight;
    //分隔线颜色
    private int dividerColor;
    //是否为 Grid布局形式
    private boolean isGridLayout;
    //Grid布局列数
    private int gridRow;
    //布局方向 默认为垂直排列
    private int oriention = VERTICAL_LIST;
    //分割线方向 默认垂直排列分隔线
    private int dividerOriention = oriention;

    private boolean isScrollVertical = true;
    private boolean isScrollHorizontal = true;

    /**
     * 是否启动item动画
     */
    private boolean enableAnim;


    private RecyclerView.OnItemTouchListener listener;
    private RecyclerView.Adapter adapter;

    //绑定布局，并且初始化
    public static RvUtils with(Context context){
        return new RvUtils(context);
    }
    //初始化
    private RvUtils(Context context){
        this.context = context;
        this.isDrawDivider = false;
        this.isDrawLast = true;
    }

    /**
     * 设置为Grid布局
     *
     * @param row  列数
     * @return
     */
    public RvUtils gridLayout(int row){
        isGridLayout = true;
//        dividerOriention = 3;
        gridRow = row;
        return this;
    }


    /**
     * 设置布局管理器
     * @param layoutManager 布局管理器
     * @return
     */
    public RvUtils layoutManager(RecyclerView.LayoutManager layoutManager){
        this.layoutManager = layoutManager;
        return this;
    }

    /**
     * 设置分割线
     * @param itemDecoration 分割线
     * @return
     */
    public RvUtils itemDecoration(RecyclerView.ItemDecoration itemDecoration){
        this.itemDecoration = itemDecoration;
        isDrawDivider = true;
        return this;
    }

    /**
     * 是否启动item动画
     * @param enableAnim
     * @return
     */
    public RvUtils enableItemAnim(boolean enableAnim){
        this.enableAnim  = enableAnim;
        return this;
    }

    /**
     * 设置布局方向
     * @param oriention 布局方向
     * @return
     */
    public RvUtils oriention(int oriention){
        this.oriention = oriention;
        return this;
    }

    /**
     * 设置是否可垂直滑动
     * @param isScrollVertical
     * @return
     */
    public RvUtils scrollVertical(boolean isScrollVertical){
        this.isScrollVertical = isScrollVertical;
        return this;
    }

    /**
     * 设置是否可水平滑动
     * @param isScrollHorizontal
     * @return
     */
    public RvUtils ScrollHorizontal(boolean isScrollHorizontal){
        this.isScrollHorizontal = isScrollHorizontal;
        return this;
    }

    /**
     * 设置分割线方向
     * @param oriention
     * @return
     */
    public RvUtils dividerOriention(int oriention){
        dividerOriention = oriention;
        return  this;
    }

    /**
     * 设置是否绘制最后一列  行分割线
     * @param isDrawLast
     * @return
     */
    public RvUtils isDrawLast(boolean isDrawLast){
        this.isDrawLast = isDrawLast;
        return this;
    }

    /**
     * 设置分隔线图片ID
     * @param drawableId
     * @return
     */
    public RvUtils drawableId(int drawableId){
        if (drawableId>0) {
            this.drawableId = drawableId;
            this.isDrawDivider = true;
        }
        return this;
    }


    public RvUtils drawable(Drawable drawable){
        return this;
    }

    /**
     * 设置是否绘制分隔线
     * @param isDrawDivider
     * @return
     */
    public RvUtils isDrawDivider(boolean isDrawDivider){
        this.isDrawDivider = isDrawDivider;
        return this;
    }

    /**
     * 设置分割线高度
     * @param dividerHeight
     * @return
     */
    public RvUtils dividerHeight(int dividerHeight){
        if (dividerHeight>0) {
            this.isDrawDivider = true;
            this.dividerHeight = dividerHeight;
        }
        return this;
    }

    /**
     * 设置分割线颜色
     * @param dividerColor
     * @return
     */
    public RvUtils dividerColor(int dividerColor){
            this.dividerColor = dividerColor;
        return this;
    }

    public RvUtils dividerColorRes(int colorRes){
        return this.dividerColor(ContextCompat.getColor(context,colorRes));
    }


    /**
     * 设置点击事件
     *
     */
    public RvUtils listener(RecyclerView.OnItemTouchListener listener){
        this.listener = listener;
        return this;
    }

    /**
     * 设置适配器
     *
     * @return
     */
    public RvUtils adapter(RecyclerView.Adapter adapter){
        this.adapter = adapter;
        return this;
    }

    /**
     * 绑定RecyclerView  设置其属性
     * @param recyclerView
     * @return
     */
    public RecyclerView into(RecyclerView recyclerView){
        setRecycleView(recyclerView);
        return recyclerView;
    }

    /**
     * 设置RecycleView的属性
     */
    private void setRecycleView(RecyclerView recyclerView) {
        if (recyclerView == null){
            new RuntimeException("you must set method into(RecyclerView recyclerView) fist...");
            return;
        }
        // 初始化 布局管理器
        if (layoutManager==null){
            if (isGridLayout){
                layoutManager = new GridLayoutManager(context,gridRow,oriention,false){
                    @Override
                    public boolean canScrollVertically() {
                        return isScrollVertical&& oriention == LinearLayout.VERTICAL;
                    }

                    @Override
                    public boolean canScrollHorizontally() {
                        return isScrollHorizontal && oriention == LinearLayout.HORIZONTAL;
                    }
                };
            }else{
                layoutManager = new LinearLayoutManager(context,oriention,false){
                    @Override
                    public boolean canScrollVertically() {
                        return isScrollVertical&& oriention == LinearLayout.VERTICAL;
                    }

                    @Override
                    public boolean canScrollHorizontally() {
                        return isScrollHorizontal && oriention == LinearLayout.HORIZONTAL;
                    }
                };
            }
        }
        //初始化 分割线
        if (itemDecoration == null&&isDrawDivider){
            if (drawableId == 0 && dividerHeight == 0 && dividerColor == 0){
                itemDecoration = new DividerItemDecoration(context, DividerItemDecoration.VERTICAL);
            }else{
                if (drawableId!=0) itemDecoration = new DividerBaseItemDecoration(context,dividerOriention,drawableId,isDrawLast);
                else itemDecoration = new DividerBaseItemDecoration(context,dividerOriention,dividerHeight,dividerColor,isDrawLast);
            }
        }

        if (layoutManager ==null){
            new RuntimeException("you must set layoutManager fist...");
            return;
        }
        recyclerView.setLayoutManager(layoutManager);
        if (itemDecoration != null && isDrawDivider)
            recyclerView.addItemDecoration(itemDecoration);
        if (listener !=null)
            recyclerView.addOnItemTouchListener(listener);
        if (adapter != null)
            recyclerView.setAdapter(adapter);
        RecyclerView.ItemAnimator anim = recyclerView.getItemAnimator();
        if (anim instanceof SimpleItemAnimator){
            ((SimpleItemAnimator) anim).setSupportsChangeAnimations(enableAnim);
        }
    }

//    public static void setSimpleBaseRecycle(Context context, RecyclerView view, RecyclerView.LayoutManager lm,boolean isDrawDivider ,int dividerOrientation,int drawableRes,int dividerHeight,int dividerColor,boolean isDrawLast){
//        view.setLayoutManager(lm);
//        if (isDrawDivider) view.addItemDecoration(new DividerBaseItemDecoration(context,dividerOrientation,drawableRes,dividerHeight,dividerColor,isDrawLast));
//    }

}
