package cn.tfb.msshop.ttlibrary.adapter;

import android.net.Uri;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.ugccommon.TCVideoFileInfo;

import org.greenrobot.eventbus.EventBus;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTChooseFile;
import cn.tfb.msshop.ttlibrary.presenter.impl.ChooseFilePresenterImpl;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.widget.entity.TTChoosEvent;

public class TTChooseFileAdapter extends BaseQuickAdapter<TTChooseFile,BaseViewHolder> {

    private int type;

    private List<Integer> selectorList = new ArrayList<>();

    public TTChooseFileAdapter(int type) {
        super(R.layout.tt_item_choose_file_view);
        this.type = type;
    }

    @Override
    protected void convert(BaseViewHolder helper, TTChooseFile item) {
        int index = selectorList.indexOf(helper.getLayoutPosition());
        String a = index>=0?(index+1)+"":"";

        helper.setGone(R.id.iv_play_icon,type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO)
                .setGone(R.id.tv_duration,type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO)
                .setGone(R.id.tv_selector,type == ChooseFilePresenterImpl.TYPE_CHOOSE_PIC)
                .setGone(R.id.video_selector_view,type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO)
                .setText(R.id.tv_selector,a)
                .setText(R.id.tv_duration,item.fileType == TCVideoFileInfo.FILE_TYPE_VIDEO ? TCUtils.formattedTime(item.duration / 1000):"");

        if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_PIC){
            helper.getView(R.id.tv_selector).setSelected(selectorList.contains(helper.getLayoutPosition()));
            Glide.with(mContext).load(item.filePath).placeholder(R.mipmap.tt_icon_choose_img_base_bg).override(360,360).into((ImageView) helper.getView(R.id.iv_thumb));
        }else{
//            helper.getView(R.id.video_selector_view).setSelected(selectorList.contains(helper.getLayoutPosition()));
            Glide.with(mContext).load(Uri.fromFile(new File(item.filePath))).placeholder(R.mipmap.tt_icon_choose_img_base_bg).override(360,360).into((ImageView) helper.getView(R.id.iv_thumb));
        }
    }

    public void selector(int position){
        int oleSelector = -1;

        if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO){
            if (selectorList.size()>0)
                oleSelector = selectorList.get(0);
            selectorList.clear();
            if (getData().get(position).duration>3*60*1000){
                PromptHelper.showToast(mContext,"视频过长");
            }else {
                if (!selectorList.contains(position))
                    selectorList.add(position);
            }
        }else{
            if (selectorList.contains(position)) {
                selectorList.remove(Integer.valueOf(position));
            }else{
//            if (videoFrom == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO){
//                if (selectorList.size()>0)
//                    oleSelector = selectorList.get(0);
//                selectorList.clear();
//                if (getData().get(position).duration>3*60*1000){
//                    PromptHelper.showToast(mContext,"视频过长");
//                }else {
//                    selectorList.add(position);
//                }
//            }else{
//                if (selectorList.size()>=12){
//                    PromptHelper.showToast(mContext,"最多选择12张图片");
//                    return;
//                }
//                selectorList.add(position);
//            }
                if (selectorList.size()>=12){
                    PromptHelper.showToast(mContext,"最多选择12张图片");
                    return;
                }
                selectorList.add(position);
            }

        }
        EventBus.getDefault().post(new TTChoosEvent(type,selectorList.size()));
//        notifyDataSetChanged();
        if (type == ChooseFilePresenterImpl.TYPE_CHOOSE_VIDEO && oleSelector != -1){
            notifyItemChanged(oleSelector);
        }
        if (!selectorList.contains(position))
            notifyItemChanged(position);
        for (Integer integer : selectorList) {
            notifyItemChanged(integer);
        }
    }


    public int getSelectorSize(){
        return selectorList.size();
    }

    public List<TTChooseFile> getSelectorList(){
        List<TTChooseFile> list = new ArrayList<>();
        for (Integer integer : selectorList) {
            list.add(getData().get(integer));
        }
        return list;
    }
}
