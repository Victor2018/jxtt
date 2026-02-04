package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.util.ActivityUtil;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTTopicPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.AnimationUtil;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITTTopicView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author XiangBill
 * @date 2019-3-13
 * @description 單個话题集合页
 * @params
 */

public class TTTopicListActivity extends TTBaseActivity<TTTopicPresenterImpl> implements ITTTopicView, PlayVideoEvent.OnVideoMsgListener {

    public static final String TOPIC_ID = "topicId";
    private RecyclerView recycleTopic;
    private TopicListAdapter topicListAdapter;
    private ImageView ivBack;
    private ImageView ivShooting;
    private ImageView ivShare;
    private ImageView ivTopicIcon;
    private TextView tvHeadTitle;
    private TextView tvHeadPlaySum;
    private TextView tvDesc;
    private View listHeadView;
    private int topicId;
    private TopicShareDialog dialog;
    private TopicInfo topicInfo;//單個主題對象

    public static void start(Activity context, int topicId) {
        Intent starter = new Intent(context, TTTopicListActivity.class);
        starter.putExtra(TOPIC_ID, topicId);
        context.startActivity(starter);
        Log.e("TTTopicListActivity", "topicId----------------:" + topicId);
        context.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected TTTopicPresenterImpl createPresenter() {
        return new TTTopicPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_topic_list;
    }

    @Override
    public String getPAGE() {
        return PointConstant.TopicDetailPage.PAGE;
    }

    @Override
    protected void initView() {
        topicId = getIntent().getIntExtra(TOPIC_ID, 0);
        listHeadView = View.inflate(this, R.layout.tt_topic_list_head, null);
        ivTopicIcon = listHeadView.findViewById(R.id.iv_topicListHead_topicIcon);
        tvDesc = listHeadView.findViewById(R.id.tv_topic_desc);
        tvHeadTitle = listHeadView.findViewById(R.id.tv_topicListHead_title);
        tvHeadPlaySum = listHeadView.findViewById(R.id.tv_topicListHead_playSum);
        ivBack = findViewById(R.id.iv_topicBack);
        ivShare = findViewById(R.id.iv_topicShare);
        recycleTopic = findViewById(R.id.recycle_topic);
        ivShooting = findViewById(R.id.iv_topic_shooting);
        setTranslucentForImageViewInFragment();
        topicListAdapter = new TopicListAdapter();
        topicListAdapter.addHeaderView(listHeadView);
        topicListAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getTopicList(true, topicId);
            }
        }, recycleTopic);
        RvUtils.with(this).gridLayout(3)
//                .itemDecoration(new GridSpacingItemDecoration(3, getResources().getDimensionPixelSize(R.dimen.ugc_progress_divider), true))
                .adapter(topicListAdapter)
                .into(recycleTopic);
        TTVideoActUtils.addTTActivity(this);
        PlayVideoEvent.getInstance().addListener(this);
    }


    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        mBasePresenter.getTopicList(false, topicId);
        PromptHelper.showLoadingDialog(this, "玩命加载中...");
    }

    private boolean visible = true;
    private int distance;

    @Override
    protected void registerListener() {
        ivShare.setOnClickListener(this);
        ivBack.setOnClickListener(this);
        ivShooting.setOnClickListener(this);
        recycleTopic.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
//                Log.e("INFO",ViewConfiguration.get(getContext()).getScaledTouchSlop()+"===============");
                if (distance < -ViewConfiguration.get(getContext()).getScaledTouchSlop()
                        && !visible) {
                    //显示fab
                    AnimationUtil.showFABAnimation(TTTopicListActivity.this, ivShooting);
                    distance = 0;
                    visible = true;
                } else if (distance > ViewConfiguration.get(getContext()).getScaledTouchSlop() && visible) {
                    //隐藏
                    AnimationUtil.hideFABAnimation(TTTopicListActivity.this,ivShooting);
                    distance = 0;
                    visible = false;
                }
                if ((dy > 0 && visible) || (dy < 0 && !visible))//向下滑并且可见  或者  向上滑并且不可见
                    distance += dy;
            }
        });
        topicListAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (null != topicInfo && null != topicInfo.getData()) {
                    PointPathListManage.setClickName(PointConstant.TopicDetailPage.CLICK_VIDEO);
                    TTPlayVideoActivity.start(TTTopicListActivity.this, TTPlayVideoActivity.TYPE_MY_TOPIC, mBasePresenter.getPageNo(), topicListAdapter.getData(), position, topicId);
                } else {
                    toast("发生未知错误");
                }
            }
        });
    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_topic_shooting) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(this);
                return;
            }
            if (null != topicInfo) {
                TTConfig.selectedTag = topicInfo.getTopicName();
                TTConfig.selectedTagId = topicInfo.getTopicId();
            }
            TTVideoRecodeManage.getInstance().startRecordVideoPage(getContext(),getSupportFragmentManager());
        } else if (viewId == R.id.iv_topicBack) {
            ActivityUtil.stopActivity(this);
        } else if (viewId == R.id.iv_topicShare) {
            if (dialog == null) {
                dialog = new TopicShareDialog();
            }
            dialog.show(getSupportFragmentManager(), TopicShareDialog.TOPIC_LIST, String.valueOf(topicId), R.drawable.tt_icon_huati_mrt);
        }
    }

    @Override
    public void setSearchTopicListView(List<TopicInfo> topicInfos, boolean isMore, boolean isLoadSuccess) {

    }

    @Override
    public void setTopicAllListView(List<TopicInfo> topicInfoItems, boolean isMore) {

    }

    @Override
    public void setTopicListView(TopicInfo topicInfo, boolean isMore) {
        PromptHelper.dismissLoadingDialog();
        if (topicInfo == null || topicInfo.getData() == null) {
            if (!isMore) {
                topicListAdapter.setHeaderAndEmpty(true);
                topicListAdapter.setEmptyView(R.layout.view_empty_list_black, recycleTopic);
            } else {
                topicListAdapter.loadMoreEnd();
            }
        } else {
            this.topicInfo = topicInfo;
            GlideUtils.load(mContext, topicInfo.getPicUrl(), R.mipmap.topic_icon, ivTopicIcon);
            tvHeadPlaySum.setText(SPUtils.toNumber(topicInfo.getPlayNum()) + "次播放");
            tvHeadTitle.setText("# " + topicInfo.getTopicName());
            tvDesc.setText(topicInfo.getTopicDesc());
            BrvahUtils.setData(topicListAdapter, topicInfo.getData(), isMore);
        }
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
    protected void onDestroy() {
        super.onDestroy();
        TTConfig.selectedTag = "";
        TTConfig.selectedTagId = 0;
        TTVideoActUtils.removeActivity(this);
        PlayVideoEvent.getInstance().removeListener(this);
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        if (msg.what == TTPlayVideoActivity.TYPE_MY_TOPIC && topicListAdapter != null) {
            msg.position = msg.position + topicListAdapter.getHeaderLayoutCount();
        }
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
                if (msg.what != TTPlayVideoActivity.TYPE_MY_TOPIC) return;
                if (topicListAdapter != null) {
                    if (msg.list != null)
                        topicListAdapter.addData(msg.list);
                    if (msg.isNoMore)
                        topicListAdapter.loadMoreEnd();
                    if (msg.pageNo != 0 && mBasePresenter != null) {
                        mBasePresenter.pageNo = msg.pageNo;
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                if (msg.what != TTPlayVideoActivity.TYPE_MY_TOPIC) return;
                if (recycleTopic != null && msg.position > -1) {
                    recycleTopic.scrollToPosition(msg.position);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                if (topicListAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MY_TOPIC) {
                    topicListAdapter.notifyItemChanged(msg.position);
                } else {
                    topicListAdapter.setLike(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                if (topicListAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MY_TOPIC) {
                    topicListAdapter.notifyItemChanged(msg.position);
                } else {
                    topicListAdapter.updataData(msg.videoId, msg.details);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                if (topicListAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MY_TOPIC) {
                    topicListAdapter.notifyItemChanged(msg.position);
                } else {
                    topicListAdapter.addComment(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ATTENTION_USER:
                if (topicListAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : topicListAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId) {
                        ttVideoInfo.setIsFollow(1);
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_UNATTENTION_USER:
                if (topicListAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : topicListAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId) {
                        ttVideoInfo.setIsFollow(0);
                    }
                }
                break;
        }
    }

    private class TopicListAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {


        TopicListAdapter() {
            super(R.layout.activity_tt_topic_item);
        }

        @Override
        protected void convert(BaseViewHolder helper, TTVideoInfo item) {
            if (null == item) return;
            ImageView ivImg = helper.getView(R.id.iv_topic_itemImg);
            ImageView ivStarting = helper.getView(R.id.iv_topic_itemStarting);
            //因为添加了头部
            if (helper.getLayoutPosition() == 1) {
                ivStarting.setVisibility(View.VISIBLE);
            } else {
                ivStarting.setVisibility(View.GONE);
            }
            GlideUtils.load(mContext, item.getVideoLogo(), R.mipmap.ic_default_img, ivImg);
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


    }
}
