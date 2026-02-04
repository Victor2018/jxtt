package cn.tfb.msshop.module.login.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import cn.tfb.msshop.module.login.entity.LoginEntity;
import cn.tfb.msshop.module.login.presenter.ILoginPresenter;
import cn.tfb.msshop.module.login.view.ILoginView;
import cn.tfb.msshop.net.listener.IResponseListenerNew;
import cn.tfb.msshop.net.netWork.NetWorkRequest;
import cn.tfb.msshop.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/10)
 */
public class LoginPresenterImpl extends BasePresenterImpl<ILoginView> implements ILoginPresenter {

    public LoginPresenterImpl(ILoginView view) {
        super(view);
    }

    @Override
    public void login() {
        NetWorkRequest.login(getView().getContext(),
                getView().getPhone(), getView().getPassword(), true, new IResponseListenerNew<LoginEntity>() {
                    @Override
                    public void onSuccess(LoginEntity loginEntity, String retCode) {
                        if (getView() == null) return;
                        getView().loginSuccess(loginEntity, retCode);
                    }

                    @Override
                    public void onFail(String retMsg, String retCode) {
                        if (getView() == null) return;
                        getView().loginFail(retMsg);
                    }
                });
    }

    @Override
    public void getSmsCode() {
        NetWorkRequest.getLoginSmsCode(getView().getContext(), getView().getPhone(), new IResponseListenerNew() {
            @Override
            public void onSuccess(Object o, String retCode) {
                if (getView() == null) return;
                getView().getSmsCodeSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    @Override
    public void smsLogin() {
        NetWorkRequest.smsLogin(getView().getContext(), getView().getPhone(), getView().getSmsCode(), new IResponseListenerNew<LoginEntity>() {
            @Override
            public void onSuccess(LoginEntity loginEntity, String retCode) {
                if (getView() == null) return;
                getView().smsLoginSuccess(loginEntity, retCode);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().smsLoginFail(retMsg);
            }
        });
    }

    @Override
    public void onResume() {

    }
}
