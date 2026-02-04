package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.SquareUserAdapter;
import cn.tfb.msshop.ttlibrary.entity.HometownNumberBean;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.square.Cluster;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareUserDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 广场查看用户列表dialog
 * -----------------------------------------------------------------
 */

public class SquareUserDialog extends AbsCommonDialog implements AdapterView.OnItemClickListener {
    private String TAG = "SquareUserDialog";
    private LMRecyclerView mRvNavMenu;

    private SquareUserAdapter mSquareUserAdapter;
    private List<Cluster> clusterList;

    public SquareUserDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_user;
    }

    @Override
    protected void handleWindow(Window window) {
        //底部弹出
        window.setGravity(Gravity.TOP | Gravity.RIGHT);

//        window.setType(WindowManager.LayoutParams.TYPE_APPLICATION_PANEL);
//        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
//        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = DeviceUtils.getDisplayMetrics(mContext).widthPixels * 7 / 10;
        wlp.height = DeviceUtils.getDisplayMetrics(mContext).heightPixels;
        wlp.windowAnimations = R.style.RightDialogAnimShow;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
        initData();
    }

    private void initialize () {
        mRvNavMenu = findViewById(R.id.rv_nav_menu);

        mSquareUserAdapter = new SquareUserAdapter(mContext,this);
        mSquareUserAdapter.setHeaderVisible(false);
        mSquareUserAdapter.setFooterVisible(false);
        mRvNavMenu.setAdapter(mSquareUserAdapter);
    }

    private void initData () {
        if (clusterList != null) {
            mSquareUserAdapter.clear();
            mSquareUserAdapter.add(clusterList);
            mSquareUserAdapter.notifyDataSetChanged();
        }
    }

    public void setClusterList (List<Cluster> clusterList) {
        this.clusterList = clusterList;
    }

    @Override
    public void onDestroy() {
    }


    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Cluster cluster = mSquareUserAdapter.getItem(position);
        if (cluster != null) {
            if (cluster.getMarkerInfo() != null) {
                if (cluster.getMarkerInfo().videoSquareInfo != null) {
                    OtherPageActivity.intentStart(mContext,cluster.getMarkerInfo().videoSquareInfo.userId,OtherPageActivity.SOURCE_SQUARE);
                }
            }
        }
    }

}
