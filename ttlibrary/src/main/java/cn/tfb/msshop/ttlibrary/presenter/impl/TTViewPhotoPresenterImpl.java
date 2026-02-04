package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.util.Log;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.TTViewPhotoView;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public class TTViewPhotoPresenterImpl extends BasePresenterImpl<TTViewPhotoView> {

    public TTViewPhotoPresenterImpl(TTViewPhotoView view) {
        super(view);
    }

    @Override
    public void onResume() {
    }


    /**
     * 获取图文详情
     * @param id 图文ID
     */
    public void getPhotoDetails(int id){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("imagesId",id);
        NetWorkRequest.photoDetails(getView().getContext(), map, new IResponseListener<TTPhotoInfo>() {
            @Override
            public void onSuccess(TTPhotoInfo info) {
                if (info==null) return;
                if (getView() == null) return;
                getView().onGetPhotoDetailsSuccess(info);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                Log.e("getPhotoDetails",retMsg);
            }
        });
    }

    /**
     * 点赞/取消点赞
     * @param id
     * @param type
     */
    public void setLike(int id, String type) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("imagesId", id);
        params.put("type", type);
        params.put("businessType",1);
        params.put("location", LocationUtil.getInstance().getLocation());
        NetWorkRequest.setVideoLike(getView().getContext(), params, 0, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                if (getView() == null) return;
                getView().setLikeSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    /**
     * 关注用户
     * @param userId
     */
    public void attentionUser(final int userId) {
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("followUserId", userId);
        NetWorkRequest.attentionUser(getView().getContext(), map, 0, new IdResponseListener<Integer>() {
            @Override
            public void onSuccess(Integer o, int position) {
                if (getView() == null) return;
                getView().attentionSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    /**
     * 删除图文
     * @param id
     */
    public void delPhoto(int id){
        Map map = new HashMap();
        map.put("imagesId", id);
        NetWorkRequest.delPhoto(getView().getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object object) {
                if (getView()==null) return;
                getView().delPhotoSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }



}
