package cn.tfb.msshop.ttlibrary.adapter;

import android.support.annotation.Nullable;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.CardView;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.ImageViewTargetFactory;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.tencent.cos.xml.utils.StringUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.util.FormatUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.widget.CircleProgressBar;

/**
 * 小视频列表的Adapter
 * 列表项布局格式: R.layout.listview_ugc_item
 * 列表项数据格式: TCLiveInfo
 */

public class TouTiaoVideoListAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {

    private int color = 0;//cardView的颜色
    private float cardElevation;//cardView的边框阴影
    private String searchContent;//搜索内容变色


    public TouTiaoVideoListAdapter() {
        super(R.layout.tt_item_toutiao);
    }

    @Override
    protected void convert(BaseViewHolder helper, TTVideoInfo item) {
        if (item == null) return;
        if (color != 0) {
            CardView cardView = helper.getView(R.id.cardView_item);
            cardView.setCardBackgroundColor(color);
        }
        if(cardElevation>0){
            LinearLayout llRoot = helper.getView(R.id.ll_videoRoot);
            llRoot.setPadding(ScreenUtil.dp2px(mContext,cardElevation),ScreenUtil.dp2px(mContext,cardElevation),
                    ScreenUtil.dp2px(mContext,cardElevation),ScreenUtil.dp2px(mContext,cardElevation));
            llRoot.setBackgroundResource(R.drawable.shape_gray_video_item);
        }
        if (item.getShowType() == 1) {
            helper.setVisible(R.id.info_group, false)
                    .setGone(R.id.top_group, true)
                    .setText(R.id.tv_top_label, "同镇头条")
                    .setTextColor(R.id.tv_top_town_name, ContextCompat.getColor(mContext, R.color.color_e044a6))
                    .setBackgroundRes(R.id.iv_top_bg, R.mipmap.tt_img_top_town_bg)
                    .setBackgroundRes(R.id.tv_top_label, R.mipmap.tt_img_town_label_bg)
                    .setText(R.id.tv_top_town_name, item.getShowTown())
                    .setText(R.id.tv_top_town_size, String.format("视频数：%s", SPUtils.toNumber(item.getShowVideoCount())))
                    .setGone(R.id.ll_upload, false)
                    .setGone(R.id.video_from, false);
        } else if (item.getShowType() == 2) {
            helper.setVisible(R.id.info_group, false)
                    .setGone(R.id.top_group, true)
                    .setText(R.id.tv_top_label, "同县头条")
                    .setTextColor(R.id.tv_top_town_name, ContextCompat.getColor(mContext, R.color.color_6677fe))
                    .setBackgroundRes(R.id.iv_top_bg, R.mipmap.tt_img_top_count_bg)
                    .setBackgroundRes(R.id.tv_top_label, R.mipmap.tt_img_count_label_bg)
                    .setText(R.id.tv_top_town_name, item.getShowTown())
                    .setText(R.id.tv_top_town_size, String.format("视频数：%s", SPUtils.toNumber(item.getShowVideoCount())))
                    .setGone(R.id.ll_upload, false)
                    .setGone(R.id.video_from, false);
        } else {
            helper.setVisible(R.id.info_group, true)
                    .setGone(R.id.top_group, false);
            GlideUtils.load(mContext, item.getUserLogo(), R.mipmap.tt_icon_base_user_pic, (ImageView) helper.getView(R.id.iv_user_pic));
            helper.setText(R.id.tv_video_title, item.getVideoExplain().length() > 15 ? item.getVideoExplain().substring(0, 15) + "..." : item.getVideoExplain());
            helper.setText(R.id.tv_user_name, PhoneUtils.format(item.getUserName()));
            helper.setText(R.id.tv_like_num, SPUtils.toNumber(item.getLikeCount()));
            helper.setGone(R.id.ll_upload, item.isPublish())
                    .setGone(R.id.video_from, !item.isPublish());

            if (TextUtils.isEmpty(item.getTown())) {
                helper.setGone(R.id.video_from, false);
            } else {
                helper.setText(R.id.video_town, item.getCity() + " " + item.getTown());
            }
            if (item.getId() < 0 && item.isPublish()) {
                ((CircleProgressBar) helper.getView(R.id.cir_progress_bar)).setProgress(item.getProgress());
            }
        }
        Glide.with(mContext).load(item.getVideoLogo()).placeholder(R.mipmap.tt_icon_tt_base_cover).centerCrop().into((ImageView) helper.getView(R.id.iv_cover));
        if(!TextUtils.isEmpty(searchContent)){
            setTextClolor((TextView) helper.getView(R.id.tv_video_title),item.getVideoExplain());
        }
//        GlideUtils.load(mContext, item.getVideoLogo(), R.mipmap.tt_icon_tt_base_cover, (ImageView) helper.getView(R.id.iv_cover));
    }

    private void setTextClolor(TextView textView,String content){
            try {
                int index = content.indexOf(searchContent);
                //查找當前的主题和搜索的主题一样的地方并且进行变色
                SpannableString spannableString = new SpannableString(content);
                ForegroundColorSpan colorSpan = new ForegroundColorSpan(mContext.getResources().getColor(R.color.color_f26624));
                spannableString.setSpan(colorSpan, index, index + searchContent.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                textView.setText(spannableString);
            } catch (Exception e) {
                e.printStackTrace();
            }
    }

    @Override
    public RecyclerView getRecyclerView() {
        return super.getRecyclerView();
    }

    public void setProgress(int publishId, int progress) {
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == publishId) {
                getData().get(i).setProgress(progress);
                notifyItemChanged(i+getHeaderLayoutCount());
                return;
            }
        }
    }

    public void setUploadSuccess(int publishId, String videoUrl, String coverUrl, int videoId) {
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == publishId) {
                getData().get(i).setId(videoId);
                getData().get(i).setPublish(false);
                getData().get(i).setVideoUrl(videoUrl);
                getData().get(i).setVideoLogo(coverUrl);
                LogUtils.e("update", "adapter 刷新");
                notifyItemChanged(i+getHeaderLayoutCount());
                return;
            }
        }
    }

    public void uploadFail(int publishId) {
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == publishId) {
                getData().remove(i);
                notifyDataSetChanged();
                return;
            }
        }
    }

    public void setLike(int videoId) {
        for (int i = 0; i < getData().size(); i++) {
            if (getData().get(i).getId() == videoId) {
                if (getData().get(i).getIsLike() == 1) {
                    getData().get(i).setIsLike(2);
                } else {
                    getData().get(i).setIsLike(1);
                }
                notifyItemChanged(i + getHeaderLayoutCount());
                return;
            }
        }
    }

    public void updataData(int videoId, VideoDetailBean bean) {
        for (int i = 0; i < getData().size(); i++) {
            TTVideoInfo info = getData().get(i);
            if (info.getId() == videoId) {
                info.setShareNum(bean.shareNum);
                info.setCommentNum(bean.shareNum);
                info.setPlayNum(bean.playNum);
                info.setLikeCount(bean.likeCount);
                info.setIsLike(bean.isLike);
                info.setIsFollow(bean.isFollow);
                notifyItemChanged(i + getHeaderLayoutCount());
                return;
            }
        }
    }

    public void addComment(int videoId) {
        for (int i = 0; i < getData().size(); i++) {
            TTVideoInfo info = getData().get(i);
            if (info.getId() == videoId) {
                info.setCommentNum(info.getCommentNum() + 1);
                notifyItemChanged(i + getHeaderLayoutCount());
                return;
            }
        }
    }

    public void setNewTop(List<TTVideoInfo> list) {
        Log.e("topBean","添加至列表---adapter"+((list == null)?0:list.size()));
        if (getData().size() > 0) {
            if (getData().get(0).getShowType() > 0) {
                getData().remove(0);
            }
            if (getData().size() > 0) {
                if (getData().get(0).getShowType() > 0) {
                    getData().remove(0);
                }
            }
        }
        if (list != null && list.size() > 0) {
            getData().addAll(0, list);
        }
        notifyDataSetChanged();
        if (getRecyclerView()!=null) {
            disableLoadMoreIfNotFullPage();
        }
    }

    public void removeTop() {
        if (getData().size() > 0) {
            if (getData().get(0).getShowType() != 0 ) {
                getData().remove(0);
            }
            if (getData().size() > 0) {
                if (getData().get(0).getShowType() != 0 ) {
                    getData().remove(0);
                }
            }
        }
        notifyDataSetChanged();
        if (getRecyclerView()!=null) {
            disableLoadMoreIfNotFullPage();
        }
    }


    public String formatNum(int i) {
        DecimalFormat df = new DecimalFormat("0.0");
        if (i < 10000) {
            return String.valueOf(i);
        } else {
            return df.format((double) i / 10000) + "万";
        }
    }

    @Override
    public void setNewData(@Nullable List<TTVideoInfo> data) {
        if (data == null) data = new ArrayList<>();
        if (getData().size() > 0) {
            if (getData().size() > 1) {
                if (getData().get(1).getShowType() > 0) {
                    data.add(0, getData().get(1));
                }
            }
            if (getData().get(0).getShowType() > 0) {
                data.add(0, getData().get(0));
            }
        }
        super.setNewData(data);
    }

    public String getIssueTime() {
        for (TTVideoInfo ttVideoInfo : getData()) {
            if (ttVideoInfo.getId() != 0 && !ttVideoInfo.isUpdataVideo()) {
                return ttVideoInfo.getIssueTime();
            }
        }
        return "";
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public float getCardElevation() {
        return cardElevation;
    }

    public void setCardElevation(float cardElevation) {
        this.cardElevation = cardElevation;
    }

    public String getSearchContent() {
        return searchContent;
    }

    public void setSearchContent(String searchContent) {
        this.searchContent = searchContent;
    }
}


