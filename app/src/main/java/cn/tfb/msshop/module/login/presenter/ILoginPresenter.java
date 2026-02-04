package cn.tfb.msshop.module.login.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/10)
 */
public interface ILoginPresenter extends BasePresenter {

    void login();
    void getSmsCode();
    void smsLogin();

}
