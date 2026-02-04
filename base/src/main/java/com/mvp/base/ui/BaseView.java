package com.mvp.base.ui;/**
 * Created by fengyin on 7/11/16.
 */

import android.content.Context;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-11 10:39
 * @package com.ccb.svca.base.ui
 * @description BaseView
 * @params
 */
public interface BaseView {

    void alert(String msg);

    void toast(String msg);

    void showProgress(String msg);

//    void showLoginTimeOutDialog();

    void hideProgress();

    void showRequestFail();

    void alertRequestSuccess();

    Context getContext();
}