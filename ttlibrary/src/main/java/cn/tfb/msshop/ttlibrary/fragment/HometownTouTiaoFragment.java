package cn.tfb.msshop.ttlibrary.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.TouTiaoVideoListAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.HometownTouTiaoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeCircleActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeTownSettingActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHometownCircleActivity;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.view.IHometownTouTiaoView;
import cn.tfb.msshop.ttlibrary.widget.FoldImageView;
import cn.tfb.msshop.ttlibrary.widget.NoTownDialog;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;
import cn.tfb.msshop.ttlibrary.widget.TTPromptDialog;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/13)
 */
public class HometownTouTiaoFragment extends BaseFragment<HometownTouTiaoPresenterImpl> implements IHometownTouTiaoView, BaseFragment.OnReceiverCallbackListener, PlayVideoEvent.OnVideoMsgListener, View.OnClickListener {

    RecyclerView commonListRv;
    SmartRefreshLayout commonListRefresh;
    ProgressActivity commonListProgress;
    TextView locationTv;
    TextView setLocationTv;

    private boolean isFirstVisible = false;
    private LinearLayout townUserLayout;
    private TextView townUserCountTv;
    private FoldImageView foldImageView;
    private LinearLayout mPutBtn;


    private List<TTVideoInfo> mVideoList = new ArrayList<>();
    private TouTiaoVideoListAdapter mUGCListViewAdapter = new TouTiaoVideoListAdapter();
    //避免连击
    private long mLastClickTime = 0;
    boolean isRefresh;
    boolean isLoadMore;
    boolean isVisible;

    private boolean isFirstCheck = true;

    private boolean isLoginCheck = false;

    private View headView;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isFirstVisible = true;
    }

    @Override
    protected void initView() {
        commonListRv = mView.findViewById(R.id.common_list_rv);
        commonListRefresh = mView.findViewById(R.id.common_list_refresh);
        commonListProgress = mView.findViewById(R.id.common_list_progress);
        mPutBtn = mView.findViewById(R.id.put_head_line_btn);
        mPutBtn.setOnClickListener(this);
        initHeadView();
    }

    private void initHeadView(){
        headView = LayoutInflater.from(getContext()).inflate(R.layout.tt_head_home_town_video_list,null);

        locationTv = headView.findViewById(R.id.location_tv);
        setLocationTv = headView.findViewById(R.id.set_location_btn);

        townUserCountTv = headView.findViewById(R.id.user_count_tv);
        townUserLayout = headView.findViewById(R.id.town_user_layout);
        foldImageView = headView.findViewById(R.id.fold_image_view);

        locationTv.setOnClickListener(this);
        townUserLayout.setOnClickListener(this);
        setLocationTv.setOnClickListener(this);
        townUserLayout.setVisibility(View.GONE);
        setLocationTv.setVisibility(View.VISIBLE);
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_hometown_toutiao;
    }

    @Override
    protected HometownTouTiaoPresenterImpl createPresenter() {
        return new HometownTouTiaoPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        mVideoList = new ArrayList<>();
        commonListProgress.showLoading();
        mUGCListViewAdapter.addHeaderView(headView);
        mUGCListViewAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    if (0 == mLastClickTime || System.currentTimeMillis() - mLastClickTime > 1000) {
                        TTVideoInfo item = mUGCListViewAdapter.getData().get(position);
                        if (item == null) {
                            Log.e("", "live list item is null at position:" + position);
                            return;
                        }

                        if (item.isPublish()) {
                            PromptHelper.showToast(getContext(), "视频上传中");
                            return;
                        }

                        if (item.getShowType() > 0) {
//                            TTHomeTownVideoActivity.start(getActivity(),item.getShowType());
                            PointPathListManage.setClickName(item.getShowType() == 1? PointConstant.HomeTownPage.CLICK_SAME_TOWN_VIDEO:PointConstant.HomeTownPage.CLICK_SAME_AREA_VIDEO);
                            mBasePresenter.getTownVideoList(item.getShowType(), item);
                            return;
                        }
                        PointPathListManage.setClickName(PointConstant.HomeTownPage.CLICK_OTHER_VIDEO);
                        startLivePlay(position, 0, null);
                    }
                    mLastClickTime = System.currentTimeMillis();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        mUGCListViewAdapter.setEnableLoadMore(true);
        mUGCListViewAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                isRefresh = false;
                isLoadMore = true;
                LogUtils.e("加载更多");
                mBasePresenter.getHotVideoList(true);
            }
        }, commonListRv);
        RvUtils.with(getActivity()).gridLayout(2)
                .itemDecoration(new GridSpacingItemDecoration(2, getResources().getDimensionPixelSize(R.dimen.tt_dp4), true,1))
                .adapter(mUGCListViewAdapter)
                .into(commonListRv);
        ((SimpleItemAnimator) commonListRv.getItemAnimator()).setSupportsChangeAnimations(false);
        isFirstCheck = true;

        foldImageView.setImages(null, new FoldImageView.OnImgLoader() {
            @Override
            public void imgLoader(String imagePath, ImageView view) {
                Glide.with(getContext()).load(imagePath).placeholder(R.mipmap.tt_icon_base_user_pic).bitmapTransform(new GlideCircleTransform(getContext())).into(view);
            }
        });

        if (mUGCListViewAdapter == null || mUGCListViewAdapter.getData().size() < 1) {
            commonListProgress.showLoading();
        }
        if (TTConfig.hasLogin()) {
//            isLoginCheck = false;
//            LogUtils.e("start","hometown启动刷新数据");
//            refreshMainData(true);
            mBasePresenter.getLatelyUserList();
        }
        mBasePresenter.getHotVideoList(false);
        isVisible = true;
        commonListRv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == 0 && recyclerView!=null &&recyclerView.getLayoutManager()!=null && mUGCListViewAdapter!=null){
                    GridLayoutManager glm = (GridLayoutManager) recyclerView.getLayoutManager();
                    int first = glm.findFirstVisibleItemPosition()-1;
                    int last = glm.findLastVisibleItemPosition()-1;
//                    TTVideoInfo firstInfo = mUGCListViewAdapter.getData().get(first>=0?first:0);
//                    TTVideoInfo lastInfo = mUGCListViewAdapter.getData().get(last);
                    //todo 上报曝光视频
                    first = first>=0?first:0;
                    last = last>=mUGCListViewAdapter.getData().size()?mUGCListViewAdapter.getData().size()-1:last;
                    int[] videoIds = new int[last-first+1];
                    for (int i = first; i <= last; i++) {
                        videoIds[i-first] = mUGCListViewAdapter.getData().get(i).getId();
                    }
//                    SensorsUtils.videoExposureData(videoIds);
                }
                super.onScrollStateChanged(recyclerView, newState);
            }
        });
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isFirstVisible) {
            isFirstVisible = false;
        }
    }


    public void refreshMainData(boolean refreshBlack) {
        Intent in = new Intent(TTConstant.REFRESH_DATA);
        in.putExtra("refreshBlack", refreshBlack);
        getActivity().sendBroadcast(in);
    }


    public void toTop() {
        if (commonListRv != null) {
            commonListRv.scrollToPosition(0);
        }
    }

    public void setHeadHeight(int size) {
    }

    public void uploadProgress(int publishId, int progress) {
        mUGCListViewAdapter.setProgress(publishId, progress);
    }

    public void uploadFail(int publishId) {
        if (mUGCListViewAdapter != null)
            mUGCListViewAdapter.uploadFail(publishId);
    }

    public void uploadSuccess(int publishId, String videoUrl, String coverUrl, int videoId) {
        LogUtils.e("update", "家乡头条页面刷新数据");
        if (mUGCListViewAdapter != null) {
            LogUtils.e("update", "jxtt:  刷新");
            mUGCListViewAdapter.setUploadSuccess(publishId, videoUrl, coverUrl, videoId);
        }
    }

    public void startUploadVideo(TTVideoInfo info) {
        if (mUGCListViewAdapter != null) {
            int index = 0;
            for (int i = 0; i < mUGCListViewAdapter.getData().size(); i++) {
                TTVideoInfo video = mUGCListViewAdapter.getData().get(i);
                if (video.getShowType() != 0) {
                    index = i+1;
                }
            }
            mUGCListViewAdapter.addData(index, info);
            mUGCListViewAdapter.notifyDataSetChanged();
            if (commonListProgress != null) commonListProgress.showContent();
        }
    }

    @Override
    protected void registerListener() {
        commonListRefresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                isRefresh = true;
                isLoadMore = false;

                if (TTConfig.hasLogin()) {
                    isLoginCheck = false;
                    refreshMainData(true);
                    mBasePresenter.getLatelyUserList();
                }
                mBasePresenter.getHotVideoList(false);
            }
        });
        PlayVideoEvent.getInstance().addListener(this);
        registerBoradcastReceiver(
                BroadcastAction.ACTION_LOGIN_SUCCESS,
                BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS,
                BroadcastAction.ACTION_LOGIN_OUT_ACTION,
                TTConstant.USER_IS_STATION,
                TTConstant.UPDATE_HOME_TOWN);
        setReceiverListener(this);
    }

    /**
     * 开始播放视频
     */
    @SuppressLint("WrongConstant")
    private void startLivePlay(final int position, final int type, final List<TTVideoInfo> list) {
        PermissionUtils.permission(Manifest.permission.READ_PHONE_STATE, PermissionConstants.STORAGE)
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        startPlay(position, type, list);
                    }

                    @Override
                    public void onDenied() {
                        startPlay(position, type, list);
                    }
                }).request();
    }

    public void startPlay(int position, int type, List<TTVideoInfo> list) {
        if (type == 0) {
            int i = position;
            list = new ArrayList<>();
            list.addAll(mUGCListViewAdapter.getData());
            if (list.get(0).getShowType() > 0) {
                list.remove(0);
                i--;
            }
            if (list.get(0).getShowType() > 0) {
                list.remove(0);
                i--;
            }
            TTPlayVideoActivity.start(getActivity(), TTPlayVideoActivity.TYPE_HOME_TOWN, SharePreferenceManager.getInstance().getHotPageNo(), 0, list, i);
        } else {
            if (list == null && list.size() < 1) return;
            TTPlayVideoActivity.start(getActivity(), type == 2 ? TTPlayVideoActivity.TYPE_COUNTY_LIST : TTPlayVideoActivity.TYPE_TOWN_LIST, 1, mBasePresenter.getPageSize(), list, 0);
        }
    }

    @Override
    public void getHeadlineVideoListSuccess(List<TTVideoInfo> videoInfoList, int pageNo, boolean isMore) {
//        BrvahUtils.setData(mUGCListViewAdapter, videoInfoList, isMore,10);

        if (isMore) {
            if (videoInfoList != null && videoInfoList.size() > 0) {
                mUGCListViewAdapter.addData(videoInfoList);
                mUGCListViewAdapter.loadMoreComplete();
            } else {
                mUGCListViewAdapter.loadMoreEnd();
            }
        } else {
            if ((videoInfoList == null || videoInfoList.size() == 0) && pageNo != 1) {//当刷新数据没有数据的时候，获取第一页的数据
                mUGCListViewAdapter.disableLoadMoreIfNotFullPage();
                mBasePresenter.getHotVideoList(false);
                return;
            }
            mUGCListViewAdapter.setNewData(videoInfoList);
        }
        commonListRefresh.finishRefresh();
        if (videoInfoList == null || videoInfoList.size() == 0) {
            if (!isMore) {
                if (mUGCListViewAdapter==null || mUGCListViewAdapter.getData().size()<1)
                commonListProgress.showEmpty(getResources().getDrawable(R.mipmap.icon_shipinshezhi_qsy), "~ 点击右下角按钮发布你的视频 ~", "");
            }
            return;
        } else {
            commonListProgress.showContent();
        }
    }

    @Override
    public void getHeadlineVideoListFail(String code, boolean isMore) {
        commonListRefresh.finishRefresh();
        commonListRefresh.finishLoadMore();
        if ("1003".equals(code)) {
            commonListProgress.showEmpty(getResources().getDrawable(R.mipmap.icon_shipinshezhi_qsy), "~ 设置家乡地址才能观看相关视频 ~", "", "去设置", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startSettingHomeTown();
                }
            });
            return;
        }
        if (isMore) {
            mUGCListViewAdapter.loadMoreFail();
        } else {
            if (mUGCListViewAdapter!=null && mUGCListViewAdapter.getData().size()>0) return;
            commonListProgress.showError(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    isRefresh = true;
                    isLoadMore = false;
                    commonListProgress.showLoading();
                    if (TTConfig.hasLogin()) {
                        isLoginCheck = false;
                        refreshMainData(true);
                        mBasePresenter.getLatelyUserList();
                    }
                    mBasePresenter.getHotVideoList(false);
                }
            });
        }
    }

    private NoTownDialog setTownDialog;

    private void showNoSetTownDialog() {
        if (setTownDialog == null) {
            setTownDialog = new NoTownDialog();
            setTownDialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startSettingHomeTown();
                    setTownDialog.dismiss();
                }
            });
        }
        if (getParentFragment() instanceof TouTiaoFragment && !getParentFragment().isHidden()){
            setTownDialog.show(getChildFragmentManager(), "noHomeTownDialog");
        }
    }

    public void refreshHomeTownData(){
        Log.e("townData","开始刷新家乡数据");
        if (setLocationTv == null) return;
        if (TTConfig.userAccount == null) return;
        if (TTConfig.userAccount.getRole() == 1 || TTConfig.userAccount.getRole() == 2 || TTConfig.userAccount.getRole() == 3) {
            setLocationTv.setVisibility(View.GONE);
        } else {
            setLocationTv.setVisibility(View.VISIBLE);
        }
        if (TTConfig.userAccount == null || TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
            if (locationTv!=null)
            locationTv.setText("未设置");
        } else {
            AddressInfo info = TTConfig.getUserHomeTown();
            String homeAddress = info.city + info.town;
            if (TextUtils.isEmpty(homeAddress)) {
                TTConfig.setUserHomeTown(null);
                TTConfig.userAccount.setIsSetAddress(0);
                homeAddress = "未设置";
            }
            Log.e("townData","家乡地址:"+homeAddress);
            if (locationTv!=null)
                locationTv.setText(homeAddress);
        }
        if (isFirstCheck && getUserVisibleHint()) {
            isFirstCheck = false;
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
                showNoSetTownDialog();
            }
        }

        if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown().townId == 0) {
            setLocationTv.setVisibility(View.VISIBLE);
            townUserLayout.setVisibility(View.GONE);
        } else {
            setLocationTv.setVisibility(View.GONE);
            townUserLayout.setVisibility(View.VISIBLE);
        }
    }

    public void onTopResult(List<HomeTownCountBean> list) {
        Log.e("topBean","接收到镇、县集合数据:"+((list == null)?0:list.size()));
        if (mUGCListViewAdapter ==null) return;
            if (mUGCListViewAdapter.getRecyclerView() == null && commonListRv!=null){
                mUGCListViewAdapter.bindToRecyclerView(commonListRv);
            }
            mUGCListViewAdapter.removeTop();
        if (list != null && list.size() > 0) {
            List<TTVideoInfo> tops = new ArrayList<>();
            for (HomeTownCountBean bean : list) {
                if (bean.videoCount >= 0) {
                    TTVideoInfo info = bean.data;
                    if (info == null) {
                        info = new TTVideoInfo();
                        info.setVideoLogo(bean.video_logo);
                    }
                    info.setShowType(bean.type);
                    info.setShowTown(bean.address);
                    info.setShowVideoCount(bean.videoCount);
                    tops.add(info);
                }
            }
            if (tops.size() > 0) {
                if (commonListProgress!=null)
                    commonListProgress.showContent();
                if (mUGCListViewAdapter != null)
                    mUGCListViewAdapter.setNewTop(tops);
            }
        }
    }

    @Override
    public void getLatelyListSuccess(HometownCircleData data) {
        if (data != null) {
            townUserCountTv.setText(new SpanUtils().append(SPUtils.toNumber(data.count)).setForegroundColor(ContextCompat.getColor(getContext(), R.color.color_ff6619))
                    .append("位家乡人").create());
            foldImageView.uploadImages(getImgPathList(data.data.hometownList));
        }
    }

    private List<String> getImgPathList(List<HometownerInfo> list) {
        if (list == null) return null;
        List<String> sList = new ArrayList<>();
        for (HometownerInfo hometownerInfo : list) {
            sList.add(hometownerInfo.headportrait);
        }
        return sList;
    }

    @Override
    public void getLatelyListFail(String msg) {
        Log.e("lately", msg);
    }

    @Override
    public void getTownVideoListSuccess(List<TTVideoInfo> list, int type) {
        startLivePlay(0, type, list);
    }

    public void onClick(View v) {
        int i = v.getId();
        if (i == R.id.location_tv || i == R.id.set_location_btn) {
            startSettingHomeTown();
        }else if (i == R.id.town_user_layout) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
            //家乡通讯录入口
            startActivity(getActivity(), TTHomeCircleActivity.class);
        }else if (i == R.id.put_head_line_btn){
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
            if (getParentFragment() instanceof TouTiaoFragment) {
                ((TouTiaoFragment) getParentFragment()).startRecordVideoPage();
            }
        }
    }

    private void startSettingHomeTown() {
        if (!TTConfig.hasLogin()) {
            TTConfig.noUserLoginDo(getActivity());
            return;
        }
        if (TTConfig.userAccount == null) {
            toast("账户异常，请重新登陆。");
        }

        if (TTConfig.userAccount != null && TTConfig.userAccount.getRole() == 1) {
            new TTPromptDialog().setMsg("不可修改家乡地址，如有疑问请联系客服400-602-1199")
                    .setBtnText("关闭")
                    .show(getChildFragmentManager(), "ttPromptDialog");
        } else {
            TTHomeTownSettingActivity.start(getActivity());
        }
    }

    @Override
    public void receiverUpdate(Intent intent) {
//        if (!isVisible) {
//            return;
//        }
        if (intent.getAction().equals(BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS)){
            isRefresh = true;
            isLoadMore = false;
            if (TTConfig.getUserHomeTown() == null) {
                locationTv.setText("未设置");
            } else {
                AddressInfo info = TTConfig.getUserHomeTown();
                String town = info.city + info.town;
                if (TextUtils.isEmpty(town)) {
                    TTConfig.setUserHomeTown(null);
                    town = "未设置";
                }
                locationTv.setText(town);
                setLocationTv.setVisibility(View.GONE);
                townUserLayout.setVisibility(View.VISIBLE);
            }
            commonListProgress.showLoading();
            mBasePresenter.getHotVideoList(false);
            mBasePresenter.getLatelyUserList();
        }else if (intent.getAction().equals(BroadcastAction.ACTION_LOGIN_SUCCESS)) {
            isRefresh = true;
            isLoadMore = false;
            mBasePresenter.getHotVideoList(false);
            mBasePresenter.getLatelyUserList();
        } else if (intent.getAction().equals(TTConstant.UPDATE_HOME_TOWN)) {
            AddressInfo info = TTConfig.getUserHomeTown();
            String homeAddress = info.city + info.town;
            if (TextUtils.isEmpty(homeAddress)) {
                TTConfig.setUserHomeTown(null);
                TTConfig.userAccount.setIsSetAddress(0);
                homeAddress = "未设置";
            }
            locationTv.setText(homeAddress);
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown().townId == 0) {
                setLocationTv.setVisibility(View.VISIBLE);
                townUserLayout.setVisibility(View.GONE);
            } else {
                setLocationTv.setVisibility(View.GONE);
                townUserLayout.setVisibility(View.VISIBLE);
                mBasePresenter.getLatelyUserList();
            }
        } else if (intent.getAction().equals(TTConstant.USER_IS_STATION)) {
            if (TTConfig.userAccount.getRole() == 1) {
                setLocationTv.setVisibility(View.GONE);
            }
        } else if (intent.getAction().equals(BroadcastAction.ACTION_LOGIN_OUT_ACTION)) {
            locationTv.setText("未设置");
            setLocationTv.setVisibility(View.VISIBLE);
            townUserLayout.setVisibility(View.GONE);
            mBasePresenter.getHotVideoList(false);
            if (mUGCListViewAdapter != null)
                mUGCListViewAdapter.removeTop();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        PlayVideoEvent.getInstance().removeListener(this);
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        if (msg.what == TTPlayVideoActivity.TYPE_HOME_TOWN) {
            for (TTVideoInfo ttVideoInfo : mUGCListViewAdapter.getData()) {
                if (ttVideoInfo.getId() == 0) {
                    msg.position++;
                } else {
                    break;
                }
            }
        }
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_ATTENTION_USER:
                if (mUGCListViewAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : mUGCListViewAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId) {
                        ttVideoInfo.setIsFollow(1);
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_UNATTENTION_USER:
                if (mUGCListViewAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : mUGCListViewAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId) {
                        ttVideoInfo.setIsFollow(0);
                    }
                }
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
