package cn.tfb.msshop.ttlibrary.widget;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.support.annotation.Nullable;
import android.support.v4.app.FragmentManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.util.UmengEventUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.BringGoodsMoneyActivity;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.TTShareUtil;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PShareBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;

public class TTVideoShareDialog<T> extends BaseDialog implements View.OnClickListener {

    public static final int TYPE_VIDEO =  0X054;
    public static final int TYPE_PHOTO = 0X056;

//    private TTVideoInfo videoInfo;
//    private TTPhotoInfo photoInfo;


    private boolean isGoodsPublishSuccess;

    private RecyclerView mMenuRecyclerView;


    private T info;

    private int type;
    private boolean isShowDel = false;
    private TTVideoShareMenuAdapter mAdapter;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_video_widget_share_dialog;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setAnimations(R.style.BottomDialog_Animation);
        setGravity(Gravity.BOTTOM);
        if (info == null){
            dismiss();
            return;
        }
        view.findViewById(R.id.tv_wx).setOnClickListener(this);
        view.findViewById(R.id.tv_wx_moment).setOnClickListener(this);
        view.findViewById(R.id.tv_qq).setOnClickListener(this);
        view.findViewById(R.id.tv_copy).setOnClickListener(this);

        mMenuRecyclerView = view.findViewById(R.id.menu_recycler_view);
        mAdapter = new TTVideoShareMenuAdapter(getMenuList());
        RvUtils.with(getContext()).oriention(RvUtils.HORIZONTAL_LIST).adapter(mAdapter).into(mMenuRecyclerView);
        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TTVideoShareMenuBean bean = mAdapter.getData().get(position);
                if (bean.id == 1){  //带货
                    takeGoods();
                }else if (bean.id == 2){//下载
                    if (listener != null) listener.onClickDownload(type,info);
                    dismiss();
                }else if (bean.id == 3){//收藏
                    collect();
                }else if (bean.id == 4){//举报
                    if (listener != null) listener.onClickReport(type,info);
                    dismiss();
                }else if (bean.id == 5){//不感兴趣
                    if (listener != null) listener.onClickNoInterest(type,info);
                    dismiss();
                }else if (bean.id == 6){//删除
                    if (listener != null) listener.onClickDeleter(type,info);
                    dismiss();
                }
            }
        });
    }

    public void setGoodsPublishSuccess(boolean goodsPublishSuccess) {
        isGoodsPublishSuccess = goodsPublishSuccess;
    }

    private List<TTVideoShareMenuBean> getMenuList(){
        List<TTVideoShareMenuBean> list = new ArrayList<>();
        if (type == TYPE_VIDEO) {
            list.add(new TTVideoShareMenuBean(R.mipmap.tt_icon_share_menu_take_good,"我要带货",1));
            if (TTConfig.switchVideoDownload){
                list.add(new TTVideoShareMenuBean(R.mipmap.tt_icon_share_menu_download,"保存到相册",2));
            }
            if (TTConfig.getUserIdInt() != ((TTVideoInfo)info).getUserId()){
                list.add(new TTVideoShareMenuBean(R.drawable.tt_share_menu_collect_selector,"收藏",3,((TTVideoInfo)info).getIsCollection() == 1));
            }
        }
        list.add(new TTVideoShareMenuBean(R.mipmap.tt_icon_share_menu_report,"举报",4));
        if (type == TYPE_VIDEO) {
            if (((TTVideoInfo)info).getUserId() != TTConfig.getUserIdInt())
                list.add(new TTVideoShareMenuBean(R.mipmap.tt_icon_share_menu_not_interest, "不感兴趣", 5));
        }else if (type == TYPE_PHOTO){
            if (((TTPhotoInfo)info).userId != TTConfig.getUserIdInt())
                list.add(new TTVideoShareMenuBean(R.mipmap.tt_icon_share_menu_not_interest, "不感兴趣", 5));
        }
        if (isShowDel){
            list.add(new TTVideoShareMenuBean(R.mipmap.tt_icon_share_menu_delete,"删除",6));
        }
        return list;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.tv_wx){
            if (info instanceof TTVideoInfo) {
                getShareWX(((TTVideoInfo)info).getId(), 1);
            }else if (info instanceof TTPhotoInfo){
                getCommonShare(0);
            }
        }else if (id == R.id.tv_wx_moment){
            if (info instanceof TTVideoInfo) {
                getShareWX(((TTVideoInfo)info).getId(), 2);
            }else if (info instanceof TTPhotoInfo){
                getCommonShare(2);
            }
        }else if (id == R.id.tv_qq){
            if (info instanceof TTVideoInfo) {
                getShare(((TTVideoInfo)info).getId(), 0);
            }else if (info instanceof TTPhotoInfo){
                getCommonShare(1);
            }
        }else if (id == R.id.iv_close){
            dismiss();
        }else if(id == R.id.tv_copy){
            if (info instanceof TTVideoInfo) {
                copyVideoUrl(((TTVideoInfo)info).getId());
            }else{
                copyVideoUrl(((TTPhotoInfo)info).id);
            }
        }
    }

    public void collect(){
        if (type == TYPE_VIDEO && info instanceof TTVideoInfo){
            if (((TTVideoInfo)info).getIsCollection() == 1){
                delCollect();
            }else{
                addCollect();
            }
        }
    }

    public void takeGoods(){
        if (info instanceof TTVideoInfo) {
            if (((TTVideoInfo)info).getIsCheck() == 2){
                PromptHelper.showToast(TTConfig.getApplication(),"视频审核不通过，不能进行带货");
                dismiss();
                return;
            }
            if (((TTVideoInfo)info).getIsShelf() == 0){
                PromptHelper.showToast(TTConfig.getApplication(),"视频已下架，不能进行带货");
                dismiss();
                return;
            }
            if ( ((TTVideoInfo)info).getRelResTyp() == 2 && ((TTVideoInfo)info).getRelResIsShelf() == 1) {
                final TTMsgDialog unFollowConfirmDialog = new TTMsgDialog()
                        .setMsg("此视频已关联商品，是否变更？");
                unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        BringGoodsMoneyActivity.start(getContext(), (TTVideoInfo) info);
                        unFollowConfirmDialog.dismiss();
                        dismiss();
                    }
                });
                unFollowConfirmDialog.show(getChildFragmentManager(),"changeVideo");
            } else {
                BringGoodsMoneyActivity.start(getContext(), (TTVideoInfo) info);
                dismiss();
            }
        }
    }


    public void show(FragmentManager manager,T info,boolean isShowDel){
        if (info instanceof TTVideoInfo) {
//            this.videoInfo = (TTVideoInfo) info;
            this.type = TYPE_VIDEO;
        }else if (info instanceof TTPhotoInfo){
//            this.photoInfo = (TTPhotoInfo) info;
            this.type = TYPE_PHOTO;
        }
        this.info = info;
        this.isShowDel = isShowDel;
        super.show(manager,"shareMenuDialog");
    }
        //-------------------------  分享视频 -------------------------------------
    public void getShare(int videoId, int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        params.put("location",LocationUtil.getInstance().getLocation());
        params.put("type",isGoodsPublishSuccess?2:1);
        NetWorkRequest.getShareInfo(getView().getContext(), params,postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareQQ(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getShareWX(int videoId, final int postion) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        params.put("location",LocationUtil.getInstance().getLocation());
        params.put("type",isGoodsPublishSuccess?2:1);
        NetWorkRequest.getShareInfoWx(getView().getContext(), params,postion, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity, int position) {
                shareWx(entity,postion);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    private void shareWx(VideoShareInfoEntity entity, int postion){
        if (type == TYPE_VIDEO) {
            PTTPlayVideoPageDataBean<PShareBean> bean = new PTTPlayVideoPageDataBean<>((TTVideoInfo) info, 5);
            if (postion == 1) {
                TTShareUtil.shareTTVideToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
                bean.Detail_Info = new PShareBean(1);
            } else {
                TTShareUtil.shareTTVideToWeChat(getContext(), false, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
                bean.Detail_Info = new PShareBean(3);
            }
            SensorsUtils.track(bean);
            pushShare(((TTVideoInfo) info).getId(),postion);
        }else{
            pushShare(((TTPhotoInfo) info).id,postion);
        }
        dismiss();
    }

    private void shareQQ(VideoShareInfoEntity entity){
        if (type == TYPE_VIDEO) {
            TTShareUtil.shareTTVideoToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo());
            PTTPlayVideoPageDataBean<PShareBean> bean = new PTTPlayVideoPageDataBean<>((TTVideoInfo) info, 5);
            bean.Detail_Info = new PShareBean(2);
            SensorsUtils.track(bean);
            pushShare(((TTVideoInfo) info).getId(), 0);
        }else{
            pushShare(((TTPhotoInfo) info).id, 0);
        }
        dismiss();
    }

    //-------------------------  分享视频 END   -------------------------------------


    //-------------------------  分享图文 -------------------------------------------


    /**
     * 获取通用分享数据
     * @param shareAction 0 分享微信好友 1 qq分享 2朋友圈分享
     */
    private void getCommonShare (final int shareAction) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("type", 12); //12图文分享
        params.put("parameter", ";imagesId=" + ((TTPhotoInfo)info).id);//H5需要的参数以逗号开头多个参数以逗号分隔
        params.put("state", shareAction);//默认微信分享，1其他分享

        NetWorkRequest.getCommonShare(getView().getContext(), params, new IResponseListener<TopicShareInfoEntity>() {
            @Override
            public void onSuccess(TopicShareInfoEntity entity) {
                if (entity == null) {
                    Log.e(getClass().getSimpleName(),"entity == null");
                    return;
                }
                if (shareAction == 0) {
                    sharePhotoWx(entity, true);
                } else if (shareAction == 2) {
                    sharePhotoWx(entity, false);
                } else if (shareAction == 1) {
                    sharePhotoQQ(entity);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }


    private void sharePhotoQQ(final TopicShareInfoEntity entity) {
        if (entity == null) return;
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTShareUtil.shareToQQ(getContext(), entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.tt_img_share_logo);
                    }

                    @Override
                    public void onDenied() {
                        PromptHelper.showToast(getContext(), "分享至QQ需要读取存储卡权限，拒绝授权将无法正常分享");
                    }
                }).request();
        pushShare(((TTPhotoInfo)info).id,0);
        dismiss();
    }


    /**
     * @param entity
     * @param isWx   是否是分享好友 否則就是朋友圈
     */
    private void sharePhotoWx(TopicShareInfoEntity entity, boolean isWx) {
        if (entity == null) return;

        if (isWx) {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(TTConfig.getApplication(), "share_wechat_friend_click");
            }
            TTShareUtil.shareToWeChat(getContext(), true, entity.getShareName(), entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.tt_img_share_logo);
        } else {
            if (PermissionUtils.isGranted(Manifest.permission.READ_PHONE_STATE)) {
                UmengEventUtils.onClick(getContext(), "share_wechat_click");
            }
            String title = entity.getShareName();
            TTShareUtil.shareToWeChat(getContext(), false, title, entity.getShareDesc(), entity.getShareUrl(), entity.getShareLogo(), R.mipmap.tt_img_share_logo);
        }
        pushShare(((TTPhotoInfo)info).id, 0);
        dismiss();
    }


    //-------------------------  分享图文 END  -------------------------------------------

    public void pushShare(int videoId, int position) {
        Map params = new HashMap();
        if (type == TYPE_VIDEO) {
            params.put("videoId", videoId);
        }else{
            params.put("imagesId",videoId);
        }
        params.put("businessType",type == TYPE_VIDEO?0:1);
        NetWorkRequest.videoShare(getView().getContext(), params,position, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
            }
        });
    }

    //businessType 业务类型:0、视频分享 1、图片分享 2、橱窗分享
    public void copyVideoUrl(int id){
        Map params = new HashMap();
        params.put("businessType",type == TYPE_VIDEO?0:1);
        if (type == TYPE_VIDEO) {
            params.put("videoId", id);
        }else{
            params.put("imagesId",id);
        }
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.copyVideoUrl(getContext(), params, new IResponseListener<CopyVideoInfo>() {
            @Override
            public void onSuccess(CopyVideoInfo copyVideoInfo) {
                copySuccess(copyVideoInfo.data);
                dismiss();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    public void copySuccess(String s){
        if (type == TYPE_VIDEO){
            PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>((TTVideoInfo) info, 7);
            SensorsUtils.track(bean);
            new TTVideoCopyUrlDialog<>().show(getFragmentManager(),info,s);
            dismiss();
            return;
        }
        StringBuilder builder = new StringBuilder();
        ClipboardManager systemService = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (type == TYPE_VIDEO) {

            builder
//                    .append("续集点击：")
                    .append(s).append("\n下载点购特产，看家乡头条！更多家乡人，家乡新闻，家乡事！");
            LogUtils.e("复制链接", builder.toString());
        }else{
            builder.append(s).append("\n下载点购特产，看家乡头条！更多家乡人，家乡新闻，家乡事");
            LogUtils.e("复制链接", builder.toString());
        }
        if (systemService != null) {
            systemService.setPrimaryClip(ClipData.newPlainText("", builder.toString()));
            PromptHelper.showToast(getContext(), "复制成功");
        }
    }

    public void addCollect(){
        Map map = new HashMap();
        map.put("videoId",((TTVideoInfo)info).getId());
        map.put("originalUserId",((TTVideoInfo)info).getUserId());
        map.put("collectionUserId",TTConfig.getUserId());
        NetWorkRequest.addCollect(getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object obj) {
                ((TTVideoInfo)info).setIsCollection(1);
                refreshCollect();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    public void delCollect(){
        Map map = new HashMap();
        map.put("videoId",((TTVideoInfo)info).getId());
        map.put("userId",TTConfig.getUserId());
        NetWorkRequest.delCollect(getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object obj) {
                ((TTVideoInfo)info).setIsCollection(0);
                refreshCollect();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private void refreshCollect(){
        for (TTVideoShareMenuBean bean : mAdapter.getData()) {
            if (bean.id == 3) {
                bean.selected = ((TTVideoInfo)info).getIsCollection() == 1;
                mAdapter.notifyDataSetChanged();
                return;
            }
        }
    }


    private OnShareMenuClick<T> listener;

    public void setOnShareMenuClickListener(OnShareMenuClick<T> clickListener){
        this.listener = clickListener;
    }

    public interface OnShareMenuClick<T>{
        void onClickDownload(int type,T info);
        void onClickReport(int type,T info);
        void onClickNoInterest(int type,T info);
        void onClickDeleter(int type,T info);
    }
    private class TTVideoShareMenuBean {
        public int iconRes;
        public String name;
        public int id;
        public boolean selected;


        public TTVideoShareMenuBean(int iconRes, String name, int id) {
            this.iconRes = iconRes;
            this.name = name;
            this.id = id;
        }

        public TTVideoShareMenuBean(int iconRes, String name, int id, boolean selected) {
            this.iconRes = iconRes;
            this.name = name;
            this.id = id;
            this.selected = selected;
        }
    }

    private class TTVideoShareMenuAdapter extends BaseQuickAdapter<TTVideoShareMenuBean,BaseViewHolder>{

        public TTVideoShareMenuAdapter( @Nullable List<TTVideoShareMenuBean> data) {
            super(R.layout.tt_item_video_share_menu_layout, data);
        }

        @Override
        protected void convert(BaseViewHolder helper, TTVideoShareMenuBean item) {
            helper.setImageResource(R.id.iv_img,item.iconRes)
                    .setText(R.id.tv_name,item.id == 3 && item.selected ?"取消收藏":item.name);
            helper.getView(R.id.iv_img).setSelected(item.selected);
        }
    }
}
