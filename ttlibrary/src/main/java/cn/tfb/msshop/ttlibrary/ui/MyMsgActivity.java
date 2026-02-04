package cn.tfb.msshop.ttlibrary.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;


import java.util.ArrayList;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTUpdateHeadListener;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMyMsgPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UpdateBackgroundPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.dialog.HomeToneRecordDialog;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.FormatUtils;
import cn.tfb.msshop.ttlibrary.util.GlideUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.HomeTownRecordUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTMyMsgView;
import cn.tfb.msshop.ttlibrary.view.UpdateBackgroundView;
import cn.tfb.msshop.ttlibrary.widget.CircleImageView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTPromptDialog;

/**
 * @author XiangBill
 * @date 2019-9-20
 * @description 我的信息
 * @params
 */

public class MyMsgActivity extends BaseActivity<TTMyMsgPresenterImpl> implements ITTMyMsgView, HomeToneRecordDialog.OnHomeToneRecordListener,
        UpdateBackgroundView<BaseReq> {

    private static final int SELECT_PIC_RESULT_CODE = 0x89;
    private static final int SELECT_PIC_HEAD_RESULT_CODE = 0x87;
    private static final int REQUEST_CODE_HOME_TOWN_NUM = 0x88;
    public static final String HOME_TONE_VOICEURL = "homeToneVoiceUrl";

    private LinearLayout llHead;
    private LinearLayout llNikeName;
    private LinearLayout llHometownNo;
    private LinearLayout llSignature;
    private RelativeLayout rlAddress;
    private LinearLayout llSetBg;
    private TextView tvHometownNo;
    private TextView tvNikeName;
    private TextView tvAddress;
    private CircleImageView ivHead;
    private UpdateBackgroundPresenterImpl updateBackgroundPresenter;
    private LoadingDialog mLoadingDialog;
    private String homeToneVoiceUrl;
    public boolean delHomeTone;

    public static void start(Context context, int intentType, String homeToneVoiceUrl) {
        Intent starter = new Intent(context, MyMsgActivity.class);
        starter.putExtra(HOME_TONE_VOICEURL, homeToneVoiceUrl);
        context.startActivity(starter);
    }

    @Override
    protected TTMyMsgPresenterImpl createPresenter() {
        return new TTMyMsgPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_my_msg;
    }

    @Override
    protected void initView() {
        homeToneVoiceUrl = getIntent().getStringExtra(HOME_TONE_VOICEURL);
        mLoadingDialog = new LoadingDialog(this);

        llHead = findViewById(R.id.ll_myMsg_head);
        llNikeName = findViewById(R.id.ll_myMsg_nikeName);
        llHometownNo = findViewById(R.id.ll_myMsg_hometownNo);
        llSignature = findViewById(R.id.ll_myMsg_signature);
        llSetBg = findViewById(R.id.ll_myMsg_setBg);
        rlAddress = findViewById(R.id.rl_myMsg_address);
        tvHometownNo = findViewById(R.id.tv_myMsg_hometownNo);
        tvNikeName = findViewById(R.id.tv_myMsg_nikeName);
        tvAddress = findViewById(R.id.tv_myMsg_address);
        ivHead = findViewById(R.id.iv_myMsg_head);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        String homeNumber = TTConfig.getHomeNumber();
        if (!TextUtils.isEmpty(homeNumber)) {
            tvHometownNo.setTextColor(getResources().getColor(R.color.color_333333));
            tvHometownNo.setText(homeNumber);
        } else {
            tvHometownNo.setTextColor(getResources().getColor(R.color.color_FFB0B0B0));
            tvHometownNo.setHint(R.string.robbery_hometown_no);
        }
        if (TTConfig.userAccount != null) {
            GlideUtils.load(this, TTConfig.userAccount.getUserLog2(), R.mipmap.ic_avatar_place_holder, ivHead);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        HomeTownRecordUtils.getInstance(this, homeToneVoiceUrl).playerPause();
        DataObservable.getInstance().setData(HomeToneRecordDialog.PAUSE_PLAYER);
    }

    @Override
    protected void onResume() {
        if (TTConfig.userAccount != null) {
            String nikeName = TTConfig.userAccount.getNickName();
            if (nikeName == null || TextUtils.isEmpty(nikeName)) {
                tvNikeName.setText("未设置");
            }else{
                tvNikeName.setText(nikeName);
            }
        }
        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
            String addr = info.province + info.city + info.area + info.town;
            if (!TextUtils.isEmpty(addr)) {
                tvAddress.setText(addr);
                tvAddress.setTextColor(getResources().getColor(R.color.color_FF232323));
            }
        } else {
            tvAddress.setTextColor(getResources().getColor(R.color.color_FFB0B0B0));
//            tvAddress.setText(getString(R.string.tt_no_setting));
        }
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
            mLoadingDialog = null;
        }
        if (updateBackgroundPresenter != null) {
            updateBackgroundPresenter.detachView();
            updateBackgroundPresenter = null;
        }
        HomeTownRecordUtils.getInstance(this, homeToneVoiceUrl).destroy();
    }

    @Override
    protected void registerListener() {
        llNikeName.setOnClickListener(this);
        llHead.setOnClickListener(this);
        llHometownNo.setOnClickListener(this);
        llSetBg.setOnClickListener(this);
        llSignature.setOnClickListener(this);
        rlAddress.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.ll_myMsg_head) {
            showSetBackgroundDlg(false);
//            VideoGoodsActivity.start(this);
        } else if (viewId == R.id.ll_myMsg_setBg) {
            showSetBackgroundDlg(true);
        } else if (viewId == R.id.ll_myMsg_nikeName) {
            MyMsgNickNameSetActivity.startReslut(this, tvNikeName.getText().toString());
        } else if (viewId == R.id.ll_myMsg_hometownNo) {
            if (TTConfig.userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
                ToastUtils.show(this, R.string.set_home_address_first);
                return;
            }
            String hometownNo = tvHometownNo.getText().toString();
            if (!TextUtils.isEmpty(hometownNo)) {
                FormatUtils.copyStr(this, hometownNo, "家乡号复制成功");
            } else {
                GrabHometownNumberActivity.intentStart(this, REQUEST_CODE_HOME_TOWN_NUM);
            }
        } else if (viewId == R.id.rl_myMsg_address) {
            if (TTConfig.userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            if (TTConfig.userAccount.getRole() == 1) {
                new TTPromptDialog().setMsg(getString(R.string.set_home_address_tip))
                        .setBtnText(getString(R.string.close))
                        .show(getSupportFragmentManager(), "ttPromptDialog");
            } else {
                TTHomeTownSettingActivity.start(this);
            }
        } else if (viewId == R.id.ll_myMsg_signature) {
            homeToneVoiceRecord();
        }
    }

    private void showSetBackgroundDlg(final boolean isSetBg) {
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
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
                        MyPageSelectPicActivity.intentStart(MyMsgActivity.this, !isSetBg, isSetBg ? SELECT_PIC_RESULT_CODE : SELECT_PIC_HEAD_RESULT_CODE);
                    }

                    @Override
                    public void onDenied() {
                        toast("查看相册需要读取权限，请给予权限");
                    }
                }).request();
    }

    private void homeToneVoiceRecord() {
        HomeTownRecordUtils.getInstance(this, homeToneVoiceUrl).playerPause();
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
        PermissionUtils.permission(PermissionConstants.STORAGE, PermissionConstants.MICROPHONE)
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
                        //没有家乡音直接录制
                        HomeTownRecordUtils.getInstance(MyMsgActivity.this, homeToneVoiceUrl).showRecordDialog();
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
            if (requestCode == REQUEST_CODE_HOME_TOWN_NUM) {//家乡号
                String num = data.getStringExtra("homeTownNum");
                if (!TextUtils.isEmpty(num)) {
                    TTConfig.setHomeNumber(num);
                    tvHometownNo.setTextColor(getResources().getColor(R.color.color_333333));
                    tvHometownNo.setText(num);
                }
            } else if (requestCode == SELECT_PIC_HEAD_RESULT_CODE) {//头像
                ArrayList<String> picPaths = data.getStringArrayListExtra(MyPageSelectPicActivity.SELECT_PIC_KEY);
                if (picPaths == null || picPaths.size() < 1) return;
                if (TextUtils.isEmpty(picPaths.get(0))) return;
                GlideUtils.load(this, picPaths.get(0));
                mLoadingDialog.show();
                TTConfig.updateUserHead(picPaths.get(0), new TTUpdateHeadListener() {
                    @Override
                    public void onUpdateUserHeadResult(boolean bool, String headUrl, String msg) {
                        if (!bool && mLoadingDialog != null) {
                            ToastUtils.show(MyMsgActivity.this, msg);
                            mLoadingDialog.dismiss();
                            return;
                        }
                        mBasePresenter.modifyUserHead(headUrl);
                    }
                });
            } else if (requestCode == SELECT_PIC_RESULT_CODE) {//背景图
                mLoadingDialog.show();
                ArrayList<String> picPaths = data.getStringArrayListExtra(MyPageSelectPicActivity.SELECT_PIC_KEY);
                if (picPaths == null || picPaths.size() < 1) return;
                if (TextUtils.isEmpty(picPaths.get(0))) return;
                updateBackgroundPresenter = new UpdateBackgroundPresenterImpl(this);
                mBasePresenter.uploadBackground(picPaths.get(0), updateBackgroundPresenter);
            }
        }
    }


    @Override
    public void OnHomeToneRecord(String voicePath, int time) {
        mLoadingDialog.show();
        HomeTownRecordUtils.getInstance(this, homeToneVoiceUrl).uploadVoice(voicePath, time);
    }

    @Override
    public void OnUpdateBackground(BaseReq data, String msg) {
        success(data, msg, 2);
    }

//    @Override
//    public void OnAddVoice(BaseReq data, String msg) {
//        success(data, msg, 1);
//    }
//
//    @Override
//    public void OnUpdateVoice(BaseReq data, String msg) {
//        success(data, msg, 3);
//    }

    private void success(BaseReq data, String msg, int type) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mContext, msg);
            return;
        }
        if (type == 1) {
            ToastUtils.show(mContext, R.string.hometown_voice_upload_success);
        } else if (type == 2) {
            ToastUtils.show(mContext, R.string.set_my_page_background_success);
        } else if (type == 3) {
            ToastUtils.show(mContext, delHomeTone ? R.string.hometown_voice_del_success : R.string.hometown_voice_update_success);
        }
    }

    @Override
    public void modifyUserNickname() {

    }

    @Override
    public void modifyUserHead(String userHeadUrl) {
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (userHeadUrl != null && !TextUtils.isEmpty(userHeadUrl)) {
            TTConfig.userAccount.setUserLog2(userHeadUrl);
            if (TTConfig.userAccount.getType() == 1) {
                TTConfig.userAccount.setUserLog(userHeadUrl);
            }
            Intent intent = new Intent(BroadcastAction.UPDATE_USER_HEAD_SUCCESS);
            intent.putExtra("userHeadUrl", userHeadUrl);
            sendBroadcast(intent);
            finish();
        }
    }

    @Override
    public void getVideoGoodsData(VideoGoodsInfo videoGoodsInfo) {

    }

    @Override
    public void checkBlackList() {

    }

    @Override
    public void getVideoGoodsDataApply() {

    }

    @Override
    public void upLoadCancel() {

    }
}
