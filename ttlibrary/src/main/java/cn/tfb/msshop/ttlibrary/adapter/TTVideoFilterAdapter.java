package cn.tfb.msshop.ttlibrary.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.FilterInfo;

/**
 * @author AJY
 * @date 2019/11/4
 * @description 滤镜适配器
 */
public class TTVideoFilterAdapter extends BaseQuickAdapter<FilterInfo, BaseViewHolder> {

    public static List<FilterInfo> getFilterList() {
        List<FilterInfo> list = new ArrayList<>();
        list.add(new FilterInfo("原图", R.mipmap.tt_img_filter_src, 0, 0));
        list.add(new FilterInfo("标准", R.mipmap.tt_img_filter_biaozhun, R.drawable.filter_biaozhun, 4));
        list.add(new FilterInfo("日系", R.mipmap.tt_img_filter_rixi, R.drawable.filter_rixi));
        list.add(new FilterInfo("清凉", R.mipmap.tt_img_filter_qingliang, R.drawable.filter_qingliang));
        list.add(new FilterInfo("蓝调", R.mipmap.tt_img_filter_landiao, R.drawable.filter_landiao));
        list.add(new FilterInfo("怀旧", R.mipmap.tt_img_filter_huaijiu, R.drawable.filter_huaijiu));
        list.add(new FilterInfo("粉嫩", R.mipmap.tt_img_filter_fennen, R.drawable.filter_fennen));
        list.add(new FilterInfo("唯美", R.mipmap.tt_img_filter_weimei, R.drawable.filter_weimei));
        list.add(new FilterInfo("樱红", R.mipmap.tt_img_filter_yinhong, R.drawable.filter_yinghong, 8));
        list.add(new FilterInfo("云裳", R.mipmap.tt_img_filter_yunshang, R.drawable.filter_yunshang, 8));
        list.add(new FilterInfo("纯真", R.mipmap.tt_img_filter_chunzhen, R.drawable.filter_chunzhen, 8));
        list.add(new FilterInfo("白兰", R.mipmap.tt_img_filter_bailan, R.drawable.filter_bailan, 10));
        list.add(new FilterInfo("元气", R.mipmap.tt_img_filter_yuanqi, R.drawable.filter_yuanqi, 8));
        list.add(new FilterInfo("超脱", R.mipmap.tt_img_filter_chaotuo, R.drawable.filter_chaotuo, 10));
        list.add(new FilterInfo("香氛", R.mipmap.tt_img_filter_xiangfen, R.drawable.filter_xiangfen));
        list.add(new FilterInfo("美白", R.mipmap.tt_img_filter_meibai, R.drawable.filter_white));
        list.add(new FilterInfo("浪漫", R.mipmap.tt_img_filter_langman, R.drawable.filter_langman));
        list.add(new FilterInfo("清新", R.mipmap.tt_img_filter_qingxin, R.drawable.filter_qingxin));
        return list;
    }

    private int selectIndex = 0;

    public TTVideoFilterAdapter() {
        super(R.layout.item_video_filter_layout,getFilterList());
    }

    @Override
    protected void convert(BaseViewHolder helper, FilterInfo item) {
        helper.getView(R.id.tv_name).setSelected(selectIndex == helper.getLayoutPosition());
        helper.getView(R.id.shade).setSelected(selectIndex == helper.getLayoutPosition());
        helper.setText(R.id.tv_name, item.name)
                .setImageResource(R.id.iv_img, item.imgRes == 0 ? R.mipmap.tt_icon_base_user_pic : item.imgRes);
    }

    public void selectFilter(int position) {
        if (position == selectIndex) return;
        int oldSelect = selectIndex;
        this.selectIndex = position;
        notifyItemChanged(oldSelect);
        notifyItemChanged(position);
    }

    public void setSelectFilter(FilterInfo info){
        if (info !=null){
            int i = getData().indexOf(info);
            selectIndex = i<0?0:i;
        }
    }
}
