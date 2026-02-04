package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (18/1/23)
 */
public interface TTSetHomeTownPresenter extends BasePresenter {

    void getHomeAddress();
    void setHomeAddress(String prov,int provId, final String city,int cityId, String area,int areaId,final String town,int townId, final String address);

}
