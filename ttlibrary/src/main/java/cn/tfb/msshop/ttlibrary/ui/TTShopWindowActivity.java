package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.mvp.base.activity.ActivityManager;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopWindowPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.ITTShopWindowView;
import cn.tfb.msshop.ttlibrary.widget.ControlDrawableTextView;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author AJY
 * @date 2019/11/12
 * @description
 */
public class TTShopWindowActivity extends BaseActivity<TTShopWindowPresenterImpl> implements ITTShopWindowView {

    private static final int SET_NAME_REQUEST_CODE = 0X07;


    private ImageView mIvBg;
    private ImageView mIvBack;
    private TextView mTvRight;
    private ImageView mTvPic;
    private TextView mTvName;
    private TextView mBtnSetName;
    private ControlDrawableTextView mBtnManage;
    private ControlDrawableTextView mBtnEarnings;
    private ControlDrawableTextView mBtnPreview;
    private ControlDrawableTextView mBtnStrategy;

    private TTShopWindowInfo info;

    public static void start(Context context) {
        Intent starter = new Intent(context, TTShopWindowActivity.class);
        context.startActivity(starter);
    }


    @Override
    protected TTShopWindowPresenterImpl createPresenter() {
        return new TTShopWindowPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_shop_window_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.setTranslucentBar(this,true,false);
        StatusBarUtil.replaceStatusBarHeight(this,findViewById(R.id.status_bar));
        mIvBg = findViewById(R.id.iv_bg);
        mIvBack = findViewById(R.id.iv_back);
        mTvRight = findViewById(R.id.tv_right);
        mTvPic = findViewById(R.id.tv_pic);
        mTvName = findViewById(R.id.tv_name);
        mBtnSetName = findViewById(R.id.btn_set_name);
        mBtnManage = findViewById(R.id.btn_manage);
        mBtnEarnings = findViewById(R.id.btn_earnings);
        mBtnPreview = findViewById(R.id.btn_preview);
        mBtnStrategy = findViewById(R.id.btn_strategy);
        mIvBack.setOnClickListener(this);
        mBtnManage.setOnClickListener(this);
        mBtnEarnings.setOnClickListener(this);
        mBtnPreview.setOnClickListener(this);
        mBtnStrategy.setOnClickListener(this);
        mBtnSetName.setOnClickListener(this);
        mTvRight.setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.getShopWindowInfo(TTConfig.getUserId(),true);
    }

    @Override
    protected void registerListener() {
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.btn_manage){
            TTShopWindowManageActivity.start(this);
        }else if (id == R.id.btn_earnings){
            DataObservable.getInstance().setData(Constant.Action.DISMISS_SQUARE_USER_DLG);//通知广场关闭用户弹窗
            getContext().sendBroadcast(new Intent(BroadcastAction.ACTION_SWITCH_ME_PAGE));
            try {
                Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
                ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
                TTVideoActUtils.exitAll();
            }
        }else if (id == R.id.btn_preview){
            TTOtherShopWindowActivity.start(this,TTConfig.getUserIdInt(),info);
        }else if (id == R.id.btn_strategy){
            WebActivity2.newInstance(getContext(), "带货攻略", TTNetWork.getWebUrl(TTConstant.TT_TAKE_GOODS_PSP,null));
        }else if (id == R.id.tv_right){
            TopicShareDialog dialog = new TopicShareDialog();
            dialog.setUserId(TTConfig.getUserId());
            dialog.setShopWindowInfo(info);
            dialog.show(getSupportFragmentManager(),TopicShareDialog.SHARE_SHOP_WINDOW);
        }else if (id == R.id.btn_set_name){
            TTSetShopWindowNameActivity.start(this,info.windowNickName,SET_NAME_REQUEST_CODE);
        }
    }


    private void setUserData(){
        Glide.with(this).load(info.logo)
                .placeholder(R.mipmap.tt_icon_base_user_pic)
                .transform(new GlideCircleTransform(this))
                .crossFade().into(mTvPic);
        String userName = info.windowNickName;
        if (!TextUtils.isEmpty(userName)) {
            userName = userName.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            if (userName.length()>12){
                userName = userName.substring(0,12)+"...";
            }
        }
        mTvName.setText(userName);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    public void onShopWindowInfo(TTShopWindowInfo info) {
        if (info==null) return;
        this.info = info;
        setUserData();
    }

    @Override
    public void onShopWindowInfoFail() {

    }

    @Override
    public void onProductList(ListEntity<TTShopWindowProductInfo> entity, boolean isMore) {

    }

    @Override
    public void onProductListFail(boolean isMore) {

    }

    @Override
    public void onModifyName() {

    }

    @Override
    public void onModifyNameFail() {

    }

    @Override
    public void onAddProduct(TTShopWindowProductInfo info) {

    }

    @Override
    public void onDelProduct() {

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SET_NAME_REQUEST_CODE && resultCode == RESULT_OK){
            if (data == null) return;
            String name = data.getStringExtra("data");
            if (TextUtils.isEmpty(name)){
                return;
            }

            info.windowNickName = name;
            mTvName.setText(info.windowNickName);
        }
    }
}
