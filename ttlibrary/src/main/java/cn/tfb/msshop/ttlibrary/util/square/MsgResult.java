package cn.tfb.msshop.ttlibrary.util.square;

import com.amap.api.maps.model.LatLng;

import java.util.Map;
import java.util.Set;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: MsgResult.java
 * Author: Victor
 * Date: 2019/8/28 11:27
 * Description:
 * -----------------------------------------------------------------
 */
public class MsgResult {
    Map<Cluster, LatLng> moveClusters;
    Set<Cluster> redrawClusters;

    public MsgResult(Map<Cluster, LatLng> moveClusters, Set<Cluster> redrawClusters) {
        this.moveClusters = moveClusters;
        this.redrawClusters = redrawClusters;
    }
}
