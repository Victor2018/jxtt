package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.constraint.ConstraintLayout;
import android.support.constraint.Group;
import android.support.v4.content.ContextCompat;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.amap.api.location.AMapLocation;
import com.bumptech.glide.Glide;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.widget.ToolBarView;
import com.tencent.cos.xml.utils.StringUtils;
import com.tencent.rtmp.ITXVodPlayListener;
import com.tencent.rtmp.TXVodPlayer;
import com.tencent.ugc.TXVideoEditConstants;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.util.Observable;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.presenter.ITTPublishPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTPublishPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoChooseActivity;
import cn.tfb.msshop.ttlibrary.ucg.TTVideoEditerAct;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.FileUtils;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SpanUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.view.ITTPublishView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUnableAddProductDialog;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/19)
 */
public class TTPublishActivity extends BaseActivity<TTPublishPresenterImpl> implements ITTPublishView,
        LocationUtil.LocationListener, ITXVodPlayListener,Observer {

    public static final String ABANDON_PUBLISH = "abandon_publish";//取消发布事件观察者key
    public static final String REMOVE_PRODUCT = "remove_produce";   //取消商品事件
    public static final String KEY_BITRATE = "key_bitrate";
    public static final String KEY_RESOLUTION = "key_resolution";
    public static final String KEY_VIDEO_SRC = "key_video_src";
    public static final String KEY_VIDEO_PATH = "key_video_path";
    public static final String KEY_COVER_PATH = "key_cover_path";
    public static final String KEY_VIDEO_PREVIEW_WIDTH = "key_video_preview_width";
    public static final String KEY_VIDEO_PREVIEW_HEIGHT = "key_video_preview_height";
    public static final String KEY_VIDEO_TYPE = "key_video_type";
    public static final String KEY_VIDEO_EDITER = "key_video_editer";
    public static final String KEY_MUSIC_INFO = "key_music_info";
    public static final String KEY_COLLECT_VIDEO_ID = "collect_video_id";

    EditText etContent;
    FrameLayout videoView;
    TextView tvLocation;
    RelativeLayout rlLocation;
//    ImageView ivSave;
//    TextView tvSave;
//    LinearLayout llSave;
    Button tvPublish;
    ToolBarView toolBarView;
    ImageView ivPlay;
    ImageView ivVideoCover;
    ImageView ivHitList;
    RelativeLayout rlTopic;
    TextView tvTopic;
    RelativeLayout rlProduct;
    TextView tvProduct;
    Group productGroup;

    CheckBox pushProtocolBox;

    Switch downloadSwitch,saveSwitch;
    LinearLayout downloadSwitchLayout,saveSwitchLayout;
    private ImageView ivProductLabel;

    private String mVideoPath;
    private String coverPath;
    private boolean isPublish;

    private TTConstant.VideoFrom videoFrom;

    private double locationLat = 360;
    private double locationLon = 360;

    private boolean isBackList = false;

    private boolean isCheckUser = false;

    private boolean isPushing;

    private int bitrate;

    private int resolution;

    private int perviewWidth;
    private int perviewHeight;

//    private boolean isSave;

    private boolean isSaveOver;

    private AddressInfo address = null;

    private boolean isSelectorAddress = false;

    private boolean isPlaying = false;

    private boolean isHasStartPlay = false;

    private boolean isEditer;

    private int publishId;

    private int topicId;

    private String topicName;

    private boolean isAddTopic;
    private int collectVideoId;

    private MusicEntity musicInfo;

    private ProductInfo productInfo;
    private ServiceInfo serviceInfo;

    public static final int LocationRequestCode = 101;
    public static final int SearchTopicResultCode = 102;//搜索话题页面的返回code
    public static final String SearchTopicResultKey = "searchTopic";//搜索话题页面的返回搜索对象
    public static final int ProductAdditionRequestCode = 103;
    private TXUGCPublishTypeDef.TXPublishParam param;

    public static void start(Context context, int bitrate, int resolution, String videoPath, String coverPath,
                             TTConstant.VideoFrom videoFrom, int w, int h, boolean isEditer, MusicEntity entity, int collectVideoId) {
        Intent starter = new Intent(context, TTPublishActivity.class);
        starter.putExtra(KEY_BITRATE, bitrate);
        starter.putExtra(KEY_RESOLUTION, resolution);
        starter.putExtra(KEY_VIDEO_PATH, videoPath);
        starter.putExtra(KEY_COVER_PATH, coverPath);
        starter.putExtra(KEY_VIDEO_PREVIEW_WIDTH, w);
        starter.putExtra(KEY_VIDEO_PREVIEW_HEIGHT, h);
        starter.putExtra(KEY_VIDEO_TYPE, videoFrom);
        starter.putExtra(KEY_VIDEO_EDITER, isEditer);
        starter.putExtra(KEY_MUSIC_INFO, entity);
        starter.putExtra(KEY_COLLECT_VIDEO_ID, collectVideoId);
        context.startActivity(starter);
    }

    @Override
    protected TTPublishPresenterImpl createPresenter() {
        return new TTPublishPresenterImpl(this, bitrate, resolution, videoFrom, mVideoPath, isEditer);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_publish;
    }

    @Override
    protected void initView() {
//        setTranslucentForImageViewInFragment();
        DataObservable.getInstance().addObserver(this);
        mVideoPath = getIntent().getStringExtra(KEY_VIDEO_PATH);
        coverPath = getIntent().getStringExtra(KEY_COVER_PATH);
        bitrate = getIntent().getIntExtra(KEY_BITRATE, 0);
        resolution = getIntent().getIntExtra(KEY_RESOLUTION, -1);
        perviewWidth = getIntent().getIntExtra(KEY_VIDEO_PREVIEW_WIDTH, 0);
        perviewHeight = getIntent().getIntExtra(KEY_VIDEO_PREVIEW_HEIGHT, 0);
        videoFrom = (TTConstant.VideoFrom) getIntent().getSerializableExtra(KEY_VIDEO_TYPE);
        isEditer = getIntent().getBooleanExtra(KEY_VIDEO_EDITER, false);
        musicInfo = (MusicEntity) getIntent().getSerializableExtra(KEY_MUSIC_INFO);
        collectVideoId = getIntent().getIntExtra(KEY_COLLECT_VIDEO_ID, 0);
        if (videoFrom == null){
            finish();
            return;
        }
//        Log.e("videoFrom",videoFrom.getExplain());
        tvTopic = findViewById(R.id.tv_topic);
        ivHitList = findViewById(R.id.iv_right_topic_hitList);
        toolBarView = findViewById(R.id.toolBarView);
        etContent = findViewById(R.id.et_content);
        videoView = findViewById(R.id.video_view);
        tvLocation = findViewById(R.id.tv_location);
        rlLocation = findViewById(R.id.rl_location);
        tvPublish = findViewById(R.id.tv_publish);
        ivPlay = findViewById(R.id.iv_play);

        downloadSwitch = findViewById(R.id.download_switch);
        saveSwitch = findViewById(R.id.save_video_switch);
        downloadSwitchLayout = findViewById(R.id.download_switch_layout);
        saveSwitchLayout = findViewById(R.id.save_video_switch_layout);
        pushProtocolBox = findViewById(R.id.push_protocol_box);

        rlProduct = findViewById(R.id.rl_product);
        tvProduct = findViewById(R.id.tv_product_title);
        ivProductLabel = findViewById(R.id.iv_product_label);

        productGroup = findViewById(R.id.product_group);

        rlProduct.setOnClickListener(this);

        ivVideoCover = findViewById(R.id.iv_video_cover);

        downloadSwitchLayout.setOnClickListener(this);
        saveSwitchLayout.setOnClickListener(this);
        rlLocation.setOnClickListener(this);
        tvPublish.setOnClickListener(this);
        ivPlay.setOnClickListener(this);
        rlTopic = findViewById(R.id.rl_topic);
        rlTopic.setOnClickListener(this);
        TTVideoActUtils.addTTActivity(this);
        isSaveOver = false;
        isPushing = false;
        EdUtils.setDisableEmoji(etContent);
        toolBarView.setOnBackClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                delCacheVideo();
                TTVideoEditerAct.start(TTPublishActivity.this);
                finish();
            }
        });
        if (null != TTConfig.selectedTag && !StringUtils.isEmpty(TTConfig.selectedTag)) {
            topicId = TTConfig.selectedTagId;
            topicName = TTConfig.selectedTag;
            tvTopic.setText(topicName);
            tvTopic.setTextColor(getResources().getColor(R.color.color_f26624));
            Drawable nav_up = getResources().getDrawable(R.mipmap.topic_tag_icon_yellow);
            nav_up.setBounds(0, 0, nav_up.getMinimumWidth(), nav_up.getMinimumHeight());
            tvTopic.setCompoundDrawables(nav_up, null, null, null);
        }
        pushProtocolBox.setHighlightColor(ContextCompat.getColor(this,R.color.transparent));
        pushProtocolBox.setMovementMethod(LinkMovementMethod.getInstance());
        pushProtocolBox.setText(new SpanUtils().append("我已阅读并同意").setUnderline()
                .append("“家乡头条”用户隐私政策").setUnderline()
                .setBackgroundColor(ContextCompat.getColor(this,R.color.transparent))
                .setForegroundColor(ContextCompat.getColor(this,R.color.transparent))
                .setClickSpan(new ClickableSpan() {
            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                ds.linkColor = pushProtocolBox.getTextColors().getColorForState(pushProtocolBox.getDrawableState(), 0);
                super.updateDrawState(ds);
                ds.clearShadowLayer();
            }

            @Override
            public void onClick(@NonNull View widget) {
                startActivity(new Intent(getContext(),TTFullProtocolActivity.class));
            }
        }).setSpans().create());
    }

    @Override
    protected void initToolBar() {
//        toolBarView.setLineVisibility(View.GONE);
//        toolBarView.setTitleColor(getResources().getColor(R.color.color_333333));
//        toolBarView.setTitleBackground(Color.TRANSPARENT);

    }

    @Override
    protected void initData() {
        mBasePresenter.checkBlacklist();
        initVideo();

    }

    @Override
    protected void registerListener() {
    }

    @Override
    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.rl_location) {
            SelectLocationActivity.start(this, locationLat, locationLon, address, LocationRequestCode);
        } else if (i == R.id.tv_publish) {
//            if (TextUtils.isEmpty(etContent.getText().toString().trim()) || etContent.getText().toString().trim().length() < 3) {
//                PromptHelper.showToast(this, "至少输入三个字");
//                return;
//            }
            if (!pushProtocolBox.isChecked()){
                PromptHelper.showToast(this, "请先阅读并同意“家乡头条”用户隐私政策");
                return;
            }
            if (isPushing) return;
            showLoadDialog("正在上传...");

            if (isAddTopic){
                mBasePresenter.addTopic(topicName);
            }else {
                if (isCheckUser) {
                    LogUtils.e("准备上传视频，检查是否有敏感词");
                    checkForbidWords();
                } else {
                    LogUtils.e("准备上传视频，检查黑名单");
                    mBasePresenter.checkBlacklist();
                }
            }
        }else if (i == R.id.iv_play) {
//            if (!isPlaying) {
//                if (isHasStartPlay){
//                 resumePlay();
//                }else {
//                    startPlay();
//                }
//            }else{
//                pausePlay();
//            }
        } else if (i == R.id.rl_topic) {
            startActivityForResult(new Intent(this, TTSearchTopicActivity.class), SearchTopicResultCode);
        } else if (i == R.id.rl_product){
            if (TTConfig.userAccount!=null && TTConfig.userAccount.getHasPriVideoRelProduct() == 1){
                if (productInfo != null){
                    productInfo.editAction = 1;
                    ProductAdditionActivity.intentStart(this,productInfo,null,ProductAdditionActivity.TYPE_SOURCE_PUBLISH_VIDEO);
                }
                if (serviceInfo != null){
                    ProductAdditionActivity.intentStart(this,null,serviceInfo,ProductAdditionActivity.TYPE_SOURCE_PUBLISH_VIDEO);
                }
                if (productInfo ==null && serviceInfo == null){
                    mBasePresenter.isNeedMoreVideo();
                }
            }else{  //无商品添加权限
                showCanAddProductDialog();
            }
        }else if (i == R.id.download_switch_layout){
            downloadSwitch.setChecked(!downloadSwitch.isChecked());
        }else if (i == R.id.save_video_switch_layout){
            saveSwitch.setChecked(!saveSwitch.isChecked());
        }
    }

    private void showCanAddProductDialog(){
        TTUnableAddProductDialog addProductDialog = new TTUnableAddProductDialog();
        addProductDialog.show(getSupportFragmentManager(),"TTUnableAddProductDialog");
    }

    @Override
    public void onLocationSuccess(AMapLocation aMapLocation,boolean isHistory) {
        LogUtils.e("定位成功");
        tvLocation.setText(TTConfig.getUserCacheLocation());
        locationLat = aMapLocation.getLatitude();
        locationLon = aMapLocation.getLongitude();
    }

    @Override
    public void onLocationDisable(boolean hasHistory) {

    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }


    private void initVideo() {
        Glide.with(this).load(coverPath).centerCrop().into(ivVideoCover);
//        mTXVodPlayer.setPlayerView(videoView);
//        mTXVodPlayer.enableHardwareDecode(false);
//        mTXVodPlayer.setRenderRotation(TXLiveConstants.RENDER_ROTATION_PORTRAIT);
//        mTXVodPlayer.setRenderMode(TXLiveConstants.RENDER_MODE_ADJUST_RESOLUTION);
//        mTXVodPlayer.setConfig(mTXPlayConfig);
//        mTXVodPlayer.setVodListener(this);
//        mTXVodPlayer.setLoop(true);
    }


    @Override
    public void onPlayEvent(TXVodPlayer txVodPlayer, int i, Bundle bundle) {

    }

    @Override
    public void onNetStatus(TXVodPlayer txVodPlayer, Bundle bundle) {
    }

    @Override
    public void onBackPressed() {
        delCacheVideo();
        TTVideoEditerAct.start(this);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mBasePresenter.onDestroy();
        TTVideoActUtils.removeActivity(this);
        LocationUtil.getInstance().removeLocationListener(this);
        DataObservable.getInstance().deleteObserver(this);
    }


    public void delCacheVideo() {
        LogUtils.e("videoPath:" + mVideoPath + "  coverPath:" + coverPath);
        if (mVideoPath != null && isEditer) {
            FileUtils.del(mVideoPath);
        }
        if (coverPath != null && coverPath.startsWith(TTConfig.SAVE_COVER_FOLDER)) {
            FileUtils.del(coverPath);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        if (resultCode != -1) {
//            return;
//        }

        if (requestCode == LocationRequestCode && resultCode == RESULT_OK) {
            isSelectorAddress = true;
            String location = data.getStringExtra(Constants.LocationConstants.LOCATION);
            tvLocation.setText(location);
            locationLat = data.getDoubleExtra(Constants.LocationConstants.LATITUDE, locationLat);
            locationLon = data.getDoubleExtra(Constants.LocationConstants.LONGITUDE, locationLon);
        } else if (requestCode == SearchTopicResultCode && null != data) {
            TopicInfo topicInfo = (TopicInfo) data.getSerializableExtra(SearchTopicResultKey);
            isAddTopic = data.getBooleanExtra(TTSearchTopicActivity.IS_ADD_TAG,false);
            if (null != topicInfo) {
                TTConfig.selectedTag = "";
                TTConfig.selectedTagId = 0;
                topicId = topicInfo.getTopicId();
                topicName = topicInfo.getTopicName();
                tvTopic.setText(topicName);
                tvTopic.setTextColor(getResources().getColor(R.color.color_f26624));
                Drawable nav_up = getResources().getDrawable(R.mipmap.topic_tag_icon_yellow);
                nav_up.setBounds(0, 0, nav_up.getMinimumWidth(), nav_up.getMinimumHeight());
                tvTopic.setCompoundDrawables(nav_up, null, null, null);
                if(topicInfo.getRanking() == 1 && topicInfo.getEffective() == 1){
                    ivHitList.setVisibility(View.VISIBLE);
                }else{
                    ivHitList.setVisibility(View.GONE);
                }
            }
        }
    }


    private void updateProduct(){
        String tv;
        if (productInfo != null){
            tv = productInfo.productShortTitle;
            ivProductLabel.setVisibility(View.GONE);

        }else if (serviceInfo!=null){
            tv = serviceInfo.productShortTitle;
            ivProductLabel.setVisibility(View.GONE);
        }else {
            tv = "关联商品";
            ivProductLabel.setVisibility(View.VISIBLE);
        }
        tvProduct.setText(tv);
    }

    @Override
    public void checkBlacklistSuccess(TTUserAccount entity) {
        if (entity == null) return;
        isCheckUser = true;
        if (isPublish && entity.getIsBlacklist() == 1) {
            PromptHelper.showOnlyBtnTipDialog(mContext, "提示", "暂无发布视频权限！若有疑问，请联系商城客服：400-602-1199", "确定", new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                }
            });
            // 黑名单
            LogUtils.e("是黑名单");
            isBackList = true;
            return;
        }
        LogUtils.e("不是黑名单");
        TTConfig.userAccount = entity;
        TTConfig.setUserHomeTown(entity.getHeadlineHomeAddress());
        TTConfig.setHomeNumber(entity.getHometownNum());
        if (entity.getIsSetAddress() == 0) {
            LogUtils.e("没有定位，启动定位");
            startGetLocation();
            return;
        } else {
            address = TTConfig.getUserHomeTown();
            String homeAddress = address.province + address.city + address.area + address.town;
            if (TextUtils.isEmpty(homeAddress)) {
                TTConfig.setUserHomeTown(null);
                TTConfig.userAccount.setIsSetAddress(0);
                homeAddress = "未设置";
                startGetLocation();
                tvLocation.setText(homeAddress);
                return;
            }
            tvLocation.setText(homeAddress);
        }

        if (isPushing) {
            LogUtils.e("准备上传，获取签名");
            if (!isBackList) {
                checkForbidWords();
            }
        }
    }

    private void checkForbidWords(){
        String s = etContent.getText().toString();
        if (s == null || TextUtils.isEmpty(s.trim())){
            s = etContent.getHint().toString();
        }
        mBasePresenter.checkForbidWords(s);
    }



    @Override
    public void checkBlackListError() {
        isPushing = false;
        dismissLoadDialog();
    }

    @Override
    public void createSignatureSuccess(String sign) {
        if (TextUtils.isEmpty(sign)) {
            return;
        }
        LogUtils.e("获取Key成功");

        String longitude, latitude;

        if (isSelectorAddress) {
            if (locationLat >= 0 && locationLon >= 0) {
                longitude = locationLon + "";
                latitude = locationLat + "";
            } else {
                PromptHelper.showToast(this, "正在获取位置信息");
                startGetLocation();
                return;
            }
        } else {
            if (address == null) {
                PromptHelper.showToast(this, "正在获取位置信息");
                startGetLocation();
                return;
            }
            longitude = address.longitude;
            latitude = address.latitude;
        }

        String s = etContent.getText().toString();
        if (s == null || TextUtils.isEmpty(s.trim())){
            s = etContent.getHint().toString();
        }

        param = new TXUGCPublishTypeDef.TXPublishParam();
        // signature计算规则可参考 https://www.qcloud.com/document/product/266/9221
        param.signature = sign;
        param.videoFrom = videoFrom.getFromId();
        publishId = TTConfig.publishId;
        param.publishId = TTConfig.publishId;
        param.videoPath = mVideoPath;
        param.coverPath = coverPath;
        param.isDownload = downloadSwitch.isChecked()?0:1;
        param.fileName = s;
        param.latitude = latitude;
        param.longitude = longitude;
        param.address = tvLocation.getText().toString();
        param.musicInfo = musicInfo;
        param.topicId = topicId;
        param.topicName = topicName;
        param.collectVideoId = collectVideoId;
        param.productInfo = productInfo;
        param.serviceInfo = serviceInfo;
        param.startClassName = TTVideoRecodeManage.getInstance().getStartClassName();
        param.startClassHashcode = TTVideoRecodeManage.getInstance().getStartClassHashcode();
        mBasePresenter.clearData();
        mBasePresenter.loadVideo();
    }

    private void startGetLocation() {
        tvLocation.setText("正在定位...");
        LogUtils.e("正在定位");
        PermissionUtils.permission(PermissionConstants.LOCATION)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        LocationUtil.getInstance().getLocation(TTPublishActivity.this);
                    }

                    @Override
                    public void onDenied() {
                        toast("发布视频需要使用定位权限，请给予权限。");
                    }
                })
                .request();
    }


    @Override
    public void createSignatureError() {
        isPushing = false;
        dismissLoadDialog();
    }

    @Override
    public void checkForbidWord(boolean bool) {
        if (bool){
            createSign();
        }else {
            dismissLoadDialog();
        }
    }

    private boolean isBackToStartRecodePage = false;

    @Override
    public void onVideoInfoResult(TXVideoEditConstants.TXVideoInfo videoInfo) {
        isPushing = true;
        param.width = videoInfo == null ? 0 : videoInfo.width;
        param.height = videoInfo == null ? 0 : videoInfo.height;
        param.duration = videoInfo == null ? 0 : (int) (videoInfo.duration / 1000);
        param.hasSave = saveSwitch.isChecked();
        isBackToStartRecodePage  = param.startClassName!=null && param.startClassHashcode!=0;
        if (!isBackToStartRecodePage) {
            Intent intent = new Intent(BroadcastAction.ACTION_PUBLISH_TT_VIDEO);
            intent.putExtra(Constants.DATA, param);
            LogUtils.e("发送上传广播: videoPath:" + param.videoPath + "  coverPath:" + param.coverPath + "  address:" + param.address);
            sendBroadcast(intent);
        }else{
            LogUtils.e("发送上传eventBus: videoPath:" + param.videoPath + "  coverPath:" + param.coverPath + "  address:" + param.address);
            EventBus.getDefault().post(param);
        }
        TTConfig.publishId--;
        if (videoInfo != null) {
            if (saveSwitch.isChecked()) {
                videoView.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dismissLoadDialog();
                        mBasePresenter.saveVideo(publishId);
                    }
                }, 200);
            } else {
                dismissLoadDialog();
                if (!isBackToStartRecodePage)
                    backMain();
                else
                    backToStartRecodePage();
            }
        } else {
            if (saveSwitch.isChecked())
                saveError("保存失败");
                dismissLoadDialog();
            if (!isBackToStartRecodePage)
                backMain();
            else
                backToStartRecodePage();
        }
    }

    @Override
    public void saveSuccess(String path) {
        isSaveOver = true;
        PromptHelper.showToast(this, "视频已保存到相册");
        updateVideo(path);
        dismissLoadDialog();
        if (!isBackToStartRecodePage)
            backMain();
        else
            backToStartRecodePage();
    }

    @Override
    public void saveError(String msg) {
        isSaveOver = false;
        dismissLoadDialog();
        PromptHelper.showToast(this, "保存视频失败");
        if (!isBackToStartRecodePage)
            backMain();
        else
            backToStartRecodePage();
    }

    @Override
    public void startSave() {
        showLoadDialog("正在保存...");
    }

    @Override
    public FrameLayout getVideoView() {
        return videoView;
    }

    @Override
    public void addTopicView(Integer i) {
        topicId = i;
        if (isCheckUser) {
            LogUtils.e("准备上传视频，检查敏感词");
            checkForbidWords();
        } else {
            LogUtils.e("准备上传视频，检查是否黑名单");
            mBasePresenter.checkBlacklist();
        }
    }

    @Override
    public void addTopicError() {
        dismissLoadDialog();
    }

    @Override
    public void checkProductPermissionSuccess(TTTakeGoodEntity entity) {
        if (entity!=null){
            if (entity.needMore>0) {
                toast("带货视频不足，请发布更多视频再进行带货");
            }else{
                ProductAdditionActivity.intentStart(this);
            }
        }
    }


    private LoadingDialog loadDialog;

    public void showLoadDialog(String msg) {
        if (loadDialog == null) {
            loadDialog = new LoadingDialog(this);
        }
        loadDialog.setMessage(msg);
        loadDialog.show();
    }

    public void dismissLoadDialog() {
        if (loadDialog != null)
            loadDialog.dismiss();
    }

    /**
     * 获取上传签名
     */
    private void createSign() {
        LogUtils.e("准备上传视频，获取签名");
        if (!isBackList)
            mBasePresenter.createSignature();
        else {
            PromptHelper.showOnlyBtnTipDialog(mContext, "提示", "暂无发布视频权限！若有疑问，请联系商城客服：400-602-1199", "确定", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                }
            });
        }
    }

    /**
     * 将视频插入图库
     *
     * @param url 视频路径地址
     */
    public void updateVideo(String url) {
        sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(new File(url))));
    }

    public void backMain(){
        if (!TTConfig.taskHasGuided && TTConfig.userAccount.getRole() == 0){
            //跳转晋升进度页面
            MyLevelActivity.intentStart(this);
            mBasePresenter.pushLevelGuide();
            TTConfig.taskHasGuided = true;
            TTVideoActUtils.exitAllIgnore(MyLevelActivity.class);
        }else{
            TTVideoActUtils.exitAll();
        }
    }


    public void backToStartRecodePage(){
        TTVideoActUtils.exitForName(TTVideoChooseActivity.class);
        finish();
    }


    public void abandonPublish(){
        if (mBasePresenter!=null) {
            mBasePresenter.clearData();
        }
//        TTVideoActUtils.exitAll();
    }

    @Override
    public void update(Observable o, Object data) {
        if (data instanceof ProductInfo) {
            productInfo = (ProductInfo) data;
            serviceInfo = null;
            MainHandler.runMainThread(new Runnable() {
                @Override
                public void run() {
                    updateProduct();
                }
            });
        }else if (data instanceof ServiceInfo){
            serviceInfo = (ServiceInfo) data;
            productInfo = null;
            MainHandler.runMainThread(new Runnable() {
                @Override
                public void run() {
                    updateProduct();
                }
            });
        }else if (data instanceof String){
            if (ABANDON_PUBLISH.equals(data)){
                abandonPublish();
            }
            if (REMOVE_PRODUCT.equals(data)){
                productInfo = null;
                serviceInfo = null;
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        updateProduct();
                    }
                });
            }
        }
    }
}
