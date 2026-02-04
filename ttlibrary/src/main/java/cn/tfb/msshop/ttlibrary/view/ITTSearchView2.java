package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.adapter.SearchReulstUserAdapter;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;

public interface ITTSearchView2 extends BaseView {

    void getSearchSuccess(SearchInfo searchInfos, boolean isMore);

    void getSearchReulstSuccess(SearchInfo searchHotInfo, boolean isMore, String content);

    void getSearchHotSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore);

    void getFindUserInSquareSuccess(List<SearchUserResultInfo> userResultInfo);

    void getProductListSuccess(List<ProductInfo> list, boolean isMore);

    void getShopTypeDescSuccess(SearchShopOpenInfo searchShopOpenInfo, boolean isMore);

}
