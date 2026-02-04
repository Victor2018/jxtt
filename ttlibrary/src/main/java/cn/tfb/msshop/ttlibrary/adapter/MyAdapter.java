package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;


public class MyAdapter extends BaseQuickAdapter<String,BaseViewHolder> {

    public MyAdapter( @Nullable List<String> data) {
        super(R.layout.item_layout, data);
    }

    @Override
    protected void convert(BaseViewHolder helper, String item) {
        helper.setText(R.id.tv,helper.getLayoutPosition()+"");
    }
}
