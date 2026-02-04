package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.presenter.ITTTopicPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTTopicPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITTTopicView;
import cn.tfb.msshop.ttlibrary.widget.ClassicsTopicHeader;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;
import cn.tfb.msshop.ttlibrary.widget.refresh.ISingleRefreshListener;
import cn.tfb.msshop.ttlibrary.widget.refresh.RefreshRelativeLayout;

/**
 * @author XiangBill
 * @date 2019-3-13
 * @description 更多话题
 * @params
 */

public class TTTopicMoreListActivity extends TTBaseActivity<ITTTopicPresenter> implements ITTTopicView {

    private ImageView ivBack;
    private ImageView ivShare;
    private RecyclerView recycleTopicMore;
    private TopicMoreAdapter topicMoreAdapter;
    private SmartRefreshLayout smartRefresh;
    private TopicShareDialog dialog;
    private final int imgSize = 6;//圖片最多加載6個，大于或等于6才有左滑加载更多

    @Override
    protected ITTTopicPresenter createPresenter() {
        return new TTTopicPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_topic_more_list;
    }

    @Override
    public String getPAGE() {
        return PointConstant.TopicListPage.PAGE;
    }

    public static void startAct(Activity context) {
        Intent intent = new Intent(context, TTTopicMoreListActivity.class);
        intent.putExtra("", "");
        context.startActivity(intent);
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        ivBack = findViewById(R.id.iv_topicBack);
        ivShare = findViewById(R.id.iv_topicShare);
        recycleTopicMore = findViewById(R.id.recycle_topicMore);
        smartRefresh = findViewById(R.id.smartRefresh_topicMoreList);
        topicMoreAdapter = new TopicMoreAdapter();
        topicMoreAdapter.setEnableLoadMore(true);
        topicMoreAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getTopicAllList(true);
            }
        }, recycleTopicMore);
        RvUtils.with(this).adapter(topicMoreAdapter).into(recycleTopicMore);
        smartRefresh.setRefreshHeader(new ClassicsTopicHeader(this));
        TTVideoActUtils.addTTActivity(this);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        mBasePresenter.getTopicAllList(false);
        PromptHelper.showLoadingDialog(this, "玩命加载中...");
    }

    @Override
    protected void registerListener() {
        ivBack.setOnClickListener(this);
        ivShare.setOnClickListener(this);
        smartRefresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getTopicAllList(false);
            }
        });
    }


    @Override
    public void setSearchTopicListView(List<TopicInfo> topicInfos, boolean isMore, boolean isLoadSuccess) {

    }

    @Override
    public void setTopicAllListView(List<TopicInfo> topicInfos, boolean isMore) {
        PromptHelper.dismissLoadingDialog();
        smartRefresh.finishRefresh();
        if (topicInfos == null || topicInfos.isEmpty()) {
            if (!isMore) {
                topicMoreAdapter.setHeaderAndEmpty(true);
                topicMoreAdapter.setEmptyView(R.layout.view_empty_list_black, recycleTopicMore);
            } else {
                topicMoreAdapter.loadMoreEnd();
            }
        } else {
            BrvahUtils.setData(topicMoreAdapter, topicInfos, isMore);
        }
    }

    @Override
    public void setTopicListView(TopicInfo topicInfo, boolean isMore) {

    }

    @Override
    public void addTopicView(Integer topicId) {

    }

    @Override
    public void checkBlacklistSuccess(TTUserAccount entity) {

    }

    @Override
    public void checkBlacklistFail() {

    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_topicBack) {
            ActivityUtil.stopActivity(this);
        } else if (viewId == R.id.iv_topicShare) {
            if (dialog == null) {
                dialog = new TopicShareDialog();
            }
            dialog.show(getSupportFragmentManager(), TopicShareDialog.TOPIC_MORE_LIST, "",R.drawable.tt_icon_huati_mrt);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    /**
     * 外层的适配器
     */
    private class TopicMoreAdapter extends BaseQuickAdapter<TopicInfo, BaseViewHolder> {

        TopicMoreAdapter() {
            super(R.layout.activity_tt_topic_more_item);
        }

        @Override
        protected void convert(final BaseViewHolder helper, final TopicInfo item) {
            if (item == null) return;
            helper.setText(R.id.tv_topicMoreItem_title, item.getTopicName());
            helper.setText(R.id.tv_topicMoreItem_playSum, SPUtils.toNumber(item.getPlayNum()) + "次播放");
            RecyclerView recyclerView = helper.getView(R.id.recycler_topicMoreItem);
            ImageView ivTopicIcon = helper.getView(R.id.iv_tv_topicMoreItemIcon);
            RelativeLayout rlTitle = helper.getView(R.id.rl_topicMoreItem_Title);
            RefreshRelativeLayout relativeLayout = helper.getView(R.id.base_refresh);
            TopicMoreImageAdapter moreImageAdapter = new TopicMoreImageAdapter();
            RvUtils.with(mContext).adapter(moreImageAdapter).oriention(RvUtils.HORIZONTAL_LIST).into(recyclerView);
            moreImageAdapter.setEnableLoadMore(false);
            GlideUtils.load(mContext, item.getIconUrl(), R.mipmap.topic_more_icon, ivTopicIcon);
            if (null != item.getData()) {
                //小于6不给拖拽
                if (item.getData().size() < imgSize) {
                    relativeLayout.setNegativeEnable(false);
                } else {
                    relativeLayout.setNegativeEnable(true);
                    //当图片数量等于6的时候就添加最后一个加载更多的item,防止上下滑動多次添加
                    if (item.getData().size() == imgSize) {
                        item.getData().add(new TTVideoInfo());
                    }
                }
                moreImageAdapter.setOnItemClickListener(new OnItemClickListener() {
                    @Override
                    public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                        if (position != imgSize) {
                            PointPathListManage.setClickName(PointConstant.TopicListPage.CLICK_VIDEO);
                            if (item.getData().size() > imgSize) {
                                List<TTVideoInfo> data = item.getData();
                                data.remove(imgSize);
                                TTPlayVideoActivity.start(TTTopicMoreListActivity.this, TTPlayVideoActivity.TYPE_TOPIC_MORE, data, position);
                            } else {
                                TTPlayVideoActivity.start(TTTopicMoreListActivity.this, TTPlayVideoActivity.TYPE_TOPIC_MORE, item.getData(), position);
                            }
                        }
                    }
                });
                BrvahUtils.setData(moreImageAdapter, item.getData(), true);
            }
            relativeLayout.addNegativeRefreshListener(new ISingleRefreshListener() {
                @Override
                public void onRefresh() {
                    PointPathListManage.setClickName(PointConstant.TopicListPage.SLIDE_TO_DETAIL);
                    TTTopicListActivity.start(TTTopicMoreListActivity.this, item.getTopicId());
                }
            });
//            rlTitle.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    TTTopicListActivity.start(TTTopicMoreListActivity.this, item.getId());
//                }
//            });
        }
    }

    /**
     * 内层显示图片的适配器
     */
    private class TopicMoreImageAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {

        TopicMoreImageAdapter() {
            super(R.layout.activity_tt_topic_more_item_img);
        }

        @Override
        protected void convert(BaseViewHolder helper, TTVideoInfo item) {
            ImageView imageView = helper.getView(R.id.iv_tv_topicMoreItemImg);
            TextView tvLoadMore = helper.getView(R.id.iv_tv_topicMoreItemText);
            int imgWidth = (ScreenUtil.getScreenWidth() - ScreenUtil.dp2px(mContext, 40)) / 3;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(imgWidth, ScreenUtil.dp2px(mContext, 154));
            params.setMargins(ScreenUtil.dp2px(mContext, 2), 0, 0, 0);
            imageView.setLayoutParams(params);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);//使图片充满控件大小
            GlideUtils.load(mContext, item.getVideoLogo(), R.mipmap.ic_default_img, imageView);
            if (helper.getAdapterPosition() > 5) {
                tvLoadMore.setVisibility(View.VISIBLE);
                imageView.setVisibility(View.GONE);
                LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(ScreenUtil.dp2px(mContext, 80), ScreenUtil.dp2px(mContext, 154));
                params.setMargins(ScreenUtil.dp2px(mContext, 2), 0, 0, 0);
                tvLoadMore.setLayoutParams(textParams);
            }
        }
    }
}
