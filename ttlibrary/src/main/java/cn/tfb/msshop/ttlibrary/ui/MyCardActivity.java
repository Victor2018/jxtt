package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.CardView;
import android.support.v7.widget.GridLayoutManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;

import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.MyCardStyleAdapter;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.MyFollowData;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.QrCodeUtil;
import cn.tfb.msshop.ttlibrary.util.ShotUtil;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;

public class MyCardActivity extends BaseActivity<BasePresenter> implements View.OnClickListener, AdapterView.OnItemClickListener {
    private static final int ACCESS_WRITE_EXTERNAL_STORAGE_CODE = 0x202;

    private ImageView mIvBack;
    private ImageView mIvShare;
    private ImageView mIvCardStyle;
    private ImageView mIvQrCode;
    private LMRecyclerView mRvStyles;
    private TextView mTvSaveLocal;
    private TextView mTvName;
    private TextView mTvInfo;
    private TextView mTvHometownNumber;
    private TextView mTvHometownAddr;
    private CardView mCvCard;

    private GridLayoutManager gridLayoutManager;
    private MyCardStyleAdapter mMyCardStyleAdapter;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_card;
    }

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, MyCardActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_my_card);
        initialize();
        initDatas();
    }


    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mIvBack = findViewById(R.id.iv_back);
        mIvShare = findViewById(R.id.iv_share);
        mIvCardStyle = findViewById(R.id.iv_card_style);
        mIvQrCode = findViewById(R.id.iv_qr_code);
        mRvStyles = findViewById(R.id.rv_styles);
        mTvSaveLocal = findViewById(R.id.tv_save_local);
        mTvName = findViewById(R.id.tv_name);
        mTvInfo = findViewById(R.id.tv_info);
        mTvHometownNumber = findViewById(R.id.tv_hometown_number);
        mTvHometownAddr= findViewById(R.id.tv_hometown_addr);
        mCvCard = findViewById(R.id.cv_card);

        gridLayoutManager = new GridLayoutManager(this, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (mMyCardStyleAdapter.isHeaderView(position) || mMyCardStyleAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvStyles.setLayoutManager(gridLayoutManager);
        mMyCardStyleAdapter = new MyCardStyleAdapter(this,this);
        mMyCardStyleAdapter.setHeaderVisible(false);
        mMyCardStyleAdapter.setFooterVisible(false);
        mRvStyles.setAdapter(mMyCardStyleAdapter);

        mIvBack.setOnClickListener(this);
        mIvShare.setOnClickListener(this);
        mTvSaveLocal.setOnClickListener(this);
    }

    private void initDatas () {
        mIvQrCode.setImageBitmap(QrCodeUtil.createBitmap("victor423099",400,400,null));

        String[] tytles = getResources().getStringArray(R.array.my_card_styles);
        mMyCardStyleAdapter.add(Arrays.asList(tytles));
        mMyCardStyleAdapter.notifyDataSetChanged();

        if (TTConfig.userAccount != null) {
            mTvName.setText(TTConfig.userAccount.getUsername());
            mTvHometownNumber.setText("家乡号：" + TTConfig.userAccount.getHometownNum());

        }
        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
            String addr = info.city + info.area + info.town;
            mTvHometownAddr.setText("家乡地址：" + addr);
        }
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back) {
            finish();
        } else if (id == R.id.iv_share) {
        } else if (id == R.id.tv_save_local) {
            shotView();
        }
    }

    private void shotView () {
        Log.e(getClass().getSimpleName(),"shotView()......");
        if (!hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            String[] permissions = {Manifest.permission.WRITE_EXTERNAL_STORAGE};
            requestPermission(permissions,ACCESS_WRITE_EXTERNAL_STORAGE_CODE);
            return;
        }
        mTvSaveLocal.setVisibility(View.GONE);
        String filePath = ShotUtil.viewShot(this,mCvCard);
        mTvSaveLocal.setVisibility(View.VISIBLE);
        ToastUtils.show(this,!TextUtils.isEmpty(filePath) ? "保存成功！" : "保存失败！");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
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

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        setCardStyle(position);
    }

    private void setCardStyle (int position) {
        mMyCardStyleAdapter.setCurrentPosition(position);

        switch (position) {
            case 0:
                mIvCardStyle.setImageResource(R.mipmap.bg_my_qr_code_simplicity);
                mTvSaveLocal.setBackgroundResource(R.drawable.bg_save_simplicity);
                mTvSaveLocal.setTextColor(getResources().getColor(R.color.white));
                mTvName.setTextColor(getResources().getColor(R.color.color_333333));
                mTvInfo.setTextColor(getResources().getColor(R.color.color_999999));
                mTvHometownNumber.setTextColor(getResources().getColor(R.color.color_999999));
                mTvHometownAddr.setTextColor(getResources().getColor(R.color.color_999999));
                break;
            case 1:
                mIvCardStyle.setImageResource(R.mipmap.bg_my_qr_code_chinese);
                mTvSaveLocal.setBackgroundResource(R.drawable.bg_save_chinese);
                mTvSaveLocal.setTextColor(getResources().getColor(R.color.white));
                mTvName.setTextColor(getResources().getColor(R.color.color_333333));
                mTvInfo.setTextColor(getResources().getColor(R.color.color_444444));
                mTvHometownNumber.setTextColor(getResources().getColor(R.color.color_444444));
                mTvHometownAddr.setTextColor(getResources().getColor(R.color.color_444444));
                break;
            case 2:
                mIvCardStyle.setImageResource(R.mipmap.bg_my_qr_code_spring);
                mTvSaveLocal.setBackgroundResource(R.drawable.bg_save_spring);
                mTvSaveLocal.setTextColor(getResources().getColor(R.color.white));
                mTvName.setTextColor(getResources().getColor(R.color.color_333333));
                mTvInfo.setTextColor(getResources().getColor(R.color.color_444444));
                mTvHometownNumber.setTextColor(getResources().getColor(R.color.color_444444));
                mTvHometownAddr.setTextColor(getResources().getColor(R.color.color_444444));
                break;
            case 3:
                mIvCardStyle.setImageResource(R.mipmap.bg_my_qr_code_honorable);
                mTvSaveLocal.setBackgroundResource(R.drawable.bg_save_honorable);
                mTvSaveLocal.setTextColor(getResources().getColor(R.color.color_F4F4F4));
                mTvName.setTextColor(getResources().getColor(R.color.color_EDBB86));
                mTvInfo.setTextColor(getResources().getColor(R.color.color_EDBB86));
                mTvHometownNumber.setTextColor(getResources().getColor(R.color.color_EDBB86));
                mTvHometownAddr.setTextColor(getResources().getColor(R.color.color_EDBB86));
                break;
            case 4:
                mIvCardStyle.setImageResource(R.mipmap.bg_my_qr_code_business);
                mTvSaveLocal.setBackgroundResource(R.drawable.bg_save_business);
                mTvSaveLocal.setTextColor(getResources().getColor(R.color.color_476BC6));
                mTvName.setTextColor(getResources().getColor(R.color.color_FFFEFE));
                mTvInfo.setTextColor(getResources().getColor(R.color.color_F4F4F4));
                mTvHometownNumber.setTextColor(getResources().getColor(R.color.color_F4F4F4));
                mTvHometownAddr.setTextColor(getResources().getColor(R.color.color_F4F4F4));
                break;
            case 5:
                mIvCardStyle.setImageResource(R.mipmap.bg_my_qr_code_fashion);
                mTvSaveLocal.setBackgroundResource(R.drawable.bg_save_fashion);
                mTvSaveLocal.setTextColor(getResources().getColor(R.color.white));
                mTvName.setTextColor(getResources().getColor(R.color.white));
                mTvInfo.setTextColor(getResources().getColor(R.color.color_EDEDED));
                mTvHometownNumber.setTextColor(getResources().getColor(R.color.color_EDEDED));
                mTvHometownAddr.setTextColor(getResources().getColor(R.color.color_EDEDED));
                break;
        }
    }

    /**
     * 权限检测
     * @param permission
     * @return
     */
    private boolean hasPermission (String permission) {
        if (TextUtils.isEmpty(permission)) return false;

        boolean hasPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                hasPermission = false;
            }
        }
        return hasPermission;
    }

    private void requestPermission (String[] permissions,int requestCode) {
        ActivityCompat.requestPermissions(this, permissions, requestCode);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ACCESS_WRITE_EXTERNAL_STORAGE_CODE) {
            if (hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                shotView();
            }
        }
    }
}
