package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.videoediter.common.widget.BaseRecyclerAdapter;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.CNPinyin;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.StickyHeaderAdapter;


/**
 * @author XiangBill
 * @date 2019-3-4
 * @description 通讯录好友适配器
 * @params
 */

public class TTMailFriendsListAdapter extends BaseRecyclerAdapter<TTMailFriendsListAdapter.ContactHolder> implements StickyHeaderAdapter<TTMailFriendsListAdapter.HeaderHolder> {

    private List<CNPinyin<TTContactsInfo>> mContactsInfos;
    private Context mContext;
    private int[] headBgColor = new int[]{R.drawable.circle_mail_friends, R.drawable.circle_mail_friends_two,
            R.drawable.circle_mail_friends_three, R.drawable.circle_mail_friends_four, R.drawable.circle_mail_friends_five};

    public TTMailFriendsListAdapter(Context context, List<CNPinyin<TTContactsInfo>> contactsInfos) {
        mContext = context;
        mContactsInfos = contactsInfos;
    }

    @Override
    public void onBindVH(ContactHolder holder, int position) {
        if (null == holder) return;
        TTContactsInfo ttContactsInfo = mContactsInfos.get(position).data;
//        if (null == ttContactsInfo.getUserHeadUrl() || StringUtils.isEmpty(ttContactsInfo.getUserHeadUrl())) {
//            holder.ivHeader.setImageResource(R.mipmap.icon_default_user_head);
//        } else {
//            holder.ivHeader.setImageBitmap(PhoneUtils.base64ToBitmap(ttContactsInfo.getUserHeadUrl()));
//        }
        holder.tvHeadName.setText(ttContactsInfo.getName());
        holder.tvContent.setText(ttContactsInfo.getPhone());
        holder.tvHeadName.setBackgroundResource(headBgColor[(int) (Math.random() * headBgColor.length)]);
        holder.tvName.setText(ttContactsInfo.getName());
//        if (position % 2 == 0) {
//            ttContactsInfo.setIsRegister(1);
//        }
        if (ttContactsInfo.getIsRegister() == 1) {
            holder.tvAlreadyInvite.setVisibility(View.VISIBLE);
            holder.llStatus.setVisibility(View.GONE);
        } else {
            holder.tvAlreadyInvite.setVisibility(View.GONE);
            holder.llStatus.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public ContactHolder onCreateVH(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_tt_invite_mail_friends_item, null);
        return new ContactHolder(itemView);
    }

    @Override
    public int getItemCount() {
        return mContactsInfos.size();
    }

    @Override
    public long getHeaderId(int childAdapterPosition) {
        return mContactsInfos.get(childAdapterPosition).getFirstChar();
    }

    @Override
    public HeaderHolder onCreateHeaderViewHolder(ViewGroup parent) {
        return new HeaderHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.view_mail_friends_sitcky_head, parent, false));
    }

    @Override
    public void onBindHeaderViewHolder(HeaderHolder holder, int childAdapterPosition) {
        holder.tvSitckyHeader.setText(String.valueOf(mContactsInfos.get(childAdapterPosition).getFirstChar()));
    }

    /**
     * 通讯录
     */
    class ContactHolder extends RecyclerView.ViewHolder {

        private ImageView ivHeader;
        private TextView tvName;
        private TextView tvHeadName;
        private TextView tvContent;
        private TextView tvStatus;
        private TextView tvAlreadyInvite;
        private LinearLayout llStatus;

        ContactHolder(View itemView) {
            super(itemView);
//            ivHeader = itemView.findViewById(R.id.iv_inviteFriends_item_userHead);
            llStatus = itemView.findViewById(R.id.ll_inviteMail_friends_status);
            tvAlreadyInvite = itemView.findViewById(R.id.tv_inviteFriends_item_alreadyInvite);
            tvName = itemView.findViewById(R.id.tv_inviteFriends_item_userName);
            tvHeadName = itemView.findViewById(R.id.tv_inviteFriends_item_userHead);
            tvContent = itemView.findViewById(R.id.iv_inviteFriends_item_content);
            tvStatus = itemView.findViewById(R.id.tv_inviteFriends_item_invite);
        }
    }

    /**
     * 头部字母排序
     */
    class HeaderHolder extends RecyclerView.ViewHolder {

        private TextView tvSitckyHeader;

        HeaderHolder(View itemView) {
            super(itemView);
            tvSitckyHeader = itemView.findViewById(R.id.tv_sitcky_header);
        }
    }
}
