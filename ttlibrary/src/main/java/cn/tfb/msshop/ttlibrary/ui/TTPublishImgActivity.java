package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.provider.Settings;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.location.AMapLocation;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.activity.ActivityManager;
import com.previewlibrary.GPreview;
import com.previewlibrary.GPreviewDialog;
import com.previewlibrary.enitity.ThumbViewInfo;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TTPublishImgRVAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTPublishImgPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.view.TTPublishImgView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import me.nereo.multi_image_selector.MultiImageSelector;
import me.nereo.multi_image_selector.bean.Image;


/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public class TTPublishImgActivity extends TTBaseActivity<TTPublishImgPresenterImpl> implements TTPublishImgView,LocationUtil.LocationListener {

    private static final int PIC_SELECTED_REQUEST_CODE = 0x0645;
    public static final int LocationRequestCode = 101;
    private static final String KEY_RETURN_MAIN = "KEY_RETURN_MAIN";

    private EditText mEtContent;
    private RecyclerView mRecyclerView;
    private RelativeLayout mRlLocation;
    private TextView mTvLocation;
    private TextView mTvLocationTitle;
    private Button mTvPublish;
    private TTPublishImgRVAdapter mAdapter = new TTPublishImgRVAdapter();
    private AddressInfo address;
    private double locationLat = 360;
    private double locationLon = 360;
    private boolean hasLocation;
    private boolean noOpenGps = false;
    private boolean noGpsPermission = false;
    private boolean permissionDeniedForever = false;
    private TTPhotoInfo info;//当前上传的图文信息。

    private boolean returnMain;

    public static void start(Context context) {
        Intent starter = new Intent(context, TTPublishImgActivity.class);
        context.startActivity(starter);
    }

    public static void start(Context context,boolean returnMain) {
        Intent starter = new Intent(context, TTPublishImgActivity.class);
        starter.putExtra(KEY_RETURN_MAIN,returnMain);
        context.startActivity(starter);
    }


    @Override
    protected TTPublishImgPresenterImpl createPresenter() {
        return new TTPublishImgPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_publich_img_layout;
    }

    @Override
    protected void initView() {
        TTVideoActUtils.addTTActivity(this);
        mEtContent = findViewById(R.id.et_content);
        mRecyclerView = findViewById(R.id.recycler_view);
        mRlLocation = findViewById(R.id.rl_location);
        mTvLocation = findViewById(R.id.tv_location);
        mTvLocationTitle = findViewById(R.id.tv_location_title);
        mTvPublish = findViewById(R.id.tv_publish);
        findViewById(R.id.iv_back).setOnClickListener(this);
        mRlLocation.setOnClickListener(this);
        mTvPublish.setOnClickListener(this);
        EdUtils.setDisableEmoji(mEtContent);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        if (TTConfig.userAccount == null) return;
        returnMain = getIntent().getBooleanExtra(KEY_RETURN_MAIN,false);
        RvUtils.with(this).gridLayout(3)
                .itemDecoration(new GridSpacingItemDecoration(3, getResources().getDimensionPixelSize(R.dimen.tt_publish_image_space_size), true))
                .adapter(mAdapter)
                .into(mRecyclerView);
        mAdapter.bindToRecyclerView(mRecyclerView);
        if (TTConfig.userAccount.getIsSetAddress() == 0 || TTConfig.userAccount.getHeadlineHomeAddress() == null) {
            LogUtils.e("没有定位，启动定位");
            startGetLocation();
            return;
        } else {
            address = TTConfig.getUserHomeTown();
            String homeAddress = address.province + address.city + address.area + address.town;
            if (TextUtils.isEmpty(homeAddress)) {
                TTConfig.userAccount.setIsSetAddress(0);
                homeAddress = "未设置";
                startGetLocation();
            }else{
                try {
                    hasLocation = true;
                    locationLat = Double.parseDouble(address.latitude);
                    locationLon = Double.parseDouble(address.longitude);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            mTvLocationTitle.setText(homeAddress);
            mTvLocation.setVisibility(View.GONE);
        }
    }

    @Override
    protected void registerListener() {
        mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter adapter, View view, int position) {
                int id = view.getId();
                if (id == R.id.photo_iv){
                    if (mAdapter.getData().get(position).equals(TTPublishImgRVAdapter.ADD_PIC_TAG)) {
                        startGetImage((ArrayList<Image>) mAdapter.getPhotoList());
                    }else{
//                        GPreviewDialog gPreviewDialog = new GPreviewDialog();
                        ArrayList<ThumbViewInfo> thumbList = new ArrayList<>();
                        List<String> photos = mAdapter.getPhotoPathList();
                        if (photos.size()<1) return;
                        for (int i = 0; i < photos.size(); i++) {
                            View imgView = adapter.getViewByPosition(i, R.id.photo_iv);
                            Rect rect = new Rect();
                            if (imgView != null) {
                                int[] viewLocation = new int[2];
                                imgView.getLocationOnScreen(viewLocation);
                                rect = new Rect(viewLocation[0], viewLocation[1], viewLocation[0] + imgView.getWidth(),
                                        viewLocation[1] + imgView.getHeight());
                            }
                            thumbList.add(new ThumbViewInfo(photos.get(i), R.mipmap.ic_default_img, rect));
                        }
                        new GPreview.Build(TTPublishImgActivity.this)
                                .imgList(thumbList)
                                .index(position)
                                .build().show();
//                        gPreviewDialog.setList(thumbList);
//                        gPreviewDialog.setPosition(position);
//                        gPreviewDialog.show(getSupportFragmentManager(), "gPreviewDialog");
//                        TTViewPhotoActivity.start(TTPublishImgActivity.this, (ArrayList<String>) mAdapter.getPhotoPathList());
                    }
                }else if (id == R.id.del_iv){
                    mAdapter.delItem(position);
                    mTvPublish.setEnabled(mAdapter.getPhotoList().size()>0);
                }
            }
        });
    }


    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_back){
            finish();
        }else if (id == R.id.rl_location){
            if (noGpsPermission){
                showOpenGpsDialog(0);
                return;
            }
            if (noOpenGps){
                showOpenGpsDialog(1);
                return;
            }
            SelectLocationActivity.start(this, locationLat, locationLon, address, LocationRequestCode);
        }else if (id == R.id.tv_publish){
            if (noGpsPermission){
                showOpenGpsDialog(0);
                return;
            }
            if (noOpenGps){
                showOpenGpsDialog(1);
                return;
            }
            if (!hasLocation){
                PromptHelper.showToast(this,"正在定位中，请稍后...");
                return;
            }
            if ((locationLon == 360 || locationLat == 360) && hasLocation ){
                PromptHelper.showToast(this,"无法获取位置信息，请检查是否授予权限");
                return;
            }

            String contextText = mEtContent.getText().toString().trim();
            if (TextUtils.isEmpty(contextText) || contextText.length()<3){
                PromptHelper.showToast(this,"至少输入三个字");
                return;
            }

            mBasePresenter.pushPhotoToCos(mAdapter.getPhotoList(),0);
        }
    }

    private void startGetLocation() {
        mTvLocationTitle.setText("添加位置");
        mTvLocation.setVisibility(View.VISIBLE);
        mTvLocation.setText("正在定位...");
        LogUtils.e("正在定位");
        PermissionUtils.permission(PermissionConstants.LOCATION)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.FullCallback() {
                    @Override
                    public void onGranted(List<String> permissionsGranted) {
                        noGpsPermission = false;
                        permissionDeniedForever = false;
                        LocationUtil.getInstance().getLocation(TTPublishImgActivity.this);
                    }

                    @Override
                    public void onDenied(List<String> permissionsDeniedForever, List<String> permissionsDenied) {
                        if (permissionsDeniedForever.contains(Manifest.permission.ACCESS_FINE_LOCATION) ||
                                permissionsDeniedForever.contains(Manifest.permission.ACCESS_COARSE_LOCATION)){
                            permissionDeniedForever = true;
                        }else{
                            permissionDeniedForever = false;
                        }
                        noGpsPermission = true;
                        mTvLocationTitle.setText("无定位权限");
                        mTvLocation.setVisibility(View.GONE);
                        toast("发布图片动态需要使用定位权限，请授予权限。");
                    }
                })
                .request();
    }



    private void startGetImage(ArrayList<Image> list){
        MultiImageSelector.create().multi().count(9).showCamera(true).origin(list,true)
                .start(this,PIC_SELECTED_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == PIC_SELECTED_REQUEST_CODE){
            if (data == null) return;
            List<Image> picPath = data.getParcelableArrayListExtra(MultiImageSelector.EXTRA_RESULT_IMAGE);
            mTvPublish.setEnabled(picPath != null && picPath.size()>0);
            if (picPath == null || picPath.size()<1) return;
            mAdapter.setNewData(picPath);
        }else if (requestCode == LocationRequestCode && resultCode == RESULT_OK) {
            String location = data.getStringExtra(Constants.LocationConstants.LOCATION);
            mTvLocationTitle.setText(location);
            mTvLocation.setVisibility(View.GONE);
            locationLat = data.getDoubleExtra(Constants.LocationConstants.LATITUDE, locationLat);
            locationLon = data.getDoubleExtra(Constants.LocationConstants.LONGITUDE, locationLon);
        }else if (requestCode == 0x56){
            startGetLocation();
        }
    }

    private TTMsgDialog msgDialog;

    /**
     * 打开GPS弹窗
     * @param type
     */
    private void showOpenGpsDialog(final int type){
        msgDialog = new TTMsgDialog();
        msgDialog.setMsg(type == 1?"发布图片动态功能需要使用定位服务，请开启定位服务。":"发布图片动态需要使用定位权限，请给予权限。");
        msgDialog.setCancelClick("取消", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                msgDialog.dismiss();
            }
        });
        msgDialog.setConfirmClick(type == 1?"前往开启":"授予", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                msgDialog.dismiss();
                if (type == 1) {
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivityForResult(intent, 0x56);
                }else{
                    if (permissionDeniedForever){
                        PermissionUtils.launchAppDetailsSettings(TTPublishImgActivity.this,0x56);
                    }else {
                        startGetLocation();
                    }
                }
            }
        });
        msgDialog.show(getSupportFragmentManager(),"TTMsgDialog");
    }

    @Override
    public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
        hasLocation = true;
        noOpenGps = false;
        LogUtils.e("定位成功");
        mTvLocationTitle.setText(TTConfig.getUserCacheLocation());
        mTvLocation.setVisibility(View.GONE);
        locationLat = aMapLocation.getLatitude();
        locationLon = aMapLocation.getLongitude();
    }

    @Override
    public void onLocationDisable(boolean hasHistory) {
            if (!hasHistory) {
                noOpenGps = true;
                mTvLocationTitle.setText("定位服务未开启");
                mTvLocation.setVisibility(View.GONE);

            }
    }

    @Override
    public Map getParamMap(List<String> uploadList) {
        Map map = new HashMap();
        map.put("address",mTvLocationTitle.getText().toString());
        map.put("longitude",locationLon);
        map.put("latitude",locationLat);
        map.put("imagesExplain",mEtContent.getText().toString().trim());

        map.put("userId",TTConfig.getUserId());

        StringBuilder buffer = new StringBuilder();
        for (String s : uploadList) {
            if (buffer.length() != 0){
                buffer.append(",");
            }
            buffer.append(s);
        }
        map.put("imagesUrl",buffer.toString());

        StringBuilder widths =new StringBuilder();
        StringBuilder heights = new StringBuilder();
        for (Image image : mAdapter.getPhotoList()) {
            if (widths.length() != 0){
                widths.append(",");
            }
            if (heights.length() != 0){
                heights.append(",");
            }
            widths.append(image.width);
            heights.append(image.height);
        }

        map.put("width",widths.toString());
        map.put("height",heights.toString());

        //拼接图文信息
        info = new TTPhotoInfo();
        info.userLogo = TTConfig.userAccount.getUserLog();
        info.userName = TTConfig.userAccount.getUsername();
        info.imagesUrl = buffer.toString();
        info.imagesExplain = mEtContent.getText().toString().trim();
        info.userId = TTConfig.getUserIdInt();
        info.setPrivacy = TTConfig.userAccount.getSetPrivacy();
        if (TTConfig.userAccount.getHeadlineHomeAddress()!=null) {
            AddressInfo addressInfo = TTConfig.userAccount.getHeadlineHomeAddress();
            info.province = addressInfo.province;
            info.proId = addressInfo.provinceId;
            info.city = addressInfo.city;
            info.cityId = addressInfo.cityId;
            info.county = addressInfo.area;
            info.countyId = addressInfo.areaId;
            info.streetId = addressInfo.townId;
            info.town = addressInfo.town;
        }
        info.latitude = locationLat;
        info.longitude = locationLon;
        return map;
    }

    @Override
    public void publishImgSuccess(int id) {
        toast("发布成功");
        info.id = id;
        EventBus.getDefault().post(info);
        if (returnMain){
            getContext().sendBroadcast(new Intent(BroadcastAction.ACTION_SWITCH_TT_MAIN));
            try {
                Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
                ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
                TTVideoActUtils.exitAll();
            }
        }else{
            finish();
        }
//        Intent in = new Intent();
//        in.putExtra("photoInfo",info);
//        setResult(RESULT_OK,in);
    }

    private LoadingDialog loadingDialog;

    @Override
    public void showLoadingDialog() {
        if (loadingDialog == null){
            loadingDialog = new LoadingDialog(this);
            loadingDialog.setMessage("图片上传中...");
        }
        loadingDialog.show();
    }

    @Override
    public void dismissLoadingDialog() {
        if (loadingDialog!=null){
            loadingDialog.dismiss();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissLoadingDialog();
        TTVideoActUtils.removeActivity(this);
    }
}
