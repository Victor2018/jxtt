package cn.tfb.msshop.ttlibrary.util;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.ui.addressbook.charindexview.CN;

public class BrvahUtils {

    public static <T> void setData(BaseQuickAdapter<T, BaseViewHolder> adapter, List<T> list, boolean isMore) {
        if (isMore) {
            if (list == null) {
                adapter.loadMoreEnd();
                return;
            }
            if (list.size() < cn.tfb.msshop.ttlibrary.TTConstant.PAGE_SIZE)
                adapter.loadMoreEnd();
            else adapter.loadMoreComplete();
            adapter.addData(list);
        } else {
            adapter.setNewData(list);
            adapter.disableLoadMoreIfNotFullPage();
        }
    }

    public static <T> void setData(BaseQuickAdapter<T, BaseViewHolder> adapter, List<T> list, boolean isMore,int pageSize) {
        if (isMore) {
            if (list == null) {
                adapter.loadMoreEnd();
                return;
            }
            if (list.size() < pageSize)
                adapter.loadMoreEnd();
            else adapter.loadMoreComplete();
            adapter.addData(list);
        } else {
            adapter.setNewData(list);
            adapter.disableLoadMoreIfNotFullPage();
        }
    }


    public static <T extends CN> void setData2(BaseQuickAdapter<T, BaseViewHolder> adapter, List<T> list, boolean isMore) {
        if (isMore) {
            if (list == null) {
                adapter.loadMoreEnd();
                return;
            }
            if (list.size() < TTConstant.PAGE_SIZE)
                adapter.loadMoreEnd();
            else adapter.loadMoreComplete();
            adapter.addData(list);
        } else {
            adapter.setNewData(list);
            adapter.disableLoadMoreIfNotFullPage();
        }
    }

}
