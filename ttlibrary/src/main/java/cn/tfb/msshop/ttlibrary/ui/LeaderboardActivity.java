package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.design.widget.AppBarLayout;
import android.support.design.widget.CoordinatorLayout;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardVideoAdapter;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.entity.HotTopicVo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicDetailParm;
import cn.tfb.msshop.ttlibrary.entity.TopicDetailReq;
import cn.tfb.msshop.ttlibrary.entity.TopicMyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.TopicMyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.TopicVideoParm;
import cn.tfb.msshop.ttlibrary.entity.TopicVideoReq;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoVoteParm;
import cn.tfb.msshop.ttlibrary.entity.VideoVoteReq;
import cn.tfb.msshop.ttlibrary.presenter.impl.TopicDetailPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TopicMyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TopicVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.VideoVotePresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.ChooseVotesNumberDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.VoteSuccessTipDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.VoteWithoutTicketTipDialog;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WeakDataHolder;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent.OnVideoMsgListener;
import cn.tfb.msshop.ttlibrary.view.TopicDetailView;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.view.TopicMyVideoView;
import cn.tfb.msshop.ttlibrary.view.TopicVideoView;
import cn.tfb.msshop.ttlibrary.view.VideoVoteView;
import cn.tfb.msshop.ttlibrary.widget.AppBarStateChangeListener;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.BottomLayoutVisibleListener;
import cn.tfb.msshop.ttlibrary.widget.SlideBottomLayout;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

public class LeaderboardActivity extends BaseActivity<BasePresenter> implements View.OnClickListener,
        AdapterView.OnItemClickListener, BottomLayoutVisibleListener, TopicDetailView<TopicDetailReq>,
        TopicVideoView<TopicVideoReq>, TopicMyVideoView<TopicMyVideoReq>, VideoVoteView<VideoVoteReq>,
        OnVideoMsgListener {

    private String TAG = "LeaderboardActivity";

    private static final String TOPIC_ID_KEY = "TOPIC_ID_KEY";
    private SmartRefreshLayout mSrlVideo;
    private LMRecyclerView mRvLeaderBoard, mRvVideo;
    private SlideBottomLayout mSlideBottomLayout;
    private View mViewBottom;
    private ImageView ivShootVideo;
    private ImageView mIvSlideBottomLayoutStatus;
    private ImageView mIvBack, mIvShare;
    private TextView mTvTopicName, mTvRemainingVotes, mTvGetMoreVotingRights;

    private LeaderBoardAdapter mLeaderBoardAdapter;
    private LeaderBoardVideoAdapter mLeaderBoardVideoAdapter;

    private TopicDetailPresenterImpl topicDetailPresenter;
    private TopicVideoPresenterImpl topicVideoPresenter;
    private TopicMyVideoPresenterImpl topicMyVideoPresenter;
    private VideoVotePresenterImpl videoVotePresenter;

    private TopicShareDialog mTopicShareDialog;

    private int topicId;
    private int currenVideoPage = 1;
    private int currentMyVideoPage = 1;
    private int remainingVotes;
    private boolean isPlayMyVideo;
    private VideoInfo currentVoteVideoInfo;
    private int currentVoteVideoPosition;
    private HotTopicVo hotTopicVo;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_leaderboard;
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {

    }

    /**
     * @param act
     * @param topicId 榜单集合页
     */
    public static void intentStart(Activity act, int topicId) {
        if (act == null) return;
        Intent intent = new Intent(act, LeaderboardActivity.class);
        intent.putExtra(TOPIC_ID_KEY, topicId);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_leaderboard);
        initialize();
        initData();
    }

    private void initialize() {
        TTVideoActUtils.addTTActivity(this);
        PlayVideoEvent.getInstance().addListener(this);
        StatusBarUtil.translucentStatusBar(this, true, false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        topicDetailPresenter = new TopicDetailPresenterImpl(this);
        topicVideoPresenter = new TopicVideoPresenterImpl(this);
        topicMyVideoPresenter = new TopicMyVideoPresenterImpl(this);
        videoVotePresenter = new VideoVotePresenterImpl(this);

        mTopicShareDialog = new TopicShareDialog();

        mIvBack = findViewById(R.id.iv_leaderboard_back);
        mIvShare = findViewById(R.id.iv_leaderboard_share);
        mTvTopicName = findViewById(R.id.tv_topic_name);
        mTvRemainingVotes = findViewById(R.id.tv_remaining_votes);
        mTvGetMoreVotingRights = findViewById(R.id.tv_get_more_voting_rights);
        mSrlVideo = findViewById(R.id.srl_video);
//        mRlToolBar = findViewById(R.id.rl_tool_bar);
        mRvLeaderBoard = findViewById(R.id.rv_leader_board);
        mRvVideo = findViewById(R.id.rv_video);
        mViewBottom = findViewById(R.id.view_bottom);
        mSlideBottomLayout = findViewById(R.id.slide_bottom_layout);
        mIvSlideBottomLayoutStatus = findViewById(R.id.iv_slide_bottom_layout_status);
        ivShootVideo = findViewById(R.id.iv_leaderboard_shootVideo);
        ivShootVideo.setOnClickListener(this);

        mLeaderBoardAdapter = new LeaderBoardAdapter(this, this);
        mLeaderBoardAdapter.setHeaderVisible(false);
        mLeaderBoardAdapter.setFooterVisible(false);

        mLeaderBoardVideoAdapter = new LeaderBoardVideoAdapter(this, this);
        mLeaderBoardVideoAdapter.setHeaderVisible(false);
        mLeaderBoardVideoAdapter.setFooterVisible(false);


        mRvLeaderBoard.setAdapter(mLeaderBoardAdapter);
        mRvVideo.setAdapter(mLeaderBoardVideoAdapter);

        mSlideBottomLayout.setBottomLayoutVisibleListener(this);
        mIvBack.setOnClickListener(this);
        mIvShare.setOnClickListener(this);
        mTvGetMoreVotingRights.setOnClickListener(this);

        mRvLeaderBoard.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currenVideoPage++;
                sendVideoRequest();
            }
        });
        mRvVideo.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                if (mSlideBottomLayout.arriveTop()) {
                    currentMyVideoPage++;
                    sendMyVideoRequest();
                }
            }
        });

        mSrlVideo.setOnMultiPurposeListener(new SimpleMultiPurposeListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                Log.e(TAG, "onRefresh()......");
                currenVideoPage = 1;
                currentMyVideoPage = 1;

                mRvLeaderBoard.setHasMore(true);
                mRvVideo.setHasMore(true);

                mLeaderBoardAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                mLeaderBoardVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                sendTopicDetailRequest(false);
            }
        });

        topicId = getIntent().getIntExtra(TOPIC_ID_KEY, 0);
        sendTopicDetailRequest(true);
    }

    private void sendTopicDetailRequest(boolean showLoading) {
        if (topicDetailPresenter == null) return;
        Log.e(TAG, "sendTopicDetailRequest()......");

        TopicDetailParm parm = new TopicDetailParm();
        parm.topicId = topicId;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.pageNo = currenVideoPage;

        topicDetailPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.TOPIC_DETAIL_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (showLoading) {
            PromptHelper.showLoadingDialog(this, getString(R.string.loading));
        }
    }

    private void sendVideoRequest() {
        if (topicVideoPresenter == null) return;
        Log.e(TAG, "sendVideoRequest()......");

        TopicVideoParm parm = new TopicVideoParm();
        parm.topicId = topicId;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.pageNo = currenVideoPage;

        topicVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.TOPIC_VIDEO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void sendMyVideoRequest() {
        if (topicMyVideoPresenter == null) return;
        Log.e(TAG, "sendMyVideoRequest()......");

        TopicMyVideoParm parm = new TopicMyVideoParm();
        parm.topicId = topicId;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.pageNo = currentMyVideoPage;

        topicMyVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.TOPIC_MYVIDEO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void sendVideoVoteRequet(VideoInfo videoInfo, int voteCount) {
        Log.e(TAG, "sendVideoVoteRequet()......");
        if (videoVotePresenter == null) return;
        if (videoInfo == null) {
            Log.e(TAG, "sendVideoVoteRequet()......videoInfo == null");
            return;
        }

        VideoVoteParm parm = new VideoVoteParm();
        parm.topicId = topicId + "";
        parm.userId = TTConfig.getUserId();
        parm.videoId = videoInfo.videoId + "";
        parm.voteNum = voteCount + "";

        videoVotePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.VIDEO_VOTE_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        PromptHelper.showLoadingDialog(this, getString(R.string.loading));

    }

    private void videoVoteAction(final VideoInfo videoInfo) {
        Log.e(TAG, "sendVideoVoteRequet()......remainingVotes = " + remainingVotes);
        if (remainingVotes <= 0) {
            VoteWithoutTicketTipDialog mVoteWithoutTicketTipDialog = new VoteWithoutTicketTipDialog();
            mVoteWithoutTicketTipDialog.setTopicId(topicId);
            mVoteWithoutTicketTipDialog.show(getSupportFragmentManager(), "VoteWithoutTicketTipDialog");
            return;
        }
        ChooseVotesNumberDialog mChooseVotesNumberDialog = new ChooseVotesNumberDialog();
        mChooseVotesNumberDialog.setMaxVoteCount(remainingVotes);
        mChooseVotesNumberDialog.setOnVoteClickListener(new ChooseVotesNumberDialog.OnVoteClickListener() {
            @Override
            public void OnVoteClick(int voteCount) {
                currentVoteVideoInfo.voteCount += voteCount;
                sendVideoVoteRequet(videoInfo, voteCount);
            }
        });
        mChooseVotesNumberDialog.show(getSupportFragmentManager(), "ChooseVotesNumberDialog");
    }

    private void showTopicDetailData(TopicDetailReq data, String msg) {
        Log.e(TAG, "showTopicDetailData()......");
        if (data == null) {
            ToastUtils.showShort(getApplicationContext(), msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.showShort(getApplicationContext(), msg);
            return;
        }
        remainingVotes = data.result.remainingVotes;
        mTvRemainingVotes.setText(String.format(Constant.REMAING_VOTES_FORMAT, SPUtils.toNumber(data.result.remainingVotes)));
        if (data.result.hotTopicVo != null) {
            hotTopicVo = data.result.hotTopicVo;
            String topicName = data.result.hotTopicVo.topicName;
            if (topicName.length() > 6) {
                topicName = topicName.substring(0, 5) + "...";
            }
            mTvTopicName.setText(topicName);
            mTvGetMoreVotingRights.setVisibility(data.result.hotTopicVo.effective == 1 ? View.VISIBLE : View.GONE);
        }
        //显示榜单视频列表
        if (data.result.videolist == null) {
            mLeaderBoardAdapter.clear();
            mLeaderBoardAdapter.notifyDataSetChanged();
        } else {
            if (data.result.videolist.currentPageNo == 1) {
                mLeaderBoardAdapter.clear();
            }
            if (data.result.videolist.data == null || data.result.videolist.data.size() == 0) {
                if (currenVideoPage > 1) {
//                    ToastUtils.showShort(getApplicationContext(),R.string.no_more_video);
                }
            } else {
                mLeaderBoardAdapter.setFooterVisible(true);
                mLeaderBoardAdapter.add(data.result.videolist.data);
                if (data.result.videolist.data.size() < WebConfig.PAGE_SIZE) {
                    mRvVideo.setHasMore(false);
                    mLeaderBoardAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
                }

            }
            mLeaderBoardAdapter.notifyDataSetChanged();
        }
        //显示榜单我的视频
        if (data.result.myvideolist == null) {
            mLeaderBoardVideoAdapter.clear();
            mLeaderBoardVideoAdapter.notifyDataSetChanged();
            mSlideBottomLayout.setVisibility(View.GONE);
            mViewBottom.setVisibility(View.GONE);
        } else {
            if (data.result.myvideolist.currentPageNo == 1) {
                mLeaderBoardVideoAdapter.clear();
            }
            if (data.result.myvideolist.data == null || data.result.myvideolist.data.size() == 0) {
                mSlideBottomLayout.setVisibility(View.GONE);
                mViewBottom.setVisibility(View.GONE);
            } else {
                mSlideBottomLayout.setVisibility(View.VISIBLE);
                mViewBottom.setVisibility(View.VISIBLE);

                mLeaderBoardVideoAdapter.setFooterVisible(true);
                mLeaderBoardVideoAdapter.add(data.result.myvideolist.data);
                if (data.result.myvideolist.data.size() < WebConfig.PAGE_SIZE) {
                    mRvVideo.setHasMore(false);
                    mLeaderBoardVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
                }
            }
            mLeaderBoardVideoAdapter.notifyDataSetChanged();
        }
    }

    private void showTopicVideoData(TopicVideoReq data, String msg) {
        Loger.e(TAG, "showTopicVideoData()......");
        if (data == null) {
            ToastUtils.showShort(getApplicationContext(), msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.showShort(getApplicationContext(), msg);
            return;
        }
        if (data.result.data == null || data.result.data.size() == 0) {
//            mSrlVideo.setNoMoreData(false);
//            ToastUtils.showShort(getApplicationContext(),R.string.no_more_video);
            mRvLeaderBoard.setHasMore(false);
            mLeaderBoardAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
//            mSrlVideo.setNoMoreData(true);
            if (currenVideoPage == 1) {
                mLeaderBoardAdapter.clear();
            }
            mLeaderBoardAdapter.add(data.result.data);
            if (data.result.data.size() < WebConfig.PAGE_SIZE) {
                mRvVideo.setHasMore(false);
                mLeaderBoardVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            } else {
                mRvLeaderBoard.setHasMore(true);
                mLeaderBoardAdapter.setLoadState(LeaderBoardAdapter.LOADING);
            }
            mLeaderBoardAdapter.notifyDataSetChanged();
        }
    }

    private void showTopicMyVideoData(TopicMyVideoReq data, String msg) {
        if (data == null) {
            ToastUtils.showShort(getApplicationContext(), msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.showShort(getApplicationContext(), msg);
            return;
        }
        if (data.result.data == null || data.result.data.size() == 0) {
//            ToastUtils.showShort(getApplicationContext(),R.string.no_more_video);
//            mSrlMyVideo.setNoMoreData(false);
            mRvVideo.setHasMore(false);
            mLeaderBoardVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            if (currentMyVideoPage == 1) {
                mLeaderBoardVideoAdapter.clear();
            }
            mLeaderBoardVideoAdapter.add(data.result.data);
            if (data.result.data.size() < WebConfig.PAGE_SIZE) {
                mRvVideo.setHasMore(false);
                mLeaderBoardVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            } else {
                mRvVideo.setHasMore(true);
                mLeaderBoardVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_leaderboard_back) {
            finish();
        } else if (id == R.id.tv_get_more_voting_rights) {
            DailyTaskActivity.intentStart(this, topicId);
        } else if (id == R.id.iv_leaderboard_share) {
            mTopicShareDialog.show(getSupportFragmentManager(), TopicShareDialog.TOPIC_VOTING, topicId + "", R.drawable.tt_icon_bangdan_mrt);
        } else if (id == R.id.iv_leaderboard_shootVideo) {
            if (null != hotTopicVo) {
                TTConfig.selectedTag = hotTopicVo.topicName;
                TTConfig.selectedTagId = hotTopicVo.topicId;
            }
            TTVideoRecodeManage.getInstance().startRecordVideoPage(this, getSupportFragmentManager());
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, final View view, final int position, long id) {
        Log.e(TAG, "onItemClick()......");
        if (id == R.id.rv_leader_board) {
            if (view.getId() == R.id.btn_leaderboard_vote) {
                if (!TTConfig.hasLogin()) {
                    TTConfig.noUserLoginDo(LeaderboardActivity.this);
                    return;
                }
                currentVoteVideoPosition = position;
                currentVoteVideoInfo = mLeaderBoardAdapter.getItem(position);
                currentVoteVideoInfo.isMyVideoVote = false;
                videoVoteAction(currentVoteVideoInfo);
            } else if (view.getId() == R.id.iv_pull_vote) {
                mTopicShareDialog.show(getSupportFragmentManager(), TopicShareDialog.SHARE_VIDEO,
                        mLeaderBoardAdapter.getItem(position).pvo.getId());
            } else {
                isPlayMyVideo = false;
                playVideo(mLeaderBoardAdapter.getDatas(), position, currenVideoPage, TTPlayVideoActivity.TYPE_LEADERBOARD);
            }
        } else if (id == R.id.rv_video) {
            if (view.getId() == R.id.btn_leaderboard_vote) {
                if (!TTConfig.hasLogin()) {
                    TTConfig.noUserLoginDo(LeaderboardActivity.this);
                    return;
                }
                currentVoteVideoPosition = position;
                currentVoteVideoInfo = mLeaderBoardVideoAdapter.getItem(position);
                currentVoteVideoInfo.isMyVideoVote = true;
                videoVoteAction(currentVoteVideoInfo);
            } else if (view.getId() == R.id.iv_pull_vote) {
                mTopicShareDialog.show(getSupportFragmentManager(), TopicShareDialog.SHARE_VIDEO,
                        mLeaderBoardVideoAdapter.getItem(position).pvo.getId());
            } else {
                isPlayMyVideo = true;
                playVideo(mLeaderBoardVideoAdapter.getDatas(), position, currentMyVideoPage, TTPlayVideoActivity.TYPE_MY_LEADERBOARD);
            }
        }
    }

    @Override
    public void BottomLayoutVisible(boolean visible) {
        mIvSlideBottomLayoutStatus.setImageResource(visible ? R.mipmap.ic_leaderboard_video_collapse : R.mipmap.ic_leaderboard_video_expand);
    }

    @Override
    public void OnTopicDetail(TopicDetailReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showTopicDetailData(data, msg);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTConfig.selectedTag = "";
        TTConfig.selectedTagId = 0;
        TTVideoActUtils.removeActivity(this);
        PlayVideoEvent.getInstance().removeListener(this);
        if (topicDetailPresenter != null) {
            topicDetailPresenter.detachView();
            topicDetailPresenter = null;
        }
        if (topicVideoPresenter != null) {
            topicVideoPresenter.detachView();
            topicVideoPresenter = null;
        }
        if (topicMyVideoPresenter != null) {
            topicMyVideoPresenter.detachView();
            topicMyVideoPresenter = null;
        }
        if (videoVotePresenter != null) {
            videoVotePresenter.detachView();
            videoVotePresenter = null;
        }
        PromptHelper.destoryLoadingDialog();
    }

    @Override
    public void OnTopicVideo(TopicVideoReq data, String msg) {
        if (isFinishing()) return;
        showTopicVideoData(data, msg);
    }

    @Override
    public void OnTopicMyVideo(TopicMyVideoReq data, String msg) {
        if (isFinishing()) return;
        showTopicMyVideoData(data, msg);
    }

    @Override
    public void OnVideoVote(VideoVoteReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            ToastUtils.showShort(this, msg);
            return;
        }

        //刷新列表票数
        if (currentVoteVideoInfo != null) {
            if (currentVoteVideoInfo.isMyVideoVote) {
                if (currentVoteVideoPosition < mLeaderBoardVideoAdapter.getItemCount()) {
                    mLeaderBoardVideoAdapter.getItem(currentVoteVideoPosition).voteCount = currentVoteVideoInfo.voteCount;
                    mLeaderBoardVideoAdapter.notifyItemChanged(currentVoteVideoPosition);
                }
            } else {
                if (currentVoteVideoPosition < mLeaderBoardAdapter.getItemCount()) {
                    mLeaderBoardAdapter.getItem(currentVoteVideoPosition).voteCount = currentVoteVideoInfo.voteCount;
                    mLeaderBoardAdapter.notifyItemChanged(currentVoteVideoPosition);
                }
            }
        }

        remainingVotes = data.result;
        mTvRemainingVotes.setText(remainingVotes + "");
        mTvRemainingVotes.setText(String.format(Constant.REMAING_VOTES_FORMAT, SPUtils.toNumber(remainingVotes)));
        VoteSuccessTipDialog mVoteSuccessTipDialog = new VoteSuccessTipDialog();
        mVoteSuccessTipDialog.setTopicId(topicId);
        mVoteSuccessTipDialog.show(getSupportFragmentManager(), "VoteSuccessTipDialog");
    }

    /**
     * 播放视频
     *
     * @param videoList
     * @param position
     */
    private void playVideo(List<VideoInfo> videoList, int position, int pageNo, int type) {
        TTPlayVideoActivity.start(LeaderboardActivity.this, type, pageNo, transPlayDatas(videoList), position, topicId);
    }

    private List<TTVideoInfo> transPlayDatas(List<VideoInfo> datas) {
        List<TTVideoInfo> videoInfos = new ArrayList<>();
        if (datas != null && datas.size() > 0) {
            for (VideoInfo info : datas) {
               /* TTVideoInfo item = new TTVideoInfo();
                item.setVideoLogo(info.videoLogo);
                item.setTopicId(info.topicId);
                item.setUserId(info.userId);
                item.setVideoExplain(info.videoExplain);
                item.setTopicName(info.topicName);
                if (info.pvo != null) {
                    item.setId(info.pvo.id);
                    item.setAddressId(info.pvo.addressId + "");
                    item.setCity(info.pvo.city);
                    item.setCommentNum(info.pvo.commentNum);
                    item.setIsCheck(info.pvo.isCheck);
                    item.setIsLike(info.pvo.isLike);
                    item.setIsShopOwner(info.pvo.isShopOwner);
                    item.setIssueTime(info.pvo.issueTime);
                    item.setLatitude(info.pvo.latitude + "");
                    item.setLikeCount(info.pvo.likeCount);
                    item.setPlayNum(info.pvo.playNum);
                    item.setShareNum(info.pvo.shareNum);
                    item.setVideoUrl(info.pvo.videoUrl);
                    videoInfos.add(item);
                }*/

                TTVideoInfo item = info.pvo;
                videoInfos.add(item);
            }
        }
        return videoInfos;
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
                if (isPlayMyVideo) {
                    currentMyVideoPage++;
                    sendMyVideoRequest();
                } else {
                    currenVideoPage++;
                    sendVideoRequest();
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                break;
        }
    }
}
