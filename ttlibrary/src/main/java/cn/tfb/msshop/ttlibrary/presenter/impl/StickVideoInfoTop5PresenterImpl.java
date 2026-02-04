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
import cn.tfb.msshop.ttlibrary.entity.StickVideoInfoTop5Req;
import cn.tfb.msshop.ttlibrary.view.AddVoiceView;
import cn.tfb.msshop.ttlibrary.view.StickVideoInfoTop5View;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: StickVideoInfoTop5PresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  推荐最新的5条视频数据Prestener实现
 * -----------------------------------------------------------------
 */
public class StickVideoInfoTop5PresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private StickVideoInfoTop5View stickVideoInfoTop5View;

    public StickVideoInfoTop5PresenterImpl(StickVideoInfoTop5View stickVideoInfoTop5View) {
        this.stickVideoInfoTop5View = stickVideoInfoTop5View;
    }

    @Override
    public void onSuccess(T data) {
        if (stickVideoInfoTop5View == null) return;
        if (data == null) {
            stickVideoInfoTop5View.OnStickVideoInfoTop5(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                stickVideoInfoTop5View.OnStickVideoInfoTop5(data,"");
            } else {
                stickVideoInfoTop5View.OnStickVideoInfoTop5(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (stickVideoInfoTop5View == null) return;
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
        stickVideoInfoTop5View.OnStickVideoInfoTop5(null,msg);
    }

    @Override
    public void detachView() {
        stickVideoInfoTop5View = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = StickVideoInfoTop5Req.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
