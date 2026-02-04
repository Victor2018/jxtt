package cn.tfb.msshop.ttlibrary.ugccommon;

import android.content.Context;
import android.net.Uri;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import cn.tfb.msshop.ttlibrary.R;

import java.io.File;
import java.util.ArrayList;

import cn.tfb.msshop.ttlibrary.common.utils.TCUtils;
import cn.tfb.msshop.ttlibrary.common.view.MToast;

public class TCVideoEditerListAdapter extends RecyclerView.Adapter<TCVideoEditerListAdapter.ViewHolder> {


    public static final int TYPE_CHOOS_PIC = 1;
    public static final int TYPE_CHOOS_VIDEO = 2;

    private Context mContext;
    private ArrayList<TCVideoFileInfo> data = new ArrayList<TCVideoFileInfo>();
    private int mLastSelected = -1;
    private int type = 1;
    private ArrayList<TCVideoFileInfo> inOrderFileInfoList = new ArrayList<>();

    public TCVideoEditerListAdapter(Context context,int type) {
        mContext = context.getApplicationContext();
        this.type = type;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = View.inflate(parent.getContext(), R.layout.ugc_tt_item_ugc_video, null);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, final int position) {
        TCVideoFileInfo fileInfo = data.get(position);
        holder.tvSelected.setText("");
        holder.tvSelected.setSelected(fileInfo.isSelected());
        int a = inOrderFileInfoList.indexOf(fileInfo);

        if (type == 1){
            holder.duration.setVisibility(View.GONE);
            holder.ivPlayIcon.setVisibility(View.GONE);
            holder.tvSelected.setVisibility(View.VISIBLE);
        }else{
            holder.duration.setVisibility(View.VISIBLE);
            holder.ivPlayIcon.setVisibility(View.VISIBLE);
            holder.tvSelected.setVisibility(View.GONE);
        }

        if (a >-1) {
            a = a + 1;
            holder.tvSelected.setText(a+"");
        }else{
            holder.tvSelected.setText("");
        }
        if(fileInfo.getFileType() == TCVideoFileInfo.FILE_TYPE_PICTURE){
            holder.duration.setText("");
//            holder.tvSelected.setVisibility(View.VISIBLE);
        }else{
            holder.duration.setText(TCUtils.formattedTime(fileInfo.getDuration() / 1000));
//            holder.tvSelected.setVisibility(View.GONE);
        }
        Glide.with(mContext).load(Uri.fromFile(new File(fileInfo.getFilePath()))).dontAnimate().into(holder.thumb);
        holder.thumb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addItemSelector(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView thumb;
        private final TextView duration;
        private final TextView tvSelected;
        private final ImageView ivPlayIcon;

        public ViewHolder(final View itemView) {
            super(itemView);
            thumb = (ImageView) itemView.findViewById(R.id.iv_thumb);
            duration = (TextView) itemView.findViewById(R.id.tv_duration);
            tvSelected = (TextView) itemView.findViewById(R.id.tv_selector);
            ivPlayIcon = (ImageView) itemView.findViewById(R.id.iv_play_icon);
        }
    }

    public ArrayList<TCVideoFileInfo> getMultiSelected() {
        ArrayList<TCVideoFileInfo> infos = new ArrayList<TCVideoFileInfo>();

        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).isSelected()) {
                infos.add(data.get(i));
            }
        }
        return infos;
    }

    public ArrayList<TCVideoFileInfo> getInOrderMultiSelected(){
        return inOrderFileInfoList;
    }

    public TCVideoFileInfo getSingleSelected() {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).isSelected()) {
                return data.get(i);
            }
        }
        return null;
    }

    public void addAll(ArrayList<TCVideoFileInfo> files) {
        try {
            this.data.clear();
            this.data.addAll(files);
        } catch (Exception e) {
            e.printStackTrace();
        }
        notifyDataSetChanged();
    }


    public void addItemSelector(int position){
        if(inOrderFileInfoList == null){
            inOrderFileInfoList = new ArrayList<>();
        }

        TCVideoFileInfo fileInfo = data.get(position);

        if (fileInfo.isSelected()) {
            fileInfo.setSelected(false);
            for (int i = 0; i < inOrderFileInfoList.size(); i++){
                TCVideoFileInfo tcVideoFileInfo = inOrderFileInfoList.get(i);
                if(tcVideoFileInfo.getFilePath().equals(fileInfo.getFilePath())){
                    inOrderFileInfoList.remove(i);
                    break;
                }
            }
        } else {
            if (type == TYPE_CHOOS_PIC){
                if (inOrderFileInfoList.size()>=12){
                    MToast.show(mContext,"最多选择12张图片");
                    return;
                }
                fileInfo.setSelected(true);
                inOrderFileInfoList.add(fileInfo);
            }else{
                inOrderFileInfoList.clear();
                fileInfo.setSelected(true);
                inOrderFileInfoList.add(fileInfo);
            }
        }
    }

    public void changeSingleSelection(int position) {
        if (mLastSelected != -1) {
            data.get(mLastSelected).setSelected(false);
        }
        notifyItemChanged(mLastSelected);

        TCVideoFileInfo info = data.get(position);
        info.setSelected(true);
        notifyItemChanged(position);







        mLastSelected = position;
    }

    public void changeMultiSelection(int position) {
        if(inOrderFileInfoList == null){
            inOrderFileInfoList = new ArrayList<>();
        }


        TCVideoFileInfo fileInfo = data.get(position);

        if (fileInfo.isSelected()) {
            fileInfo.setSelected(false);
            for (int i = 0; i < inOrderFileInfoList.size(); i++){
                TCVideoFileInfo tcVideoFileInfo = inOrderFileInfoList.get(i);
                if(tcVideoFileInfo.getFilePath().equals(fileInfo.getFilePath())){
                    inOrderFileInfoList.remove(i);
                    break;
                }
            }
        } else {
            if (inOrderFileInfoList.size()>=12){
                MToast.show(mContext,"最多选择12张图片");
                return;
            }
            fileInfo.setSelected(true);
            inOrderFileInfoList.add(fileInfo);
        }
        notifyDataSetChanged();
    }

}
