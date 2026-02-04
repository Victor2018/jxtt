package cn.tfb.msshop.module.login.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.module.login.entity.LoginEntity;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/10)
 */
public interface ILoginView extends BaseView {

    void loginSuccess(LoginEntity loginEntity, String retCode);
    void loginFail(String retMsg);
    void getSmsCodeSuccess();
    void smsLoginSuccess(LoginEntity loginEntity, String retCode);
    void smsLoginFail(String retMsg);

    String getPhone();
    String getPassword();
    String getSmsCode();

}
