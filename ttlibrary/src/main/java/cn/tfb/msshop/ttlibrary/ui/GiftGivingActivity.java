package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.widget.ToolBarView;
import com.tencent.ugc.TXVideoEditConstants;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.fragment.GiftGivingFragment;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTGiftGivingPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTUCGVideoRecordActivity;
import cn.tfb.msshop.ttlibrary.util.AnimationUtil;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTGiftGivingView;
import cn.tfb.msshop.ttlibrary.widget.NoTownDialog;
import cn.tfb.msshop.ttlibrary.widget.TTPromptDialog;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;

/**
 * @author XiangBill
 * @date 2019-7-8
 * @description 送礼说页面
 * @params
 */

public class GiftGivingActivity extends BaseActivity<TTGiftGivingPresenterImpl> implements ITTGiftGivingView {

    private TabIndicator tabIndicator;
    private ToolBarView toolBarView;
    private ViewPager viewPager;
    private LinearLayout llRecordingVoice;
    private TextView tvRecordingVoice;
    private List<CharSequence> tabStringList = new ArrayList<>();
    private List<Fragment> fragmentList = new ArrayList<>();
    private int selectedType;//选中的tab
    private CustomPagerAdapter mPagerAdapter;
    private NoTownDialog setTownDialog;
    private int intentType;//从哪里进入的 0 默认 1 代表礼品订单选择视频
    public static String TAB_TYPE = "tabType";
    public static String INTENT_TYPE = "intentType";

    public static void start(Context context, int intentType) {
        Intent starter = new Intent(context, GiftGivingActivity.class);
        starter.putExtra(INTENT_TYPE, intentType);
        context.startActivity(starter);
    }

    @Override
    protected TTGiftGivingPresenterImpl createPresenter() {
        return new TTGiftGivingPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_gift_giving_layout;
    }

    @Override
    protected void initView() {
        intentType = getIntent().getIntExtra(INTENT_TYPE, 0);
        EventBus.getDefault().register(this);
        toolBarView = findViewById(R.id.toolBarView);
        tabIndicator = findViewById(R.id.tab_giftGiving);
        viewPager = findViewById(R.id.viewPager_giftGiving);
        llRecordingVoice = findViewById(R.id.ll_giftGiving_RecordingVoice);
        tvRecordingVoice = findViewById(R.id.tv_giftGiving_RecordingVoice);
        toolBarView.setLineVisibility(View.GONE);
        llRecordingVoice.setOnClickListener(this);
        if (intentType == 1) {
            llRecordingVoice.setVisibility(View.GONE);
        } else {
            llRecordingVoice.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.getTabCount(1, 1,intentType);
    }

    @Override
    protected void registerListener() {
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                selectedType = position;
                if (position == 0) {
                    tvRecordingVoice.setText("录制语音");
                } else {
                    tvRecordingVoice.setText("录制视频");
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ll_giftGiving_RecordingVoice) {
            if (selectedType == 0) {
                RecordingVoiceActivity.startAct(this);
            } else {
                if(TTConfig.userAccount ==null)
                    ToastUtils.show(this,"请先登录");
                if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown().townId == 0) {
                    showNoSetTownDialog();
                }else{
                    startVideoRecordActivity();
                }
            }
        }
    }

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
        setTownDialog.show(getSupportFragmentManager(), "noHomeTownDialog");
    }

    private void startSettingHomeTown() {
        if (!TTConfig.hasLogin()) {
            TTConfig.noUserLoginDo(this);
            return;
        }
        if (TTConfig.userAccount == null) {
            toast("账户异常，请重新登陆。");
        }

        if (TTConfig.userAccount != null && TTConfig.userAccount.getRole() == 1) {
            new TTPromptDialog().setMsg("不可修改家乡地址，如有疑问请联系客服400-602-1199")
                    .setBtnText("关闭")
                    .show(getSupportFragmentManager(), "ttPromptDialog");
        } else {
            TTHomeTownSettingActivity.start(this);
        }
    }

    private void startVideoRecordActivity(){
        PermissionUtils.permission(
                PermissionConstants.STORAGE,
                PermissionConstants.CAMERA,
                PermissionConstants.MICROPHONE,
                PermissionConstants.LOCATION)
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
                        TTUCGVideoRecordActivity.startRecording(GiftGivingActivity.this, TTConstant.VideoFrom.SEND_GIFT_RECODE);
                    }

                    @Override
                    public void onDenied() {
                        ToastUtils.show(GiftGivingActivity.this, "发布视频需要拍摄、录音、存储和定位权限，请给予权限");
                    }
                })
                .request();
    }


    @Override
    public void postTabCountSuccess(GiftGivingTabCountEntity giftGivingTabCountEntity) {
        if (giftGivingTabCountEntity != null) {
            String voiceSum = String.valueOf(giftGivingTabCountEntity.getVoiceCount() > 99 ? "99+" : giftGivingTabCountEntity.getVoiceCount());
            String videoSum = String.valueOf(giftGivingTabCountEntity.getVideoCount() > 99 ? "99+" : giftGivingTabCountEntity.getVideoCount());
            if (!tabStringList.isEmpty()) {
                tabStringList.set(0, "语音(" + voiceSum + ")");
                tabStringList.set(1, "视频(" + videoSum + ")");
                tabIndicator.refresh();
                return;
            } else {
                tabStringList.add("语音(" + voiceSum + ")");
                tabStringList.add("视频(" + videoSum + ")");
            }
        } else {
            tabStringList.add("语音");
            tabStringList.add("视频");
        }
        fragmentList.add(GiftGivingFragment.newInstance(0, intentType));
        fragmentList.add(GiftGivingFragment.newInstance(1, intentType));
        mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(tabStringList.size());
        tabIndicator.setupWithViewPager(viewPager);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(String type) {
        if (type.equals(BroadcastAction.ACTION_GIFTGIVING_SUCCESS)) {
            refresh();
        }
    }

    private void refresh() {
        initData();
        GiftGivingFragment givingFragment = (GiftGivingFragment) fragmentList.get(selectedType);
        if (givingFragment != null) {
            givingFragment.refresh(selectedType, false,false);
        }
    }

    @Override
    public void postTabListSuccess(List<GiftGivingTabListEntity> giftGivingTabListEntities, boolean isMore) {

    }

    @Override
    public void giftGivingDelete(boolean isSuccess, int position) {

    }

    @Override
    public void postImageListSuccess(List<RecordingImgeEntity> list, boolean isMore) {

    }

    @Override
    public void createSignatureSuccess(String sign) {

    }

    @Override
    public void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo) {

    }

    @Override
    public void onVoiceInfoResult(boolean isSuccess, String filePaths) {
    }

    @Override
    public void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId) {

    }

    @Override
    public void uploadFail(int publishId) {

    }

    /**
     * 预览视频或者语音的时候点击使用
     *
     * @param givingTabListEntity 预览视频对象
     */

    public void previewClick(GiftGivingTabListEntity givingTabListEntity) {
        if (intentType == 1) {
            Intent intent = new Intent();
            intent.putExtra("videoId", givingTabListEntity.getId());
            setResult(RESULT_OK, intent);
            finish();
        } else {
            TTConfig.goGiftLibrary(this, 0,0,"",0);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            String returnData = data.getStringExtra("returnData");
            if (returnData != null) {
                ToastUtils.show(this, "发送完成");
                finish();
            }
        }
    }

    public void showDeleteWatermark() {
        AnimationUtil.showFABAnimation(this, llRecordingVoice);
    }

    public void hideDeleteWatermark() {
        AnimationUtil.hideFABAnimation(this, llRecordingVoice);
    }
}
