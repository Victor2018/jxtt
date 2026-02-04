package cn.tfb.msshop.ttlibrary.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.text.SpannableString;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.videoediter.common.widget.BaseRecyclerAdapter;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.KeywordUtil;

/**
 * 小视频列表的Adapter
 * 列表项布局格式: R.layout.listview_ugc_item
 * 列表项数据格式: TCLiveInfo
 */

public class TTSearchAdapter extends BaseRecyclerAdapter<TTSearchAdapter.VideoVideoHolder> {

    private List<String> mList;
    private Context mContext;
    private String searchKey;

    public TTSearchAdapter(Context context, List<String> list) {
        mContext = context;
        mList = list;
    }

    public void setSearchKey(String searchKey) {
        this.searchKey = searchKey;
    }

    @Override
    public void onBindVH(VideoVideoHolder holder, int position) {
        final String data = mList.get(position);
        if (data == null) return;
        SpannableString string = KeywordUtil.matcherSearchTitle(mContext.getResources().getColor(R.color.color_ff6619), data, searchKey);
        holder.tvStr.setText(string);
    }

    @Override
    public VideoVideoHolder onCreateVH(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tt_search, null);
        return new VideoVideoHolder(itemView);
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    public static class VideoVideoHolder extends RecyclerView.ViewHolder {

        TextView tvStr;

        public VideoVideoHolder(View itemView) {
            super(itemView);
            tvStr = itemView.findViewById(R.id.tv_str);
        }
    }
}


