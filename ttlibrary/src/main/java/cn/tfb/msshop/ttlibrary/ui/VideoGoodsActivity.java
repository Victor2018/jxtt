package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Rect;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.lcodecore.tkrefreshlayout.footer.LoadingView;
import com.mvp.base.activity.BaseActivity;
import com.previewlibrary.GPreview;
import com.previewlibrary.GPreviewDialog;
import com.previewlibrary.enitity.ThumbViewInfo;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsItemInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMyMsgPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTMyMsgView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;

/**
 * @author XiangBill
 * @date 2019-9-24
 * @description 视频带货
 * @params
 */

public class VideoGoodsActivity extends BaseActivity<TTMyMsgPresenterImpl> implements ITTMyMsgView {

    private static final int SELECT_PIC_RESULT_CODE = 0x89;
    private ImageView ivBack;
    private RecyclerView recycleView;
    private TextView tvGotoPublish;
    private TextView tvGotoApprove;
    private TextView tvGotoScreenshot;
    private TextView tvApplyFor;
    private TextView tvPublishSum;
    private TextView vPublishSuccessSum;
    private boolean isSubmit;
    private VideoGoodsAdapter videoGoodsAdapter;
    private VideoGoodsInfo videoGoodsInfo;
    private List<VideoGoodsItemInfo> arrayList;
    private LoadingDialog loadingDialog;

    public static void start(Activity context) {
        Intent starter = new Intent(context, VideoGoodsActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected TTMyMsgPresenterImpl createPresenter() {
        return new TTMyMsgPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_video_goods;
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        TTVideoActUtils.addTTActivity(this);
        loadingDialog = new LoadingDialog(this);
        ivBack = findViewById(R.id.iv_videoGoodsBack);
        recycleView = findViewById(R.id.recycleView_videoGoods);
        tvGotoPublish = findViewById(R.id.tv_videoGoods_gotoPublish);
        tvGotoApprove = findViewById(R.id.tv_videoGoods_gotoApprove);
        tvGotoScreenshot = findViewById(R.id.tv_videoGoods_gotoScreenshot);
        tvApplyFor = findViewById(R.id.tv_videoGoods_applyFor);
        tvPublishSum = findViewById(R.id.tv_videoGoods_publishSum);
        vPublishSuccessSum = findViewById(R.id.tv_videoGoods_publishSuccessSum);
        videoGoodsAdapter = new VideoGoodsAdapter();
        videoGoodsAdapter.bindToRecyclerView(recycleView);
        videoGoodsAdapter.setEnableLoadMore(false);
        RvUtils.with(mActivity).gridLayout(3).adapter(videoGoodsAdapter).into(recycleView);
//        refreshCheck();
    }

    /**
     * 刷新认证状态
     */
    private void refreshCheck() {
        if (TTConfig.userAccount != null) {
            if (TTConfig.userAccount.getIscheck() == 1) {
//                tvGotoApprove.setText("已认证");
                setGotoTvStyle(1, tvGotoApprove);
            } else if (TTConfig.userAccount.getIscheck() == 2) {
                tvGotoApprove.setText("审核中");
                tvGotoApprove.setEnabled(false);
                tvGotoApprove.setBackgroundResource(R.drawable.shape_gray_video_goods);
                tvGotoApprove.setTextAppearance(this, R.style.videoGoods_tv_goto_finish);
                setGotoTvStyle(1, tvGotoApprove);
            } else if (TTConfig.userAccount.getIscheck() == 3) {
                tvGotoApprove.setText("审核不通过");
                tvGotoApprove.setEnabled(false);
                tvGotoApprove.setBackgroundResource(R.drawable.shape_gray_video_goods);
                tvGotoApprove.setTextAppearance(this, R.style.videoGoods_tv_goto_finish);
            } else {
//                tvGotoApprove.setText("去认证");
                setGotoTvStyle(0, tvGotoApprove);
            }
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.getVideoGoodsData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mBasePresenter.checkBlacklist();
    }

    @Override
    protected void registerListener() {
        ivBack.setOnClickListener(this);
        tvApplyFor.setOnClickListener(this);
        tvGotoPublish.setOnClickListener(this);
        tvGotoApprove.setOnClickListener(this);
        tvGotoScreenshot.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_videoGoodsBack) {
            onBackPressed();
        } else if (viewId == R.id.tv_videoGoods_applyFor) {
            if (TTConfig.userAccount.getRole() == -1) {
                ToastUtils.showShort(this,"请先报名预备村文件代表再申请带货权益");
                return;
            }
            loadingDialog.setMessage("上传中...");
            loadingDialog.show();
            mBasePresenter.uploadGoodsDataImg(arrayList);
        } else if (viewId == R.id.tv_videoGoods_gotoPublish) {
            TTVideoRecodeManage.getInstance().startRecordVideoPage(this, getSupportFragmentManager());
        } else if (viewId == R.id.tv_videoGoods_gotoApprove) {
            TTConfig.goRealName(this);
        } else if (viewId == R.id.tv_videoGoods_gotoScreenshot) {
            if (arrayList == null) return;
            if (arrayList.size() < 10) {
                gotoPicSelect();
            }
        }
    }

    @Override
    public void modifyUserNickname() {

    }

    @Override
    public void modifyUserHead(String headUrl) {

    }

    @Override
    public void getVideoGoodsData(VideoGoodsInfo videoGoodsInfo) {
        if (videoGoodsInfo != null) {
            this.videoGoodsInfo = videoGoodsInfo;
            tvPublishSum.setText("≥" + videoGoodsInfo.getVideoCount() + "个(审核通过的视频)");
            vPublishSuccessSum.setText("(" + videoGoodsInfo.getExamineVideoCount() + "/" + videoGoodsInfo.getVideoCount() + ")");
            setGotoTvStyle(videoGoodsInfo.getVideoStatus(), tvGotoPublish);
            setGotoTvStyle(videoGoodsInfo.getAutheStatus(), tvGotoApprove);
            setGotoTvStyle(videoGoodsInfo.getPiclsStatus(), tvGotoScreenshot);
            arrayList = videoGoodsInfo.getPicls();
            if (arrayList == null || arrayList.isEmpty()) {
                arrayList = new ArrayList<>();
                arrayList.add(new VideoGoodsItemInfo("", true));
            } else {
                setGotoTvStyle(1, tvGotoScreenshot);
            }
            if (videoGoodsInfo.getApplyStatus() == 0) {
                tvApplyFor.setText("审核中，预计2个工作日出审核结果");
                tvApplyFor.setEnabled(false);
                tvApplyFor.setBackgroundResource(0);
            } else if (videoGoodsInfo.getApplyStatus() == 1) {
                tvApplyFor.setText("审核通过");
                tvApplyFor.setEnabled(false);
                tvApplyFor.setBackgroundResource(0);
//            } else if (videoGoodsInfo.getApplyStatus() == 2) {
//                tvApplyFor.setText("审核未通过");
//                tvApplyFor.setEnabled(false);
//                tvApplyFor.setBackgroundResource(0);
            } else {
                tvApplyFor.setText("立即申请");
                tvApplyFor.setEnabled(false);
                tvApplyFor.setBackgroundResource(R.drawable.tt_bg_video_apply_gray);
            }
            videoGoodsAdapter.setNewData(arrayList);
        }
    }

    @Override
    public void checkBlackList() {
        refreshCheck();
    }

    @Override
    public void getVideoGoodsDataApply() {
        try {
            isSubmit = true;
            loadingDialog.dismiss();
            tvApplyFor.setText("审核中，预计2个工作日出审核结果");
            tvApplyFor.setBackgroundResource(0);
            setGotoTvStyle(1, tvGotoPublish);
            setGotoTvStyle(1, tvGotoApprove);
            setGotoTvStyle(1, tvGotoScreenshot);
            arrayList.remove(arrayList.size() - 1);
            videoGoodsAdapter.notifyDataSetChanged();
//            videoGoodsAdapter.notifyItemRemoved(arrayList.size() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void upLoadCancel() {

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    private void setGotoTvStyle(int status, TextView tv) {
        if (status == 0) {
            tv.setEnabled(true);
            tv.setBackgroundResource(R.drawable.shape_orange_video_goods);
            tv.setTextAppearance(this, R.style.videoGoods_tv_goto);
            if (tv == tvGotoScreenshot || tv == tvGotoPublish) {
                tv.setText("去完成");
            } else {
                tv.setText("去认证");
            }
        } else {
            tv.setEnabled(false);
            tv.setBackgroundResource(R.drawable.shape_gray_video_goods);
            tv.setTextAppearance(this, R.style.videoGoods_tv_goto_finish);
            if (tv == tvGotoScreenshot || tv == tvGotoPublish) {
                tv.setText("已完成");
            } else {
                tv.setText("已认证");
            }
        }
    }

    private void gotoPicSelect() {
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @SuppressLint("MissingPermission")
                    @Override
                    public void onGranted() {
                        Log.e("permission", "授予了权限:");
                        MyPageSelectPicActivity.intentStart(VideoGoodsActivity.this, false,
                                9 - (arrayList.size() - 1), SELECT_PIC_RESULT_CODE);
                    }

                    @Override
                    public void onDenied() {
                        toast("查看相册需要读取权限，请给予权限");
                    }
                }).request();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == SELECT_PIC_RESULT_CODE) {//背景图
                ArrayList<String> picPaths = data.getStringArrayListExtra(MyPageSelectPicActivity.SELECT_PIC_KEY);
                if (picPaths == null) return;
                for (int i = 0; i < picPaths.size(); i++) {
                    arrayList.add(0, new VideoGoodsItemInfo(picPaths.get(i), false));
                }
                videoGoodsAdapter.notifyDataSetChanged();
                if (videoGoodsInfo != null) {
                    if (videoGoodsInfo.getAutheStatus() == 1 && videoGoodsInfo.getVideoStatus() == 1 && arrayList.size() > 3) {
                        tvApplyFor.setEnabled(true);
                        tvApplyFor.setBackgroundResource(R.drawable.tt_bg_video_apply_orange);
                    } else {
                        tvApplyFor.setEnabled(false);
                        tvApplyFor.setBackgroundResource(R.drawable.tt_bg_video_apply_gray);
                    }
                }
                if (arrayList.size() >= 4) {
                    setGotoTvStyle(1, tvGotoScreenshot);
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    private class VideoGoodsAdapter extends BaseQuickAdapter<VideoGoodsItemInfo, BaseViewHolder> {

        VideoGoodsAdapter() {
            super(R.layout.act_video_goods_item);
            setOnItemChildClickListener(new OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
//                    GPreviewDialog gPreviewDialog = new GPreviewDialog();
                    ArrayList<ThumbViewInfo> thumbList = new ArrayList<>();
                    int dataSize = 0;
                    // 不等空的時候代表查出來是有数据的，所以不需要减去默认添加的
                    if (videoGoodsInfo != null && videoGoodsInfo.getPicls() != null && !videoGoodsInfo.getPicls().isEmpty()) {
                        dataSize = getData().size();
                    } else {
                        dataSize = getData().size() - 1;
                    }
                    for (int i = 0; i < dataSize; i++) {
                        View imgView = adapter.getViewByPosition(i, R.id.iv_videoGoods_item);
                        Rect rect = new Rect();
                        if (imgView != null) {
                            int[] viewLocation = new int[2];
                            imgView.getLocationOnScreen(viewLocation);
                            rect = new Rect(viewLocation[0], viewLocation[1], viewLocation[0] + imgView.getWidth(),
                                    viewLocation[1] + imgView.getHeight());
                        }
                        thumbList.add(new ThumbViewInfo(arrayList.get(i).getPicUrl(), R.mipmap.ic_default_img, rect));
                    }
                    new GPreview.Build(VideoGoodsActivity.this)
                            .imgList(thumbList)
                            .index(position)
                            .build().show();
//                    gPreviewDialog.setList(thumbList);
//                    gPreviewDialog.setPosition(position);
//                    gPreviewDialog.show(getSupportFragmentManager(), "videoGoods");
                }
            });
        }

        @Override
        protected void convert(final BaseViewHolder helper, VideoGoodsItemInfo item) {
            ImageView ivDelete = helper.getView(R.id.iv_videoGoods_delete);
            ImageView ivAdd = helper.getView(R.id.iv_videoGoods_itemAdd);
            RelativeLayout rlItem = helper.getView(R.id.rl_videoGoods_item);
            boolean isShowDelete = videoGoodsInfo != null && videoGoodsInfo.getPicls() != null && !videoGoodsInfo.getPicls().isEmpty();
            if (isSubmit || isShowDelete) {
                rlItem.setVisibility(View.VISIBLE);
                ivDelete.setVisibility(View.GONE);
                ivAdd.setVisibility(View.GONE);
            } else {
                if (item.isAdd()) {
                    if (arrayList.size() == 10) {
                        ivAdd.setVisibility(View.GONE);
                    } else {
                        ivAdd.setVisibility(View.VISIBLE);
                        rlItem.setVisibility(View.GONE);
                        ivAdd.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                gotoPicSelect();
                            }
                        });
                    }
                } else {
                    ivAdd.setVisibility(View.GONE);
                    rlItem.setVisibility(View.VISIBLE);
                }
            }
            GlideUtils.load(mContext, item.getPicUrl(), R.mipmap.ic_default_img, (ImageView) helper.getView(R.id.iv_videoGoods_item));
            ivDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    arrayList.remove(helper.getAdapterPosition());
                    videoGoodsAdapter.notifyDataSetChanged();
                    if (arrayList.size() < 4) {
                        tvApplyFor.setEnabled(false);
                        tvApplyFor.setBackgroundResource(R.drawable.tt_bg_video_apply_gray);
                        setGotoTvStyle(0, tvGotoScreenshot);
                    }
//                        videoGoodsAdapter.notifyItemRemoved(helper.getAdapterPosition());
                }
            });
            helper.addOnClickListener(R.id.iv_videoGoods_item);
        }
    }
}
