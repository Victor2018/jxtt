package cn.tfb.msshop.ttlibrary.widget;
/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: HomeHeadLineView
 * Author: Victor
 * Date: 2019/11/29 19:24
 * Description:
 * -----------------------------------------------------------------
 */

import android.content.Context;
import android.os.Message;
import android.support.annotation.NonNull;
import android.widget.FrameLayout;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.util.MainHandler;

public class HomeHeadLineView extends FrameLayout implements MainHandler.OnMainHandlerImpl {
    private static final int REPLAY = 0x901;

    private List<TTVideoInfo> datas;

    public HomeHeadLineView(@NonNull Context context) {
        super(context);
        MainHandler.get().register(this);
    }

    public void setDatas(List<TTVideoInfo> datas) {
        this.datas = datas;
    }

    public List<TTVideoInfo> getDatas() {
        return datas;
    }

    public void start () {

        if (datas == null) return;
        if (datas.size() == 0) return;

        if (getContext() != null) {
            removeAllViews();
            HomeHeadlineImageSwitcher homeHeadlineImageSwitcher = new HomeHeadlineImageSwitcher(getContext());
            homeHeadlineImageSwitcher.setDatas(datas);
            homeHeadlineImageSwitcher.resumePlay();
            addView(homeHeadlineImageSwitcher);

            MainHandler.get().sendEmptyMessageDelayed(REPLAY, datas.size() * 1000);
        }
    }

    public int getPosition () {
        if (getChildCount() > 0) {
            HomeHeadlineImageSwitcher homeHeadlineImageSwitcher = (HomeHeadlineImageSwitcher) getChildAt(0);
            if (homeHeadlineImageSwitcher != null) {
                return homeHeadlineImageSwitcher.getPosition();
            }
        }
        return 0;
    }

    public void onDestroy () {
        MainHandler.get().register(this).unregister(this);
    }

    @Override
    public void handleMainMessage(Message message) {
        switch (message.what) {
            case REPLAY:
                start();
                break;
        }
    }
}
