package cn.tfb.msshop.ttlibrary.util.square;


import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import cn.tfb.msshop.ttlibrary.entity.MarkerInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareInfo;

public class Cluster implements IClusterItem {

    private String _id; //唯一表示

    public LatLng getmLatLng() {
        return mLatLng;
    }

    private LatLng mLatLng;
    private List<Cluster> mClusterItems;
    private Marker mMarker;

    private IconRes iconRes;

    public void setIconRes(IconRes iconRes) {
        this.iconRes = iconRes;
    }

    private MarkerInfo markerInfo;

    public Cluster(LatLng latLng, IconRes iconRes, MarkerInfo info) {
        mLatLng = latLng;
        this.iconRes = iconRes;
        markerInfo = info;
        mClusterItems = Collections.synchronizedList(new ArrayList<Cluster>());
        mClusterItems.add(this);
        this._id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cluster cluster = (Cluster) o;
        return _id.equals(cluster._id);
    }

    public String get_id() {
        return _id;
    }

    @Override
    public int hashCode() {
        return _id.hashCode();
    }

    @Override
    public LatLng getPosition() {
        return mLatLng;
    }

    public Marker getMarker() {
        return mMarker;
    }

    @Override
    public IconRes getIconRes() {
        return iconRes;
    }


    public synchronized void addClusterItem(Cluster clusterItem) {
        if (mClusterItems == null || mClusterItems.size() == 0) return;
       /* if (!mClusterItems.contains(clusterItem)) {
            //去重
            mClusterItems.add(clusterItem);
        }*/

        int addUserId = -1;

        if (clusterItem.getMarkerInfo() != null) {
            if (clusterItem.getMarkerInfo().videoSquareInfo != null) {
                addUserId = clusterItem.getMarkerInfo().videoSquareInfo.userId;
            }
        }
        boolean addCluster = true;
        for (int i=0;i<mClusterItems.size();i++) {
            if (mClusterItems.get(i).getMarkerInfo() != null) {
                if (mClusterItems.get(i).getMarkerInfo().videoSquareInfo != null) {
                    if (mClusterItems.get(i).getMarkerInfo().videoSquareInfo.userId == addUserId) {
                        addCluster = false;
                        break;
                    }
                }
            }
        }
        if (addCluster) {
            mClusterItems.add(clusterItem);
        }
    }

    public boolean removeClusterItem(Cluster clusterItem) {
        if (clusterItem.equals(this)) {
            return false;
        }
        return mClusterItems.remove(clusterItem);
    }

    public void clearClusterItem() {
        mClusterItems.clear();
        mClusterItems.add(this);
    }

    public boolean containsClusterItem(Cluster clusterItem) {
        return mClusterItems.contains(clusterItem);
    }

    //去重的addAll
    public void addAllClusterItem(List<Cluster> items) {
        for (Cluster item : items) {
            addClusterItem(item);
        }
    }

    public int getClusterCount() {
        return mClusterItems.size();
    }


    void setMarker(Marker marker) {
        mMarker = marker;
    }

    public List<Cluster> getClusterItems() {
        return mClusterItems;
    }

    @Override
    public MarkerInfo getMarkerInfo() {
        return markerInfo;
    }
}
