package cn.tfb.msshop.ttlibrary.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Build;
import android.support.annotation.IdRes;
import android.support.annotation.IntRange;
import android.support.annotation.LayoutRes;
import android.support.annotation.RequiresApi;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;


public class StatusLayout extends FrameLayout {

    public static final int LOADING = 1;
    public static final int NET_ERROR = 2;
    public static final int EMPTY = 3;
    public static final int CONTENT = 0;


    private int lastStatus = CONTENT;

    private int status = LOADING;

    private View loadingView;

    private View emptyView;

    private View netErrorView;

    private List<View> itemViews;

    private SparseArray<View> customMap;

    private View nowShowView;

    public StatusLayout(Context context) {
        this(context,null);
    }

    public StatusLayout(Context context, AttributeSet attrs) {
        this(context, attrs,0);
    }

    public StatusLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context.obtainStyledAttributes(attrs,R.styleable.StatusLayout,defStyleAttr,0));
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public StatusLayout(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context.obtainStyledAttributes(attrs,R.styleable.StatusLayout,defStyleAttr,defStyleRes));
    }

    private void init(TypedArray ta){
        int loadingViewRes = ta.getResourceId(R.styleable.StatusLayout_loadingLayout,0);
        int emptyViewRes = ta.getResourceId(R.styleable.StatusLayout_emptyLayout,0);
        int netErrorViewRes = ta.getResourceId(R.styleable.StatusLayout_netErrorLayout,0);
        status = ta.getInt(R.styleable.StatusLayout_firstStatus,0);
        ta.recycle();
        if (loadingViewRes!=0)
        loadingView = LayoutInflater.from(getContext()).inflate(loadingViewRes,this,false);
        if (emptyViewRes != 0)
        emptyView = LayoutInflater.from(getContext()).inflate(emptyViewRes,this,false);
        if (netErrorViewRes != 0)
        netErrorView = LayoutInflater.from(getContext()).inflate(netErrorViewRes,this,false);
    }


    public void setStatus(int status){
        this.status = status;
        refreshView();
        requestLayout();
    }

    public int getStatus() {
        return status;
    }

    private void refreshView(){
        if (lastStatus == status){
            return;
        }
        if (status != CONTENT){
            if (lastStatus == CONTENT) {
                if (itemViews == null) {
                    itemViews = new ArrayList<View>();
                    for (int i = 0; i < getChildCount(); i++) {
                        itemViews.add(getChildAt(i));
                        getChildAt(i).setVisibility(GONE);
                    }
                }
            }
            removeView(nowShowView);
            switch (status){
                case EMPTY:
                    if (emptyView!=null) {
//                        removeAllViews();

                        nowShowView = emptyView;
                        addView(nowShowView);
                        lastStatus = status;
                    }
                    break;
                case LOADING:
                    if (loadingView!=null) {
                        nowShowView = loadingView;
                        addView(nowShowView);
                        lastStatus = status;
                    }
                    break;
                case NET_ERROR:
                    if (netErrorView!=null) {
                        nowShowView = netErrorView;
                        addView(nowShowView);
                        lastStatus = status;
                    }
                    break;
                default:
                    View customView = customMap.get(status,null);
                    if (customView!=null) {
                        nowShowView = customView;
                        addView(nowShowView);
                        lastStatus = status;
                    }
                    break;
            }
        }else{
//            removeAllViews();
            removeView(nowShowView);
            nowShowView = null;
            for (View itemView : itemViews) {
//                addView(itemView);
                itemView.setVisibility(VISIBLE);
            }
            lastStatus = status;
        }
    }


    public StatusLayout setEmptyViewClick(OnClickListener listener){
        if (emptyView!=null)
            emptyView.setOnClickListener(listener);
        return this;
    }

    public StatusLayout addEmptyViewChildClick(@IdRes int ids , OnClickListener listener){
        if (emptyView == null) return this;
        emptyView.findViewById(ids).setOnClickListener(listener);
        return this;
    }

    public StatusLayout setNetErrorViewClick(OnClickListener listener){
        if (netErrorView!=null)
            netErrorView.setOnClickListener(listener);
        return this;
    }

    public StatusLayout addNetErrorViewChildClick(@IdRes int ids , OnClickListener listener){
        if (netErrorView == null) return this;
        netErrorView.findViewById(ids).setOnClickListener(listener);
        return this;
    }

    public StatusLayout setLoadingViewClick(OnClickListener listener){
        if (loadingView!=null)
            loadingView.setOnClickListener(listener);
        return this;
    }

    public StatusLayout addLoadingViewChildClick(@IdRes int ids , OnClickListener listener){
        if (loadingView == null) return this;
        loadingView.findViewById(ids).setOnClickListener(listener);
        return this;
    }

    public StatusLayout addCustomStatusView(@IntRange(from = 4) int status, View view){
        if (customMap == null) customMap = new SparseArray<>();
        customMap.put(status,view);
        return this;
    }

    public View getLoadingView(){
        return loadingView;
    }

    public View getEmptyView(){
        return emptyView;
    }

    public View getNetErrorView() {
        return netErrorView;
    }

    public <T extends View> T getLoadingViewChild(@IdRes int idRes){
        return loadingView.findViewById(idRes);
    }

    public <T extends View> T getEmptyViewChild(@IdRes int idRes){
        return emptyView.findViewById(idRes);
    }

    public <T extends View> T getNetErrorViewChild(@IdRes int idRes) {
        return netErrorView.findViewById(idRes);
    }

    public void setLoadingView(View loadingView) {
        this.loadingView = loadingView;
    }

    public void setNetErrorView(View netErrorView) {
        this.netErrorView = netErrorView;
    }

    public void setEmptyView(View emptyView) {
        this.emptyView = emptyView;
    }

    public void setLoadingView(@LayoutRes int res){
        loadingView = LayoutInflater.from(getContext()).inflate(res,this,false);
    }

    public void setNetErrorView(@LayoutRes int res){
        netErrorView = LayoutInflater.from(getContext()).inflate(res,this,false);
    }


    public void setEmptyView(@LayoutRes int layoutRes){
        emptyView = LayoutInflater.from(getContext()).inflate(layoutRes,this,false);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
//        refreshView();
    }
}
