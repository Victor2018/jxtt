package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;

/**
 * @author AJY
 * @date 2019/10/18
 * @description
 */
public interface ITTAddProductView extends BaseView {
    void getProductListSuccess(List<ProductInfo> list,boolean isMore);
    void getProductListFail(String msg,boolean isMore);

    void getServiceListSuccess(ListEntity<ServiceInfo> list, boolean isMore);
    void getServiceListFail(String msg,boolean isMore);
}
