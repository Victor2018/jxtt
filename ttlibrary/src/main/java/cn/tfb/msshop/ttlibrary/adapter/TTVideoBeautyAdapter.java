package cn.tfb.msshop.ttlibrary.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.FilterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoBeautyInfo;
import cn.tfb.msshop.ttlibrary.util.TTUCGRecodeHelper;

/**
 * @author AJY
 * @date 2019/11/4
 * @description 滤镜适配器
 */
public class TTVideoBeautyAdapter extends BaseQuickAdapter<TTVideoBeautyInfo, BaseViewHolder> {

    public static List<TTVideoBeautyInfo> getBeautyList() {
        List<TTVideoBeautyInfo> list = new ArrayList<>();
        list.add(new TTVideoBeautyInfo("磨皮", R.mipmap.tt_ic_beauty_buffing, (int) (TTUCGRecodeHelper.getInstance().beautyBuffing * 10)));
        list.add(new TTVideoBeautyInfo("美白", R.mipmap.tt_ic_beauty_white, (int) (TTUCGRecodeHelper.getInstance().beautyWhite * 10)));
        list.add(new TTVideoBeautyInfo("红润", R.mipmap.tt_ic_beauty_ruddy, (int) (TTUCGRecodeHelper.getInstance().beautyRuddy * 10)));
        return list;
    }

    private int selectIndex = 0;

    public TTVideoBeautyAdapter() {
        super(R.layout.item_video_beauty_layout,getBeautyList());
    }

    @Override
    protected void convert(BaseViewHolder helper, TTVideoBeautyInfo item) {
        helper.getView(R.id.tv_name).setSelected(selectIndex == helper.getLayoutPosition());
        helper.getView(R.id.iv_img).setSelected(selectIndex == helper.getLayoutPosition());
        helper.setText(R.id.tv_name, item.name)
                .addOnClickListener(R.id.ll_content)
                .setBackgroundRes(R.id.iv_img,item.imgRes);
    }

    public void select(int position) {
        if (position == selectIndex) return;
        int oldSelect = selectIndex;
        this.selectIndex = position;
        notifyItemChanged(oldSelect);
        notifyItemChanged(position);
    }

    public void select(TTVideoBeautyInfo info){
        if (info !=null){
            int i = getData().indexOf(info);
            selectIndex = i<0?0:i;
            getData().get(i).defLevel = info.defLevel;
        }
    }

    public void setValue(int progress){
        getData().get(selectIndex).defLevel = progress;
    }

    public TTVideoBeautyInfo getSelect(){
        return getData().get(selectIndex);
    }

    public int getSelectIndex(){
        return selectIndex;
    }

    public void reset(){
        setNewData(getBeautyList());
    }
}
