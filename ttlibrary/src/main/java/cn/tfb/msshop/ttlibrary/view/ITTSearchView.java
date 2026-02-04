package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/28)
 */
public interface ITTSearchView extends BaseView {

    void getSearchSuccess(SearchInfo searchInfos, boolean isMore);

    void getSearchHotSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore);

    void getSearchReulstSuccess(SearchReusltInfo searchHotInfo, boolean isMore, String content);
}
