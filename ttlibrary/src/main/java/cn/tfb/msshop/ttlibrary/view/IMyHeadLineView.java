package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.entity.TTMyData;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;

public interface IMyHeadLineView extends BaseView {

    void getMyVideoSuccess(MineVideoEntity entity, boolean isMore);

    void getMyVideoFail(Boolean isMore);

    void delVideoSuccess(int videoId);

    void getHomeAddressSuccess(AddressInfo info);

    void getHomeAddressFailed(String rstMsg);

    void getHasStation(String status);

    void checkBlacklistSuccess(TTUserAccount entity);

}
