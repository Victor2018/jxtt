package cn.tfb.msshop.ttlibrary.widget;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.support.constraint.ConstraintLayout;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.opensource.svgaplayer.SVGACallback;
import com.opensource.svgaplayer.SVGAClickAreaListener;
import com.opensource.svgaplayer.SVGADynamicEntity;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.opensource.svgaplayer.drawer.SVGACanvasDrawer;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteEntity;
import com.opensource.svgaplayer.entities.SVGAVideoSpriteFrameEntity;
import com.opensource.svgaplayer.utils.SVGAScaleInfo;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTUpdateHeadListener;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.PerfectUserInfoParm;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPerfectUserResultBean;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsActivity;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.amaputils.MyOnGeocodeSearchListener;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressEvent;

import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.CIRCLE_CROP_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.MAX_SELECT_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.OPEN_CROP_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.SELECT_PIC_KEY;
import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.SINGLE_SELECT_KEY;

public class TTNewUserDialog extends BaseDialog implements View.OnClickListener {
    private static final String TAG = "TTNewUserDialog";

    private static final int SELECT_PIC_REQUEST_CODE = 0x86;

    public static final int TYPE_NO_LOGIN = 1;
    public static final int TYPE_NO_COMPLETE = 2;
    public static final int TYPE_COMPLETE = 3;

    private static final String SVGA_NAME_NO_LOGIN = "svga_no_login.svga";
    private static final String SVGA_NAME_NO_COMPLETE = "svga_no_data.svga";
    private static final String SVGA_NAME_COMPLETE = "svga_complete.svga";

    /**
     * 关闭按钮图片
     */
    private static final String CLOSE_IMAGE_KEY = "img_572";
    /**
     * 登录按钮图片
     */
    private static final String LOGIN_IMAGE_KEY = "dl-an";

    /**
     * 邀请按钮
     */
    private static final String INVITE_IMAGE_KEY = "button1";
    /**
     * 填充资料图片
     */
    private static final String DATA_LAYOUT_IMAGE_KEY = "img_635";

    private int type;
    SVGAImageView svgaView;
    ConstraintLayout parentLayout;

    ConstraintLayout mUserDataLayout;
    ImageView mIvUserPic, mBtnComplete, mIvAdd;
    TextView mTvGiftName, mTvUserAddress;
    EditText mEtNikeName;
    SVGAVideoEntity entity;

    RoundRectImageView mIvGiftPic;


    private ProductInfo info;

    private boolean isAnimEnd = false;

    private float top, bottom, right, left, width, height, statusBarHeight;
    private AddressEvent mAddressEvent;

    private String userPic;
    private String nikeName;

    private boolean isShowAnim = true;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_new_user_dialog;
    }

    @Override
    protected int dialogType() {
        return MATCH_ALL;
    }

    @Override
    protected void initSet(View view) {
        EventBus.getDefault().register(this);
        setTranslucentStatus();
        setCancelable(false);
        parentLayout = view.findViewById(R.id.parent);
        svgaView = view.findViewById(R.id.svga_view);
        mUserDataLayout = view.findViewById(R.id.user_data_layout);
        mIvGiftPic = view.findViewById(R.id.iv_gift_pic);
        mTvGiftName = view.findViewById(R.id.tv_gift_name);
        mIvUserPic = view.findViewById(R.id.iv_user_pic);
        mIvAdd = view.findViewById(R.id.iv_add);
        mEtNikeName = view.findViewById(R.id.et_nickname);
        mTvUserAddress = view.findViewById(R.id.tv_addr);
        mBtnComplete = view.findViewById(R.id.iv_complete);

        mUserDataLayout.setVisibility(type == TYPE_NO_COMPLETE ? View.VISIBLE : View.GONE);

        mBtnComplete.setOnClickListener(this);
        mIvUserPic.setOnClickListener(this);
        mTvUserAddress.setOnClickListener(this);
        mIvAdd.setOnClickListener(this);
        mIvGiftPic.setOnClickListener(this);
        parentLayout.setOnClickListener(this);
        mUserDataLayout.setOnClickListener(this);

        if (type == TYPE_NO_COMPLETE) {
            initUserData();
            if (!isShowAnim) {
                mUserDataLayout.setVisibility(View.VISIBLE);
                mUserDataLayout.setScaleX(1);
                mUserDataLayout.setScaleY(1);
                svgaView.setVisibility(View.GONE);
                isAnimEnd = true;
                return;
            }else{
                mUserDataLayout.setScaleX(0);
                mUserDataLayout.setScaleY(0);
            }
        }


        svgaView.setClearsAfterStop(false);
        svgaView.setLoops(1);
        String attressFileName = SVGA_NAME_NO_LOGIN;
        if (type == TYPE_NO_COMPLETE) {
            attressFileName = SVGA_NAME_NO_COMPLETE;
            svgaView.setClearsAfterStop(true);
        } else if (type == TYPE_COMPLETE) {
            attressFileName = SVGA_NAME_COMPLETE;
        }
        statusBarHeight = ScreenUtil.getStatusBarHeight(getContext());
        mUserDataLayout.setScaleX(0);
        mUserDataLayout.setScaleY(0);

        new SVGAParser(getContext()).decodeFromAssets(attressFileName, new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(SVGAVideoEntity svgaVideoEntity) {
                top = mUserDataLayout.getTop();
                left = mUserDataLayout.getLeft();
                right = mUserDataLayout.getRight();
                bottom = mUserDataLayout.getBottom();
                width = mUserDataLayout.getWidth();
                height = mUserDataLayout.getHeight();
                entity = svgaVideoEntity;
                startAnim(svgaVideoEntity);
            }

            @Override
            public void onError() {
                dismiss();
            }
        });
        svgaView.setOnAnimKeyClickListener(new SVGAClickAreaListener() {
            @Override
            public void onClick(String s) {
                Log.e(TAG, "click:" + s);
                if (CLOSE_IMAGE_KEY.equals(s)) {
                    dismiss();
                } else if (LOGIN_IMAGE_KEY.equals(s)) {
                    TTConfig.noUserLoginDo(getContext());
                    dismiss();
                }else if (INVITE_IMAGE_KEY.equals(s)){
                    TTInviteFriendsActivity.gotoInviteFriendsAct(getActivity(),0);
                    dismiss();
                }
            }
        });
        svgaView.setCallback(new SVGACallback() {
            @Override
            public void onPause() {
            }

            @Override
            public void onFinished() {
                isAnimEnd = true;
                if (type == TYPE_NO_LOGIN) {
                    SharePreferencesUtil.putBoolean(getContext(), Constant.SHOW_NEW_USER_GIFT_NO_LOGIN_KEY, false);
                } else if (type == TYPE_COMPLETE) {
                    SharePreferencesUtil.putBoolean(getContext(), Constant.SHOW_NEW_USER_GIFT_COMPLETE_KEY, false);
                }
            }

            @Override
            public void onRepeat() {
            }

            @Override
            public void onStep(int i, double v) {
//                Log.e(TAG,"i:"+i+"  v:"+v);
                if (type != TYPE_NO_COMPLETE) return;
                if (i < 51) return;
                for (SVGAVideoSpriteEntity it : entity.getSprites$library_release()) {
                    if (it.getImageKey().equals(DATA_LAYOUT_IMAGE_KEY)) {
                        if (it.getFrames().size() > i) {
                            SVGAVideoSpriteFrameEntity frame = it.getFrames().get(i);
                            Matrix m = frame.getTransform();
                            SVGAScaleInfo info = new SVGAScaleInfo();
//                            info.performScaleType( svgaView.getWidth(), svgaView.getHeight(),(float) entity.getVideoSize().getWidth(), (float) entity.getVideoSize().getHeight(), ImageView.ScaleType.MATRIX);
                            Matrix matrix = shareFrameMatrix(m, info);
                            Bitmap bit = entity.getImages$library_release().get(DATA_LAYOUT_IMAGE_KEY);
                            float[] dst = new float[]{0, 0, bit.getWidth(), 0, 0, bit.getHeight(), bit.getWidth(), bit.getHeight()};
                            float[] src = new float[8];
                            matrix.mapPoints(src, dst);
                            RectF rectF = new RectF(src[0], src[1], src[2], src[5]);
                            float scanX = rectF.width() / bit.getWidth();
                            float scanY = rectF.height() / bit.getHeight();
                            if (scanX - mUserDataLayout.getScaleX() < 0.4 && scanY - mUserDataLayout.getScaleY() < 0.4) {
                                mUserDataLayout.setScaleX(scanX);
                                mUserDataLayout.setScaleY(scanY);
                            }
                            float centy = (rectF.top + rectF.bottom) / 2 / (float) (entity.getVideoSize().getWidth()/svgaView.getWidth());
                            float centy2 = (top + bottom) / 2;
                            mUserDataLayout.setTranslationY(centy - centy2 + svgaView.getTop() + statusBarHeight);
                        }
                    }
                }
            }
        });
    }

    private void initUserData() {
        if (TTConfig.userAccount != null) {
            TTUserAccount account = TTConfig.userAccount;
            if (!TextUtils.isEmpty(account.getNickName())) {
                mEtNikeName.setText(account.getNickName());
                mEtNikeName.setSelection(mEtNikeName.getText().length());
            }
            if (!TextUtils.isEmpty(account.getUserLog())) {
                userPic = account.getUserLog();
                Glide.with(getContext()).load(account.getUserLog()).placeholder(R.mipmap.ic_perfect_personal_info_avatar).transform(new GlideCircleTransform(getContext())).into(mIvUserPic);
            }
            if (account.getHeadlineHomeAddress() != null) {
                mTvUserAddress.setText(String.format("%s%s", account.getHeadlineHomeAddress().city, account.getHeadlineHomeAddress().area));
                mAddressEvent = new AddressEvent();
                mAddressEvent.address = account.getHeadlineHomeAddress().address;
                mAddressEvent.province = account.getHeadlineHomeAddress().province;
                mAddressEvent.city = account.getHeadlineHomeAddress().city;
                mAddressEvent.area = account.getHeadlineHomeAddress().area;
                mAddressEvent.town = account.getHeadlineHomeAddress().town;
                mAddressEvent.provinceId = account.getHeadlineHomeAddress().provinceId;
                mAddressEvent.cityId = account.getHeadlineHomeAddress().cityId;
                mAddressEvent.areaId = account.getHeadlineHomeAddress().areaId;
                mAddressEvent.townId = account.getHeadlineHomeAddress().townId;
                mAddressEvent.latitude = account.getHeadlineHomeAddress().latitude;
                mAddressEvent.longitude = account.getHeadlineHomeAddress().longitude;

            }
        }
        if (info !=null){
            mTvGiftName.setText(info.productFullTitle);
            Glide.with(getContext()).load(info.productMainImgUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(mIvGiftPic);
        }
    }

    private Matrix shareFrameMatrix(Matrix m, SVGAScaleInfo info) {
        SVGACanvasDrawer.ShareValues shareValues = new SVGACanvasDrawer.ShareValues();
        Matrix matrix = shareValues.sharedMatrix();
        matrix.postScale(info.getScaleFx(), info.getScaleFy());
        matrix.postTranslate(info.getTranFx(), info.getTranFy());
        matrix.preConcat(m);
        return matrix;
    }

    private void startAnim(SVGAVideoEntity entity) {
        SVGADynamicEntity dyEntity = new SVGADynamicEntity();
        dyEntity.setClickArea(CLOSE_IMAGE_KEY);
        dyEntity.setClickArea(LOGIN_IMAGE_KEY);
        dyEntity.setClickArea(INVITE_IMAGE_KEY);
        svgaView.setVideoItem(entity, dyEntity);
        svgaView.startAnimation();
    }

    public TTNewUserDialog setType(int type) {
        this.type = type;
        return this;
    }

    public TTNewUserDialog setShowAnim(boolean showAnim) {
        isShowAnim = showAnim;
        return this;
    }

    public TTNewUserDialog setNewGiftInfo(ProductInfo info){
        this.info = info;
        return this;
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (!isAnimEnd) return;
        if (id == R.id.parent) {
            if (type == TYPE_NO_COMPLETE)
                dismiss();
        } else if (id == R.id.iv_complete) {

            if (TextUtils.isEmpty(userPic)) {
                ToastUtils.show(getContext(), "请添加头像！");
                return;
            }
            if (TextUtils.isEmpty(mEtNikeName.getText().toString())) {
                ToastUtils.show(getContext(), "请填写昵称！");
                return;
            }
            if (mAddressEvent == null) {
                ToastUtils.show(getContext(), "请填写家乡地址！");
                return;
            }

//            mLoadingDialog.show();
            showLoading();
            if (TextUtils.isEmpty(mAddressEvent.latitude) || TextUtils.isEmpty(mAddressEvent.longitude)) {
                geocodeSearch(mAddressEvent);
            } else {
                sendPerfectUserInfoRequest();
            }

        } else if (id == R.id.iv_gift_pic) {

        } else if (id == R.id.iv_add || id == R.id.iv_user_pic) {
            Intent intent = new Intent(getActivity(), MyPageSelectPicActivity.class);
            intent.putExtra(SINGLE_SELECT_KEY, true);
            intent.putExtra(OPEN_CROP_KEY, false);
            intent.putExtra(MAX_SELECT_KEY, 1);
            intent.putExtra(CIRCLE_CROP_KEY, false);
            startActivityForResult(intent, SELECT_PIC_REQUEST_CODE);
        } else if (id == R.id.tv_addr) {
            TTAddressDialog ttAddressDialog = new TTAddressDialog();
            ttAddressDialog.show(getChildFragmentManager(), "TTAddressDialog");
        }
    }


    public int getType() {
        return type;
    }

    public boolean getComplete() {
        return isAnimEnd;
    }


    @Subscribe
    public void onEvent(AddressEvent event) {
        mAddressEvent = event;
        if (mAddressEvent != null) {
            mAddressEvent.address = mAddressEvent.getTownAddress();
            mTvUserAddress.setText(String.format("%s%s", event.city, event.area));
        }
    }

    //发起正地理编码搜索
    public void geocodeSearch(AddressEvent event) {
        //构造 GeocodeSearch 对象，并设置监听。
        GeocodeSearch geocodeSearch = new GeocodeSearch(getView().getContext());
        geocodeSearch.setOnGeocodeSearchListener(new MyOnGeocodeSearchListener(event) {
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
                        event.longitude = latLongPoint.getLongitude() + "";
                        event.latitude = latLongPoint.getLatitude() + "";
                        mAddressEvent = event;
                        sendPerfectUserInfoRequest();
                    }
                } else {
                    dismissLoading();
                    PromptHelper.showToast(getContext(), "获取地址错误");
                }
            }
        });
        //通过GeocodeQuery设置查询参数,调用getFromLocationNameAsyn(GeocodeQuery geocodeQuery) 方法发起请求。
        //address表示地址，第二个参数表示查询城市，中文或者中文全拼，citycode、adcode都ok
        GeocodeQuery query = new GeocodeQuery(event.address, event.address);
        geocodeSearch.getFromLocationNameAsyn(query);
    }

    private void sendPerfectUserInfoRequest() {
        Map map = new HashMap();
        map.put("receiveGiftFlag",1);
        map.put("userId",TTConfig.getUserId());
        map.put("headPortrait" , userPic);
        map.put("nickname",mEtNikeName.getText().toString());
        map.put("loginToken",TTConfig.getUserLoginToken());
        map.put("address",mAddressEvent.address);
        map.put("province",mAddressEvent.province);
        map.put("city",mAddressEvent.city);
        map.put("area",mAddressEvent.area);
        map.put("town",mAddressEvent.town);
        map.put("provinceId",mAddressEvent.provinceId);
        map.put("cityId",mAddressEvent.cityId);
        map.put("areaId",mAddressEvent.areaId);
        map.put("townId",mAddressEvent.townId);
        map.put("latitude",mAddressEvent.latitude);
        map.put("longitude",mAddressEvent.longitude);

        NetWorkRequest.perfectUserInfo(getContext(), map, new IResponseListener<TTPerfectUserResultBean>() {
            @Override
            public void onSuccess(TTPerfectUserResultBean bean) {
                dismissLoading();
                if (TTConfig.userAccount != null) {
                    TTConfig.userAccount.setIsSetAddress(1);
                    TTConfig.userAccount.setUserLog(userPic);
                    TTConfig.userAccount.setNickName(mEtNikeName.getText().toString());
                    AddressInfo info = new AddressInfo();
                    info.town = mAddressEvent.town;
                    info.townId = mAddressEvent.townId;
                    info.area = mAddressEvent.area;
                    info.areaId = mAddressEvent.areaId;
                    info.city = mAddressEvent.city;
                    info.cityId = mAddressEvent.cityId;
                    info.province = mAddressEvent.province;
                    info.provinceId = mAddressEvent.provinceId;
                    TTConfig.userAccount.setIsSetAddress(1);
                    TTConfig.userAccount.setHeadlineHomeAddress(info);
                    TTConfig.setUserHomeTown(info);
                }
                getContext().sendBroadcast(new Intent(BroadcastAction.ACTION_COMPLETE_USER_DATA_SUCCESS));
                if (bean != null) {
                    if (bean.recveiveSuccess) {
                        PromptHelper.showToast(getContext(), "提交成功！");
                        if (onReceiveNewUserGiftListener != null)
                            onReceiveNewUserGiftListener.onReceiveGiftStatus(bean);
                    } else {
                        PromptHelper.showToast(getContext(), bean.recveiveErrorMsg);
                    }
                }
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                dismissLoading();
                PromptHelper.showToast(getContext(), retMsg);
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SELECT_PIC_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            List<String> picList = data.getStringArrayListExtra(SELECT_PIC_KEY);
            if (picList != null && picList.size() > 0) {
                showLoading();
                uploadPic(picList.get(0));
            }
        }
    }

    private void uploadPic(String imgPath) {
        TTConfig.updateUserHead(imgPath, new TTUpdateHeadListener() {
            @Override
            public void onUpdateUserHeadResult(boolean bool, String headUrl, String msg) {
                Loger.e(TAG, "uploadPic()-onUploadResult-isSuccess = " + bool);
                Loger.e(TAG, "uploadPic()-onUploadResult-msg = " + msg);
                Loger.e(TAG, "uploadPic()-onUploadResult-filePath = " + headUrl);
                mLoadingDialog.dismiss();
                if (!bool) {
                    ToastUtils.show(getContext(), msg);
                    return;
                }
                userPic = headUrl;
                Glide.with(getContext()).load(headUrl).placeholder(R.mipmap.ic_perfect_personal_info_avatar).transform(new GlideCircleTransform(getContext())).into(mIvUserPic);
            }
        });
    }

    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }

    @Override
    public boolean onBackPressed() {
        if (isAnimEnd) {
            return super.onBackPressed();
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
    }

    private OnReceiveNewUserGiftListener onReceiveNewUserGiftListener;

    public void setOnReceiveNewUserGiftListener(OnReceiveNewUserGiftListener onReceiveNewUserGiftListener) {
        this.onReceiveNewUserGiftListener = onReceiveNewUserGiftListener;
    }

    public interface OnReceiveNewUserGiftListener{
        void onReceiveGiftStatus(TTPerfectUserResultBean bean);
    }
}
