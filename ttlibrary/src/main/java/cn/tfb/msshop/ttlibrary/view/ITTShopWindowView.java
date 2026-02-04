package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public interface ITTShopWindowView extends BaseView {

    void onShopWindowInfo(TTShopWindowInfo info);

    void onShopWindowInfoFail();

    void onProductList(ListEntity<TTShopWindowProductInfo> entity, boolean isMore);

    void onProductListFail(boolean isMore);

    void onModifyName();

    void onModifyNameFail();

    void onAddProduct(TTShopWindowProductInfo info);

    void onDelProduct();

}
