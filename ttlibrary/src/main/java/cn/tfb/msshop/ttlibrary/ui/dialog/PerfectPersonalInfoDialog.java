package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.app.Activity;
import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.os.Message;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.bumptech.glide.Glide;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTUpdateHeadListener;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackParm;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackReq;
import cn.tfb.msshop.ttlibrary.entity.PerfectUserInfoParm;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.CheckBlackPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.PerfectUserInfoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSetHomeTownPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.MyMsgActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity;
import cn.tfb.msshop.ttlibrary.util.DeviceUtils;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.view.CheckBlackView;
import cn.tfb.msshop.ttlibrary.view.PerfectUserInfoView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAddressDialog;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressEvent;

import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.CIRCLE_CROP_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.MAX_SELECT_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.OPEN_CROP_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.SELECT_PIC_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.SINGLE_SELECT_KEY;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: PerfectPersonalInfoDialog.java
 * Author: Victor
 * Date: 2019/3/22 14:05
 * Description: 完善个人信息提示dialog
 * -----------------------------------------------------------------
 */

public class PerfectPersonalInfoDialog extends AbsDialogFragment implements View.OnClickListener,
        CheckBlackView<CheckBlackReq>, PerfectUserInfoView<BaseReq>,
        MainHandler.OnMainHandlerImpl, View.OnFocusChangeListener {
    private static final int AVATAR_REQUEST_CODE = 22;
    private static final int DISMISS = 0x404;
    private Activity mActivity;
    private FrameLayout mFlAvatar;
    private EditText mEtNickName;
    private TextView mTvAddr;
    private CircleBorderImageView mCivAvatar;
    private ImageView mIvComplete;
    private String avatarUrl;
    private String address;
    private AddressEvent mAddressEvent;

    private CheckBlackPresenterImpl checkBlackPresenter;
    private PerfectUserInfoPresenterImpl perfectUserInfoPresenter;
    private LoadingDialog mLoadingDialog;
    private OnPerfectPersonalDismissListener mOnPerfectPersonalDismissListener;

    @Override
    protected int bindContentView() {
        return R.layout.dlg_perfect_personal_info;
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mActivity = getActivity();
//        getDialog().setCancelable(false);
//        getDialog().setCanceledOnTouchOutside(false);

        EventBus.getDefault().register(this);
        MainHandler.get().register(this);
        initData();
    }

    @Override
    public void handleLayoutParams(WindowManager.LayoutParams wlp) {
        wlp.width = (int) (DeviceUtils.getDisplayMetrics(mContext).widthPixels * 0.9);
    }

    @Override
    protected void initView(View rootView) {
        super.initView(rootView);

        mFlAvatar = rootView.findViewById(R.id.fl_avatar);
        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mEtNickName = rootView.findViewById(R.id.et_nickname);
        mTvAddr = rootView.findViewById(R.id.tv_addr);
        mIvComplete = rootView.findViewById(R.id.iv_complete);

        mIvComplete.setOnClickListener(this);
        mFlAvatar.setOnClickListener(this);
        mTvAddr.setOnClickListener(this);

        mEtNickName.setOnFocusChangeListener(this);

        checkBlackPresenter = new CheckBlackPresenterImpl(this);
        perfectUserInfoPresenter = new PerfectUserInfoPresenterImpl(this);
        mLoadingDialog = new LoadingDialog(mContext);

    }

    private void initData () {
        sendCheckBlackRequest();
    }

    private void sendCheckBlackRequest() {
        if (mContext == null) return;
        if (checkBlackPresenter == null) return;
        CheckBlackParm parm = new CheckBlackParm();
        parm.userId = TTConfig.getUserId();
        parm.mbphn = TTConfig.getUserName();
        Location location = LocationUtils.getInstance(mContext).getLocation();
        if (location != null) {
            parm.latitude = location.getLatitude();
            parm.longitude = location.getLongitude();
        }
        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
            parm.city = info.city;
        }
        checkBlackPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.CHECK_BLACK_URL),
                WebConfig.getHttpHeaderParm(mContext), JSON.toJSONString(parm));
    }

    private void showCheckBlackData (CheckBlackReq data, String msg) {
        if (data == null) return;
        if (data.result == null) return;

        TTConfig.userAccount = data.result;
        TTConfig.setUserHomeTown(data.result.getHeadlineHomeAddress());

        mEtNickName.setText(data.result.getNickName());
        mEtNickName.setSelection(mEtNickName.getText().length());
        avatarUrl = data.result.getUserLog();
        Glide.with(mContext).load(data.result.getUserLog()).placeholder(R.mipmap.ic_perfect_personal_info_avatar).into(mCivAvatar);
        if (data.result.getHeadlineHomeAddress() != null) {
            address = data.result.getHeadlineHomeAddress().city + data.result.getHeadlineHomeAddress().area;
            mTvAddr.setText(data.result.getHeadlineHomeAddress().city + data.result.getHeadlineHomeAddress().area);

            mAddressEvent = new AddressEvent();
            mAddressEvent.address = data.result.getHeadlineHomeAddress().address;
            mAddressEvent.province = data.result.getHeadlineHomeAddress().province;
            mAddressEvent.city = data.result.getHeadlineHomeAddress().city;
            mAddressEvent.area = data.result.getHeadlineHomeAddress().area;
            mAddressEvent.town = data.result.getHeadlineHomeAddress().town;
            mAddressEvent.provinceId = data.result.getHeadlineHomeAddress().provinceId;
            mAddressEvent.cityId = data.result.getHeadlineHomeAddress().cityId;
            mAddressEvent.areaId = data.result.getHeadlineHomeAddress().areaId;
            mAddressEvent.townId = data.result.getHeadlineHomeAddress().townId;
            mAddressEvent.latitude = data.result.getHeadlineHomeAddress().latitude;
            mAddressEvent.longitude = data.result.getHeadlineHomeAddress().longitude;

        }
    }

    private void sendPerfectUserInfoRequest () {
        if (mContext == null) return;
        if (perfectUserInfoPresenter == null) return;
        if (mAddressEvent == null) return;
        PerfectUserInfoParm parm = new PerfectUserInfoParm();
        parm.userId = TTConfig.getUserId();
        parm.headPortrait = avatarUrl;
        parm.nickname = mEtNickName.getText().toString();
        parm.loginToken = TTConfig.getUserLoginToken();
        parm.address = mAddressEvent.address;
        parm.province = mAddressEvent.province;
        parm.city = mAddressEvent.city;
        parm.area = mAddressEvent.area;
        parm.town = mAddressEvent.town;
        parm.provinceId = mAddressEvent.provinceId;
        parm.cityId = mAddressEvent.cityId;
        parm.areaId = mAddressEvent.areaId;
        parm.townId = mAddressEvent.townId;
        parm.latitude = mAddressEvent.latitude;
        parm.longitude = mAddressEvent.longitude;

        perfectUserInfoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.PERFECT_USERINFO_URL),
                WebConfig.getHttpHeaderParm(mContext),JSON.toJSONString(parm));
    }

    @Override
    public void onClick(View v) {
        MainHandler.get().removeCallbacks(dismissRunnable);
        int id = v.getId();
        if (id == R.id.iv_complete) {

            if (TextUtils.isEmpty(avatarUrl)) {
                ToastUtils.show(getContext(), "请添加头像！");
                return;
            }
            if (TextUtils.isEmpty(address) || mAddressEvent == null) {
                ToastUtils.show(getContext(), "请填写家乡地址！");
                return;
            }
            if (TextUtils.isEmpty(mEtNickName.getText().toString())) {
                ToastUtils.show(getContext(), "请填写昵称！");
                return;
            }
            if (TextUtils.isEmpty(mAddressEvent.latitude) || TextUtils.isEmpty(mAddressEvent.longitude)) {
                geocodeSearch(mAddressEvent);
            }else{
                sendPerfectUserInfoRequest();
            }
            mLoadingDialog.show();
        } else if (id == R.id.fl_avatar) {
            Intent intent = new Intent(getActivity(),MyPageSelectPicActivity.class);
            intent.putExtra(SINGLE_SELECT_KEY,true);
            intent.putExtra(OPEN_CROP_KEY,false);
            intent.putExtra(MAX_SELECT_KEY,1);
            intent.putExtra(CIRCLE_CROP_KEY,false);
            startActivityForResult(intent,AVATAR_REQUEST_CODE);
        } else if (id == R.id.tv_addr) {
            TTAddressDialog ttAddressDialog = new TTAddressDialog();
            ttAddressDialog.show(getChildFragmentManager(),"TTAddressDialog");
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Loger.e(TAG,"onActivityResult()......");
        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == AVATAR_REQUEST_CODE) {
                List<String> picList = data.getStringArrayListExtra(SELECT_PIC_KEY);
                if (picList != null && picList.size() > 0) {
                    uploadPic(picList.get(0));
                }
            }
        }
    }

    private void uploadPic(String imgPath){
        TTConfig.updateUserHead(imgPath, new TTUpdateHeadListener() {
            @Override
            public void onUpdateUserHeadResult(boolean bool, String headUrl, String msg) {
                Loger.e(TAG, "uploadPic()-onUploadResult-isSuccess = " + bool);
                Loger.e(TAG, "uploadPic()-onUploadResult-msg = " + msg);
                Loger.e(TAG, "uploadPic()-onUploadResult-filePath = " + headUrl);
                if (!bool && mLoadingDialog != null) {
                    ToastUtils.show(mContext, msg);
                    mLoadingDialog.dismiss();
                    return;
                }
                avatarUrl = headUrl;
                Glide.with(mActivity).load(headUrl).placeholder(R.mipmap.ic_perfect_personal_info_avatar).into(mCivAvatar);
            }
        });
    }

    /**
     * 上传图片到腾讯COS
     *
     * @param imgPath
     */
    private void uploadPic(final String imgPath, final boolean isAdLogo) {
        Loger.e(TAG, "uploadPic()-imgPath = " + imgPath);
        COSManager.getInstance().upload(COSManager.Type.IMAGE, imgPath, false, new COSManager.COSUploadListener() {

            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, final String filePath) {
                Loger.e(TAG, "uploadPic()-onUploadResult-isSuccess = " + isSuccess);
                Loger.e(TAG, "uploadPic()-onUploadResult-msg = " + msg);
                Loger.e(TAG, "uploadPic()-onUploadResult-filePath = " + filePath);
                if (!isSuccess || TextUtils.isEmpty(filePath)) {
                    ToastUtils.show(mContext, msg);
                    return;
                }
                avatarUrl = filePath;
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        Glide.with(mActivity).load(filePath).placeholder(R.mipmap.ic_perfect_personal_info_avatar).into(mCivAvatar);
                    }
                });

            }
        });
    }

    @Subscribe
    public void onEvent(AddressEvent event) {
        mAddressEvent = event;
        if (mAddressEvent != null) {
            mAddressEvent.address = mAddressEvent.getTownAddress();
        }
        address = event.city + event.area;
        mTvAddr.setText(event.city + event.area);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        MainHandler.get().unregister(this);
        if (checkBlackPresenter != null) {
            checkBlackPresenter.detachView();
            checkBlackPresenter = null;
        }
        if (perfectUserInfoPresenter != null) {
            perfectUserInfoPresenter.detachView();
            perfectUserInfoPresenter = null;
        }
    }

    @Override
    public void OnCheckBlack(CheckBlackReq data, String msg,int type) {
        showCheckBlackData(data,msg);
    }

    @Override
    public void OnPerfectUserInfo(BaseReq data, String msg) {
        if (mContext == null) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mContext,msg);
            return;
        }

        if (TTConfig.userAccount != null) {
            TTConfig.userAccount.setIsSetAddress(1);
            TTConfig.userAccount.setUserLog(avatarUrl);
            TTConfig.userAccount.setNickName(mEtNickName.getText().toString());
            AddressInfo info = new AddressInfo();
            info.town = mAddressEvent.town;
            info.townId = mAddressEvent.townId;
            info.area = mAddressEvent.area;
            info.areaId = mAddressEvent.areaId;
            info.city = mAddressEvent.city;
            info.cityId = mAddressEvent.cityId;
            info.province = mAddressEvent.province;
            info.provinceId = mAddressEvent.provinceId;
            TTConfig.userAccount.setHeadlineHomeAddress(info);
            TTConfig.setUserHomeTown(info);
        }
        ToastUtils.show(mContext,"提交成功！");
        getContext().sendBroadcast(new Intent(BroadcastAction.ACTION_COMPLETE_USER_DATA_SUCCESS));
        MainHandler.get().postDelayed(dismissRunnable,2000);
    }

    public void setOnPerfectPersonalDismissListener(OnPerfectPersonalDismissListener listener) {
        mOnPerfectPersonalDismissListener = listener;
    }

    @Override
    public void handleMainMessage(Message message) {
        switch (message.what) {
            case DISMISS:
                if (isAdded()) {
                    if (mOnPerfectPersonalDismissListener != null) {
                        mOnPerfectPersonalDismissListener.OnPerfectPersonalDismiss();
                    }
                    dismiss();
                }
                break;
        }
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        if (hasFocus) {
            MainHandler.get().removeCallbacks(dismissRunnable);
        }
    }

    public interface OnPerfectPersonalDismissListener {
        void OnPerfectPersonalDismiss();
    }

    Runnable dismissRunnable = new Runnable() {
        @Override
        public void run() {
            MainHandler.get().removeMessages(DISMISS);
            MainHandler.get().sendEmptyMessage(DISMISS);
        }
    };


    class OnGeocodeSearchListener implements GeocodeSearch.OnGeocodeSearchListener {
        private AddressEvent event;

        public OnGeocodeSearchListener(AddressEvent event) {
            this.event = event;
        }

        @Override
        public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int i) {

        }

        @Override
        public void onGeocodeSearched(GeocodeResult geocodeResult, int i) {
            if (i == AMapException.CODE_AMAP_SUCCESS) {
                if (geocodeResult != null && geocodeResult.getGeocodeAddressList() != null
                        && geocodeResult.getGeocodeAddressList().size() > 0) {
                    GeocodeAddress geocodeAddress = geocodeResult.getGeocodeAddressList().get(0);
//                addressName = "经纬度值:" + address.getLatLonPoint() + "\n位置描述:"
//                        + address.getFormatAddress();
                    //获取到的经纬度
                    LatLonPoint latLongPoint = geocodeAddress.getLatLonPoint();
                        event.longitude = latLongPoint.getLongitude()+"";
                        event.latitude = latLongPoint.getLatitude()+"";
                    mAddressEvent = event;
                    sendPerfectUserInfoRequest();
                }
            } else {
                if (mLoadingDialog != null) {
                    mLoadingDialog.dismiss();
                }
                PromptHelper.showToast(getContext(),"获取地址错误");
            }
        }
    }

    //发起正地理编码搜索
    public void geocodeSearch(AddressEvent event) {
        //构造 GeocodeSearch 对象，并设置监听。
        GeocodeSearch geocodeSearch = new GeocodeSearch(getView().getContext());
        geocodeSearch.setOnGeocodeSearchListener(new OnGeocodeSearchListener(event));
        //通过GeocodeQuery设置查询参数,调用getFromLocationNameAsyn(GeocodeQuery geocodeQuery) 方法发起请求。
        //address表示地址，第二个参数表示查询城市，中文或者中文全拼，citycode、adcode都ok
        GeocodeQuery query = new GeocodeQuery(event.address, event.address);
        geocodeSearch.getFromLocationNameAsyn(query);
    }

}
