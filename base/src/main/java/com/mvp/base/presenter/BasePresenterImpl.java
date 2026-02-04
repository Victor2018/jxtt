package com.mvp.base.presenter;/**
 * Created by fengyin on 7/11/16.
 */

import com.mvp.base.ui.BaseView;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-11 10:40
 * @package com.ccb.svca.base.presenter
 * @description BasePresenterImpl
 * @params
 */
public abstract class BasePresenterImpl<T extends BaseView> implements BasePresenter{
    protected T mView;

    public BasePresenterImpl(T view){
        mView = view;
    }

    public void setView(T view) {
        this.mView = view;
    }

    protected T getView(){
        return mView;
    }

    public boolean isViewAttached(){
        return mView != null;
    }

    private void detachView(){
        if(mView != null){
            mView = null;
        }
    }

    @Override
    public void onDestroy() {
        detachView();
    }
}
