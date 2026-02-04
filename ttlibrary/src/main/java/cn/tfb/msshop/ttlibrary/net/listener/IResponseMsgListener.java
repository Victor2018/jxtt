package cn.tfb.msshop.ttlibrary.net.listener;/**
 * Created by fengyin on 7/15/16.
 */

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-15 11:09
 * @package com.ccb.svca.base.listener
 * @description IReponseListener
 * @params
 */
public interface IResponseMsgListener<T> {

    void onSuccess(T t, String retMsg);

    void onFail(String retMsg, String retCode);

//    void beforeRequest();
//
//    void afterRequest();

//    void loginTimeOut();

//    void connectNetworkFail(String msg);
}
