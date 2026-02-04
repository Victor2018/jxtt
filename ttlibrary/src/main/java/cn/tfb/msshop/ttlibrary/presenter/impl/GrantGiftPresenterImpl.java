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
import cn.tfb.msshop.ttlibrary.view.AddVoiceView;
import cn.tfb.msshop.ttlibrary.view.GrantGiftView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: GrantGiftPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  发礼包Prestener实现
 * -----------------------------------------------------------------
 */
public class GrantGiftPresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private GrantGiftView grantGiftView;

    public GrantGiftPresenterImpl(GrantGiftView grantGiftView) {
        this.grantGiftView = grantGiftView;
    }

    @Override
    public void onSuccess(T data) {
        if (grantGiftView == null) return;
        if (data == null) {
            grantGiftView.OnGrantGift(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                grantGiftView.OnGrantGift(data,"");
            } else {
                grantGiftView.OnGrantGift(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (grantGiftView == null) return;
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
        grantGiftView.OnGrantGift(null,msg);
    }

    @Override
    public void detachView() {
        grantGiftView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = BaseReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
