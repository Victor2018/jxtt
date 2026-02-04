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
import cn.tfb.msshop.ttlibrary.entity.MyPageConfigureReq;
import cn.tfb.msshop.ttlibrary.view.AddVoiceView;
import cn.tfb.msshop.ttlibrary.view.MyPageConfigureView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicDetailPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  添加家乡音Prestener实现
 * -----------------------------------------------------------------
 */
public class MyPageConfigruePresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private MyPageConfigureView myPageConfigureView;

    public MyPageConfigruePresenterImpl(MyPageConfigureView myPageConfigureView) {
        this.myPageConfigureView = myPageConfigureView;
    }

    @Override
    public void onSuccess(T data) {
        if (myPageConfigureView == null) return;
        if (data == null) {
            myPageConfigureView.OnMyPageConfigure(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                myPageConfigureView.OnMyPageConfigure(data,"");
            } else {
                myPageConfigureView.OnMyPageConfigure(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (myPageConfigureView == null) return;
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
        myPageConfigureView.OnMyPageConfigure(null,msg);
    }

    @Override
    public void detachView() {
        myPageConfigureView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = MyPageConfigureReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
