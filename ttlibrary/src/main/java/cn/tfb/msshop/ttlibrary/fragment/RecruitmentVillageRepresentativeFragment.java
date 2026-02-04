package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.View;

import java.lang.reflect.InvocationTargetException;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.widget.ProgressWebView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: DownloadAppFragment.java
 * Author: Victor
 * Date: 2019/5/23 17:07
 * Description: 村代表招募 Fragment
 * -----------------------------------------------------------------
 */
public class RecruitmentVillageRepresentativeFragment extends BaseFragment {
    private String TAG = "RecruitmentVillageRepresentativeFragment";
    private static final String ID_KEY = "ID_KEY";
    private ProgressWebView mWebView;

    @Override
    public boolean handleBackEvent() {
        return false;
    }

    public static RecruitmentVillageRepresentativeFragment newInstance (int id) {
        RecruitmentVillageRepresentativeFragment fragment = new RecruitmentVillageRepresentativeFragment();
        Bundle bundle = new Bundle();
        bundle.putInt(ID_KEY,id);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        initialize();
        initData();
    }

    @Override
    public void freshFragData() {

    }

    @Override
    protected int getLayoutResource() {
        return R.layout.frag_recruitment_village_representative;
    }

    private void initialize () {
        mWebView = rootView.findViewById(R.id.webview);
        mWebView.setWebViewBackgroundColor(false);
        mWebView.setProgressbarVisible(false);
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setSupportZoom(false);
        mWebView.getSettings().setBuiltInZoomControls(false);
        mWebView.getSettings().setDisplayZoomControls(false);
        mWebView.getSettings().setUseWideViewPort(true);
        mWebView.getSettings().setLoadWithOverviewMode(true);

        String url = WebConfig.getH5Url(String.format(WebConfig.H5_VILLAGE_REPRESENTATIVE_RECRUIT_URL, TTConfig.getUserId(),TTConfig.getUserName()));
        Log.e(TAG,"url = " + url);
        mWebView.loadUrl(url);
    }

    private void initData () {
        Bundle bundle = getArguments();
        if (bundle != null) {
            if (bundle.containsKey(ID_KEY)) {
                fragmentId = bundle.getInt(ID_KEY);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mWebView != null) {
            try {
                mWebView.getClass().getMethod("onPause").invoke(mWebView,  (Object[])null);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mWebView != null) {
            try {
                mWebView.getClass().getMethod("onResume").invoke(mWebView,  (Object[])null);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mWebView != null) {
            mWebView.clearHistory();
            mWebView.clearCache(true);
            mWebView.loadUrl("about:blank"); // clearView() should be changed to loadUrl("about:blank"), since clearView() is deprecated now
            mWebView.freeMemory();
            mWebView.pauseTimers();
            mWebView = null; // Note that mWebView.destroy() and mWebView = null do the exact same thing
        }
    }
}
