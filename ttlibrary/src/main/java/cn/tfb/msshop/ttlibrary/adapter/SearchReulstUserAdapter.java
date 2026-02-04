package cn.tfb.msshop.ttlibrary.adapter;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;

/**
 * @author XiangBill
 * @date 2019-4-3
 * @description 搜索结果页 用户的适配器
 * @params
 */

public class SearchReulstUserAdapter extends BaseQuickAdapter<SearchUserResultInfo, BaseViewHolder> {

    private TTMsgDialog ttMsgDialog;

    public SearchReulstUserAdapter() {
        super(R.layout.activity_search_list_result_user);
    }

    @Override
    protected void convert(final BaseViewHolder helper, final SearchUserResultInfo item) {
        ImageView ivCrown = helper.getView(R.id.iv_search_userItemHead_crown);
        ImageView ivVip = helper.getView(R.id.iv_search_userItemHead_vip);
        ImageView imageView = helper.getView(R.id.iv_searchUser_userHead);
        ImageView ivTxl = helper.getView(R.id.iv_searchUser_txl);
        TextView tvUserName = helper.getView(R.id.tv_searchUser_userName);

        ivTxl.setVisibility(item.inAddressBook ? View.VISIBLE : View.GONE);
        GlideUtils.loadCircle(mContext, item.logo, R.mipmap.tt_icon_base_user_pic, imageView);
        helper.setText(R.id.tv_searchUser_userPhone, PhoneUtils.format(item.petName));
//        if (item.shopName == null || TextUtils.isEmpty(item.shopName)) {
//            tvUserName.setText(item.userName);
//        } else {
        tvUserName.setText(item.name);
//        }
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

    /**
     * 点击关注
     *
     * @param userId
     * @param position
     * @param tvFollow
     * @param tvFollowCancel
     */
    public void attentionUser(final int userId, int position, final TextView tvFollow, final TextView tvFollowCancel) {
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("followUserId", userId);
        NetWorkRequest.attentionUser(mContext, map, position, new IdResponseListener<Integer>() {
            @Override
            public void onSuccess(Integer status, int position) {
                tvFollowCancel.setVisibility(View.VISIBLE);
                tvFollow.setVisibility(View.GONE);
                if (null != status) {
                    getData().get(position).isFollow = status;
                }
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                ToastUtils.showShort(mContext, retMsg);
            }
        });
    }

    /**
     * 取消關注
     *
     * @param userId
     * @param position
     * @param tvFollow
     * @param tvFollowCancel
     */
    public void attentionCancelUser(final int userId, int position, final TextView tvFollow, final TextView tvFollowCancel) {
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("followUserId", userId);
        NetWorkRequest.attentionCancelUser(mContext, map, position, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                tvFollowCancel.setVisibility(View.GONE);
                tvFollow.setVisibility(View.VISIBLE);
                getData().get(position).isFollow = 0;
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                ToastUtils.showShort(mContext, retMsg);
            }
        });
    }
}