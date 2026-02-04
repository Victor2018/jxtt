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
import cn.tfb.msshop.ttlibrary.entity.TopicMyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.TopicVideoReq;
import cn.tfb.msshop.ttlibrary.view.TopicMyVideoView;
import cn.tfb.msshop.ttlibrary.view.TopicVideoView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicVideoPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  获取榜单集合我的视频Prestener实现
 * -----------------------------------------------------------------
 */
public class TopicMyVideoPresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private TopicMyVideoView topicMyVideoView;

    public TopicMyVideoPresenterImpl(TopicMyVideoView topicMyVideoView) {
        this.topicMyVideoView = topicMyVideoView;
    }

    @Override
    public void onSuccess(T data) {
        if (topicMyVideoView == null) return;
        if (data == null) {
            topicMyVideoView.OnTopicMyVideo(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                topicMyVideoView.OnTopicMyVideo(data,"");
            } else {
                topicMyVideoView.OnTopicMyVideo(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (topicMyVideoView == null) return;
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
        topicMyVideoView.OnTopicMyVideo(null,msg);
    }

    @Override
    public void detachView() {
        topicMyVideoView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = TopicMyVideoReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
