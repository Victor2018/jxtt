package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.victor.okhttp.library.annotation.HttpParms;
import com.victor.okhttp.library.data.Request;
import com.victor.okhttp.library.inject.HttpInject;
import com.victor.okhttp.library.module.HttpRequest;
import com.victor.okhttp.library.presenter.impl.BasePresenterImpl;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.BindHometownNumberReq;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackReq;
import cn.tfb.msshop.ttlibrary.view.BindHometownNumberView;
import cn.tfb.msshop.ttlibrary.view.CheckBlackView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicDetailPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  获取榜单详情Prestener实现
 * -----------------------------------------------------------------
 */
public class CheckBlackPresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private CheckBlackView checkBlackView;

    private int type = -1;


    public CheckBlackPresenterImpl(CheckBlackView checkBlackView) {
        this.checkBlackView = checkBlackView;
    }

    @Override
    public void onSuccess(T data) {
        if (checkBlackView == null) return;
        if (data == null) {
            checkBlackView.OnCheckBlack(null,"no data response",type);
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                checkBlackView.OnCheckBlack(data,"",type);
            } else {
                checkBlackView.OnCheckBlack(null,((BaseReq)data).resultMessage,type);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (checkBlackView == null) return;
        String msg = error.getMessage();
        if (error instanceof SocketTimeoutException) {
            //判断超时异常
            msg = "服务器繁忙，请稍后再试！";
        } else if (error instanceof ConnectException) {
            ////判断连接异常，
            msg = "服务器繁忙，请稍后再试！";
        } else if (error instanceof UnknownHostException) {
            ////判断连接异常，
            msg = "服务器繁忙，请稍后再试！";
        }
        checkBlackView.OnCheckBlack(null,msg,type);
    }

    @Override
    public void detachView() {
        checkBlackView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = CheckBlackReq.class)
    public void sendRequest(String url,H header,T parm,int type) {
        HttpInject.inject(this);
        this.type = type;
        super.sendRequest(url,header,parm);
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = CheckBlackReq.class)
    @Override
    public void sendRequest(String url, H header, T parm) {
        HttpInject.inject(this);
        super.sendRequest(url, header, parm);
    }
}
