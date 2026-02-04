package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/28)
 */
public interface ITTSearchResultView extends BaseView {

    void getSearchListSuccess(List<TTVideoInfo> list);
    void getSearchListFail();

    String getSearchKey();
    int getPage();

}
