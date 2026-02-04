package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;
import android.util.Log;

import com.amap.api.services.core.AMapException;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.Network;
import cn.tfb.msshop.ttlibrary.presenter.IHometownTouTiaoPresenter;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PhoneUtils;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.view.IHometownTouTiaoView;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public class HometownTouTiaoPresenterImpl extends MyBasePresenterImpl<IHometownTouTiaoView> implements IHometownTouTiaoPresenter {


    public HometownTouTiaoPresenterImpl(IHometownTouTiaoView view) {
        super(view);
        pageSize = 10;
    }

    @Override
    public void getHeadlineVideoList(boolean isMore,String issueTime) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        params.put("issueTime",issueTime);
        NetWorkRequest.getHeadlineVideoList(getView().getContext(), params, isMore, new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> ttVideoInfos,boolean isMore) {
                if (getView() == null) return;
                getView().getHeadlineVideoListSuccess(ttVideoInfos.data,pageNo,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode,boolean isMore) {
                if (isMore) revertPageNo();
                if (getView() == null) return;
                if (!"1003".equals(retCode)) {
//                    ToastUtils.show(retMsg);
                }
                getView().getHeadlineVideoListFail(retCode,isMore);
            }
        });
    }

    @Override
    public void getHotVideoList(boolean isMore) {
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        if (!TTConfig.hasLogin() && TextUtils.isEmpty(TTConfig.getUserId())){
            map.put("uuid",SharePreferenceManager.getInstance().getUUID());
        }
        map.put("pageNo",SharePreferenceManager.getInstance().getHotPageNo());
        NetWorkRequest.getRecommendVideoList(getView().getContext(), map, isMore,new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> entity,boolean isMore) {
                int pageNo = SharePreferenceManager.getInstance().getHotPageNo();
                if (entity!=null && entity.data!=null && entity.data.size()>0){
                    SharePreferenceManager.getInstance().pageNoInc();
                }else{
                    SharePreferenceManager.getInstance().pageNoRestore();
                }
                if (getView() == null) return;
                getView().getHeadlineVideoListSuccess(entity==null?null:entity.data,pageNo,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode,boolean isMore){
                if (getView()==null)  return;
                getView().getHeadlineVideoListFail(retCode,isMore);
            }
        });
    }


    @Override
    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

//    @Override
//    public void getHomeTownCount() {
//        Map params = new HashMap();
//        params.put("userId",TTConfig.getUserId());
//        NetWorkRequest.getHomeTownCount(getView().getContext(), params, new IResponseListener<List<HomeTownCountBean>>() {
//            @Override
//            public void onSuccess(List<HomeTownCountBean> list) {
//                if (list!=null && list.size()>0){
//                    List<TTVideoInfo> tops = new ArrayList<>();
//                    for (HomeTownCountBean bean : list) {
//                        if (bean.videoCount>0) {
//                            TTVideoInfo info = bean.data;
//                            if (info == null) {
//                                info = new TTVideoInfo();
//                                info.setVideoLogo(bean.video_logo);
//                            }
//                            info.setShowType(bean.type);
//                            info.setShowTown(bean.address);
//                            info.setShowVideoCount(bean.videoCount);
//                            tops.add(info);
//                        }
//                    }
//                    if (tops.size()>0 && getView()!=null) getView().onTopResult(tops);
//                }else{
//                    if (getView()!=null) getView().onTopResult(null);
//                }
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode) {
//                LogUtils.e(retMsg);
//            }
//        });
//    }

    public void getTownVideoList(int type, final TTVideoInfo info){
        Map params = new HashMap();
        params.put("pageNo", 1);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        params.put("type",type);
        params.put("videoId",info.getId());
        NetWorkRequest.getTownVideoList(getView().getContext(), params, type, new IdResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> listEntity, int id) {

                List<TTVideoInfo> list;
                if (listEntity == null || listEntity.data == null){
                    list = new ArrayList<>();
                    list.add(info);
                }else{
                    list = new ArrayList<>(listEntity.data);
                    list.add(0,info);
                }
                if (getView() == null) return;
                getView().getTownVideoListSuccess(list,id);
            }

            @Override
            public void onFail(String retMsg, String retCode, int id) {
                if (getView() == null) return;
                getView().toast(retMsg);
            }
        });
    }


    public void getLatelyUserList() {
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        params.put("type","BASE");
        NetWorkRequest.getHomeTownLatelyUserList(getView().getContext(), params, new IResponseListener<HometownCircleData>() {
            @Override
            public void onSuccess(HometownCircleData hometownCircleData) {
                if (getView()==null)return;
                getView().getLatelyListSuccess(hometownCircleData);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().getLatelyListFail(retMsg);
            }
        });
    }

}
