package cn.tfb.msshop.ttlibrary.adapter;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;

/**
 * 搜索用户的适配器
 */
public class SearchUserAdapter extends BaseQuickAdapter<SearchUserResultInfo, BaseViewHolder> {

    public SearchUserAdapter() {
        super(R.layout.activity_search_list2_user);
    }

    @Override
    protected void convert(BaseViewHolder helper, SearchUserResultInfo item) {
        ImageView icHead = helper.getView(R.id.iv_search_userItemHead);
        icHead.setBackgroundResource(R.drawable.shape_search_user_item);
        ImageView ivCrown = helper.getView(R.id.iv_search_userItemHead_crown);
        ImageView ivVip = helper.getView(R.id.iv_search_userItemHead_vip);
        ImageView ivTxl = helper.getView(R.id.iv_searchUser_txl);
        TextView tvName = helper.getView(R.id.tv_search_userItemName);
        ivTxl.setVisibility(item.inAddressBook ? View.VISIBLE : View.GONE);
        GlideUtils.loadCircle(mContext, item.logo, R.mipmap.tt_icon_base_user_pic, icHead);
        String name;
        if (!TextUtils.isEmpty(item.addressBookName)) {
            name = item.addressBookName;
//            helper.setText(R.id.tv_search_userPhone, item.petName);
        } else {
            name = item.name;
        }
        tvName.setVisibility(TextUtils.isEmpty(name) ? View.GONE : View.VISIBLE);
        tvName.setText(name);
        switch (item.headPicType) {
            case 1:
                ivVip.setVisibility(View.GONE);
                ivCrown.setVisibility(View.GONE);
                break;
            case 2:
                ivCrown.setVisibility(View.VISIBLE);
                ivCrown.setImageResource(R.mipmap.ic_square_user_marker_village_representative);
                break;
            case 3:
                ivCrown.setVisibility(View.VISIBLE);
                ivCrown.setImageResource(R.mipmap.ic_square_user_marker_webmaster);
                break;
            case 4:
                ivCrown.setVisibility(View.GONE);
                ivVip.setVisibility(View.VISIBLE);
                break;
            case 5:
                ivCrown.setVisibility(View.VISIBLE);
                ivCrown.setImageResource(R.mipmap.ic_square_user_marker_store_manager);
                break;
        }
    }
}