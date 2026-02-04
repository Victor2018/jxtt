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
import cn.tfb.msshop.ttlibrary.entity.SquareOnlineCountReq;
import cn.tfb.msshop.ttlibrary.view.AddVoiceView;
import cn.tfb.msshop.ttlibrary.view.SquareOnlineCountView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareOnlineCountPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  添加家乡音Prestener实现
 * -----------------------------------------------------------------
 */
public class SquareOnlineCountPresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private SquareOnlineCountView squareOnlineCountView;

    public SquareOnlineCountPresenterImpl(SquareOnlineCountView squareOnlineCountView) {
        this.squareOnlineCountView = squareOnlineCountView;
    }

    @Override
    public void onSuccess(T data) {
        if (squareOnlineCountView == null) return;
        if (data == null) {
            squareOnlineCountView.OnSquareOnlineCount(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                squareOnlineCountView.OnSquareOnlineCount(data,"");
            } else {
                squareOnlineCountView.OnSquareOnlineCount(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (squareOnlineCountView == null) return;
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
        squareOnlineCountView.OnSquareOnlineCount(null,msg);
    }

    @Override
    public void detachView() {
        squareOnlineCountView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = SquareOnlineCountReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
