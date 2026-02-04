package cn.tfb.msshop.ttlibrary.widget;

import android.support.annotation.NonNull;
import android.support.v4.app.FragmentManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTVideoCommentAdapter;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.subscriber.MyRequestSubscriber;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PVideoCommentBean;
import cn.tfb.msshop.ttlibrary.widget.entity.CommentEvent;
import io.reactivex.disposables.Disposable;

/**
 * @author AJY
 * @date 2019/3/11
 * @description
 */
public class TTCommentDialog extends BaseDialog implements  View.OnClickListener{
    private TextView mTvCommentCount;
    private ImageView mIvClose;
    private SmartRefreshLayout mRefreshLayout;
    private ProgressActivity mProgressLayout;
    private RecyclerView mRecyclerView;
    private LinearLayout mLlComment;
    private TextView mTvSend;

    private LinearLayout parent;

    private TTVideoInfo videoInfo;
    private TTPhotoInfo photoInfo;

    private int type = 0; // 评论类型 0:视频评论  1：图文评论

    private int position ;
    private TTVideoCommentAdapter adapter;
    private int page = 1;
    private boolean isRefresh;
    private boolean isLoadMore;
    private boolean isFirstShow;
    private PublishCommentDialog publishCommentDialog;
    private Disposable dis;
    public TTCommentDialog(){
        super(R.style.TTDialogCommentStyle);
    }

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_comment_dialog;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setGravity(Gravity.BOTTOM);
        setAnimations(R.style.BottomDialog_Animation);
        StatusBarUtil.setTranslucentBar(getActivity(),true,false);
        mTvCommentCount = view.findViewById(R.id.tv_comment_count);
        mIvClose = view.findViewById(R.id.iv_close);
        mRefreshLayout = view.findViewById(R.id.refresh_layout);
        mProgressLayout = view.findViewById(R.id.progress_layout);
        mRecyclerView = view.findViewById(R.id.recyclerView);
        mLlComment = view.findViewById(R.id.ll_comment);
        mTvSend = view.findViewById(R.id.tv_send);
        view.findViewById(R.id.close_layout).setOnClickListener(this);
        mIvClose.setOnClickListener(this);
        mTvCommentCount.setText(String.format("%s条评论 ", SPUtils.toNumber(type == 0?videoInfo.getCommentNum():photoInfo.commentNum)));
        isFirstShow = true;
        initView();
    }

    private void initView() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        mRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                page = 1;
                isRefresh = true;
                isLoadMore = false;
                getVideoCommentList(false);
            }
        });

        mRefreshLayout.setOnLoadMoreListener(new OnLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                page = page + 1;
                isRefresh = false;
                isLoadMore = true;
                getVideoCommentList(true);
            }
        });
        adapter = new TTVideoCommentAdapter(type);
        adapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter a, View view, int position) {
                int id = view.getId();
                VideoCommentEntity entity = adapter.getData().get(position);
                if (id == R.id.ll_like) {
                    if (entity == null) return;
                    videoCommentLike(entity, position);
                }else if (id == R.id.civ_avatar){
                    if (entity.isYy == 1 || entity.userId == 0){
                        PromptHelper.showToast(getContext(),getString(R.string.user_turned_on_privacy_settings));
                    }else{
                        if (String.valueOf(entity.userId).equals(TTConfig.getUserId())){
                            MyPageActivity.intentStart(getActivity());
                        }else {
                            if (entity.setPrivacy == 0)
                                OtherPageActivity.intentStart(getActivity(), entity.userId,OtherPageActivity.SOURCE_VIDEO_PAGE);
                            else
                                PromptHelper.showToast(getContext(),getString(R.string.user_turned_on_privacy_settings));
                        }
                    }
                }else if (id == R.id.item_content_layout){
                    showMenuDialog(new CommentEvent(entity.videoId,CommentEvent.TYPE_ADD_REPLY,position,0,entity.id,0,entity.username,entity.content,entity.businessType));
                }else if (id == R.id.item_voice_comment_voice_layout){
                    adapter.play(position);
                }
            }
        });
        adapter.setOnContextClick(new TTVideoCommentAdapter.OnContextClick() {
            @Override
            public void contextClick(CommentEvent event) {
                showMenuDialog(event);
            }

            @Override
            public void likeClick(CommentEvent event) {
                likeReply(event);
            }

            @Override
            public void loadMoreReply(VideoCommentEntity entity,int position) {
                loadMoreReplyList(entity,position);
            }

            @Override
            public void clickPic(VideoReplyEntity entity) {
//                if (entity.isYy == 1 || entity.userId == 0){
//                    PromptHelper.showToast(getContext(),"对方已开启隐私保护");
//                }else{
                    if (String.valueOf(entity.fromUserId).equals(TTConfig.getUserId())){
                        MyPageActivity.intentStart(getActivity());
                    }else {
                        if (entity.fromUserSetPrivacy == 0)
                            OtherPageActivity.intentStart(getActivity(), entity.fromUserId,OtherPageActivity.SOURCE_VIDEO_PAGE);
                        else
                            PromptHelper.showToast(getContext(),getString(R.string.user_turned_on_privacy_settings));
                    }
//                }
            }
        });
        adapter.bindToRecyclerView(mRecyclerView);
        RvUtils.with(getContext()).adapter(adapter).into(mRecyclerView);
        ((SimpleItemAnimator) mRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
//        mRecyclerView.setNestedScrollingEnabled(false);
        mLlComment.setOnClickListener(this);
        page = 1;
        mProgressLayout.showLoading();
        getVideoCommentList(false);
    }


    public void show(FragmentManager manager, TTVideoInfo ttVideoInfo, int position) {
        this.type = 0;
        this.videoInfo = ttVideoInfo;
        this.position = position;
        super.show(manager, "TTCommentDialog");
//        getVideoCommentList(false);
    }

    public void show(FragmentManager manager, TTPhotoInfo info, int position) {
//        this.videoInfo = ttVideoInfo;
        this.type = 1;
        this.photoInfo = info;
        this.position = position;
        super.show(manager, "TTCommentDialog");
//        getVideoCommentList(false);
    }


    public void showPublishCommentDialog(CommentEvent event){
        if (getContext() == null) return;
        if (publishCommentDialog == null) {
            publishCommentDialog = new PublishCommentDialog(getContext());
        }
        publishCommentDialog.setData(event);
        publishCommentDialog.show();
    }

    public void showMenuDialog(final CommentEvent event){
        final TTCommentMenuDialog menuDialog = new TTCommentMenuDialog();
        menuDialog.show(getChildFragmentManager(), event, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPublishCommentDialog(event);
                menuDialog.dismiss();
            }
        });
    }

    public void getVideoCommentList(boolean isMore) {
        if (!isRefresh && !isLoadMore) {
            mProgressLayout.showLoading();
        }

        Map params = new HashMap();
        if (type == 1){
            params.put("videoId", photoInfo.id);
        }else {
            params.put("videoId", videoInfo.getId());
        }
        params.put("businessType",type);
        params.put("pageNo", page);
        params.put("pageSize", 20);
        params.put("userId",TTConfig.getUserId());
        params.put("source",0);//获取类型 0 正常的  1屏蔽的
        NetWorkRequest.getVideoCommentList(params, new MyRequestSubscriber<ListEntity<VideoCommentEntity>>(getContext(), false, isMore, new IMyResponseListener<ListEntity<VideoCommentEntity>>() {
            @Override
            public void onSuccess(ListEntity<VideoCommentEntity> videoComment, boolean isMore) {
                if (videoComment!=null && !isMore)
                    EventBus.getDefault().post(new CommentEvent((type == 0?videoInfo.getId():photoInfo.id),CommentEvent.TYPE_GET_NUM,videoComment.countNum,position,type));
                mRefreshLayout.finishRefresh();
                mRefreshLayout.finishLoadMore();
                if (videoComment == null || videoComment.data == null || videoComment.data.size()<1) {
                    if (!isMore) {
                        mProgressLayout.showEmpty(null, "暂无评论，来抢沙发", "");
                        if (isFirstShow) {
                            isFirstShow = false;
                            showPublishCommentDialog(new CommentEvent((type == 0?videoInfo.getId():photoInfo.id),position,type));
                        }
                    } else {
                        page = page - 1;
                    }
                    return;
                }

                if (!isMore) {
                    mTvCommentCount.setText((type == 0?videoInfo.getCommentNum():photoInfo.commentNum)+"条评论 ");
                }

                List<VideoCommentEntity> list = new ArrayList<>();
                for (VideoCommentEntity entity : videoComment.data) {
                    if (0 == entity.isShow) {
                        list.add(entity);
                    }
                }
                if (!isMore){
                    adapter.setNewData(list);
                    mRecyclerView.scrollToPosition(0);
                }else{
                    adapter.addData(list);
                }
                mProgressLayout.showContent();
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                mRefreshLayout.finishRefresh();
                mRefreshLayout.finishLoadMore();
                if (!isMore) {
                    mProgressLayout.showError(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            page = 1;
                            isLoadMore = false;
                            isRefresh = false;
                            getVideoCommentList(false);
                        }
                    });
                }
            }
        }) {
            @Override
            public void onSubscribe(Disposable d) {
                super.onSubscribe(d);
                dis = d;
            }
        });
    }

    private void videoCommentLike(final VideoCommentEntity entity, final int position) {
        Map params = new HashMap();
        params.put("commentId", entity.id);
        params.put("userId", TTConfig.getUserId());
        int likeType = 1;
        if (entity.isLike == 1) {
            likeType = 2;
        }
        params.put("type", likeType);

        params.put("businessType",type);
        if (type == 0){
            params.put("videoId",videoInfo.getId());
        }else {
            params.put("videoId",photoInfo.id);
        }

        params.put("location",LocationUtil.getInstance().getLocation());
        NetWorkRequest.videoCommentLike(getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                VideoCommentEntity temp = adapter.getData().get(position);
                if (temp.isLike == 1) {
                    adapter.getData().get(position).isLike = 2;
                    adapter.getData().get(position).likeNum = temp.likeNum - 1;
                } else {
                    adapter.getData().get(position).isLike = 1;
                    adapter.getData().get(position).likeNum = temp.likeNum + 1;
                }
                adapter.notifyItemChanged(position, temp);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private void likeReply(final CommentEvent event){
        Map map = new HashMap();
        map.put("videoId",event.videoId);
        map.put("sCommentId",event.toCommentId);
        map.put("userId",TTConfig.getUserId());
        map.put("type",event.like);
        map.put("businessType",type);
        NetWorkRequest.addVideoCommentReplyLike(getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                adapter.setReplyLike(event.position,event.childPosition);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private void loadMoreReplyList(final VideoCommentEntity entity, final int position){
        Map map = new HashMap();
        map.put("videoId",entity.videoId);
        map.put("fCommentId",entity.id);
        map.put("userId",TTConfig.getUserId());
        map.put("pageNo",entity.pageNo+1);
        map.put("pageSize",entity.pageSize);
        NetWorkRequest.getMoreReplyList(getContext(), map, new IResponseListener<ListEntity<VideoReplyEntity>>() {
            @Override
            public void onSuccess(ListEntity<VideoReplyEntity> listEntity) {
                if (adapter==null) return;
                if (listEntity!=null && listEntity.data!=null){
                    adapter.setLoadMoreData(listEntity.data,position,listEntity.data.size()>=entity.pageSize);
                }else{
                    adapter.setLoadMoreFial(position);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (adapter == null) return;
                adapter.setLoadMoreFial(position);
            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        if (adapter!=null){
            adapter.stop(false);
        }
    }

    @Override
    public void dismiss() {
        EventBus.getDefault().unregister(this);
        if (dis!=null) {
            dis.dispose();
        }
        if (adapter!=null){
            adapter.stop(false);
        }
        super.dismiss();
    }

    @Subscribe
    public void onEvent(CommentEvent event) {
        if (event.type == CommentEvent.TYPE_ADD_COMMENT) {
            page = 1;
//            isLoadMore = false;
//            isRefresh = false;
//            VideoCommentEntity entity  = new VideoCommentEntity();
            if (event.commentEntity!=null){
                mTvCommentCount.setText(String.format("%s条评论 ", SPUtils.toNumber(type == 0?videoInfo.getCommentNum():photoInfo.commentNum)));
                if (adapter!=null){
                    mProgressLayout.showContent();
                    adapter.addData(0,event.commentEntity);
                    mRecyclerView.scrollToPosition(0);
                }
                if (type == 0) {
                    PTTPlayVideoPageDataBean<PVideoCommentBean> bean = new PTTPlayVideoPageDataBean<>(videoInfo, 4);
                    bean.Detail_Info = new PVideoCommentBean(event.commentEntity.content);
                    SensorsUtils.track(bean);
                }
            }
//            entity.
//            isRefresh = true;
//            getVideoCommentList(false);
        } else if (event.type == CommentEvent.TYPE_ADD_REPLY||event.type == CommentEvent.TYPE_ADD_REPLY_SECOND){
            if (adapter!=null){
                adapter.addReply(event.entity,event.position);
            }
        }
    }

    @Override
    public void onClick(View v) {
        int i = v.getId();
        if (i == R.id.ll_comment) {
            showPublishCommentDialog(new CommentEvent((type == 0?videoInfo.getId():photoInfo.id),position,type));
        } else if (i == R.id.iv_close) {
            dismiss();
        }else if (i == R.id.close_layout){
            dismiss();
        }
    }
}
