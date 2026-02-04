package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.ScorerInfo;

public interface ITTScorerView extends BaseView {

    void getRegistrarListSuccess(List<ScorerInfo> list);

    void getRegistrarListError();

    void delRegistrarSuccess(int id);
}
