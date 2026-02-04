package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public interface ITTHomeTownPeopleView extends BaseView {
    void onPeopleList(HometownCircleData data);
    void onPeopleFail();

    void onDynamicList(List<TTTownDynamicInfo> list,boolean isMore);

    void onDynamicFail(boolean isMore);
}
