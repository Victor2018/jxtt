package cn.tfb.msshop.ttlibrary.adapter;

import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;

/**
 * @author AJY
 * @date 2019/10/18
 * @description
 */
public class TTShopWindowProductAdapter extends BaseQuickAdapter<TTShopWindowProductInfo,BaseViewHolder> {
    private DecimalFormat df;

    private boolean isEdit; //是否编辑状态

    private List<TTShopWindowProductInfo> selectList = new ArrayList<>();


    public TTShopWindowProductAdapter(RecyclerView recyclerView) {
        super(R.layout.rv_product_cell);
        bindToRecyclerView(recyclerView);
        df = new DecimalFormat("0.00");
    }

    @Override
    protected void convert(BaseViewHolder helper, TTShopWindowProductInfo item) {
        helper.setText(R.id.tv_product_title,item.relResTitle)
                .setVisible(R.id.tv_price, !TextUtils.isEmpty(item.mproMallPrice) && !(Double.parseDouble(item.mproMallPrice) == 0))
                .setText(R.id.tv_price,"¥" + df.format(TextUtils.isEmpty(item.mproMallPrice)?0:Double.parseDouble(item.mproMallPrice)))
                .setVisible(R.id.tv_order_earn,item.pmdAmount != 0)
                .setText(R.id.tv_order_earn,"预计每单赚¥" + df.format(item.pmdAmount))
                .setText(R.id.tv_add,"添加")
                .addOnClickListener(R.id.tv_add)
                .setGone(R.id.tv_add,false)
                .setVisible(R.id.iv_server_label,item.relResTyp == 1)
                .setGone(R.id.iv_check,isEdit);
        helper.getView(R.id.tv_add).setPadding((int)mContext.getResources().getDimension(R.dimen.dp_35),0,
                (int)mContext.getResources().getDimension(R.dimen.dp_35),0);
        Glide.with(mContext).load(item.relMainPic).placeholder(R.mipmap.ic_goods_place_holder).into((ImageView) helper.getView(R.id.iv_product_img));
        helper.getView(R.id.iv_check).setSelected(selectList.contains(item));
    }

    public boolean isEdit() {
        return isEdit;
    }

    /**
     * 开关编辑
     */
    public void toggleEdit(){
        this.isEdit = !isEdit;
        selectList.clear();
        notifyDataSetChanged();
    }

    /**
     * 取消全选
     */
    public void clearAll(){
        selectList.clear();
        notifyDataSetChanged();
    }

    /**
     * 全选
     */
    public void selectAll(){
        selectList = new ArrayList<>(getData());
        notifyDataSetChanged();
    }

    /**
     * 选中/取消选中对象
     * @param position
     */
    public void selectItem(int position){
        TTShopWindowProductInfo info = getData().get(position);
        if (selectList.contains(info)){
            selectList.remove(info);
        }else {
            selectList.add(getData().get(position));
        }
        notifyItemChanged(position);
    }

    /**
     * 获取选中的数量
     * @return
     */
    public int getSelectCount(){
        return selectList.size();
    }

    /**
     * 拼接选中对象的ID
     * @return
     */
    public String getSelectListId(){
        StringBuilder builder = new StringBuilder();
        for (TTShopWindowProductInfo info : selectList) {
            if (builder.length() != 0 && !TextUtils.isEmpty(builder.toString())){
                builder.append(",");
            }
            builder.append(info.id);
        }
        return builder.toString();
    }


    public void delSelect(){
        getData().removeAll(selectList);
        selectList.clear();
        notifyDataSetChanged();
    }

    /**
     * 判断是否全选
     * @return
     */
    public boolean isSelectAll(){
        return selectList.size() == getData().size();
    }
}
