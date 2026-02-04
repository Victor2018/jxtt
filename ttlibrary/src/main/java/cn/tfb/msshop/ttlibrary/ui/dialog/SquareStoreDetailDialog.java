package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.support.constraint.ConstraintLayout;
import android.support.design.widget.CoordinatorLayout;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.loadmore.LoadMoreView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTHomeTownDynamicAdapter;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.ShopLableInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTStoreDetailPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.ShopCheckInRecordingAct;
import cn.tfb.msshop.ttlibrary.ui.TTViewPhotoActivity;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.view.ITTStoreDetailView;
import cn.tfb.msshop.ttlibrary.widget.BaseDialog;
import cn.tfb.msshop.ttlibrary.widget.FlowLayout;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.StatusLayout;
import cn.tfb.msshop.ttlibrary.widget.behavior.BottomSheetBehavior;
import cn.tfb.msshop.ttlibrary.widget.behavior.TTStoreDetailTitleBarBehavior;
import cn.tfb.msshop.ttlibrary.widget.behavior.TTStoreDetailTopBehavior;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedConstraintLayout;
import cn.tfb.msshop.ttlibrary.widget.nested.NestedBottomSheetLayout;

public class SquareStoreDetailDialog extends BaseDialog implements ITTStoreDetailView,View.OnClickListener {

    private static final String TAG = "SquareStoreDetailDialog";

    private ImageView mStorePhotoBgIv;
    private RoundRectImageView mStorePhotoIv;
    private ImageView mInStoreIv;
    private ImageView mImIv;
    private ImageView mCouponLabelIv;
    private TextView mSignTv;
    private LinearLayout mSignLl;
    private TextView mDiscountsTv;
    private TextView mShopName2Tv;
    private ImageView mCard2Iv;
    private LinearLayout mDialogShopName2Ll;
    private ImageView mEditShopInfoIv;
    private TextView mShopExplain2Tv;
    private TextView mExplainTv;
    private TextView mExplainSupTv;
    private LinearLayout mExplainLl;
    private TextView mShopNameTv;
    private ImageView mCardIv;
    private LinearLayout mDialogShopNameLl;
    private TextView mShopUserNameTv;
    private TextView mUserNameTv;
    private TextView mShopUserPhoneTv;
    private TextView mUserPhoneTv;
    private TextView mMainPubTv;
    private TextView mMainScopeTv;
    private TextView mStoreAddressTv;
    private FlowLayout mLabelFl;
    private ImageView mNavigationStoreIv;
    private ImageView mCallPhoneIv;
    private TextView mShopExplainTv;
    private ConstraintLayout mSmallLayoutCl;
    private TextView mTitle1;
    private TextView mDiscountsTitleTv;
    private TextView mDiscounts2Tv;
    private LinearLayout mSign2Ll;
    private TextView mExplain2Tv;
    private TextView mExplainSup2Tv;
    private ImageView mSign2Tv;
    private TextView mSignHistoryTv;
    private ConstraintLayout mDiscountsCl;
    private TextView mLookStoreLicenseTv;
    private TextView mDynamicTitleTv;
    private RecyclerView mDynamicRv;
    private ImageView mVipIv,mVipShadeIv;
    private TextView mTitleTv;

    private View mBarStatus;
    private ImageView mBackIv;
    private ImageView mShareIv;
    private LinearLayout mBarLayoutTitle;
    private LinearLayout mLlEditShopName;

    private NestedConstraintLayout mNdllLayout1;

    private ShopDetailData shopData;

    private BottomSheetBehavior<NestedBottomSheetLayout> behavior;

    private boolean smallLayout;

    private TTStoreDetailPresenterImpl mPresenter;

    private int shopType;
    private String shopId;


    private boolean hasDiscounts = false;
    private boolean hasDiscountsExplain;
    private LinearLayout mTopLl;
    private TTHomeTownDynamicAdapter mAdapter;
    private TTStoreDetailTitleBarBehavior<LinearLayout> titleBehavior;
    private BottomSheetBehavior.BottomSheetCallback bottomSheetCallback;
    private NestedBottomSheetLayout mNsvConstance;
    private TTStoreDetailTopBehavior<LinearLayout> topBehaviore;
    private LoadMoreView mLoadMoreView;

    public SquareStoreDetailDialog() {
        super(R.style.SquareStoreDetailDialogStyle);
    }

    @Override
    protected int bindDialogLayout() {
        return R.layout.square_dialog_store_detail_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_ALL;
    }

    @Override
    protected void initSet(View view) {
        setTranslucentStatus(false);
        mBarStatus = (View) view.findViewById(R.id.status_bar);
        StatusBarUtil.replaceStatusBarHeight(getActivity(),mBarStatus);
        mStorePhotoBgIv = (ImageView) view.findViewById(R.id.iv_store_photo_bg);
        mStorePhotoIv = (RoundRectImageView) view.findViewById(R.id.iv_store_photo);
        mInStoreIv = (ImageView) view.findViewById(R.id.iv_in_store);
        mInStoreIv.setOnClickListener(this);
        mImIv = (ImageView) view.findViewById(R.id.iv_im);
        mImIv.setOnClickListener(this);
        mCouponLabelIv = (ImageView) view.findViewById(R.id.iv_coupon_label);
        mSignTv = (TextView) view.findViewById(R.id.tv_sign);
        mSignTv.setOnClickListener(this);
        mSignLl = (LinearLayout) view.findViewById(R.id.ll_sign);
        mSignLl.setOnClickListener(this);
        mDiscountsTv = (TextView) view.findViewById(R.id.tv_discounts);
        mShopName2Tv = (TextView) view.findViewById(R.id.tv_shop_name2);
        mCard2Iv = (ImageView) view.findViewById(R.id.iv_card2);
        mCard2Iv.setOnClickListener(this);
        mDialogShopName2Ll = (LinearLayout) view.findViewById(R.id.ll_dialog_shop_name2);
        mEditShopInfoIv = (ImageView) view.findViewById(R.id.iv_edit_shop_info);
        mShopExplain2Tv = (TextView) view.findViewById(R.id.tv_shop_explain2);
        mExplainTv = (TextView) view.findViewById(R.id.tv_explain);
        mExplainSupTv = (TextView) view.findViewById(R.id.tv_explain_sup);
        mExplainLl = (LinearLayout) view.findViewById(R.id.ll_explain);
        mShopNameTv = (TextView) view.findViewById(R.id.tv_shop_name);
        mCardIv = (ImageView) view.findViewById(R.id.iv_card);
        mCardIv.setOnClickListener(this);
        mDialogShopNameLl = (LinearLayout) view.findViewById(R.id.ll_dialog_shop_name);
        mShopUserNameTv = (TextView) view.findViewById(R.id.tv_shop_user_name);
        mUserNameTv = (TextView) view.findViewById(R.id.tv_user_name);
        mShopUserPhoneTv = (TextView) view.findViewById(R.id.tv_shop_user_phone);
        mUserPhoneTv = (TextView) view.findViewById(R.id.tv_user_phone);
        mMainPubTv = (TextView) view.findViewById(R.id.tv_main_pub);
        mMainScopeTv = (TextView) view.findViewById(R.id.tv_main_scope);
        mStoreAddressTv = (TextView) view.findViewById(R.id.tv_store_address);
        mLabelFl = (FlowLayout) view.findViewById(R.id.fl_label);
        mNavigationStoreIv = (ImageView) view.findViewById(R.id.iv_navigation_store);
        mNavigationStoreIv.setOnClickListener(this);
        mCallPhoneIv = (ImageView) view.findViewById(R.id.iv_call_phone);
        mCallPhoneIv.setOnClickListener(this);
        mShopExplainTv = (TextView) view.findViewById(R.id.tv_shop_explain);
        mSmallLayoutCl = (ConstraintLayout) view.findViewById(R.id.cl_small_layout);
        mTitle1 = (TextView) view.findViewById(R.id.title1);
        mDiscountsTitleTv = (TextView) view.findViewById(R.id.tv_discounts_title);
        mDiscounts2Tv = (TextView) view.findViewById(R.id.tv_discounts2);
        mSign2Ll = (LinearLayout) view.findViewById(R.id.ll_sign2);
        mExplain2Tv = (TextView) view.findViewById(R.id.tv_explain2);
        mExplainSup2Tv = (TextView) view.findViewById(R.id.tv_explain_sup2);
        mSign2Tv = (ImageView) view.findViewById(R.id.tv_sign2);
        mSign2Tv.setOnClickListener(this);
        mSignHistoryTv = (TextView) view.findViewById(R.id.tv_sign_history);
        mSignHistoryTv.setOnClickListener(this);
        mDiscountsCl = (ConstraintLayout) view.findViewById(R.id.cl_discounts);
        mLookStoreLicenseTv = (TextView) view.findViewById(R.id.tv_look_store_license);
        mDynamicTitleTv = (TextView) view.findViewById(R.id.tv_dynamic_title);
        mDynamicRv = (RecyclerView) view.findViewById(R.id.rv_dynamic);
            mBackIv = (ImageView) view.findViewById(R.id.iv_back);
            mBackIv.setOnClickListener(this);
            mShareIv = (ImageView) view.findViewById(R.id.iv_share);
            mShareIv.setOnClickListener(this);
            mBarLayoutTitle = (LinearLayout) view.findViewById(R.id.title_bar_layout);
        mNsvConstance = view.findViewById(R.id.nsv_constance);
        mLlEditShopName = view.findViewById(R.id.ll_edit_shop_layout);
        mTitleTv = view.findViewById(R.id.tv_title);
        showDialog(true);
        smallLayout = true;

        bottomSheetCallback = new BottomSheetBehavior.BottomSheetCallback() {

            @Override
            public void onStateChanged(View view, int i) {
                Log.e("bottomSheet", "状态改变：" + i);
                if (i == BottomSheetBehavior.STATE_EXPANDED) {
                    smallLayout = false;
                } else if (i == BottomSheetBehavior.STATE_COLLAPSED) {
                    smallLayout = true;
                }
            }

            @Override
            public void onSlide(View view, float v) {
                Log.e("bottomSheet", "滑动中，百分比：" + v);
                showDialog(v == 0);
            }
        };

        mBarLayoutTitle.measure(View.MeasureSpec.makeMeasureSpec(ScreenUtil.getScreenWidth(), View.MeasureSpec.EXACTLY)
                , View.MeasureSpec.makeMeasureSpec(ScreenUtil.getScreenHeight(), View.MeasureSpec.AT_MOST));

        CoordinatorLayout.LayoutParams lp = (CoordinatorLayout.LayoutParams) mNsvConstance.getLayoutParams();
        lp.topMargin = (int) (mBarLayoutTitle.getMeasuredHeight());
        mNsvConstance.setLayoutParams(lp);

        behavior = BottomSheetBehavior.from(mNsvConstance);
        if (behavior != null) {
            behavior.setHideable(false);
            behavior.setBottomSheetCallback(bottomSheetCallback);
            behavior.setSkipCollapsed(true);
            behavior.setTopOffset((int) getContext().getResources().getDimension(R.dimen.dp_236));
            mSmallLayoutCl.measure(View.MeasureSpec.makeMeasureSpec(ScreenUtil.getScreenWidth(), View.MeasureSpec.EXACTLY)
                    , View.MeasureSpec.makeMeasureSpec(ScreenUtil.getScreenHeight(), View.MeasureSpec.UNSPECIFIED));
            behavior.setPeekHeight(mSmallLayoutCl.getMeasuredHeight());
        }
        mTopLl = view.findViewById(R.id.ll_top);
        topBehaviore = TTStoreDetailTopBehavior.from(mTopLl);
        if (topBehaviore!=null) {
            topBehaviore.setOnTopShowListener(new TTStoreDetailTopBehavior.OnTopShowListener() {
                @Override
                public void onTopShow(boolean show) {
                    setTranslucentStatus(show);
                }
            });
        }

        mAdapter = new TTHomeTownDynamicAdapter();
        mAdapter.bindToRecyclerView(mDynamicRv);
        mLoadMoreView = new LoadMoreView() {
            @Override
            public int getLayoutId() {
                return R.layout.tt_shop_window_product_load_more_layout;
            }

            @Override
            protected int getLoadingViewId() {
                return R.id.load_more_loading_view;
            }

            @Override
            protected int getLoadFailViewId() {
                return R.id.load_more_load_fail_view;
            }

            @Override
            protected int getLoadEndViewId() {
                return R.id.load_more_load_end_view;
            }
        };
        RvUtils.with(getContext()).adapter(mAdapter).into(mDynamicRv);

        mAdapter.setOnImageItemClickListener(new TTHomeTownDynamicAdapter.OnImageItemClickListener() {
            @Override
            public void onClickImage(TTTownDynamicInfo item, int imagePosition) {
                startViewPhoto(item,imagePosition);
            }
        });

        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mPresenter.getCircleDynamicList(shopData.userId,true);
            }
        },mDynamicRv);

        mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int id = view.getId();
                TTTownDynamicInfo info = mAdapter.getData().get(position);
                if (id == R.id.tv_nike_name || id == R.id.iv_pic){
                    if (TTConfig.hasLogin() && String.valueOf(info.userId).equals(TTConfig.getUserId())) {
                        MyPageActivity.intentStart(getActivity());
                    } else {
                        if (info.setPrivacy == 0) {
                            OtherPageActivity.intentStart(getActivity(), info.userId, OtherPageActivity.SOURCE_VIDEO_PAGE);
                        } else {
                            PromptHelper.showToast(getContext(),getString(R.string.user_turned_on_privacy_settings));
                        }
                    }
                }else if (id == R.id.tv_context || id == R.id.iv_thumb){
                    if (info.resourceType == 0){
                        startPlayVideo(info);
                    }else if (info.resourceType == 1){
                        startViewPhoto(info,0);
                    }
                }
            }
        });


        mPresenter = new TTStoreDetailPresenterImpl(this);
        mPresenter.getStoreDetail(shopId,shopType);
    }

    private void setStoreData(ShopDetailData data){
        mPresenter.getCircleDynamicList(data.userId,false);
        LogUtils.eTag("bottomSheet","高度:"+mSmallLayoutCl.getHeight());
        if (data.dataType == 1){
            if (data.infocompleted && data.squareLightFlg == 1 && data.hasDiscount == 1){
                hasDiscounts = true;
            }else{
                hasDiscounts = false;
            }
            mLookStoreLicenseTv.setVisibility(data.isQualifications == 1?View.VISIBLE:View.GONE);
        }else{
            hasDiscounts = data.hasDiscount == 1;
            mLookStoreLicenseTv.setVisibility(View.GONE);
        }

        if (hasDiscounts){
            mSignLl.setVisibility(View.VISIBLE);
            mDiscountsTv.setVisibility(View.VISIBLE);
            if (!TextUtils.isEmpty(data.discountDesc)){
                hasDiscountsExplain = true;
                mExplainLl.setVisibility(View.VISIBLE);
                mExplain2Tv.setVisibility(View.VISIBLE);
                mExplainSup2Tv.setVisibility(View.VISIBLE);
                mExplainTv.setText(data.discountDesc);
                mExplain2Tv.setText(data.discountDesc);
            }else{
                mExplainLl.setVisibility(View.GONE);
                mExplain2Tv.setVisibility(View.GONE);
                mExplainSup2Tv.setVisibility(View.GONE);
            }

            //资料完整
            String discount = "";
            if (data.cutdownType == 1){
                DecimalFormat df = new DecimalFormat("0.#");
                discount = String.format(Locale.getDefault(),"立享%s折",df.format(data.discountValue));
            }else if (data.cutdownType == 2){
                DecimalFormat df = new DecimalFormat("0.##");
                discount = String.format(Locale.getDefault(),"立减%s元",df.format(data.cutdownAmt));
            }
            mDiscountsTv.setText(discount);
            mDiscounts2Tv.setText(discount);

            mDiscountsCl.setVisibility(View.VISIBLE);
            mTitle1.setVisibility(View.VISIBLE);

            if (data.clockTimesToday>0){

//                mVipIv.setVisibility(View.VISIBLE);
//                mVipShadeIv.setVisibility(View.VISIBLE);
                mSign2Tv.setSelected(true);
            }else{
//                mVipIv.setVisibility(View.GONE);
//                mVipShadeIv.setVisibility(View.GONE);
                mSign2Tv.setSelected(false);
            }

        }else{
            mSignLl.setVisibility(View.GONE);
            mDiscountsTv.setVisibility(View.GONE);
            mExplainLl.setVisibility(View.GONE);
            mDiscountsCl.setVisibility(View.GONE);
            mTitle1.setVisibility(View.GONE);
//            mVipIv.setVisibility(View.GONE);
//            mVipShadeIv.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(data.shopDescribe)){
            mShopExplainTv.setVisibility(View.VISIBLE);
            mShopExplainTv.setText(data.shopDescribe);
            mShopExplain2Tv.setText(data.shopDescribe);
            mTitleTv.setText(data.shopDescribe);
        }else{
            mShopExplainTv.setVisibility(View.GONE);
        }

        mInStoreIv.setVisibility(data.giftShopId > 0 ? View.VISIBLE : View.GONE);
        mUserNameTv.setText(data.userName);
        mUserPhoneTv.setText(data.businessPhoneNo);


        String avatarUrl = data.shopPhoto;
        if (TextUtils.isEmpty(avatarUrl)) {
            avatarUrl = data.giftShopLogUrl;
        }
        Glide.with(getContext()).load(avatarUrl).placeholder(R.mipmap.tt_img_square_distribution)
                .diskCacheStrategy(DiskCacheStrategy.ALL).override(400,400).centerCrop()
                .into(mStorePhotoIv);
        Glide.with(getContext()).load(avatarUrl).placeholder(R.mipmap.square_store_head_img)
                .diskCacheStrategy(DiskCacheStrategy.ALL).override(1080,1080).centerCrop()
                .into(mStorePhotoBgIv);

        String shopName = data.shopName;
        if (!TextUtils.isEmpty(shopName)) {
            if (shopName.length() > 13) {
                shopName = shopName.substring(0,12) + "...";
            }
        }
        mShopNameTv.setText(shopName);
        mShopName2Tv.setText(shopName);
        mTitleTv.setText(shopName);

        SpanUtils sp = new SpanUtils()
                .append("门店地址:").setForegroundColor(ContextCompat.getColor(getContext(), R.color.color_585858))
                .append("\t")
                .append(data.shopAddress).append(data.distance > 1000 ? String.format(Locale.getDefault()
                        , " (距离%d公里)", data.distance / 1000)
                        : String.format(Locale.getDefault()," (距离%d米)", data.distance));
        mStoreAddressTv.setText(sp.create());

        mMainScopeTv.setText(data.mainScope);

        if (data.getUserIInfoRes != null) {
            mImIv.setVisibility(View.VISIBLE);
            if (data.getUserIInfoRes.imType == 1) {
                mImIv.setImageResource(R.mipmap.ic_add_friend);
            } else if (data.getUserIInfoRes.imType == 2) {
                mImIv.setImageResource(R.mipmap.ic_private_letter);
            } else if (data.getUserIInfoRes.imType == 3) {
                mImIv.setImageResource(R.mipmap.ic_private_letter);
            } else if (data.imType == 4) {
                mImIv.setImageResource(R.mipmap.ic_pending);
            }
            if (data.getUserIInfoRes.headlineHomeAddress != null) {
                mCardIv.setVisibility(data.getUserIInfoRes.headlineHomeAddress.setCardSwith == 0 ? View.GONE : View.VISIBLE);
                mCard2Iv.setVisibility(data.getUserIInfoRes.headlineHomeAddress.setCardSwith == 0 ? View.GONE : View.VISIBLE);
            }
        }else{
            mImIv.setVisibility(View.GONE);
            mCardIv.setVisibility(View.GONE);
        }

        if (data.dataType == 2){
            mLabelFl.removeAllViews();
            if (data.labels != null && data.labels.size() > 0) {
                mLabelFl.setVisibility(View.VISIBLE);
                for (ShopLableInfo lableInfo : data.labels) {
                    TextView mTvLable = (TextView) LayoutInflater.from(getContext())
                            .inflate(R.layout.square_store_info_dlg_lable_cell, null);
                    mTvLable.setText(lableInfo.lableName);
                    mLabelFl.addView(mTvLable);
                }
            }else{
                mLabelFl.setVisibility(View.GONE);
            }
        }
//        mSmallLayoutCl.measure(View.MeasureSpec.makeMeasureSpec(ScreenUtil.getScreenWidth(), View.MeasureSpec.EXACTLY)
//                , View.MeasureSpec.makeMeasureSpec(ScreenUtil.getScreenHeight(), View.MeasureSpec.UNSPECIFIED));
//        behavior.setPeekHeight(mSmallLayoutCl.getHeight());
        MainHandler.get().postDelayed(new Runnable() {
            @Override
            public void run() {
//                mSmallLayoutCl.invalidate();
                LogUtils.eTag("bottomSheet","高度2:"+mSmallLayoutCl.getHeight());
                if (behavior!=null) {
                    behavior.setPeekHeight(mSmallLayoutCl.getHeight());
                }
            }
        },100);
    }

    private void showDialog(boolean showDialog) {
        if (showDialog) {
            mStorePhotoIv.setVisibility(View.VISIBLE);
            mSignLl.setVisibility(hasDiscounts?View.VISIBLE:View.GONE);
            mDiscountsTv.setVisibility(hasDiscounts?View.VISIBLE:View.GONE);
            mDialogShopNameLl.setVisibility(View.VISIBLE);
            mLlEditShopName.setVisibility(View.GONE);
            mEditShopInfoIv.setVisibility(View.GONE);
            if (shopData!=null  && !TextUtils.isEmpty(shopData.shopDescribe)){
                mShopExplainTv.setVisibility(View.VISIBLE);
            }else{
                mShopExplainTv.setVisibility(View.GONE);
            }
            if (hasDiscounts && hasDiscountsExplain) {
                mExplainLl.setVisibility(View.VISIBLE);
            }else{
                mExplainLl.setVisibility(View.GONE);
            }
            mDialogShopName2Ll.setVisibility(View.GONE);
        } else {
            mStorePhotoIv.setVisibility(View.GONE);
            mSignLl.setVisibility(View.GONE);
            mDiscountsTv.setVisibility(View.GONE);
            mDialogShopNameLl.setVisibility(View.GONE);
            mLlEditShopName.setVisibility(View.VISIBLE);
            mEditShopInfoIv.setVisibility(shopData!=null && shopData.userId == TTConfig.getUserIdInt() && TTConfig.hasLogin()?View.VISIBLE:View.GONE);
            mShopExplainTv.setVisibility(View.GONE);
            mShopExplainTv.setVisibility(View.GONE);
            mExplainLl.setVisibility(View.GONE);
            mDialogShopName2Ll.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onClick(View v) {
        int i = v.getId();
        if (i == R.id.iv_in_store) {// TODO 20/01/03

        } else if (i == R.id.iv_im) {// TODO 20/01/03

        } else if (i == R.id.tv_sign) {// TODO 20/01/03

        } else if (i == R.id.ll_sign) {// TODO 20/01/03

        } else if (i == R.id.iv_card2) {// TODO 20/01/03

        } else if (i == R.id.iv_card) {// TODO 20/01/03

        } else if (i == R.id.iv_navigation_store) {// TODO 20/01/03

        } else if (i == R.id.iv_call_phone) {// TODO 20/01/03

        } else if (i == R.id.tv_sign2) {// TODO 20/01/03

        } else if (i == R.id.tv_sign_history) {// TODO 20/01/03
            ShopCheckInRecordingAct.start(getContext());
        } else {
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mPresenter!=null) {
            mPresenter.destory();
            mPresenter = null;
        }
    }

    @Override
    public void onStoreDetail(ShopDetailData data) {
        if (data!=null) {
            shopData = data;
            setStoreData(data);
        }else{
            PromptHelper.showToast(getContext(),"无店铺信息");
        }
    }

    @Override
    public void onStoreDetailFail() {
//        dismiss();
    }

    @Override
    public void onDynamicList(List<TTTownDynamicInfo> list, boolean isMore) {
        if (isMore){
            if (list == null || list.size()<20){
                mAdapter.loadMoreEnd();
                if (list!=null && list.size()>0)
                    mAdapter.addData(list);
            }else{
                mAdapter.loadMoreComplete();
                mAdapter.addData(list);
            }
        }else{
//            mRefreshLayout.finishRefresh();
            if (list == null || list.size()<1){
//                showEmptyLayout();
            }else{
                mAdapter.setNewData(list);
//                mBtnSub.setVisibility(View.VISIBLE);
//                mStatusLayout.setStatus(StatusLayout.CONTENT);
                if (list.size()<20){
                    mAdapter.loadMoreEnd();
                }else{
                    mAdapter.disableLoadMoreIfNotFullPage();
                }
            }
        }
    }

    @Override
    public void onDynamicFail(boolean isMore) {
        if (isMore){
            mAdapter.loadMoreFail();
        }else{
//            mRefreshLayout.finishRefresh(false);
//            mStatusLayout.setStatus(StatusLayout.NET_ERROR);
        }
    }


    private void startPlayVideo(TTTownDynamicInfo info){
        List<TTVideoInfo> ttVideoInfoList = new ArrayList<>();
        TTVideoInfo videoInfo = new TTVideoInfo();
        videoInfo.setId(info.id);
        videoInfo.setUserId(info.userId);
        videoInfo.setUserName(info.userName);
        videoInfo.setVideoLogo(info.resourceLogo);
        videoInfo.setVideoUrl(info.resourceUrl);
        videoInfo.setSetPrivacy(info.setPrivacy);
        videoInfo.setUserLogo(info.headportrait);
        videoInfo.setVideoExplain(info.explain);
        ttVideoInfoList.add(videoInfo);
        if (!ttVideoInfoList.isEmpty()) {
            TTPlayVideoActivity.start(getActivity(), TTPlayVideoActivity.TYPE_HOME_TOWM_CIRCLE, ttVideoInfoList);
        }
    }

    private void startViewPhoto(TTTownDynamicInfo info,int position){
        TTPhotoInfo photoInfo = new TTPhotoInfo();
        photoInfo.id = info.id;
        photoInfo.userId = info.userId;
        photoInfo.userName = info.userName;
        photoInfo.userLogo = info.headportrait;
        photoInfo.setPrivacy = info.setPrivacy;
        photoInfo.imagesExplain = info.explain;
        photoInfo.imagesUrl = info.resourceUrl;
        TTViewPhotoActivity.start(getContext(),photoInfo,position);
    }

    public void setShopId(int type,String id){
        this.shopType = type;
        this.shopId = id;
    }
}
