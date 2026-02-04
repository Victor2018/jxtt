package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;

/**
 * @author AJY
 * @date 2019/3/7
 * @description
 */
public class MyFlowAdapter extends BaseAdapter {
    private Context context;
    private List<String> list;

    public MyFlowAdapter(Context context, List<String> strings){
        this.context = context;
        this.list = strings;
        if (this.list == null)
            list = new ArrayList<>();
    }


    public void setNewData(List<String> list){
        this.list = list;
        if (this.list == null)
            this.list = new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<String> getData(){
        return this.list;
    }


    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = LayoutInflater.from(context).inflate(R.layout.tt_item_flow_view,parent,false);
        TextView tv = view.findViewById(R.id.item_name);
        tv.setText(list.get(position));
        return view;
    }
}
