package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public interface IHometownTouTiaoPresenter extends BasePresenter {

    void getHeadlineVideoList(boolean isMore,String issueTime);
    void getHotVideoList(boolean isMore);
    void setPageNo(int pageNo);
}
