package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;
import java.util.Map;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public interface TTPublishImgView extends BaseView {

    Map getParamMap(List<String> uploadList);

    void publishImgSuccess(int id);

    void showLoadingDialog();

    void dismissLoadingDialog();
}
