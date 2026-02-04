package cn.tfb.msshop.ttlibrary.util.square;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.View;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: ClusterRender.java
 * Author: Victor
 * Date: 2019/8/7 17:53
 * Description:
 * -----------------------------------------------------------------
 */
public interface ClusterRender {
    /**
     * @param bitmap 可能为null
     * @return
     */
    View getClusterView(int num, Bitmap bitmap);
}
