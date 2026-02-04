package cn.tfb.msshop.ttlibrary.util.amaputils;

import com.amap.api.services.geocoder.GeocodeSearch;

import cn.tfb.msshop.ttlibrary.widget.entity.AddressEvent;

public abstract class MyOnGeocodeSearchListener  implements GeocodeSearch.OnGeocodeSearchListener {
    public AddressEvent event;

    public MyOnGeocodeSearchListener(AddressEvent event) {
        this.event = event;
    }
}
