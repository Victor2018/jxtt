package cn.tfb.msshop.ttlibrary.widget.adapter;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/4/17)
 */
public class SelectAreaAdapter extends RecyclerView.Adapter<SelectAreaAdapter.RvViewHolder> {

    private LayoutInflater mLayoutInflater;
    private Context mContext;
    private List<String> mDatas;
    private OnItemClickInteractor onItemClickInteractor;
    private String provinceSel;
    private String citySel;
    private String countySel;
    private String townSel;

    public void setProvinceSel(String provinceSel) {
        this.provinceSel = provinceSel;
    }

    public void setCitySel(String citySel) {
        this.citySel = citySel;
    }

    public void setCountySel(String countySel) {
        this.countySel = countySel;
    }

    public void setTownSel(String townSel) {
        this.townSel = townSel;
    }

    public void setEmpty() {
        this.provinceSel = "";
        this.citySel = "";
        this.countySel = "";
        this.townSel = "";
    }

    public void setOnItemClickInteractor(OnItemClickInteractor onItemClickInteractor) {
        this.onItemClickInteractor = onItemClickInteractor;
    }

    public SelectAreaAdapter(Context mContext, List<String> datas) {
        this.mContext = mContext;
        this.mDatas = datas;
        mLayoutInflater = LayoutInflater.from(mContext);
    }

    @Override
    public RvViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = mLayoutInflater.inflate(R.layout.item_delivery_address, null);
        return new RvViewHolder(view);
    }

    @Override
    public void onBindViewHolder(RvViewHolder holder, final int position) {
        String entity = mDatas.get(position);
        if (entity == null) return;
        holder.tv_address.setText(entity);
        if (entity.equals(provinceSel) || entity.equals(citySel) || entity.equals(countySel) || entity.equals(townSel)) {
            holder.tv_address.setTextColor(mContext.getResources().getColor(R.color.color_ff6619));
        } else {
            holder.tv_address.setTextColor(mContext.getResources().getColor(R.color.color_666666));
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onItemClickInteractor != null) {
                    onItemClickInteractor.onItemClick(view, position);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return mDatas.size();
    }

    public class RvViewHolder extends RecyclerView.ViewHolder {
        TextView tv_address;

        public RvViewHolder(View itemView) {
            super(itemView);
            tv_address = itemView.findViewById(R.id.delivery_address_tv_address);
        }
    }

    public interface OnItemClickInteractor {
        void onItemClick(View v, int position);
    }
}
