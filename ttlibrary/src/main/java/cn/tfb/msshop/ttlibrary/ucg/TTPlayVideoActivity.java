package cn.tfb.msshop.ttlibrary.ucg;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.support.constraint.Group;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.LinearSnapHelper;
import android.support.v7.widget.PagerSnapHelper;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.util.StatusBarUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import cn.jzvd.JZMediaManager;
import cn.jzvd.JZUserActionStd;
import cn.jzvd.Jzvd;
import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.VoiceCommentAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoDetailBean;
import cn.tfb.msshop.ttlibrary.entity.VideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VoiceInfo;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTPlayVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.LeaderboardActivity;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MapVideoActivity2;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTAdvActivity;
import cn.tfb.msshop.ttlibrary.ui.TTTopicListActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.ReceiveGiftsDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.ReceiveGiftsFailedDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.VideoGiftShareDialog;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGiftBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGoodsBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PStoreBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTVideoLookTimeBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PVoiceCommentBean;
import cn.tfb.msshop.ttlibrary.util.voice.Mp3RecodeUtils;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceManager;
import cn.tfb.msshop.ttlibrary.util.voice.VoiceRecordCallBack;
import cn.tfb.msshop.ttlibrary.view.ITTPlayVideoView;
import cn.tfb.msshop.ttlibrary.widget.CircleProgressBar;
import cn.tfb.msshop.ttlibrary.widget.ControlDrawableTextView;
import cn.tfb.msshop.ttlibrary.widget.MyPagerSnapHelper;
import cn.tfb.msshop.ttlibrary.widget.TTCommentDialog;
import cn.tfb.msshop.ttlibrary.widget.TTGoodsPublishSuccessDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTReportDialog;
import cn.tfb.msshop.ttlibrary.widget.TTSaveSpeedDialog;
import cn.tfb.msshop.ttlibrary.widget.TTVideoLayoutManager;
import cn.tfb.msshop.ttlibrary.widget.TTVideoShareDialog;
import cn.tfb.msshop.ttlibrary.widget.TTVideoShareDialog.OnShareMenuClick;
import cn.tfb.msshop.ttlibrary.widget.TTVideoDownloadDialog;
import cn.tfb.msshop.ttlibrary.widget.TTVideoPlayer;
import cn.tfb.msshop.ttlibrary.widget.VoiceRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.entity.CommentEvent;

public class TTPlayVideoActivity extends TTBaseActivity<TTPlayVideoPresenterImpl> implements ITTPlayVideoView, OnShareMenuClick<TTVideoInfo>, VoiceRecordCallBack, PlayVideoEvent.OnVideoMsgListener {

    private static final String KEY_PAGE_NO = "page_no";

    private static final String KEY_PAGE_SIZE = "page_size";

    private static final String KEY_PLAY_INDEX = "play_index";

    private static final String KEY_TYPE = "type";

    private static final String KEY_LATITUDE = "latitude";

    private static final String KEY_LONITUDE = "longitude";

    private static final String KEY_TOPIC_ID = "topicId";

    private static final String KEY_OPEN_LOAD_MORE = "open_load_more";

    private static final String KEY_SEARCH_VALUE = "search_value";

    private static final String KEY_OTHER_USER_ID = "otherUserId";

    private static final int GIFT_ANIM_STATUS_PLAYING = 1;

    private static final int GIFT_ANIM_STATUS_PAUSE = 2;

    private static final int GIFT_ANIM_STATUS_NONE = 0;

    private static final int GIFT_ANIM_STATUS_END = 3;

    public static final int TYPE_HOME_TOWN = 0;
    public static final int TYPE_NEARBY = 1;
    public static final int TYPE_MY_VIDEO = 2;
    public static final int TYPE_TOWN_LIST = 5;
    public static final int TYPE_COUNTY_LIST = 6;
    public static final int TYPE_MY_TOPIC = 4;
    public static final int TYPE_TOPIC_MORE = 7;
    public static final int TYPE_LEADERBOARD = 8;
    public static final int TYPE_MY_LEADERBOARD = 9;
    public static final int TYPE_SEARCH = 10;
    public static final int TYPE_SEARCH_RESLUT_ALL = 11;
    public static final int TYPE_SEARCH_RESLUT_VIDEO = 12;
    public static final int TYPE_MAP_VIDEO_LIST = 13;
    public static final int TYPE_SEND_GIFT_SUCCEED = 14;
    public static final int GOODS_PUBLISH_SUCCEED = 15;
    public static final int TYPE_OTHER = 3;
    public static final int TYPE_MY_COLLECT_LIST = 16;
    public static final int TYPE_HOME_TOWM_CIRCLE = 17;

    RecyclerView recyclerView;
    ImageView ivClose;
    RelativeLayout recordLayout;
    LinearLayout recordingLayout;
    ImageView recordVoiceLevelIv;
    ImageView recordCancelIv;
    TextView recordTv;

    private long lastClickTime = 0;

    private PlayVideoAdapter mAdapter = new PlayVideoAdapter();

    private int type;
    private int pageNo;
    private int pageSize;
    private int index;
    private int position;

    private String latitude, longitude;

    private boolean isLoading = false;

    private boolean isNoMore = false;

    private TTVideoPlayer nowPlayView;

    private boolean isChangeVideo = false;

    private boolean openLoadMore = false;

    private int topicId;

    private String searchKey;

    private int otherUserId;

    private int voicePageNo = 1;

    private long startLookTime;

    private AdvInfo advInfo;

    public static void start(Activity context, int type, int pageNo, int pageSize, List<TTVideoInfo> list, int index, int otherUserId) {
        start(context, type, pageNo, pageSize, list, index, "", "", 0, null, otherUserId, true);
    }

    public static void start(Activity context, int type, int pageNo, int pageSize, List<TTVideoInfo> list, int index) {
        start(context, type, pageNo, pageSize, list, index, "", "", 0, null, 0, true);
    }

    public static void start(Activity context, int type, int pageNo, int pageSize, List<TTVideoInfo> list, int index, String latitude, String longitude) {
        start(context, type, pageNo, pageSize, list, index, latitude, longitude, 0, null, 0, true);
    }

    /**
     * 启动播放页
     *
     * @param context
     * @param type    标识
     * @param list    视频集合
     * @param index   视频所在集合中的下标
     */
    public static void start(Activity context, int type, List<TTVideoInfo> list, int index) {
        start(context, type, 1, 20, list, index, "", "", 0, null, 0, false);
    }

    public static void start(Activity context, int type, int pageNo, List<TTVideoInfo> list, int index, int topicId) {
        start(context, type, pageNo, 20, list, index, "", "", topicId, null, 0, true);
    }

    public static void start(Activity context, int type, int pageNo, List<TTVideoInfo> list, int index, String searchKey) {
        start(context, type, pageNo, 20, list, index, "", "", 0, searchKey, 0, true);
    }

    /**
     * 启动播放页---发布视频礼包成功调用
     *
     * @param activity
     * @param type
     * @param list
     */
    public static void start(Activity activity, int type, List<TTVideoInfo> list) {
        start(activity, type, 1, 20, list, 0, "", "", 0, null, 0, false);
    }

    public static void start(Activity context, int type, int pageNo, int pageSize, List<TTVideoInfo> list, int index, String latitude, String longitude, int topicId, String searchKey, int otherUserId, boolean isOpenLoadMore) {
        TTConfig.playList = new ArrayList<>(list);
        Intent starter = new Intent(context, TTPlayVideoActivity.class);
        starter.putExtra(KEY_TYPE, type);
        starter.putExtra(KEY_PAGE_NO, pageNo);
        starter.putExtra(KEY_PAGE_SIZE, pageSize);
        starter.putExtra(KEY_PLAY_INDEX, index);
        starter.putExtra(KEY_LATITUDE, latitude);
        starter.putExtra(KEY_LONITUDE, longitude);
        starter.putExtra(KEY_OPEN_LOAD_MORE, isOpenLoadMore);
        starter.putExtra(KEY_TOPIC_ID, topicId);
        starter.putExtra(KEY_SEARCH_VALUE, searchKey);
        starter.putExtra(KEY_OTHER_USER_ID, otherUserId);
        context.startActivity(starter);
        context.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    public String getPAGE() {
        return PointConstant.TTPlayViedeoPage.PAGE;
    }

    @Override
    protected TTPlayVideoPresenterImpl createPresenter() {
        return new TTPlayVideoPresenterImpl(this, type, topicId, otherUserId, searchKey);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        getIntentData(intent);
        if (mAdapter != null) mAdapter.setNewData(TTConfig.playList);
        if (recyclerView != null)
            recyclerView.scrollToPosition(index);
        if (mBasePresenter != null) {
            mBasePresenter.getVideoDetail(String.valueOf(mAdapter.getData().get(index).getId()), index);
            mBasePresenter.getAdv(index);
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_videp_play_layout;
    }

    @Override
    protected void initView() {
        getIntentData(getIntent());
        recyclerView = findViewById(R.id.recycler_view);
        ivClose = findViewById(R.id.iv_close);
        recordLayout = findViewById(R.id.record_layout);
        recordingLayout = findViewById(R.id.recording_layout);
        recordVoiceLevelIv = findViewById(R.id.record_voice_level_iv);
        recordCancelIv = findViewById(R.id.record_cancel_iv);
        recordTv = findViewById(R.id.record_tv);
        ivClose.setOnClickListener(this);
        StatusBarUtil.setTranslucentForImageViewInFragment(this, ivClose);
        TTVideoActUtils.addTTActivity(this);
    }

    private void getIntentData(Intent intent) {
        type = intent.getIntExtra(KEY_TYPE, 0);
        pageNo = intent.getIntExtra(KEY_PAGE_NO, 1);
        pageSize = intent.getIntExtra(KEY_PAGE_SIZE, 10);
        index = intent.getIntExtra(KEY_PLAY_INDEX, 0);
        latitude = intent.getStringExtra(KEY_LATITUDE);
        longitude = intent.getStringExtra(KEY_LONITUDE);
        openLoadMore = intent.getBooleanExtra(KEY_OPEN_LOAD_MORE, false);
        topicId = intent.getIntExtra(KEY_TOPIC_ID, 0);
        searchKey = intent.getStringExtra(KEY_SEARCH_VALUE);
        otherUserId = intent.getIntExtra(KEY_OTHER_USER_ID, 0);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        Log.e("ttplayVideoAct", this.getComponentName().getClassName());
        mAdapter.setNewData(TTConfig.playList);
        PagerSnapHelper snapHelper = new MyPagerSnapHelper() {

            @Override
            public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int velocityX, int velocityY) {
                int position = super.findTargetSnapPosition(layoutManager, velocityX, velocityY);
                if (index == 0 && position == 0) {
                    isChangeVideo = false;
                    PromptHelper.showToast(TTPlayVideoActivity.this, "已经到顶啦");
                } else if (position >= mAdapter.getData().size()) {
                    isChangeVideo = false;
                    if (isNoMore || !openLoadMore) {
                        PromptHelper.showToast(TTPlayVideoActivity.this, "已经到底啦");
                    } else {
                        if (isLoading) {
                            PromptHelper.showToast(TTPlayVideoActivity.this, "正在加载更多...");
                        } else {
                            startLoadMore();
                        }
                    }
                } else {
                    isChangeVideo = true;
                    if (index == position) {
                        return position;
                    } else {
                        if (nowPlayView != null) {
                            uploadLookTime();
                        }
                        resetVideoItem();
//                        releasePlay(index);
                        index = position;
                        Jzvd.releaseAllVideos();
                        if (mAdapter.getData().size() <= index) return position;
                        mBasePresenter.getVideoDetail(String.valueOf(mAdapter.getData().get(index).getId()), position);
                        mBasePresenter.getAdv(position);
                        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(index);
                        LogUtils.e("播放第：" + index + "个视频");
                        play(holder);
                        if (mAdapter.getData().size() - index <= 4 && openLoadMore) {
                            startLoadMore();
                        }
                    }
                    PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, index));
                }
                return position;
            }
        };
        snapHelper.attachToRecyclerView(recyclerView);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                Log.e("recycler", "newState:" + newState);
            }
        });
        RvUtils.with(this).layoutManager(new TTVideoLayoutManager(this)).adapter(mAdapter).into(recyclerView);
        ((SimpleItemAnimator) recyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        if (mAdapter.getData().size() > index) {
            recyclerView.scrollToPosition(index);
            mBasePresenter.getVideoDetail(String.valueOf(mAdapter.getData().get(index).getId()), index);
            mBasePresenter.getAdv(index);
        }
        if (type == TYPE_SEND_GIFT_SUCCEED && mAdapter.getData().size() > 0) {
            new VideoGiftShareDialog().show(getSupportFragmentManager(), mAdapter.getData().get(0).getId());
        }

        if (type == GOODS_PUBLISH_SUCCEED && mAdapter.getData().size() > 0) {
            TTGoodsPublishSuccessDialog goodsDialog = new TTGoodsPublishSuccessDialog();
            goodsDialog.show(getSupportFragmentManager(), mAdapter.getData().get(0));
        }
    }

    /**
     * 重置播放item
     */
    private void resetVideoItem() {
        if (index < 0) return;
        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(index);
        if (holder == null) return;
        TTVideoPlayer player = holder.getView(R.id.player_cloud_view);
        player.release();
        holder.getView(R.id.tv_music).setSelected(false);
        holder.getView(R.id.iv_music).clearAnimation();
        stopPlayVoice();
        closeVoiceRv(holder);
        stopAnimGift(holder);
        switchShopInfoLayout(holder, false, true);
    }

    @Override
    protected void registerListener() {
        EventBus.getDefault().register(this);
        PlayVideoEvent.getInstance().addListener(this);
        registerBoradcastReceiver(BroadcastAction.ACTION_LOGIN_SUCCESS);
        setReceiverListener(new OnReceiverCallbackListener() {
            @Override
            public void receiverUpdate(Intent intent) {
                if (intent.getAction().equals(BroadcastAction.ACTION_LOGIN_SUCCESS)) {
                    mBasePresenter.getVideoDetail(String.valueOf(mAdapter.getData().get(index).getId()), index);
                    mBasePresenter.getAdv(index);
                }
            }
        });
    }

    private void startLoadMore() {
        if (!isLoading) {
            isLoading = true;
            pageNo++;
            mBasePresenter.getVideoList(pageNo, pageSize);
        }
    }


    @Override
    public void onClick(View v) {
        super.onClick(v);
        if (v.getId() == R.id.iv_close) {
            finish();
        }
    }


    @Override
    protected void onDestroy() {
        uploadLookTime();
        super.onDestroy();
//        Jzvd.releaseAllVideos();
        resetVideoItem();
        TTConfig.playList = null;
        stopPlayVoice();
        EventBus.getDefault().unregister(this);
        TTVideoActUtils.removeActivity(this);
        Mp3RecodeUtils.getInstance().setVoiceRecodeCallBack(null);
    }

    @Override
    public void setLikeSuccess(int position) {
        TTVideoInfo info = mAdapter.getData().get(position);
        if (info.getIsLike() == 1) {
            info.setIsLike(2);
            info.setLikeCount(mAdapter.getData().get(position).getLikeCount() - 1);
//            mIvLike.setSelected(false);
            mAdapter.resetLikeAnim(position);
            PTTPlayVideoPageDataBean bean = new PTTPlayVideoPageDataBean(info, -2);
            SensorsUtils.track(bean);
        } else {
            info.setIsLike(1);
//            mIvLike.setSelected(true);
            info.setLikeCount(mAdapter.getData().get(position).getLikeCount() + 1);
            mAdapter.showLikeAnim(position);
            PTTPlayVideoPageDataBean bean = new PTTPlayVideoPageDataBean(info, 2);
            SensorsUtils.track(bean);
        }
        refreshViewDataForPosition(position);
        PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, PlayVideoEvent.VideoMsg.TYPE_SET_LIKE, position, mAdapter.getData().get(position).getId()));
    }

    @Override
    public void setLikeFail(int position) {

    }

    @Override
    public void getVideoDetailSuccess(int position, TTVideoInfo bean) {
        if (bean == null) return;
        int oldGiftStatus = mAdapter.getData().get(position).getGitfStatus();
        bean.isOpen = mAdapter.getData().get(position).isOpen;
        bean.hasShowShopLyout = mAdapter.getData().get(position).hasShowShopLyout;
        bean.setAdvUrl(bean.getAdvUrl());
        mAdapter.getData().set(position, bean);

        refreshViewDataForPosition(position);
        refreshVoiceCommentDataForPosition(position);
        if (oldGiftStatus == 0 && bean.getGitfStatus() == 1 && position == index && nowPlayView != null && nowPlayView.isPlay()) {
            BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
            if (holder != null) {
                startAnimGift(holder, false);
            }
        }
//        PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, bean, position, mAdapter.getData().get(position).getId()));
    }

    @Override
    public void getVideoDetailFail(int position) {
    }

    @Override
    public void onLoadMoreVideoSuccess(List<TTVideoInfo> list, int type) {

        isLoading = false;
        if (list == null || list.size() < 1) {
            isNoMore = true;
            pageNo--;
//            PromptHelper.showToast(this,"没有更多视频");
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, list, pageNo, isNoMore));
        } else {
            if (pageSize > list.size()) {
                isNoMore = true;
            }
            mAdapter.addData(list);
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, list, pageNo, isNoMore));
        }
    }

    @Override
    public void onLoadHotVideoPlayListSuccess(List<TTVideoInfo> list, int pageNo, int type) {
        isLoading = false;
        this.pageNo = pageNo;
        if (list == null || list.size() < 1) {
//            isNoMore = true;
//            PromptHelper.showToast(this,"没有更多视频");
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, list, pageNo, isNoMore));
        } else {
            mAdapter.addData(list);
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, list, pageNo, isNoMore));
        }
    }

    @Override
    public void onloadLeaderboardSuccess(List<VideoInfo> list, int type) {
        isLoading = false;
        if (list == null || list.size() < 1) {
            isNoMore = true;
            pageNo--;
//            PromptHelper.showToast(this,"没有更多视频");
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, list, pageNo, isNoMore, true));
        } else {
            if (pageSize > list.size()) {
                isNoMore = true;
            }
            List<TTVideoInfo> videoInfos = new ArrayList<>();
            for (VideoInfo info : list) {
                TTVideoInfo item = info.pvo;
                videoInfos.add(item);
            }
            mAdapter.addData(videoInfos);
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, list, pageNo, isNoMore, true));
        }
    }

    @Override
    public void onLoadMoreVideoFail(int type) {
        pageNo--;
        isLoading = false;
//        PromptHelper.showToast(this,"获取视频失败");
    }

    @Override
    public void onLoadLeaderboardFail(int type) {

    }

    //删除成功
    @Override
    public void delVideoSuccess(int id) {
        if (shareDialog != null) {
            shareDialog.dismiss();
        }
        toast("删除成功");
        mAdapter.setDelId(id);
        if (mAdapter.getData() == null || mAdapter.getData().size() < 1) {
            finish();
        }
    }

    @Override
    public String getLon() {
        return longitude;
    }

    @Override
    public String getLat() {
        return latitude;
    }

    @Override
    public void startSave() {

    }

    @Override
    public void saveSuccess(String videoPath) {

    }

    @Override
    public void saveError(String msg) {

    }

    @Override
    public void attentionSuccess(int position) {
        //关注成功
        playAttentionAnim(position);
        refreshAttentionData(mAdapter.getData().get(position).getUserId());
        PlayVideoEvent.getInstance().sendAttention(mAdapter.getData().get(position).getUserId(), this);
        PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>(mAdapter.getData().get(position), 3);
        SensorsUtils.track(bean);
    }

    private void playAttentionAnim(int position) {
        if (position < 0) return;
        //关注成功
        final BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        if (holder == null) return;
        final ImageView imageView = holder.getView(R.id.btn_attention);
        imageView.setImageResource(R.drawable.tt_icon_player_has_attention);
        imageView.postDelayed(new Runnable() {
            @Override
            public void run() {
                //                imageView.setVisibility(View.GONE);
                ValueAnimator animator = ValueAnimator.ofFloat(1, 0).setDuration(100);
                animator.setInterpolator(new DecelerateInterpolator());
                animator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        imageView.setVisibility(View.GONE);
                        holder.setGone(R.id.tv_has_attention, true);
                    }
                });
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        float val = (Float) animation.getAnimatedValue();
                        imageView.setAlpha(val);
                    }
                });
                animator.start();
            }
        }, 1000);
        mAdapter.getData().get(position).setIsFollow(1);
    }

    private void refreshAttentionData(int userId) {
        for (TTVideoInfo ttVideoInfo : mAdapter.getData()) {
            if (ttVideoInfo.getUserId() == userId) {
                ttVideoInfo.setIsFollow(1);
            }
        }
    }

    private void refreshNoAttentionData(int userId) {
        for (TTVideoInfo ttVideoInfo : mAdapter.getData()) {
            if (ttVideoInfo.getUserId() == userId) {
                ttVideoInfo.setIsFollow(0);
            }
        }
    }


    private void showNoAttention(int position) {
        if (position < 0) return;
        //清除关注信息
        final BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        if (holder == null) return;
        holder.setGone(R.id.btn_attention, true)
                .setAlpha(R.id.btn_attention, 1f)
                .setGone(R.id.tv_has_attention, false);
        final ImageView imageView = holder.getView(R.id.btn_attention);
        imageView.setImageResource(R.drawable.tt_icon_player_attention);
        mAdapter.getData().get(position).setIsFollow(1);
    }



    @Override
    public void getAdvSuccess(final AdvInfo info, int position) {
        //广告
        if (info == null) return;
        this.advInfo = info;
        mAdapter.getData().get(position).setAdvUrl(info.activityUrl);
        final BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        if (holder == null) return;
        final ImageView imageView = holder.getView(R.id.iv_banner);
        if (imageView == null) return;

        Glide.with(this).load(info.picUrl).override(ScreenUtil.dip2px(144), ScreenUtil.dip2px(101)).into(imageView);
    }

    @Override
    public String getFirstVideoTime() {
        return TTConfig.refreshLocationVideoListTime;
    }

    @Override
    public TTVideoInfo getFirstVideo() {
        return (mAdapter == null || mAdapter.getData().size() < 1) ? null : mAdapter.getData().get(0);
    }

    @Override
    public TTVideoInfo getEndVideo() {
        return (mAdapter == null || mAdapter.getData().size() < 1) ? null : mAdapter.getData().get(mAdapter.getData().size() - 1);
    }

    @Override
    public void addVoiceCommentSuccess(int position, VoiceInfo info) {
        toast("评论成功");
        voicePageNo = 1;
        mAdapter.getData().get(position).getVoiceList().add(0, info);
        mAdapter.getData().get(position).setVoiceSize(mAdapter.getData().get(position).getVoiceSize() + 1);
        mAdapter.getData().get(position).setCommentNum(mAdapter.getData().get(position).getCommentNum() + 1);
        refreshVoiceCommentDataForPosition(position);

        PTTPlayVideoPageDataBean<PVoiceCommentBean> bean = new PTTPlayVideoPageDataBean<>(mAdapter.getData().get(position), 9);
        bean.Detail_Info = new PVoiceCommentBean(info.voiceUrl);
        SensorsUtils.track(bean);
    }

    @Override
    public void getVoiceListSuccess(List<VoiceInfo> list, int position) {
        mAdapter.getData().get(position).getVoiceList().addAll(list);
        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        voicePageNo++;
        if (holder != null) {
            RecyclerView rv = holder.getView(R.id.voice_recycler_view);
            RecyclerView.Adapter adapter = rv.getAdapter();
            if (adapter instanceof VoiceCommentAdapter) {
                ((VoiceCommentAdapter) adapter).addData(list);
                if (list.size() < 20) {
                    ((VoiceCommentAdapter) adapter).loadMoreEnd();
                } else {
                    ((VoiceCommentAdapter) adapter).loadMoreComplete();
                }
            }
        } else {
            mAdapter.notifyItemChanged(position);
        }
    }

    @Override
    public void getVoiceListFail(String msg, int position) {
        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        if (holder != null) {
            RecyclerView rv = holder.getView(R.id.voice_recycler_view);
            RecyclerView.Adapter adapter = rv.getAdapter();
            if (adapter instanceof VoiceCommentAdapter) {
                ((VoiceCommentAdapter) adapter).loadMoreComplete();
            }
        }
    }

    @Subscribe
    public void onEvent(CommentEvent event) {
        if (event.businessType!=0) return;
        if (event.type == CommentEvent.TYPE_GET_NUM) {
            if (mAdapter.getData().get(event.position).getId() == event.videoId) {
                mAdapter.getData().get(event.position).setCommentNum(event.commentNum);
                refreshViewDataForPosition(event.position);
                VideoDetailBean bean = new VideoDetailBean();
                bean.commentNum = event.commentNum;
                bean.isLike = mAdapter.getData().get(event.position).getIsLike();
                bean.likeCount = mAdapter.getData().get(event.position).getLikeCount();
                bean.playNum = mAdapter.getData().get(event.position).getPlayNum();
                bean.shareNum = mAdapter.getData().get(event.position).getShareNum();
                PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, bean, event.position, event.videoId));
            }
        } else if (event.type == CommentEvent.TYPE_ADD_COMMENT) {
            int a;
            if (mAdapter.getData().get(event.position).getId() == event.videoId) {
                a = mAdapter.getData().get(event.position).getCommentNum();
                mAdapter.getData().get(event.position).setCommentNum(a + 1);
                refreshViewDataForPosition(event.position);
            }
            PlayVideoEvent.getInstance().Send(new PlayVideoEvent.VideoMsg(type, PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT, event.position, event.videoId));
        }
    }

    private TTCommentDialog commentDialog;

    private void showCommentDialog(TTVideoInfo info, int position) {
        if (commentDialog == null || isChangeVideo) {
            commentDialog = new TTCommentDialog();
        }
        commentDialog.show(getSupportFragmentManager(), info, position);
    }

    private void refreshViewDataForPosition(int position) {
        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        if (holder != null) {
            refreshViewHolderData(holder, mAdapter.getData().get(position));
        } else {
            mAdapter.notifyItemChanged(position);
        }
    }

    private void refreshViewHolderData(BaseViewHolder holder, TTVideoInfo item) {
        holder.setText(R.id.location_tv, item.getCity() + " " + item.getTown())
                .setText(R.id.tv_introduction, item.getVideoExplain())
                .setText(R.id.tv_userName, PhoneUtils.format(item.getUserName()))
                .setText(R.id.iv_comment, item.getCommentNum() == 0 ? "评论" : SPUtils.toNumber(item.getCommentNum()))
                .setText(R.id.iv_like_num, item.getLikeCount() == 0 ? "点赞" : SPUtils.toNumber(item.getLikeCount()))
                .setText(R.id.iv_share, "分享")
                .setText(R.id.video_topic_btn, item.getTopicName())
                .setGone(R.id.video_gift_layout, item.getGitfStatus() != 0)
                .setGone(R.id.video_topic_btn, item.getTopicId() != 0 && !TextUtils.isEmpty(item.getTopicName()))
                .setGone(R.id.iv_shop_adv, item.getIsShopOwner() != 2 && item.getUserAdverise() != null)
                .setGone(R.id.iv_go_shop, item.getIsShopOwner() == 2)
                .setGone(R.id.tv_has_attention, item.getIsFollow() == 1 && !(item.getUserId() + "").equals(TTConfig.getUserId()))
                .setGone(R.id.iv_label_list, !TextUtils.isEmpty(item.getRanking()) && "1".equals(item.getRanking()))
                .setGone(R.id.btn_attention, item.getIsFollow() != 1 && !(item.getUserId() + "").equals(TTConfig.getUserId()))
                .setGone(R.id.iv_music, !TextUtils.isEmpty(item.getMusicName()))
                .setGone(R.id.tv_music, !TextUtils.isEmpty(item.getMusicName()))
//                .setGone(R.id.video_shade_layout,SharePreferenceManager.getInstance().getFirstLook())
                .setGone(R.id.user_info_layout, !item.isOpen)
                .setGone(R.id.video_shop_adv_layout, item.getRelResTyp() == 1 || ((item.getRelResTyp() == 2 || item.getRelResTyp() ==3) && item.getRelResIsShelf() == 1))
                .setGone(R.id.tv_video_top_adv_label, item.getRelResTyp() == 1)
                .setGone(R.id.tv_video_top_shop_label, item.getRelResTyp() == 2||item.getRelResTyp() ==3)
                .setImageResource(R.id.tv_video_top_shop_label,item.getRelResTyp() == 3?R.drawable.tt_img_video_service:R.drawable.tt_icon_shop_adv_label)
                .setText(R.id.tv_video_top_title, item.getRelResShortTitle() == null ? "" : item.getRelResShortTitle())
                .setText(R.id.shop_info_label_tv,item.getRelResTyp() == 3?"视频中的服务":"视频中的商品")
                .setText(R.id.tv_music, TextUtils.isEmpty(item.getMusicName()) ? "" : item.getMusicName())
                .setText(R.id.shop_info_title_tv, TextUtils.isEmpty(item.getRelResTitle()) ? "" : item.getRelResTitle())
        ;
        holder.setImageResource(R.id.btn_attention, R.drawable.tt_icon_player_attention);
        holder.setImageResource(R.id.video_gift_iv, item.getGiftType() == 4 ? R.mipmap.ic_gift_package : R.mipmap.ic_square_gift);
        if (item.getIsShopOwner() != 2 && item.getUserAdverise() != null) {
            Glide.with(mContext).load(item.getUserAdverise().picUrl).into((ImageView) holder.getView(R.id.iv_shop_adv));
        }
        if (!TextUtils.isEmpty(item.getRelMainPic())) {
            Glide.with(mContext).load(item.getRelMainPic()).placeholder(R.drawable.tt_img_video_play_shop).into((ImageView) holder.getView(R.id.shop_info_cover));
        }

        if (!TextUtils.isEmpty(item.getMusicName())) {
            holder.getView(R.id.tv_music).setSelected(true);
            holder.getView(R.id.iv_music).startAnimation(AnimationUtils.loadAnimation(this, R.anim.tt_video_player_bgm_anim));
        }
//        final LottieAnimationView giftView = holder.getView(R.id.video_gift);
//        giftView.setVisibility(item.getGitfStatus()==0?View.GONE:View.VISIBLE);
        if (item.getGitfStatus() == 2) {
//            giftView.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_END);
//            giftView.setProgress(1);
            CircleProgressBar progressBar = holder.getView(R.id.video_gift_progress);
            progressBar.setProgress(0);
        }


        holder.getView(R.id.iv_like).setSelected(item.getIsLike() == 1);
    }

    /**
     * 关闭语音评论列表
     */
    private void closeVoiceRv(BaseViewHolder holder) {
        if (holder == null) return;
        final VoiceRecyclerView voiceRV = holder.getView(R.id.voice_recycler_view);
        final Group cl = holder.getView(R.id.user_info_layout);
        mAdapter.getData().get(index).isOpen = false;
        mAdapter.animClose(voiceRV, cl);
    }

    /**
     * 显示或隐藏 视频中商品信息面板
     *
     * @param holder
     * @param isOpen  是否显示
     * @param isReset 是否重置
     */
    private void switchShopInfoLayout(BaseViewHolder holder, boolean isOpen, boolean isReset) {
        TTVideoInfo info = mAdapter.getData().get(index);
        if (info.getRelResTyp() != 2 && info.getRelResTyp() !=3) return;
        if (info.getRelResIsShelf() !=1) return;
        if (isReset)
            info.hasShowShopLyout = false;
        if (!info.hasShowShopLyout || !isOpen) {
            if (holder == null) return;
            holder.setGone(R.id.user_data_layout, !isOpen)
                    .setGone(R.id.shop_info_layout, isOpen);
            if (isOpen) {
                info.hasShowShopLyout = true;
            }
        }
    }


    /**
     * 刷新语音评论列表
     *
     * @param position
     */
    private void refreshVoiceCommentDataForPosition(int position) {
        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
        if (holder != null) {
            refreshVoiceCommentData(holder, mAdapter.getData().get(position));
        } else {
            mAdapter.notifyItemChanged(position);
        }
    }

    /**
     * 刷新语音评论列表
     *
     * @param holder
     * @param item
     */
    private void refreshVoiceCommentData(BaseViewHolder holder, TTVideoInfo item) {
        holder.setText(R.id.iv_comment, item.getCommentNum() == 0 ? "评论" : SPUtils.toNumber(item.getCommentNum()));
        RecyclerView rv = holder.getView(R.id.voice_recycler_view);
        ((SimpleItemAnimator) rv.getItemAnimator()).setSupportsChangeAnimations(false);
        VoiceCommentAdapter vCAdapter = new VoiceCommentAdapter();
        vCAdapter.bindToRecyclerView(rv);
        vCAdapter.setEnableLoadMore(true);
        vCAdapter.setLoadMoreView(new LoadMoreView() {
            @Override
            public int getLayoutId() {
                return R.layout.tt_brvah_voice_list_load_more_layout;
            }

            @Override
            protected int getLoadingViewId() {
                return R.id.load_more_layout;
            }

            @Override
            protected int getLoadFailViewId() {
                return R.id.load_more_layout;
            }

            @Override
            protected int getLoadEndViewId() {
                return R.id.load_more_layout;
            }
        });
        vCAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getVoiceList(index, voicePageNo + 1, mAdapter.getData().get(index).getId());
            }
        }, rv);
        vCAdapter.setPreLoadNumber(10);
        vCAdapter.setListener(new VoiceCommentAdapter.OnVoicePlayStatus() {
            @Override
            public void onVoiceStartPlay() {
                JZMediaManager.instance().jzMediaInterface.setVolume(0f, 0f);
            }

            @Override
            public void onVoicePlayEnd() {
                JZMediaManager.instance().jzMediaInterface.setVolume(1f, 1f);
            }
        });
        TTVideoLayoutManager tvlm = new TTVideoLayoutManager(this);
//        tvlm.setCanScroll(item.isOpen);

        ConstraintLayout.LayoutParams lp = (ConstraintLayout.LayoutParams) rv.getLayoutParams();

        if (item.isOpen) {
            lp.height = ScreenUtil.dip2px(126);
        } else {
            lp.height = ScreenUtil.dip2px(42);
        }
        rv.setLayoutParams(lp);
        RvUtils.with(this).layoutManager(tvlm).adapter(vCAdapter).into(rv);
        rv.setOnFlingListener(null);//清空监听 否则已经设置SnapHelper的再次设置会报错
        //设置RV滑动结束后自动使Item居中
        new LinearSnapHelper().attachToRecyclerView(rv);
        if (item.getVoiceList() != null && item.getVoiceList().size() > 0) {
            holder.setGone(R.id.voice_comment_count_tv, true)
                    .setGone(R.id.voice_recycler_view, true)
                    .setText(R.id.voice_comment_count_tv, String.format("%d条语音评论", item.getVoiceSize()));
            vCAdapter.setNewData(item.getVoiceList());
        } else {
            holder.setGone(R.id.voice_comment_count_tv, false)
                    .setGone(R.id.voice_recycler_view, false);
        }
//        mAdapter.notifyItemChanged(holder.getLayoutPosition());
    }

    private void closeVoiceRecord() {
        BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(index);
        if (holder == null) return;
        hasSend = true;
        ControlDrawableTextView cdtv = holder.getView(R.id.sub_voice_btn);
        cdtv.setPressed(false);
        cdtv.setText("长按用家乡话评论");
        cdtv.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(mContext, R.drawable.tt_icon_voice_comment_btn_drawable), null, null, null);
        Mp3RecodeUtils.getInstance().stop();
        hideRecordView();
    }

    private void setGiftProgress(int progress,long duration) {
        if (index >= 0) {
            mAdapter.getData().get(index).videoLong = duration;
            BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(index);
            if (holder == null) return;
            CircleProgressBar bar = holder.getView(R.id.video_gift_progress);
            if ((int) bar.getTag(R.id.gift_tag_anim_status) == GIFT_ANIM_STATUS_NONE) {
                bar.setProgress(progress);
                if (progress == 100) {
                    bar.setTag(R.id.gift_tag_anim_status, GIFT_ANIM_STATUS_END);
                    bar.setVisibility(View.INVISIBLE);
                    startGiftDownAnim(holder.getView(R.id.video_gift_iv));
                }
            }
        }
    }

    private void stopAnimGift(BaseViewHolder holder) {
        if (holder == null) return;
        holder.getView(R.id.video_gift_iv).clearAnimation();
//            LottieAnimationView view = holder.getView(R.id.video_gift);
//            view.removeAllAnimatorListeners();
//            view.clearAnimation();
//            view.setProgress(0);
//            view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_NONE);
    }

    private void pauseAnimGift(BaseViewHolder holder) {
        if (mAdapter.getData() != null && mAdapter.getData().size() > 0) {
            if (holder.getLayoutPosition() < mAdapter.getData().size() && holder.getLayoutPosition() >= 0) {
                if (mAdapter.getData().get(holder.getLayoutPosition()).getGitfStatus() == 1) {
//            LottieAnimationView view = holder.getView(R.id.video_gift);
//            if ((int)view.getTag(R.id.gift_tag_anim_status) != GIFT_ANIM_STATUS_PLAYING) return;
//            view.pauseAnimation();
//            view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_PAUSE);
//            view.startAnimation(AnimationUtils.loadAnimation(mContext, R.anim.tt_video_get_gift_anim));
                }
            }
        }
    }

    private void startAnimGift(BaseViewHolder holder, boolean resetGiftAnim) {
        if (mAdapter.getData().get(holder.getLayoutPosition()).getGitfStatus() == 1) {
//            final LottieAnimationView view = holder.getView(R.id.video_gift);
//            if (resetGiftAnim) view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_NONE);
//            if ((int)view.getTag(R.id.gift_tag_anim_status) == GIFT_ANIM_STATUS_NONE) {
//                view.setAnimation("giftAnim.json");
//                view.setImageAssetsFolder("giftAnimImgs/");
//                view.addAnimatorListener(new AnimatorListenerAdapter() {
//                    @Override
//                    public void onAnimationPause(Animator animation) {
//                        super.onAnimationPause(animation);
//                        view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_PAUSE);
//                    }
//
//                    @Override
//                    public void onAnimationStart(Animator animation) {
//                        super.onAnimationStart(animation);
//                        view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_PLAYING);
//                    }
//
//                    @Override
//                    public void onAnimationEnd(Animator animation) {
//                        super.onAnimationEnd(animation);
//                        view.removeAllAnimatorListeners();
//                        view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_END);
//                        startGiftDownAnim(view);
//
//                    }
//                });
//                view.playAnimation();
//            } else if ((int)view.getTag(R.id.gift_tag_anim_status) == GIFT_ANIM_STATUS_PAUSE) {
//                view.resumeAnimation();
//                view.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_PLAYING);
//            }
        }
    }


    private void startGiftDownAnim(View view) {
        view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.tt_video_get_gift_anim));
    }


    private void setContentViewShowHide(BaseViewHolder holder, boolean show) {
        holder.setGone(R.id.user_data_layout, show)
                .setGone(R.id.iv_banner, show)
                .setGone(R.id.video_right_menu_layout, show);
    }

    private void releasePlay(int index) {
        if (index >= 0) {
            BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(index);
            if (holder == null) return;
            TTVideoPlayer playView = holder.getView(R.id.player_cloud_view);
            playView.release();
        }
    }

    /**
     * 播放视频
     *
     * @param holder
     */
    private void play(BaseViewHolder holder) {
        if (holder == null) return;
        startLookTime = System.currentTimeMillis();
//        startAnimGift(holder,true);
        JZMediaManager.instance().jzMediaInterface.setVolume(1f, 1f);
        holder.getView(R.id.video_gift_progress).setTag(R.id.gift_tag_anim_status, GIFT_ANIM_STATUS_NONE);
        holder.setGone(R.id.video_gift_progress, true);
        nowPlayView = holder.getView(R.id.player_cloud_view);
        nowPlayView.release();
        nowPlayView.setWifiTip(wifiTip);
        nowPlayView.setOnPlayerStatusListener(new OnVideoPlayerListener(this, holder));
        nowPlayView.startVideo(true);
    }

    private TTVideoPlayer.WifiTip wifiTip = new TTVideoPlayer.WifiTip() {
        @Override
        public boolean onShowWifiTip(JzvdStd jzvdStd) {
            showWifiDialog();
            return true;
        }
    };


    public void showWifiDialog() {
        final TTMsgDialog dialog = new TTMsgDialog();
        dialog.setMsg("当前为非wifi环境，是否使用流量观看视频");
        dialog.setConfirmClick("播放", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                nowPlayView.onEvent(JZUserActionStd.ON_CLICK_START_WIFIDIALOG);
                Jzvd.WIFI_TIP_DIALOG_SHOWED = true;
                nowPlayView.startVideo();
            }
        });
        dialog.setCancelClick("暂停播放", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                nowPlayView.clearFloatScreen();
            }
        });
        dialog.show(getSupportFragmentManager(), "ttWifiTip");
    }


    /**
     * 停止播放语音评论
     */
    private void stopPlayVoice() {
        if (index >= 0 && mAdapter != null && index < mAdapter.getData().size()) {
            BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(index);
            if (holder == null) return;
            RecyclerView rv = holder.getView(R.id.voice_recycler_view);
            if (rv.getAdapter() instanceof VoiceCommentAdapter) {
                ((VoiceCommentAdapter) rv.getAdapter()).stop();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nowPlayView != null) {
            nowPlayView.onVideoPause();
        }

        if (Mp3RecodeUtils.getInstance().isRecording()) {
            isRecordVoiceCancel = true;
            Mp3RecodeUtils.getInstance().abandonVoice();//放弃
            hideRecordView();
        } else if (VoiceManager.getInstance().isPlaying()) {
            stopPlayVoice();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nowPlayView != null) {
            nowPlayView.onVideoResume(false);
        }
    }

    private void requestPermission(final int level, final TTVideoInfo info) {
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                }).callback(new PermissionUtils.SimpleCallback() {
            @Override
            public void onGranted() {
                PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>(info, 6);
                SensorsUtils.track(bean);
                new TTVideoDownloadDialog().show(getSupportFragmentManager(), level, info);
                mBasePresenter.videoSave(info.getId());
            }

            @Override
            public void onDenied() {
                PromptHelper.showToast(TTPlayVideoActivity.this, "保存视频到本地需要使用存储卡使用权限，请授予相关权限。");
            }
        }).request();
    }

    @Override
    public void onClickDownload(int type, TTVideoInfo info) {

        if (info.getIsDownload() == 1) {
            if (TTConfig.hasLogin() && !TextUtils.isEmpty(TTConfig.getUserId()) && Integer.parseInt(TTConfig.getUserId()) == info.getUserId()) {

            } else {
                PromptHelper.showToast(this, "抱歉，该视频发布者不允许下载！");
                return;
            }
        }

        if (TTConfig.TTPublishing) {
            PromptHelper.showToast(this, "正在上传视频，为了保证避免引起上传失败，请稍后再试。");
            return;
        }
        TTSaveSpeedDialog speedDialog = new TTSaveSpeedDialog();
        speedDialog.setOnSelecterLevel(new TTSaveSpeedDialog.OnSelecterLevel() {
            @Override
            public void selecterLevel(int level, TTVideoInfo info1) {
                requestPermission(level, info1);
            }
        });
        speedDialog.show(getSupportFragmentManager(), info);
    }

    @Override
    public void onClickReport(int type, TTVideoInfo info) {
        new TTReportDialog().show(getSupportFragmentManager(), info);
    }

    @Override
    public void onClickNoInterest(int type, TTVideoInfo info) {//不感兴趣
        PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>(info, 14);
        SensorsUtils.track(bean);
        mBasePresenter.videoNoInterest(info.getId());
    }

    /**
     * 删除视频
     *
     * @param info
     */
    @Override
    public void onClickDeleter(int type, TTVideoInfo info) {
        showDelDialog(info.getId());
//        mBasePresenter.delVideo(info.getId());
    }

    private TTVideoShareDialog<TTVideoInfo> shareDialog;

    private void showShareDialog(TTVideoInfo info,boolean goodsPublishSuccess) {
        if (shareDialog == null) {
            shareDialog = new TTVideoShareDialog<>();
            shareDialog.setOnShareMenuClickListener(this);
        }
        shareDialog.setGoodsPublishSuccess(goodsPublishSuccess);
        shareDialog.show(getSupportFragmentManager(), info, type == TYPE_MY_VIDEO);
    }

    private TTMsgDialog delDialog;

    private void showDelDialog(final int delVideoId) {
        delDialog = new TTMsgDialog().setMsg("确定删除本条视频吗？").setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                delDialog.dismiss();
                mBasePresenter.delVideo(delVideoId);
            }
        });
        delDialog.show(getSupportFragmentManager(), "delDialog");
    }


    private void uploadLookTime() {
        double lookTime = 0;
        double duration = 0;
        if (nowPlayView != null) {
            double[] a = nowPlayView.getVideolookTime();
            lookTime = a[0];
            duration = a[1];
        }
        if (mAdapter.getData() == null || mAdapter.getData().size() < 1) return;
        mBasePresenter.videoLookTime(mAdapter.getData().get(index).getId(), lookTime, duration);
        PTTPlayVideoPageDataBean<PTTVideoLookTimeBean> bean = new PTTPlayVideoPageDataBean<>(mAdapter.getData().get(index), 1);
        bean.Detail_Info = new PTTVideoLookTimeBean(startLookTime + "", System.currentTimeMillis() + "");
        SensorsUtils.track(bean);
    }

    /**
     * -----------------------------------------------------------------
     * 录制音频回调
     */

    boolean isRecordVoiceCancel;

    @Override
    public void recDoing(long time, String strTime) {
        //录制中
        if (time >= TTConstant.MAX_RECORD_VOICE_TIME) {//大于30S自动停止
            closeVoiceRecord();
        }
    }

    @Override
    public void recVoiceGrade(int grade) {
        Log.e("recode", "音量等级:" + grade);
        //音量等级
        recordVoiceLevelIv.setImageLevel(grade);
    }

    @Override
    public void recStart(boolean init) {
        //录制开始
        showRecording();
    }

    @Override
    public void recPause(String str) {
        //录制暂停
    }

    @Override
    public void recFinish(long length, String strLength, String path) {
        //录制结束
        LogUtils.e("recordVoice", "录制结束,长度:" + length + " " + strLength + " path:" + path);
        if (length < 3) {
            toast("录制时间太短");
            return;
        }
        mBasePresenter.addVoiceComment(index, path, mAdapter.getData().get(index).getId(), (int) length);
    }

    @Override
    public void recError(String msg) {
        toast(msg);
    }

    @Override
    public void recResume() {

    }

    public void showRecordCancel() {
        //取消录制
        isRecordVoiceCancel = true;
        recordingLayout.setVisibility(View.GONE);
        recordCancelIv.setVisibility(View.VISIBLE);
        recordTv.setText("松开即可取消");
    }

    public void showRecording() {
        isRecordVoiceCancel = false;
        recordLayout.setVisibility(View.VISIBLE);
        recordingLayout.setVisibility(View.VISIBLE);
        recordCancelIv.setVisibility(View.GONE);
        recordTv.setText("上滑取消，松手即可发送");
    }

    public void hideRecordView() {
        isRecordVoiceCancel = false;
        recordLayout.setVisibility(View.GONE);
    }

    public void startRecordVoice() {
        if (PermissionUtils.isGranted(Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE)) {
            if (TTConfig.hasLogin()) {
                Mp3RecodeUtils.getInstance().setVoiceRecodeCallBack(this);
                Mp3RecodeUtils.getInstance().start();
            } else {
                TTConfig.noUserLoginDo(this);
            }
            return;
        }
        PermissionUtils.permission(PermissionConstants.MICROPHONE, PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {

                    }

                    @Override
                    public void onDenied() {
                        toast("语音评论需要麦克风使用权限，请授予相关权限。");
                    }
                })
                .request();
    }

    /**
     * 录制音频回调  END
     * ------------------------------------------------------------------------
     */

    boolean hasSend = false;

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_ATTENTION_USER:
                if (mAdapter == null) return;
                if (mAdapter.getData().get(index).getUserId() == msg.userId) {
                    playAttentionAnim(index);
                }
                refreshAttentionData(msg.userId);
                break;
            case PlayVideoEvent.VideoMsg.TYPE_UNATTENTION_USER:
                if (mAdapter == null) return;
                if (mAdapter.getData().get(index).getUserId() == msg.userId) {
                    showNoAttention(index);
                }
                refreshNoAttentionData(msg.userId);
                break;
        }
    }


    class PlayVideoAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {
        PlayVideoAdapter() {
            super(R.layout.tt_item_video_player);
            setOnItemChildClickListener(new OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                    TTVideoInfo info = mAdapter.getData().get(position);
                    if (info != null) {
                        int i = view.getId();
                        if (i == R.id.iv_like || i == R.id.lottie_view) {
                            if (!TTConfig.hasLogin()) {
                                TTConfig.noUserLoginDo(getContext());
                                return;
                            }
                            if (System.currentTimeMillis() - lastClickTime > 1000) {
                                lastClickTime = System.currentTimeMillis();
                                String type = "1";
                                if (info.getIsLike() == 1) {
                                    type = "2";
                                }
                                mBasePresenter.setLike(String.valueOf(info.getId()), type, position);
                            }
                        } else if (i == R.id.iv_comment) {
                            if (!TTConfig.hasLogin()) {
                                TTConfig.noUserLoginDo(getContext());
                                return;
                            }
                            showCommentDialog(info, position);
                        } else if (i == R.id.iv_share) {
                            if (!TTConfig.hasLogin()) {
                                TTConfig.noUserLoginDo(getContext());
                                return;
                            }
                            showShareDialog(info,type == GOODS_PUBLISH_SUCCEED);
                        } else if (i == R.id.iv_go_shop) {
                            if (!TTConfig.hasLogin()) {
                                TTConfig.noUserLoginDo(getContext());
                                return;
                            }
                            if (info.getIsShopOwner() == 2 && !TextUtils.isEmpty(info.getShopId())) {
                                PTTPlayVideoPageDataBean<PStoreBean> bean = new PTTPlayVideoPageDataBean<>(info, 12);
                                bean.Detail_Info = new PStoreBean(info.getShopId(), info.getShopType());
                                SensorsUtils.track(bean);
                                mBasePresenter.userGoShop(info.getId());
                                TTConfig.goShop(TTPlayVideoActivity.this, info.getShopId());
                            }
                        } else if (i == R.id.iv_label_list) {
                            //榜单入口
                            LeaderboardActivity.intentStart(TTPlayVideoActivity.this, info.getTopicId());
                        } else if (i == R.id.video_topic_btn) {
                            TTTopicListActivity.start(TTPlayVideoActivity.this, info.getTopicId());
                        } else if (i == R.id.btn_attention) {
                            if (!TTConfig.hasLogin()) {
                                TTConfig.noUserLoginDo(getContext());
                                return;
                            }
                            if (info.getSetPrivacy() == 1) {
                                toast(getString(R.string.user_turned_on_privacy_settings));
                            } else {
                                mBasePresenter.attentionUser(info.getUserId(), position);
                            }
                        } else if (i == R.id.iv_banner) {
                            PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>(info, 10);
                            SensorsUtils.track(bean);
                            if (advInfo!=null && !TextUtils.isEmpty(advInfo.activityUrl)) {
                                //广告
                                TTAdvActivity.start(TTPlayVideoActivity.this, advInfo.activityUrl);
                            }
                        } else if (i == R.id.civ_avatar) {
                            PointPathListManage.setClickName(PointConstant.TTPlayViedeoPage.CLICK_USER_PIC);
                            if (TTConfig.hasLogin() && String.valueOf(info.getUserId()).equals(TTConfig.getUserId())) {
                                MyPageActivity.intentStart(TTPlayVideoActivity.this);
                            } else {
                                if (info.getSetPrivacy() == 0) {
                                    PTTPlayVideoPageDataBean<PUserBean> bean = new PTTPlayVideoPageDataBean<>(info, 15);
                                    bean.Detail_Info = new PUserBean(info.getUserId() + "");
                                    SensorsUtils.track(bean);
                                    OtherPageActivity.intentStart(TTPlayVideoActivity.this, info.getUserId(), OtherPageActivity.SOURCE_VIDEO_PAGE);
                                } else {
                                    toast(getString(R.string.user_turned_on_privacy_settings));
                                }
                            }
                        } else if (i == R.id.location_tv) {
                            MapVideoActivity2.start(TTPlayVideoActivity.this, info);
                        } else if (i == R.id.video_shade_layout) {
                            SharePreferenceManager.getInstance().setHasLook();
                            notifyItemChanged(position);
                        } else if (i == R.id.iv_shop_adv) {
                            if (info.getUserAdverise() != null && !TextUtils.isEmpty(info.getUserAdverise().activityUrl)) {
                                TTAdvActivity.start(TTPlayVideoActivity.this, info.getUserAdverise().activityUrl);
                            }
                        } else if (i == R.id.video_gift_layout) {
                            if (info.getGitfStatus() == 2) {
                                ReceiveGiftsFailedDialog failedDialog = new ReceiveGiftsFailedDialog();
                                failedDialog.setTitle("您非首次领取礼包\n请分享给您家人朋友去领取");
                                failedDialog.setShareVideo(info.getId());
                                failedDialog.show(getSupportFragmentManager(), "giftFailDialog");
                            } else if (info.getGitfStatus() == 1) {
                                PTTPlayVideoPageDataBean<PGiftBean> bean = new PTTPlayVideoPageDataBean<>(info, 8);
                                bean.Detail_Info = new PGiftBean(info.getGiftId() + "", null);
                                SensorsUtils.track(bean);
                                if ((int) view.findViewById(R.id.video_gift_progress).getTag(R.id.gift_tag_anim_status) == GIFT_ANIM_STATUS_END) {
                                    ReceiveGiftsDialog giftDialog = new ReceiveGiftsDialog();
                                    GiftInfo giftInfo = new GiftInfo();
                                    giftInfo.giftId = info.getGiftId() + "";
                                    giftInfo.adLogoUrl = info.getUserLogo();
                                    giftInfo.nickName = info.getUserName();
                                    giftInfo.giftUrl = info.getGiftUrl();
//                                    giftInfo.adSlogan = null;
                                    giftInfo.giftPicUrl = info.getGiftPicUrl();
                                    giftInfo.giftName = info.getGiftName();
                                    giftDialog.setGiftInfo(giftInfo);
                                    giftDialog.show(getSupportFragmentManager(), "giftsDialog");
                                } else {
                                    //礼物读条中
                                    toast("礼包加载中，请稍等！");
                                }
                            }
                        } else if (i == R.id.shop_info_go_look_btn || i == R.id.video_shop_adv_layout || i == R.id.shop_info_layout) {
                            if (info.getRelResTyp() == 2) {//商品
                                PTTPlayVideoPageDataBean<PGoodsBean> bean;
                                if (i == R.id.video_shop_adv_layout) {
                                    bean = new PTTPlayVideoPageDataBean<>(info, 16);
                                } else {
                                    bean = new PTTPlayVideoPageDataBean<>(info, 17);
                                }
                                bean.Detail_Info = new PGoodsBean(info.getRelResId() + "");
                                SensorsUtils.track(bean);
                                TTConfig.openProductDetailPage(TTPlayVideoActivity.this, info.getRelProductId(), info.getRelResId(),"1_"+info.getId());
                            } else if (info.getRelResTyp() == 1) {//广告
                                TTConfig.openWebView(TTPlayVideoActivity.this, info.getRelResUrl());
                            }else if (info.getRelResTyp() == 3){
                                TTConfig.openWebView(TTPlayVideoActivity.this,TTNetWork.urlAddUserLoginInfo(info.getRelResUrl()));
                            }
                        }
                    }
                }
            });
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        protected void convert(final BaseViewHolder helper, final TTVideoInfo item) {
            item.isOpen = false;
            refreshViewHolderData(helper, item);
            refreshVoiceCommentData(helper, item);
            helper
                    .addOnClickListener(R.id.location_tv)
                    .addOnClickListener(R.id.iv_like)
                    .addOnClickListener(R.id.lottie_view)
                    .addOnClickListener(R.id.iv_comment)
                    .addOnClickListener(R.id.iv_share)
                    .addOnClickListener(R.id.iv_go_shop)
                    .addOnClickListener(R.id.tv_introduction)
                    .addOnClickListener(R.id.civ_avatar)
                    .addOnClickListener(R.id.tv_userName)
                    .addOnClickListener(R.id.location_tv)
                    .addOnClickListener(R.id.video_topic_btn)
                    .addOnClickListener(R.id.iv_label_list)
                    .addOnClickListener(R.id.user_layout)
                    .addOnClickListener(R.id.iv_banner)
                    .addOnClickListener(R.id.btn_attention)
                    .addOnClickListener(R.id.video_shade_layout)
                    .addOnClickListener(R.id.iv_shop_adv)
                    .addOnClickListener(R.id.video_info_layout)
                    .addOnClickListener(R.id.sub_voice_btn)
                    .addOnClickListener(R.id.voice_comment_count_tv)
                    .addOnClickListener(R.id.video_right_menu_layout)
                    .addOnClickListener(R.id.shop_info_close)
                    .addOnClickListener(R.id.shop_info_go_look_btn)
                    .addOnClickListener(R.id.shop_info_layout)
                    .addOnClickListener(R.id.video_gift_layout)
                    .addOnClickListener(R.id.video_shop_adv_layout)
                    .setGone(R.id.user_data_layout, true)
                    .setGone(R.id.shop_info_layout, false);
            LottieAnimationView lottieView = helper.getView(R.id.lottie_view);
            lottieView.setFrame(item.getIsLike() == 1 ? 24 : 0);

            CircleProgressBar progressBar = helper.getView(R.id.video_gift_progress);
            progressBar.setTag(R.id.gift_tag_anim_status, GIFT_ANIM_STATUS_NONE);
            progressBar.setProgress(0);
//            final LottieAnimationView giftView = helper.getView(R.id.video_gift);
//            if (item.getGitfStatus() ==2){
//                giftView.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_END);
//                giftView.setProgress(1);
//            }else{
//                giftView.setTag(R.id.gift_tag_anim_status,GIFT_ANIM_STATUS_NONE);
//                giftView.setProgress(0);
//            }
            Glide.with(mContext).load(item.getVideoLogo()).centerCrop().placeholder(R.color.black).into(((TTVideoPlayer) helper.getView(R.id.player_cloud_view)).thumbImageView);
            GlideUtils.load(mContext, item.getUserLogo(), R.mipmap.tt_icon_base_user_pic, (ImageView) helper.getView(R.id.civ_avatar));

            ((TTVideoPlayer) helper.getView(R.id.player_cloud_view)).setUp(item.getVideoUrl(), "", Jzvd.SCREEN_WINDOW_NORMAL);
            ((TTVideoPlayer) helper.getView(R.id.player_cloud_view)).positionInList = helper.getLayoutPosition();
            ((TTVideoPlayer) helper.getView(R.id.player_cloud_view)).setEnabledSeek(item.getLongVideoFlag() == 1);
            if (index == helper.getLayoutPosition()) {
                play(helper);
            }
            final ControlDrawableTextView cdtv = helper.getView(R.id.sub_voice_btn);
            final View subView = helper.getView(R.id.sub_voice_btn);
            subView.setOnTouchListener(new View.OnTouchListener() {
                float downY;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    RecyclerView.LayoutManager lm = recyclerView.getLayoutManager();
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            hasSend = false;
                            stopPlayVoice();
                            JZMediaManager.instance().jzMediaInterface.setVolume(0f, 0f);
                            if (lm instanceof TTVideoLayoutManager) {
                                ((TTVideoLayoutManager) lm).setCanScroll(false);
                            }
                            subView.setPressed(true);
                            cdtv.setText("松开结束");
                            cdtv.setCompoundDrawablesWithIntrinsicBounds(null, null, null, null);
                            downY = event.getY();
                            startRecordVoice();
                            break;
                        case MotionEvent.ACTION_MOVE:
                            if (hasSend) return true;
                            if (downY - event.getY() > ScreenUtil.dip2px(100)) {
                                showRecordCancel();
                            } else {
                                if (isRecordVoiceCancel) {
                                    showRecording();
                                }
                            }
                            break;
                        case MotionEvent.ACTION_CANCEL:
                        case MotionEvent.ACTION_UP:
                            JZMediaManager.instance().jzMediaInterface.setVolume(1f, 1f);

                            if (lm instanceof TTVideoLayoutManager) {
                                ((TTVideoLayoutManager) lm).setCanScroll(true);
                            }

                            if (hasSend) return true;
                            hasSend = true;
                            subView.setPressed(false);
                            cdtv.setText("长按用家乡话评论");
                            cdtv.setCompoundDrawablesWithIntrinsicBounds(ContextCompat.getDrawable(mContext, R.drawable.tt_icon_voice_comment_btn_drawable), null, null, null);
                            if (PermissionUtils.isGranted(Manifest.permission.RECORD_AUDIO)) {
                                if (TTConfig.hasLogin() && Mp3RecodeUtils.getInstance().isRecording()) {
                                    if (isRecordVoiceCancel) {
                                        Log.e("voiceRecord", "放弃");
                                        Mp3RecodeUtils.getInstance().abandonVoice();//放弃
                                    } else {
                                        Log.e("voiceRecord", "结束录制");
                                        Mp3RecodeUtils.getInstance().stop();
                                    }
                                }
                            }
                            hideRecordView();
                            break;
                    }
                    return true;
                }
            });

            final ControlDrawableTextView cdtv_voice_list_switch = helper.getView(R.id.voice_comment_count_tv);
            final VoiceRecyclerView voiceRV = helper.getView(R.id.voice_recycler_view);
            final Group cl = helper.getView(R.id.user_info_layout);
            cdtv_voice_list_switch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    RecyclerView.LayoutManager lm = voiceRV.getLayoutManager();
                    if (mAdapter.getData().get(helper.getLayoutPosition()).isOpen) {
                        //关闭
                        cdtv_voice_list_switch.setSelected(false);
                        mAdapter.getData().get(helper.getLayoutPosition()).isOpen = false;
                        animClose(voiceRV, cl);
                        helper.getView(R.id.tv_music).setSelected(true);
                    } else {
                        //开启
                        cdtv_voice_list_switch.setSelected(true);
                        mAdapter.getData().get(helper.getLayoutPosition()).isOpen = true;
                        animOpen(voiceRV, cl);
                        helper.getView(R.id.tv_music).setSelected(false);
                    }
                }
            });
            voiceRV.setOnInterceptTouchListener(new VoiceRecyclerView.OnInterceptTouchListener() {
                @Override
                public void onTouch(View v, MotionEvent event) {
                    if (!item.isOpen) return;
                    RecyclerView.LayoutManager lm = recyclerView.getLayoutManager();
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            if (lm instanceof TTVideoLayoutManager) {
                                ((TTVideoLayoutManager) lm).setCanScroll(false);
                            }
                            break;
                        case MotionEvent.ACTION_CANCEL:
                        case MotionEvent.ACTION_UP:
                            if (lm instanceof TTVideoLayoutManager) {
                                ((TTVideoLayoutManager) lm).setCanScroll(true);
                            }
                            break;
                    }
                }
            });
            helper.getView(R.id.shop_info_close).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchShopInfoLayout(helper, false, false);
                }
            });
        }

        public void setDelId(int videoId) {
            for (int i = 0; i < getData().size(); i++) {
                if (getData().get(i).getId() == videoId) {
                    remove(i);
                    return;
                }
            }
        }

        public void animOpen(final View view1, View view2) {
            final ValueAnimator anim = ValueAnimator.ofInt(ScreenUtil.dip2px(42), ScreenUtil.dip2px(126));
            anim.setDuration(200);
            anim.setInterpolator(new AccelerateInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    ConstraintLayout.LayoutParams ll = (ConstraintLayout.LayoutParams) view1.getLayoutParams();
                    ll.height = (int) animation.getAnimatedValue();
                    view1.setLayoutParams(ll);
                }
            });
            anim.start();
            view2.setVisibility(View.GONE);
        }


        public void animClose(final View view1, final View view2) {
            final ValueAnimator anim = ValueAnimator.ofInt(ScreenUtil.dip2px(126), ScreenUtil.dip2px(42));
            anim.setDuration(200);
            anim.setInterpolator(new AccelerateInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    ConstraintLayout.LayoutParams ll = (ConstraintLayout.LayoutParams) view1.getLayoutParams();
                    ll.height = (int) animation.getAnimatedValue();
                    view1.setLayoutParams(ll);
                }
            });
            anim.start();
            view2.setVisibility(View.VISIBLE);
        }


        public void resetLikeAnim(int position) {
            BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
            if (holder != null) {
                LottieAnimationView view = holder.getView(R.id.lottie_view);
                view.setFrame(0);
            }
        }

        public void showLikeAnim(int position) {

            BaseViewHolder holder = (BaseViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
            if (holder != null) {
                LottieAnimationView view = holder.getView(R.id.lottie_view);
                view.playAnimation();
            }
        }
    }


    private static class OnVideoPlayerListener implements TTVideoPlayer.OnPlayerStatusListener {
        private WeakReference<TTPlayVideoActivity> weak;
        private WeakReference<BaseViewHolder> holderWeak;
        private boolean isShowShop = false;

        public OnVideoPlayerListener(TTPlayVideoActivity activity, BaseViewHolder holder) {
            weak = new WeakReference<>(activity);
            holderWeak = new WeakReference<>(holder);
        }


        @Override
        public void onStatusStart() {
            if (weak.get() != null && holderWeak.get() != null)
                weak.get().startAnimGift(holderWeak.get(), false);
        }

        @Override
        public void onStatusPause() {
            if (weak.get() != null && holderWeak.get() != null)
                weak.get().pauseAnimGift(holderWeak.get());
        }

        @Override
        public void onStatusComplete(long duration) {
            if (!isShowShop && weak.get() != null && holderWeak.get() != null && duration< 6*1000) {
                weak.get().switchShopInfoLayout(holderWeak.get(), true, false);
                isShowShop = true;
            }
        }

        @Override
        public void onPlayProgress(long position, long duration) {
            if (weak.get() != null && holderWeak.get() != null) {
                float progress;
                if (duration > 30 * 1000) {
                    progress = position / (30 * 1000F) * 100;
                } else {
                    progress = position / (float) duration * 100;
                }
                int a = (int) (progress / 0.8);
                weak.get().setGiftProgress(a > 100 ? 100 : a,duration);
            }
            if (!isShowShop && weak.get() != null && holderWeak.get() != null && duration>6*1000 && position>=6*1000){
                weak.get().switchShopInfoLayout(holderWeak.get(), true, false);
                isShowShop = true;
            }

        }

        @Override
        public void onSeekStatusChange(boolean seeking) {
            if (weak.get() != null && holderWeak.get() != null) {
                weak.get().setContentViewShowHide(holderWeak.get(), !seeking);
            }
        }
    }
}
