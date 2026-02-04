package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.AdapterView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;
import cn.tfb.msshop.ttlibrary.holder.HometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.MyPagePicContentViewHolder;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * @Author Victor
 * @Date Create on 2018/1/17 18:01.
 * @Describe
 */

public class MyPagePicAdapter extends BaseRecycleAdapter<TTChooseFile, RecyclerView.ViewHolder> {

    private List<Integer> selectorList = new ArrayList<>();
    private boolean singleSelect;
    private int maxSelect;


    public MyPagePicAdapter(Context context, boolean singleSelect,int maxSelect, AdapterView.OnItemClickListener listener) {
        super(context,listener);
        this.singleSelect = singleSelect;
        this.maxSelect = maxSelect;
    }

    @Override
    public RecyclerView.ViewHolder onCreateHeadVHolder(ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindHeadVHolder(RecyclerView.ViewHolder viewHolder, TTChooseFile data, int position) {

    }

    @Override
    public RecyclerView.ViewHolder onCreateContentVHolder(ViewGroup parent, int viewType) {
        return new MyPagePicContentViewHolder(mLayoutInflater.inflate(R.layout.rv_my_page_pic_cell, parent, false));
    }

    @Override
    public void onBindContentVHolder(RecyclerView.ViewHolder viewHolder, TTChooseFile data, int position) {
        MyPagePicContentViewHolder contentViewHolder = (MyPagePicContentViewHolder) viewHolder;

        contentViewHolder.mCbChecked.setSelected(selectorList.contains(position));

        Glide.with(mContext).load(data.filePath).placeholder(R.mipmap.ic_avatar_place_holder).into(contentViewHolder.mIvPic);

        contentViewHolder.setOnItemClickListener(mOnItemClickListener);
    }


    public void select(int position){
        if (singleSelect){
            if (selectorList.contains(position)) {
                selectorList.remove(Integer.valueOf(position));
            }else {
                if (selectorList.size()>0) {
                    int oldPosition = selectorList.get(0);
                    selectorList.clear();
                    notifyItemChanged(oldPosition);
                }
                selectorList.add(position);
            }
        }else {
            if (selectorList.contains(position)) {
                selectorList.remove(Integer.valueOf(position));
            } else {
                if (selectorList.size() == maxSelect){
                    PromptHelper.showToast(mContext,String.format(Locale.getDefault(),"最多选择%d张图片",maxSelect));
                    return;
                }
                selectorList.add(position);
            }
        }
        notifyItemChanged(position);
    }


    public int getSelectSize(){
        return selectorList.size();
    }

    public ArrayList<String> getSelectList(){
        ArrayList<String> list = new ArrayList<>();
        for (Integer integer : selectorList) {
            list.add(getDatas().get(integer).filePath);
        }
        return list;
    }

}
