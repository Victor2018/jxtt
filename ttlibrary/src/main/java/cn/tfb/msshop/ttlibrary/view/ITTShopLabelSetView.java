package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTShopLabelInfo;

/**
 * @author AJY
 * @date 2019/10/21
 * @description
 */
public interface ITTShopLabelSetView extends BaseView {

    void getShopLabelListSuccess(List<TTShopLabelInfo> list);

    void getShopLabelListFail();

    void saveShopLabelSuccess();
}
