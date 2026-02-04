package cn.tfb.msshop.ttlibrary.presenter.impl;


import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.view.TTPublishImgView;
import me.nereo.multi_image_selector.bean.Image;

/**
 * @author AJY
 * @date 2019/10/11
 * @description
 */
public class TTPublishImgPresenterImpl extends MyBasePresenterImpl<TTPublishImgView> {

    private List<String> uploadList = new ArrayList<>();
    private List<Image> hasUploadList = null;

    private boolean hasUploadToCos = false;

    public TTPublishImgPresenterImpl(TTPublishImgView view) {
        super(view);
    }

    /**
     * 上传到腾讯COS
     * @param list
     * @param position
     */
    public void pushPhotoToCos(final List<Image> list, final int position){
        if (list == null || list.isEmpty() || position>=list.size()) return;
        if (position == 0){
            if (getView()!=null)
                getView().showLoadingDialog();
            if (hasUploadToCos && hasUploadList!=null && hasUploadList.size() ==list.size()){
                if (hasUploadList.containsAll(list) && list.containsAll(hasUploadList)) {
                    Log.e("cos upload","图片已上传");
                    pushPhotoToServer(uploadList);
                    return;
                }
            }
            uploadList.clear();
            hasUploadToCos = false;
        }
        Log.e("cos upload","开始上传第 "+(position+1)+" 张图片,本地路径："+list.get(position).path);
        COSManager.getInstance().upload(this, COSManager.Type.IMAGE, list.get(position).path, new COSManager.COSUploadListener() {
            @Override
            public void onProgress(int progress) {
                Log.e("cos progress", String.valueOf((progress + position*100)/(double)list.size()));
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, String filePath) {
                if (isSuccess){
                    Log.e("cos upload","图片上传完成："+filePath);
                    uploadList.add(filePath);
                    if (position < list.size()-1){
                        pushPhotoToCos(list, position + 1);
                    }else{
                        Log.e("cos upload","批量上传结束");
                        hasUploadToCos = true;
                        hasUploadList = list;
                        pushPhotoToServer(uploadList);
                    }
                }else{
                    if (getView()!=null) {
                        getView().dismissLoadingDialog();
                        getView().toast("上传失败:"+msg);
                    }

                    Log.e("cos upload","上传失败:"+position+"  path:"+list.get(position).path);
                }
            }
        });
    }

    public void pushPhotoToServer(final List<String> list){
        Log.e("cos upload","上报服务器");
        if (getView() == null) return;
        Map map = getView().getParamMap(list);

        NetWorkRequest.publishPhoto(getView().getContext(), map, new IResponseListener<Integer>() {
            @Override
            public void onSuccess(Integer integer) {
                Log.e("cos upload","上报服务器成功");
                hasUploadToCos = false;
                hasUploadList = null;
                uploadList.clear();
                if (getView() == null) return;
                getView().dismissLoadingDialog();
                getView().publishImgSuccess(integer);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                Log.e("cos upload","上报服务器失败："+retMsg);
                if (getView() == null) return;
                getView().dismissLoadingDialog();
                getView().toast(retMsg);
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        COSManager.getInstance().cancel(this);
    }
}
