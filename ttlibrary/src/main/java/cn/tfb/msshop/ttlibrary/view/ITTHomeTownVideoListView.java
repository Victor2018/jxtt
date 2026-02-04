package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;

/**
 * @author AJY
 * @date 2019/3/22
 * @description
 */
public interface ITTHomeTownVideoListView extends BaseView {

    void getHomeTownVideoListSuccess(List<TTVideoInfo> list,boolean isMore);

    void getHomeTownVideoListFail(String retCode,boolean isMore);
}
