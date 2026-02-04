package cn.tfb.msshop.ttlibrary.base;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mvp.base.fragment.BaseFragment;
import com.mvp.base.presenter.BasePresenter;

/**
 * @author AJY
 * @date 2019/10/17
 * @description
 */
public abstract class TTBaseFragment<T extends BasePresenter> extends BaseFragment<T> {

    private boolean isCreate = false;
    private boolean hasLoadData = false;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);
        isCreate = true;
        return view;
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void registerListener() {

    }


    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser){
            if (isCreate && !hasLoadData){
                hasLoadData = true;
                lazyInitData();
            }else if (isCreate){
                onVisible();
            }
        }else{
            if (isCreate){
                onHint();
            }
        }
    }


    /**
     * 当FragmentTransaction show()、hide() fragment 时调用
     * @param hidden
     */
//    @Override
//    public void onHiddenChanged(boolean hidden) {
//        super.onHiddenChanged(hidden);
//        if (isCreate){
//            if (hidden){
//                onHint();
//            }else{
//                onVisible();
//            }
//        }
//    }

    /**
     * 懒加载数据
     */
    protected void lazyInitData(){

    }

    /**
     * fragment可见
     */
    protected void onVisible(){

    }

    /**
     * fragment不可见
     */
    protected void onHint(){

    }


}
