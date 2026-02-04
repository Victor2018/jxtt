package cn.tfb.msshop.ttlibrary.widget;

import android.support.annotation.Nullable;
import android.support.v4.app.FragmentManager;
import android.support.v7.widget.RecyclerView;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PTTPlayVideoPageDataBean;

public class TTReportDialog<T> extends BaseDialog implements View.OnClickListener {

    private ListView listView;

    private String[] reportList = {"低俗色情","标题夸张","封面令人反感","内容质量差","广告软文","播放问题","侵权（抄袭、侵犯名誉等）"};
    private String[] reportImgList = { "图片模糊不清","图片内容违规","图片内容与标题不符","图片内容质量差","图片使用侵权","无关的广告图片","其他"};

    private T info ;

    private int type;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_report_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        view.findViewById(R.id.iv_close).setOnClickListener(this);
        listView = view.findViewById(R.id.recycler_view);
        listView.setAdapter(new ArrayAdapter<String>(getContext(), android.R.layout.simple_list_item_1,type == 0?reportList:reportImgList));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (info!=null) {
                    if (info instanceof TTVideoInfo) {
                        videoReport(((TTVideoInfo)info).getId(), reportList[position]);
                    }else if (info instanceof TTPhotoInfo){
                        videoReport(((TTPhotoInfo)info).id, reportImgList[position]);
                    }
                }
                dismiss();
                PromptHelper.showToast(getView().getContext(),"提交成功!");
            }
        });
        setGravity(Gravity.BOTTOM);
        setAnimations(R.style.BottomDialog_Animation);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close){
            dismiss();
        }
    }

    public void show(FragmentManager manager,T info) {
        if (info instanceof TTVideoInfo){
            this.type = 0;
        }else{
            this.type = 1;
        }
        this.info = info;
        super.show(manager, "reportDialog");
    }


    public void videoReport(int videoId,String reportStr){
        Map params = new HashMap();
        if (type == 0) {
            params.put("videoId", videoId);
        }else{
            params.put("imagesId",videoId);
        }
        params.put("businessType",type);
        params.put("content",reportStr);
        params.put("userId",TTConfig.getUserId());
        params.put("userName",TTConfig.getUserName());
        params.put("location",LocationUtil.getInstance().getLocation());
        NetWorkRequest.videoReport(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                if (type == 0 && info instanceof TTVideoInfo) {
                    PTTPlayVideoPageDataBean<String> bean = new PTTPlayVideoPageDataBean<>((TTVideoInfo)info, 13);
                    SensorsUtils.track(bean);
                }
                if (getView() ==null) return;
//                PromptHelper.showToast(getView().getContext(),"提交成功!");
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() ==null) return;
//                PromptHelper.showToast(getView().getContext(),retMsg);
            }
        });
    }

}
