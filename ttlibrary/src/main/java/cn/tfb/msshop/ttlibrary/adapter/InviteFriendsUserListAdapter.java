package cn.tfb.msshop.ttlibrary.adapter;


import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.tencent.cos.xml.utils.StringUtils;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;


/**
 * @author XiangBill
 * @date 2019-3-4
 * @description 邀请好友可能认识的人适配器
 * @params
 */

public class InviteFriendsUserListAdapter extends BaseQuickAdapter<TTContactsInfo, BaseViewHolder> {

    public InviteFriendsUserListAdapter() {
        super(R.layout.activity_tt_invite_friends_userlist_item);
    }

    @Override
    protected void convert(BaseViewHolder helper, TTContactsInfo item) {
        if (item == null) return;
        helper.setText(R.id.tv_inviteFriends_item_userName, item.getName());
        if (null == item.getUserHeadUrl() || StringUtils.isEmpty(item.getUserHeadUrl())) {
            helper.setImageResource(R.id.iv_inviteFriends_item_userHead, R.mipmap.icon_default_user_head);
        } else {
            helper.setImageBitmap(R.id.iv_inviteFriends_item_userHead, PhoneUtils.base64ToBitmap(item.getUserHeadUrl()));
        }
        helper.setVisible(R.id.view_item_line, false);
    }
}
