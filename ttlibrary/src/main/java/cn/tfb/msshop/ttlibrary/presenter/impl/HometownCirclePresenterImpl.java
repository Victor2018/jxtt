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
import cn.tfb.msshop.ttlibrary.entity.HometownCircleReq;
import cn.tfb.msshop.ttlibrary.view.HometownCircleView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicDetailPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  到场家乡人Prestener实现
 * -----------------------------------------------------------------
 */
public class HometownCirclePresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private HometownCircleView hometownCircleView;

    public HometownCirclePresenterImpl(HometownCircleView hometownCircleView) {
        this.hometownCircleView = hometownCircleView;
    }

    @Override
    public void onSuccess(T data) {
        if (hometownCircleView == null) return;
        if (data == null) {
            hometownCircleView.OnHometownCircle(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                hometownCircleView.OnHometownCircle(data,"");
            } else {
                hometownCircleView.OnHometownCircle(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (hometownCircleView == null) return;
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
        hometownCircleView.OnHometownCircle(null,msg);
    }

    @Override
    public void detachView() {
        hometownCircleView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = HometownCircleReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
