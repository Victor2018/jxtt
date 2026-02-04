package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.AddressInfo;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (18/1/23)
 */
public interface ISettingAddressView extends BaseView {

    void setHomeAddressSuccess(String address, boolean isGet);
    void getHomeAddressSuccess(AddressInfo address);
    void getHomeAddressFailed(String msg);
    void setHomeAddressFailed(String msg);
}
