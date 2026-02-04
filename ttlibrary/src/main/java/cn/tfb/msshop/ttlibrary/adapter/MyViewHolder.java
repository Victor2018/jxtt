package cn.tfb.msshop.ttlibrary.adapter;

import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;


public class MyViewHolder extends RecyclerView.ViewHolder {
    public TextView tv;

    public MyViewHolder(View itemView) {
        super(itemView);
        tv = itemView.findViewById(R.id.tv);
    }
}
