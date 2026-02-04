package cn.tfb.msshop.ttlibrary.adapter;

import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.entity.MultiPeopleEntity;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class TTHomeTownPeopleListAdapter extends BaseMultiItemQuickAdapter<MultiPeopleEntity,BaseViewHolder> {

    public TTHomeTownPeopleListAdapter() {
        super(null);
        addItemType(MultiPeopleEntity.TYPE_HEAD, R.layout.tt_home_town_people_list_item_head);
        addItemType(MultiPeopleEntity.TYPE_DATA,R.layout.tt_home_town_people_list_item_data);
    }

    @Override
    protected void convert(BaseViewHolder helper, MultiPeopleEntity item) {
        if (item.getItemType() == MultiPeopleEntity.TYPE_HEAD) {
            helper.setText(R.id.tv_title_name,item.headName)
                    .addOnClickListener(R.id.tv_more);
        }else if (item.getItemType() == MultiPeopleEntity.TYPE_DATA){
            HometownerInfo info = item.info;
            String phone = info.userName;
            if (!TextUtils.isEmpty(phone)) {
                phone = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2");
                if (phone.length()>12){
                    phone = phone.substring(0,12)+"...";
                }
            }
            helper.setText(R.id.tv_nike_name,phone)
                    .addOnClickListener(R.id.btn_chat);
            Glide.with(mContext).load(info.headportrait).placeholder(R.mipmap.tt_icon_base_user_pic)
                    .override(400,400)
                    .transform(new GlideCircleTransform(mContext))
                    .crossFade().into((ImageView) helper.getView(R.id.iv_pic));
            if (info.imType == 1) {
                helper.setBackgroundRes(R.id.btn_chat,R.mipmap.ic_add_friend);
            } else if (info.imType == 2) {
                helper.setBackgroundRes(R.id.btn_chat,R.mipmap.ic_private_letter);
            } else if (info.imType == 3) {
                helper.setBackgroundRes(R.id.btn_chat,R.mipmap.ic_private_letter);
            } else if (info.imType == 4) {
                helper.setBackgroundRes(R.id.btn_chat,R.mipmap.ic_pending);
            }

            if (info.headPicType == 1) {//普通用户
                helper.setGone(R.id.iv_primary_agent,false)
                        .setGone(R.id.iv_pic_role,false);
            } else if (info.headPicType == 2) {//村文建代表
                helper.setGone(R.id.iv_primary_agent,false)
                        .setGone(R.id.iv_pic_role,true)
                        .setImageResource(R.id.iv_pic_role,R.mipmap.ic_square_user_marker_village_representative);
            } else if (info.headPicType == 3) {//站长
                helper.setGone(R.id.iv_primary_agent,false)
                        .setGone(R.id.iv_pic_role,true)
                        .setImageResource(R.id.iv_pic_role,R.mipmap.ic_square_user_marker_webmaster);
            } else if (info.headPicType == 4) {//一级代理商
                helper.setGone(R.id.iv_primary_agent,true)
                        .setGone(R.id.iv_pic_role,false);
            } else if (info.headPicType == 5) {//店长
                helper.setGone(R.id.iv_primary_agent,false)
                        .setGone(R.id.iv_pic_role,true)
                        .setImageResource(R.id.iv_pic_role,R.mipmap.ic_square_user_marker_store_manager);
            }
        }
    }
}
