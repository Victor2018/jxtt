package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TouTiaoVideoListAdapter;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTHomwTownVideoListPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.view.ITTHomeTownVideoListView;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;

/**
 * @author AJY
 * @date 2019/3/22
 * @description
 */
public class TTHomeTownVideoActivity extends BaseActivity<TTHomwTownVideoListPresenterImpl> implements ITTHomeTownVideoListView,PlayVideoEvent.OnVideoMsgListener {
    private RelativeLayout mTitleLayout;
    private ImageView mBackBtn;
    private TextView mTitleTv;
    private ImageView mShareBtn;
    private SmartRefreshLayout mRefreshLayout;
    private ProgressActivity mProgressLayout;
    private RecyclerView mRecyclerView;

    private int type;
    private TouTiaoVideoListAdapter mAdapter;

    private long mLastClickTime;


    public static void start(Context context,int type) {
        Intent starter = new Intent(context, TTHomeTownVideoActivity.class);
        starter.putExtra("type",type);
        context.startActivity(starter);
    }


    @Override
    protected TTHomwTownVideoListPresenterImpl createPresenter() {
        return new TTHomwTownVideoListPresenterImpl(this,type);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_hometown_video_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        mTitleLayout = findViewById(R.id.title_layout);
        mBackBtn = findViewById(R.id.back_btn);
        mTitleTv = findViewById(R.id.title_tv);
        mShareBtn = findViewById(R.id.share_btn);
        mRefreshLayout = findViewById(R.id.refresh_layout);
        mProgressLayout = findViewById(R.id.progress_layout);
        mRecyclerView = findViewById(R.id.recycler_view);

        mBackBtn.setOnClickListener(this);
        mShareBtn.setOnClickListener(this);
        type = getIntent().getIntExtra("type",0);

        if (type<1){
            finish();
            return;
        }
        mTitleTv.setText(type == 2?"本县头条":"本镇头条");
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mProgressLayout.showLoading();
        mAdapter = new TouTiaoVideoListAdapter();
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    if (0 == mLastClickTime || System.currentTimeMillis() - mLastClickTime > 1000) {
                        TTVideoInfo item = mAdapter.getData().get(position);
                        if (item == null) {
                            Log.e("", "live list item is null at position:" + position);
                            return;
                        }

                        if (item.getShowType()> 0){
                            return;
                        }

                        if (item.isPublish()){
                            PromptHelper.showToast(getContext(),"视频上传中");
                            return;
                        }
                        startLivePlay(position);
                    }
                    mLastClickTime = System.currentTimeMillis();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        mAdapter.setEnableLoadMore(true);
        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getHomeTownList(true,mAdapter.getData().get(0).getIssueTime());
            }
        }, mRecyclerView);
        RvUtils.with(this).gridLayout(2)
                .itemDecoration(new GridSpacingItemDecoration(2, getResources().getDimensionPixelSize(R.dimen.tt_dp4), true))
                .adapter(mAdapter)
                .into(mRecyclerView);
        ((SimpleItemAnimator) mRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        mBasePresenter.getHomeTownList(false,"");
    }

    @Override
    protected void registerListener() {
        mRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mBasePresenter.getHomeTownList(false,"");
            }
        });
        PlayVideoEvent.getInstance().addListener(this);
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back_btn){
            finish();
        }else if (id == R.id.share_btn){
            //分享
        }
    }

    /**
     * 开始播放视频
     */
    @SuppressLint("WrongConstant")
    private void startLivePlay(final int position) {
        PermissionUtils.permission(Manifest.permission.READ_PHONE_STATE,PermissionConstants.STORAGE)
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTPlayVideoActivity.start(TTHomeTownVideoActivity.this, type == 2?TTPlayVideoActivity.TYPE_COUNTY_LIST:TTPlayVideoActivity.TYPE_TOWN_LIST, mBasePresenter.getPageNo(), mBasePresenter.getPageSize(),mAdapter.getData(), position);
                    }

                    @Override
                    public void onDenied() {
                        TTPlayVideoActivity.start(TTHomeTownVideoActivity.this, type == 2?TTPlayVideoActivity.TYPE_COUNTY_LIST:TTPlayVideoActivity.TYPE_TOWN_LIST, mBasePresenter.getPageNo(), mBasePresenter.getPageSize(),mAdapter.getData(), position);
                    }
                }).request();
    }

    @Override
    public void getHomeTownVideoListSuccess(List<TTVideoInfo> list, boolean isMore) {
        mRefreshLayout.finishRefresh(!isMore);

        BrvahUtils.setData(mAdapter, list, isMore,10);

        if (list == null || list.size() == 0) {
            if (!isMore) {
                mProgressLayout.showEmpty(getResources().getDrawable(R.mipmap.icon_shipinshezhi_qsy), "没有更多视频，快去发布你家乡的视频吧~", "");
            }
            return;
        } else {
            mProgressLayout.showContent();
        }
    }

    @Override
    public void getHomeTownVideoListFail(String retCode, boolean isMore) {
        mRefreshLayout.finishRefresh();
        if (isMore) {
            mAdapter.loadMoreFail();
        } else {
            mProgressLayout.showError(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mProgressLayout.showLoading();
                    mBasePresenter.getHomeTownList(false,"");
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        PlayVideoEvent.getInstance().removeListener(this);
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
                if (msg.what != TTPlayVideoActivity.TYPE_TOWN_LIST && msg.what != TTPlayVideoActivity.TYPE_COUNTY_LIST) return;
                if (mAdapter != null) {
                    if (msg.list != null)
                        mAdapter.addData(msg.list);
                    if (msg.isNoMore)
                        mAdapter.loadMoreEnd();
                    if (msg.pageNo != 0 && mBasePresenter != null) {
                        mBasePresenter.pageNo = msg.pageNo;
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                if (msg.what != TTPlayVideoActivity.TYPE_TOWN_LIST && msg.what != TTPlayVideoActivity.TYPE_COUNTY_LIST) return;
                if (mRecyclerView != null && msg.position > -1) {
                    mRecyclerView.scrollToPosition(msg.position);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                if (mAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_TOWN_LIST || msg.what == TTPlayVideoActivity.TYPE_COUNTY_LIST) {
                    mAdapter.notifyItemChanged(msg.position);
                } else {
                    mAdapter.setLike(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                if (mAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_TOWN_LIST || msg.what == TTPlayVideoActivity.TYPE_COUNTY_LIST) {
                    mAdapter.notifyItemChanged(msg.position);
                } else {
                    mAdapter.updataData(msg.videoId, msg.details);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                if (mAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_TOWN_LIST || msg.what == TTPlayVideoActivity.TYPE_COUNTY_LIST) {
                    mAdapter.notifyItemChanged(msg.position);
                } else {
                    mAdapter.addComment(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ATTENTION_USER:
                if (mAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : mAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId){
                        ttVideoInfo.setIsFollow(1);
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_UNATTENTION_USER:
                if (mAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : mAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId){
                        ttVideoInfo.setIsFollow(0);
                    }
                }
                break;
        }
    }
}
