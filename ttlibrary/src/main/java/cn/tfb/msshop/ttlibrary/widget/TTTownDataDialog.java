package cn.tfb.msshop.ttlibrary.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.support.constraint.ConstraintLayout;
import android.support.constraint.Group;
import android.support.v4.app.FragmentManager;
import android.support.v7.widget.RecyclerView;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.TTTownDyNamicImageAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTownInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeCircleActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeTownSettingActivity;
import cn.tfb.msshop.ttlibrary.ui.TTViewPhotoActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.GlideRoundTransform;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * @author AJY
 * @date 2019/11/19
 * @description
 */
public class TTTownDataDialog extends BaseDialog implements View.OnClickListener {
    private ImageView mIvPic;
    private ImageView mIvDirectory;
    private TextView mTvTownName;
    private TextView mTvTownFullName;
    private TextView mTvData;
    private ControlDrawableTextView mTvTownCircle;
    private ImageView mIvUserPic;
    private TextView mTvNikeName;
    private TextView mTvContext;
    private RecyclerView mRvImage;
    private ImageView mIvThumb;
    private ImageView mIvPlay;
    private Group mVideoGroup;
    private TextView mEmptyLayout;
    private ConstraintLayout mClDynamic;
    private ConstraintLayout parent;
    private View mBg;
    private Group mCircleGroup;
    private RelativeLayout putLayout;
    private Button putBtn;

    private long townId;

    private TTTownInfo info;

    private TTTownDynamicInfo dynamicInfo;

    private int level;  //等级  1镇 2市 3县 4镇 5村

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_town_data_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setGravity(Gravity.BOTTOM);
        setAnimations(R.style.BottomDialog_Animation);
        mIvPic = view.findViewById(R.id.iv_pic);
        mIvDirectory = view.findViewById(R.id.iv_directory);
        mTvTownName = view.findViewById(R.id.tv_town_name);
        mTvTownFullName = view.findViewById(R.id.tv_town_full_name);
        mTvData = view.findViewById(R.id.tv_data);
        mTvTownCircle = view.findViewById(R.id.tv_town_circle);
        mIvUserPic = view.findViewById(R.id.iv_user_pic);
        mTvNikeName = view.findViewById(R.id.tv_nike_name);
        mTvContext = view.findViewById(R.id.tv_context);
        mRvImage = view.findViewById(R.id.rv_image);
        mIvThumb = view.findViewById(R.id.iv_thumb);
        mIvPlay = view.findViewById(R.id.iv_play);
        mVideoGroup = view.findViewById(R.id.video_group);
        mEmptyLayout = view.findViewById(R.id.empty_layout);
        mClDynamic = view.findViewById(R.id.cl_dynamic);
        parent = view.findViewById(R.id.parent);
        mBg = view.findViewById(R.id.bg);
        mCircleGroup = view.findViewById(R.id.circle_group);
        putLayout = view.findViewById(R.id.put_layout);
        putBtn = view.findViewById(R.id.btn_put);

        mIvUserPic.setOnClickListener(this);
        mTvNikeName.setOnClickListener(this);
        mTvContext.setOnClickListener(this);
        mIvThumb.setOnClickListener(this);
        parent.setOnClickListener(this);
        mBg.setOnClickListener(this);
        mIvPic.setOnClickListener(this);
        mTvTownCircle.setOnClickListener(this);
        mIvDirectory.setOnClickListener(this);
        putBtn.setOnClickListener(this);

        if (level>4){
            mCircleGroup.setVisibility(View.GONE);
            mEmptyLayout.setVisibility(View.GONE);
            mClDynamic.setVisibility(View.GONE);
        }else{
            mCircleGroup.setVisibility(View.VISIBLE);
            mEmptyLayout.setVisibility(View.VISIBLE);
        }

        if (level == 5){
            mIvPic.setImageResource(R.mipmap.tt_ic_village_base_pic);
        }else if (level == 4){
            mIvPic.setImageResource(R.mipmap.tt_ic_town_base_pic);
        }else{
            mIvPic.setImageResource(R.mipmap.tt_ic_county_base_pic);
        }


        if (townId!=0)
            getTownData(townId);
        //注册设置地址成功通知监听器
        IntentFilter filter = new IntentFilter();
        filter.addAction(BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS);
        getContext().registerReceiver(mBroadcastReceiver,filter);
    }

    public void show(FragmentManager manager, long townId) {
        this.townId = townId;
        String id = String.valueOf(townId);
        if (id.length()>9){
            level = 5;
        }else if (id.length()>6){
            level = 4;
        }else if (id.length()>4){
            level = 3;
        }else if (id.length()>2){
            level = 2;
        }else{
            level = 1;
        }
        super.show(manager, "TTTownDataDialog");
    }

    private void getTownData(long townId){
        Map map = new HashMap();
        map.put("areaCode",townId);
        map.put("pageSize",1);
        map.put("pageNo",1);
        NetWorkRequest.getTownData(getContext(), map, new IResponseListener<TTTownInfo>() {

            @Override
            public void onSuccess(TTTownInfo info) {
                setData(info);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
                putLayout.setVisibility(View.VISIBLE);
                mTvData.setVisibility(View.GONE);
            }
        });
    }

    private void setData(TTTownInfo info){
        if (info == null) {
            putLayout.setVisibility(View.VISIBLE);
            mTvData.setVisibility(View.GONE);
            return;
        }
        this.info = info;
        mTvTownName.setText(info.areaName);
        StringBuilder address = new StringBuilder();
        for (int i = 1; i < info.level; i++) {
            if (i == 1){
                address.append(info.levelName1);
            }else if (i == 2){
                address.append(info.levelName2);
            }else if (i == 3){
                address.append(info.levelName3);
            }else if (i == 4){
                address.append(info.levelName4);
            }
        }
        mTvTownFullName.setText(address.toString());
        formatData(info.contentsHtml);
        if (level<5)
            updateDynamic((info.jxdt == null || info.jxdt.size()<1)?null:info.jxdt.get(0));
    }

    private void updateDynamic(final TTTownDynamicInfo dynamicInfo){
        if (dynamicInfo!=null){
            this.dynamicInfo = dynamicInfo;
            mEmptyLayout.setVisibility(View.GONE);
            mClDynamic.setVisibility(View.VISIBLE);

            Glide.with(this).load(dynamicInfo.headportrait).placeholder(R.mipmap.tt_icon_base_user_pic)
                    .transform(new GlideCircleTransform(getContext()))
                    .crossFade()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(mIvUserPic);

            mTvNikeName.setText(dynamicInfo.userName);
            mTvContext.setText(dynamicInfo.explain);

            if (dynamicInfo.resourceType == 0) {
                mVideoGroup.setVisibility(View.VISIBLE);
                mRvImage.setVisibility(View.GONE);
                Glide.with(this).load(dynamicInfo.resourceLogo).placeholder(R.color.color_f4f4f4).crossFade().transform(new GlideRoundTransform(getContext())).into(mIvThumb);
            }else{
                mVideoGroup.setVisibility(View.GONE);
                mRvImage.setVisibility(View.VISIBLE);
                List<String> list = dynamicInfo.getImagesList();
                if (list.size() == 4){
                    list.add(2,"空");
                }
                TTTownDyNamicImageAdapter mAdapter = new TTTownDyNamicImageAdapter(list);
                mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                    @Override
                    public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                        String s = (String) adapter.getData().get(position);
                        int i = position;
                        if (!"空".equals(s) && dynamicInfo.getImagesList()!=null){
                            if (dynamicInfo.getImagesList().size() == 4) {
                                if (i>2) i = i-1;
                            }
                            startViewPhoto(dynamicInfo,i);
                        }
                    }
                });
                RvUtils.with(getContext())
                        .gridLayout(3)
                        .itemDecoration(new GridSpacingItemDecoration(3,ScreenUtil.dip2px(5),false))
                        .adapter(mAdapter)
                        .into(mRvImage);
            }
        }else{
            mEmptyLayout.setVisibility(View.VISIBLE);
            mClDynamic.setVisibility(View.GONE);
        }
    }

    private void formatData(String data){
        if (!TextUtils.isEmpty(data)){
            data = data.replace("<br />","\n");
            data = data.replace("<br/>","\n");
            List<String> list = new ArrayList<>();
            InputStream is = new ByteArrayInputStream(data.getBytes());
            InputStreamReader isr = new InputStreamReader(is);
            BufferedReader br = new BufferedReader(isr);
            try {
                String s;
                do {
                    s = br.readLine();
                    list.add(s);
                }while (s != null);
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                is.close();
                isr.close();
                br.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

            Iterator<String> it = list.iterator();
            while (it.hasNext()) {
                String next = it.next();
                if (TextUtils.isEmpty(next) || TextUtils.isEmpty(next.trim())){
                    it.remove();
                }
            }
            StringBuilder builder = new StringBuilder();
            for (String s : list) {
                if (s.startsWith("<h")) continue;
                if (TextUtils.isEmpty(s)) continue;
                if (TextUtils.isEmpty(s.trim())) continue;
                if (builder.length()>0 && !builder.toString().endsWith(">")){
                    builder.append("\n");
                }
                builder.append(s);
            }
            mTvData.setText(Html.fromHtml(builder.toString()));
        }
        if (TextUtils.isEmpty(mTvData.getText())){
            mTvData.setVisibility(View.GONE);
            putLayout.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.parent){
            dismiss();
        }else if (id == R.id.iv_thumb || id == R.id.tv_context){
            if (dynamicInfo == null)return;
            if (dynamicInfo.resourceType == 0){
                startPlayVideo(dynamicInfo);
            }else if (dynamicInfo.resourceType == 1){
                startViewPhoto(dynamicInfo,0);
            }
        }else if (id == R.id.iv_user_pic || id == R.id.tv_nike_name) {
            if (dynamicInfo == null) return;
            if (TTConfig.hasLogin() && String.valueOf(dynamicInfo.userId).equals(TTConfig.getUserId())) {
                MyPageActivity.intentStart(getActivity());
            } else {
                if (dynamicInfo.setPrivacy == 0) {
                    OtherPageActivity.intentStart(getActivity(), dynamicInfo.userId, OtherPageActivity.SOURCE_VIDEO_PAGE);
                } else {
                    PromptHelper.showToast(getContext(),getString(R.string.user_turned_on_privacy_settings));
                }
            }
        }else if (id == R.id.tv_town_circle){
            if (!TTConfig.hasLogin() || TTConfig.userAccount == null){
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            if (TTConfig.userAccount.getHeadlineHomeAddress() !=null && TTConfig.userAccount.getIsSetAddress() == 1){
                TTHomeCircleActivity.start(getContext());
                dismiss();
            }else{
                showSetTownDialog();
            }
        }else if (id == R.id.iv_directory || id == R.id.btn_put){
            WebActivity2.newInstance(getContext(), "地方名录", TTConstant.getTtDirectory(0, info.areaCode));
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

    TTMsgDialog msgDialog;
    private void showSetTownDialog(){
        msgDialog = new TTMsgDialog();
        msgDialog.setConfirmClick("立即去设置", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTHomeTownSettingActivity.start(getContext());
                msgDialog.dismiss();
            }
        });
        msgDialog.setMsg("您需要设置家乡地址才能进入家乡圈哦~");
        msgDialog.show(getFragmentManager(),"TTMsgDialog");
    }

    private  BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver(){
        @Override
        public void onReceive(Context context, Intent intent) {
            if (BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS.equals(intent.getAction())){
                //设置地址成功
                TTHomeCircleActivity.start(getContext());
            }
        }
    };

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        getContext().unregisterReceiver(mBroadcastReceiver);
        mBroadcastReceiver = null;
    }
}


