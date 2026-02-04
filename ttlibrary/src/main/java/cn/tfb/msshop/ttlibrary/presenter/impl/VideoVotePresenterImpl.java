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
import cn.tfb.msshop.ttlibrary.entity.VideoVoteReq;
import cn.tfb.msshop.ttlibrary.view.VideoVoteView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: TopicVideoPresenterImpl.java
 * Author: Victor
 * Date: 2019/3/22 11:20
 * Description:  榜单视频投票Prestener实现
 * -----------------------------------------------------------------
 */
public class VideoVotePresenterImpl<H,T> extends BasePresenterImpl<H,T> {

    /*Presenter作为中间层，持有View和Model的引用*/
    private VideoVoteView videoVoteView;

    public VideoVotePresenterImpl(VideoVoteView videoVoteView) {
        this.videoVoteView = videoVoteView;
    }

    @Override
    public void onSuccess(T data) {
        if (videoVoteView == null) return;
        if (data == null) {
            videoVoteView.OnVideoVote(null,"no data response");
        } else {
            if ("0000".equals(((BaseReq)data).resultCode)) {
                videoVoteView.OnVideoVote(data,"");
            } else {
                videoVoteView.OnVideoVote(null,((BaseReq)data).resultMessage);
            }
        }
    }

    @Override
    public void onError(IOException error) {
        if (videoVoteView == null) return;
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
        videoVoteView.OnVideoVote(null,msg);
    }

    @Override
    public void detachView() {
        videoVoteView = null;
    }

    @HttpParms(method = Request.POST,bodyContentType = HttpRequest.mJsonBodyContentType,
            responseCls = VideoVoteReq.class)
    @Override
    public void sendRequest(String url,H header,T parm) {
        HttpInject.inject(this);
        super.sendRequest(url,header,parm);
    }
}
