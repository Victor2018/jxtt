package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.ui.BaseView;

public class MyBasePresenterImpl<T extends BaseView> extends BasePresenterImpl<T> {

    public int pageSize = 20;
    public int pageNo = 1;


    public MyBasePresenterImpl(T view) {
        super(view);
    }

    @Override
    public void onResume() {

    }


    public void  updatePageNo(boolean isMore){
        if (!isMore) pageNo=1;
        else pageNo ++;
    }

    public void revertPageNo(){
        if (pageNo>1)
            pageNo--;
    }


    public int getPageSize() {
        return pageSize;
    }

    public int getPageNo() {
        return pageNo;
    }
}
