package cn.tfb.msshop.ttlibrary.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.support.constraint.ConstraintLayout;
import android.support.v7.widget.PagerSnapHelper;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTViewPhotoAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTViewPhotoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.TTViewPhotoView;
import cn.tfb.msshop.ttlibrary.widget.ControlDrawableTextView;
import cn.tfb.msshop.ttlibrary.widget.MyPagerSnapHelper;
import cn.tfb.msshop.ttlibrary.widget.TTCommentDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTReportDialog;
import cn.tfb.msshop.ttlibrary.widget.TTVideoShareDialog;
import cn.tfb.msshop.ttlibrary.widget.entity.CommentEvent;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public class TTViewPhotoActivity extends TTBaseActivity<TTViewPhotoPresenterImpl> implements TTViewPhotoView {

    private static final String KEY_PHOTO_INFO = "photo_list";
    private static final String KEY_PHOTO_POSITION = "photo_position";
    private static final String KEY_SOURCE_MY_PAGE = "source_my_page";

    private RecyclerView mRecyclerView;
    private ImageView mBackIv;
    private ConstraintLayout mUserLayout;
    private ImageView mPicIv;
    private TextView mTvUserName;
    private TextView mTvHasAttention;
    private ImageView mBtnAttention;
    private ControlDrawableTextView mLocationTv;
    private ConstraintLayout mMenuLayout;
    private ControlDrawableTextView mIvShare;
    private ControlDrawableTextView mIvComment;
    private ControlDrawableTextView mIvLike;
    private TextView mContentTv;
    private TextView mIndicateTv;
    private TTPhotoInfo info = null;
    private TTViewPhotoAdapter mAdapter = new TTViewPhotoAdapter();
    private long lastClickTime;
    private TTMsgDialog delDialog;

    private boolean sourceMyPage;

    private int imgPosition;

    public static void start(Context context, TTPhotoInfo info,boolean sourceMyPage) {
        Intent starter = new Intent(context, TTViewPhotoActivity.class);
        starter.putExtra(KEY_PHOTO_INFO,info);
        starter.putExtra(KEY_SOURCE_MY_PAGE,sourceMyPage);
        context.startActivity(starter);
    }

    public static void start(Context context, TTPhotoInfo info) {
        Intent starter = new Intent(context, TTViewPhotoActivity.class);
        starter.putExtra(KEY_PHOTO_INFO,info);
        context.startActivity(starter);
    }

    public static void start(Context context, TTPhotoInfo info,int position) {
        Intent starter = new Intent(context, TTViewPhotoActivity.class);
        starter.putExtra(KEY_PHOTO_INFO,info);
        starter.putExtra(KEY_PHOTO_POSITION,position);
        context.startActivity(starter);
    }


    @Override
    protected TTViewPhotoPresenterImpl createPresenter() {
        return new TTViewPhotoPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_view_photo_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.setTranslucentBar(this,true,false);
        StatusBarUtil.replaceStatusBarHeight(this,findViewById(R.id.status_bar));
        mRecyclerView = findViewById(R.id.recycler_view);
        mBackIv = findViewById(R.id.back_iv);
        mUserLayout = findViewById(R.id.user_layout);
        mPicIv = findViewById(R.id.pic_iv);
        mTvUserName = findViewById(R.id.tv_userName);
        mTvHasAttention = findViewById(R.id.tv_has_attention);
        mBtnAttention = findViewById(R.id.btn_attention);
        mLocationTv = findViewById(R.id.location_tv);
        mMenuLayout = findViewById(R.id.menu_layout);
        mIvShare = findViewById(R.id.iv_share);
        mIvComment = findViewById(R.id.iv_comment);
        mIvLike = findViewById(R.id.iv_like);
        mContentTv = findViewById(R.id.content_tv);
        mIndicateTv = findViewById(R.id.indicate_tv);

        mBackIv.setOnClickListener(this);
        mPicIv.setOnClickListener(this);
        mIvShare.setOnClickListener(this);
        mIvComment.setOnClickListener(this);
        mIvLike.setOnClickListener(this);
        mContentTv.setOnClickListener(this);
        mLocationTv.setOnClickListener(this);
        mBtnAttention.setOnClickListener(this);
        mTvUserName.setOnClickListener(this);
        mUserLayout.setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        EventBus.getDefault().register(this);
        sourceMyPage = getIntent().getBooleanExtra(KEY_SOURCE_MY_PAGE,false);
        imgPosition = getIntent().getIntExtra(KEY_PHOTO_POSITION,0);
        if (getIntent().hasExtra(KEY_PHOTO_INFO)) {
            info = (TTPhotoInfo) getIntent().getSerializableExtra(KEY_PHOTO_INFO);
        }
        if (info == null || info.getImageUrlList() == null){
            finish();
            return;
        }
        PagerSnapHelper snapHelper = new MyPagerSnapHelper(){
            @Override
            public int findTargetSnapPosition(RecyclerView.LayoutManager layoutManager, int velocityX, int velocityY) {
                int position = super.findTargetSnapPosition(layoutManager, velocityX, velocityY);
                mIndicateTv.setText(String.format(Locale.getDefault(),"%d/%d",mAdapter.getData().size()>position?position+1:mAdapter.getData().size(),mAdapter.getData().size()));
                return position;
            }
        };
        mAdapter.bindToRecyclerView(mRecyclerView);
        RvUtils.with(this)
                .oriention(RvUtils.HORIZONTAL_LIST)
                .isDrawLast(false)
                .dividerColorRes(R.color.transparent)
                .adapter(mAdapter)
                .into(mRecyclerView);
        snapHelper.attachToRecyclerView(mRecyclerView);
        mAdapter.setNewData(info.getImageUrlList());
        mIndicateTv.setText(String.format(Locale.getDefault(),"%1$d/%2$d",1,mAdapter.getData().size()));
        setUserInfo();
        if (info.id != 0 && mBasePresenter!=null){
            mBasePresenter.getPhotoDetails(info.id);
        }
        if (imgPosition>0) {
            mRecyclerView.scrollToPosition(imgPosition);
            mIndicateTv.setText(String.format(Locale.getDefault(),"%1$d/%2$d",imgPosition+1,mAdapter.getData().size()));
        }
    }

    private void setUserInfo(){
        GlideUtils.loadCircle(this,info.userLogo,R.mipmap.tt_icon_base_user_pic,mPicIv);
        mContentTv.setText(info.imagesExplain);
        mBtnAttention.setVisibility((info.isFollow == 1 || String.valueOf(info.userId).equals(TTConfig.getUserId()))?View.GONE:View.VISIBLE);
        mTvUserName.setText(PhoneUtils.format(info.userName));
        mIvComment.setText(info.commentNum == 0 ? "评论" : SPUtils.toNumber(info.commentNum));
        mIvLike.setText(info.likeCount == 0 ? "点赞" : SPUtils.toNumber(info.likeCount));
        mIvLike.setSelected(info.isLike == 1);
        mIvShare.setText( "分享");
        mLocationTv.setText(String.format("%1$s %2$s",info.city,(info.town == null?"":info.town)));
    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.back_iv){
            finish();
        }else if (id == R.id.iv_share){
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            showShareDialog();
        }else if (id == R.id.iv_comment){
            showCommentDialog();
        }else if (id == R.id.iv_like){
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            if (System.currentTimeMillis() - lastClickTime > 1000) {
                lastClickTime = System.currentTimeMillis();
                mBasePresenter.setLike(info.id, info.isLike == 1?"2":"1");
            }
        }else if (id == R.id.btn_attention){
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            if (info.setPrivacy == 1) {
                toast(getString(R.string.user_turned_on_privacy_settings));
            }else {
                mBasePresenter.attentionUser(info.userId);
            }
        }else if (id == R.id.pic_iv){
            if (TTConfig.hasLogin() && String.valueOf(info.userId).equals(TTConfig.getUserId())){
                MyPageActivity.intentStart(this);
            }else {
                if (info.setPrivacy == 0) {
//                    PTTPlayVideoPageDataBean<PUserBean> bean = new PTTPlayVideoPageDataBean<>(info,15);
//                    bean.Detail_Info = new PUserBean(info.getUserId()+"");
//                    SensorsUtils.track(bean);
                    OtherPageActivity.intentStart(this, info.userId,OtherPageActivity.SOURCE_VIDEO_PAGE);
                }else{
                    toast(getString(R.string.user_turned_on_privacy_settings));
                }
            }
        }else if (id == R.id.location_tv){

            TTVideoInfo videoInfo = new TTVideoInfo();
            videoInfo.setLatitude(info.latitude);
            videoInfo.setLongitude(info.longitude);
            videoInfo.setProvince(info.province);
            videoInfo.setCity(info.city);
            videoInfo.setTown(info.town);
            videoInfo.setCounty(info.county);
            videoInfo.setStreetId(info.streetId);
            MapVideoActivity2.start(mActivity,videoInfo);
        }
    }

    private void showCommentDialog(){
        TTCommentDialog dialog = new TTCommentDialog();
        dialog.show(getSupportFragmentManager(),info,0);
    }


    private void showShareDialog(){
        TTVideoShareDialog<TTPhotoInfo> shareDialog = new TTVideoShareDialog<>();
        shareDialog.setOnShareMenuClickListener(new TTVideoShareDialog.OnShareMenuClick<TTPhotoInfo>() {
            @Override
            public void onClickDownload(int type, TTPhotoInfo info) {

            }

            @Override
            public void onClickReport(int type, TTPhotoInfo info) {
                new TTReportDialog<TTPhotoInfo>().show(getSupportFragmentManager(),info);
            }

            @Override
            public void onClickNoInterest(int type, TTPhotoInfo info) {

            }

            @Override
            public void onClickDeleter(int type, TTPhotoInfo info) {
                showDelDialog();
            }
        });
        shareDialog.show(getSupportFragmentManager(),info,info.userId == TTConfig.getUserIdInt() && sourceMyPage);
    }


    private void showDelDialog(){
        delDialog = new TTMsgDialog().setMsg("确定删除本条图片动态吗？").setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                delDialog.dismiss();
                if (mBasePresenter!=null)
                    mBasePresenter.delPhoto(info.id);
            }
        });
        delDialog.show(getSupportFragmentManager(), "delDialog");
    }


    @Override
    public void onGetPhotoDetailsSuccess(TTPhotoInfo info) {
        if (info!=null) {
            this.info = info;
            setUserInfo();
        }
    }

    @Override
    public void attentionSuccess() {
        mBtnAttention.setImageResource(R.drawable.tt_icon_player_has_attention);
        mBtnAttention.postDelayed(new Runnable() {
            @Override
            public void run() {
                //                imageView.setVisibility(View.GONE);
                ValueAnimator animator =  ValueAnimator.ofFloat(1,0).setDuration(100);
                animator.setInterpolator(new DecelerateInterpolator());
                animator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        mBtnAttention.setVisibility(View.GONE);
                    }
                });
                animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        float val = (Float) animation.getAnimatedValue();
                        mBtnAttention.setAlpha(val);
                    }
                });
                animator.start();
            }
        },1000);
        info.isFollow = 1;
    }

    @Override
    public void setLikeSuccess() {
        if (info.isLike == 1) {
            info.isLike = 0;
            info.likeCount--;
        }else{
            info.isLike = 1;
            info.likeCount++;
        }
        mIvLike.setSelected(info.isLike == 1);
        mIvLike.setText(info.likeCount == 0 ? "点赞" : SPUtils.toNumber(info.likeCount));
    }

    @Override
    public void delPhotoSuccess() {
        //删除成功
        toast("删除成功");
        info.isDel = 1;
        EventBus.getDefault().post(info);
        finish();
    }


    @Subscribe
    public void onEvent(CommentEvent event) {
        if (event.businessType!=1) return;
        if (event.type == CommentEvent.TYPE_GET_NUM) {
            if (info.id== event.videoId) {
               info.commentNum = event.commentNum;
               mIvComment.setText(info.commentNum == 0 ? "评论" : SPUtils.toNumber(info.commentNum));
            }
        } else if (event.type == CommentEvent.TYPE_ADD_COMMENT) {
            if (info.id== event.videoId) {
                info.commentNum++;
                mIvComment.setText(info.commentNum == 0 ? "评论" : SPUtils.toNumber(info.commentNum));
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        EventBus.getDefault().unregister(this);
    }
}
