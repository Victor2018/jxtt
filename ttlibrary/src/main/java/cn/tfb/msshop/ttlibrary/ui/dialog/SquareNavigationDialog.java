package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import com.amap.api.maps.model.LatLng;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.square.MapUtils;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: CommonShareDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 导航dialog
 * -----------------------------------------------------------------
 */

public class SquareNavigationDialog extends AbsBottomDialog implements View.OnClickListener {

    private TextView mTvGaodeMap,mTvBaiduMap,mTvTentcentMap,mTvCancel;

    private LatLng mDestinationLatLng;
    private String mDestinationAddress;

    public SquareNavigationDialog(Context context) {
        super(context);
    }

    @Override
    protected int bindContentView() {
        return R.layout.dlg_square_navigation;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();
    }

    private void initialize () {
        mTvGaodeMap = findViewById(R.id.tv_gaode_map);
        mTvBaiduMap = findViewById(R.id.tv_baidu_map);
        mTvTentcentMap = findViewById(R.id.tv_tentcent_map);
        mTvCancel = findViewById(R.id.tv_cancel);

        mTvGaodeMap.setOnClickListener(this);
        mTvBaiduMap.setOnClickListener(this);
        mTvTentcentMap.setOnClickListener(this);
        mTvCancel.setOnClickListener(this);
    }


    @Override
    public void onDestroy() {
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_gaode_map) {
            MapUtils.openGaodeMap(mContext,mDestinationLatLng,mDestinationAddress);
            dismiss();
        } else if (id == R.id.tv_baidu_map) {
            MapUtils.openBaiduMap(mContext,mDestinationLatLng,mDestinationAddress);
            dismiss();
        } else if (id == R.id.tv_tentcent_map) {
            MapUtils.openTentcentMap(mContext,mDestinationLatLng,mDestinationAddress);
            dismiss();
        } else if (id == R.id.tv_cancel) {
            dismiss();
        }
    }

    public void setDestinationLatLng (LatLng latLng) {
        mDestinationLatLng = latLng;
    }
    public void setDestinationAddress (String destinationAddress) {
        mDestinationAddress = destinationAddress;
    }

}
