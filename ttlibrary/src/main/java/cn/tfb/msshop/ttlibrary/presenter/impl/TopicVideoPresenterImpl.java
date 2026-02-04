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
import cn.tfb.msshop.ttlibrary.entity.TopicVideoReq;
import cn.tfb.msshop.ttlibrary.view.TopicVideoView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicVideoPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  获取榜单集合视频Prestener实现
 * -----------------------------------------------------------------
 */
public class TopicVideoPresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private TopicVideoView topicVideolView;

    public TopicVideoPresenterImpl(TopicVideoView topicVideolView) {
        this.topicVideolView = topicVideolView;
    }

    @Override
    public void onSuccess(T data) {
        if (topicVideolView == null) return;
        if (data == null) {
            topicVideolView.OnTopicVideo(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                topicVideolView.OnTopicVideo(data,"");
            } else {
                topicVideolView.OnTopicVideo(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (topicVideolView == null) return;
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
        topicVideolView.OnTopicVideo(null,msg);
    }

    @Override
    public void detachView() {
        topicVideolView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = TopicVideoReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
