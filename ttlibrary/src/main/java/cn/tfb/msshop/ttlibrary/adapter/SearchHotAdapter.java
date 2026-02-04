package cn.tfb.msshop.ttlibrary.adapter;

import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.SearchItemInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * @author XiangBill
 * @date 2019-4-3
 * @description 搜索熱門話題的适配器
 * @params
 */

public class SearchHotAdapter extends BaseQuickAdapter<SearchItemInfo, BaseViewHolder> {

    public SearchHotAdapter() {
        super(R.layout.activity_search_list_hot_topic);
    }

    @Override
    protected void convert(BaseViewHolder helper, SearchItemInfo item) {
        ImageView imageView = helper.getView(R.id.iv_tv_topicMoreItemImg);
        RelativeLayout relativeLayout = helper.getView(R.id.rl_searchList_hot_root);
        int imgWidth = (ScreenUtil.getScreenWidth() - ScreenUtil.dp2px(mContext, 40)) / 3;
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(imgWidth, imgWidth);
        params.setMargins(ScreenUtil.dp2px(mContext, 2), 0, 0, 0);
        relativeLayout.setLayoutParams(params);
//        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);//使图片充满控件大小
        GlideUtils.load(mContext, item.getTopicUrl(), R.mipmap.topic_icon, imageView);
        helper.setText(R.id.iv_tv_topicMoreItemText, item.getTopicName());
    }
}