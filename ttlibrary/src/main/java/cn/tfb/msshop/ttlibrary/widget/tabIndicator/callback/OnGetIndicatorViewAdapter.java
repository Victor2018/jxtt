package cn.tfb.msshop.ttlibrary.widget.tabIndicator.callback;

import android.content.Context;

import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.IPagerIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.IPagerTitleView;


public class OnGetIndicatorViewAdapter {
    public IPagerTitleView getTitleView(Context context, int index){
        return null;
    }

    public IPagerIndicator getIndicator(Context context){
        return null;
    }

    public void getSelectedIndex(int  index){ }
}
