package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.location.AMapLocation;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.decoration.SimpleListDividerDecorator;
import com.mvp.base.presenter.BasePresenter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.util.ArrayList;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/19)
 */
public class SelectLocationActivity extends BaseActivity implements PoiSearch.OnPoiSearchListener, TextView.OnEditorActionListener, LocationUtil.LocationListener {

    private static final String KEY_LAT = "key_lat";
    private static final String KEY_LON = "key_lon";
    private static final String KEY_ADDRESS_INFO = "";
    private static final String KEY_ADDRESS = "key_address";

    RecyclerView recyclerView;
    EditText etSearch;
    TextView tvSearch;

    PoiSearch poiSearch;
    InputMethodManager imm;

    RelativeLayout searchLayout;
    TextView homeTownAddressTv;
    ProgressActivity progressLayout;
    SmartRefreshLayout refreshLayout;

    private double latitude = 360, longitude = 360;

    private int PageNum = 1;

    private boolean isMore = false;

    private AddressAdapter mAdapter = new AddressAdapter();

    private PoiItem firstItem;

    public static void start(Object o, double latitude, double longitude, String address, int requestCode) {
        Context context = null;
        if (o instanceof Activity) {
            context = (Context) o;
        } else if (o instanceof Fragment) {
            context = ((Fragment) o).getContext();
        }
        Intent starter = new Intent(context, SelectLocationActivity.class);
        starter.putExtra(KEY_LAT, latitude);
        starter.putExtra(KEY_LON, longitude);
        starter.putExtra(KEY_ADDRESS, address);
        if (o instanceof Activity) {
            ((Activity) o).startActivityForResult(starter, requestCode);
        } else if (o instanceof Fragment) {
            ((Fragment) o).startActivityForResult(starter, requestCode);
        }
    }

    public static void start(Object o, double latitude, double longitude, AddressInfo info, int requestCode) {
        Context context = null;
        if (o instanceof Activity) {
            context = (Context) o;
        } else if (o instanceof Fragment) {
            context = ((Fragment) o).getContext();
        }
        Intent starter = new Intent(context, SelectLocationActivity.class);
        starter.putExtra(KEY_LAT, latitude);
        starter.putExtra(KEY_LON, longitude);
        starter.putExtra(KEY_ADDRESS_INFO, info);
        if (o instanceof Activity) {
            ((Activity) o).startActivityForResult(starter, requestCode);
        } else if (o instanceof Fragment) {
            ((Fragment) o).startActivityForResult(starter, requestCode);
        }
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_select_location;
    }

    @Override
    protected void initView() {
        recyclerView = findViewById(R.id.recyclerView);
        etSearch = findViewById(R.id.et_search);
        tvSearch = findViewById(R.id.tv_search);
        searchLayout = findViewById(R.id.search_view_layout);
        homeTownAddressTv = findViewById(R.id.home_town_address_tv);
        progressLayout = findViewById(R.id.progress_layout);
        refreshLayout = findViewById(R.id.refresh_layout);

        tvSearch.setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {
    }

    @Override
    protected void initData() {
        PoiSearch.Query query = new PoiSearch.Query("","110000|120000|130000" ,"");
        poiSearch = new PoiSearch(this, query);
        imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        etSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        etSearch.setOnEditorActionListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new SimpleListDividerDecorator(ContextCompat.getDrawable(mContext, R.drawable.list_divider_h), true));
        recyclerView.setAdapter(mAdapter);
        mAdapter.setEnableLoadMore(true);
        mAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                startPoiSearch(latitude, longitude, true);
            }
        }, recyclerView);

        latitude = getIntent().getDoubleExtra(KEY_LAT, 360);
        longitude = getIntent().getDoubleExtra(KEY_LON, 360);
        String address = getIntent().getStringExtra(KEY_ADDRESS);
        AddressInfo info = (AddressInfo) getIntent().getSerializableExtra(KEY_ADDRESS_INFO);
        if (info != null) {
            firstItem = new PoiItem("home", new LatLonPoint(Double.parseDouble(info.latitude), Double.parseDouble(info.longitude)), info.address, "");
        } else {
            firstItem = new PoiItem("home", new LatLonPoint(latitude, longitude), address, "");
        }
        poiSearch.setOnPoiSearchListener(this);
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshPoi();
            }
        });

        progressLayout.showLoading();
//        if (latitude >= 360 || longitude >= 360) {
//            refreshPoi();
//            return;
//        }
//        startPoiSearch(latitude, longitude, false);
        refreshPoi();
    }

    private void refreshPoi() {
        isMore = false;
        PermissionUtils.permission(PermissionConstants.LOCATION)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        LocationUtil.getInstance().getLocation(SelectLocationActivity.this);
                    }

                    @Override
                    public void onDenied() {
                        progressLayout.showError(null,"获取附近位置，需要授予定位权限。","","前往授权",new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                refreshPoi();
                            }
                        });
                    }
                })
                .request();
    }

    private void startPoiSearch(double latitude, double longitude, boolean isMore) {
        this.isMore = isMore;
        if (isMore) {
            PageNum++;
        } else {
            PageNum = 1;
        }
        poiSearch.getQuery().setPageNum(PageNum);
        int pageSize = 30;
        poiSearch.getQuery().setPageSize(pageSize);
        poiSearch.setBound(new PoiSearch.SearchBound(new LatLonPoint(latitude,
                longitude), 2000));
        poiSearch.searchPOIAsyn();
    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void onPoiSearched(final PoiResult poiResult, int i) {
        refreshLayout.finishRefresh(true);
        if (poiResult == null) {
            if (isMore) {
                PageNum--;
                mAdapter.loadMoreFail();
            } else {
                progressLayout.showError(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startPoiSearch(latitude, longitude, isMore);
                    }
                });
            }
            PromptHelper.showToast(this, "未搜索到结果");
            return;
        }

        if (poiResult.getPois() == null || poiResult.getPois().size() == 0) {
            if (isMore) {
                PageNum--;
                mAdapter.loadMoreEnd();
            } else {
                progressLayout.showEmpty(null, "没有数据", "未搜索到附近数据");
            }
            PromptHelper.showToast(this, "未搜索到结果");
            return;
        }
        if (isMore) {
            mAdapter.addData(poiResult.getPois());
            mAdapter.loadMoreComplete();
        } else {
            progressLayout.showContent();
            ArrayList<PoiItem> list = poiResult.getPois();
            list.add(0, firstItem);
            mAdapter.setNewData(list);
            mAdapter.disableLoadMoreIfNotFullPage();
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        if (v.getId() == R.id.tv_search) {
            tvSearch.setVisibility(View.GONE);
            etSearch.setEnabled(true);
            etSearch.setHint("搜索附近位置");
            etSearch.requestFocus();
            imm.showSoftInput(etSearch, 0);
        }
    }

    @Override
    public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
            if (TextUtils.isEmpty(etSearch.getText().toString())) {
                PromptHelper.showToast(this, "请输入具体地址");
                return false;
            }

            imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
            PoiSearch.Query query = new PoiSearch.Query(etSearch.getText().toString(), "");
            poiSearch = new PoiSearch(this, query);
            poiSearch.setBound(new PoiSearch.SearchBound(new LatLonPoint(
                    Constants.LocationConstants.sLatitude,
                    Constants.LocationConstants.sLongitude), 5000));
            poiSearch.setOnPoiSearchListener(this);
            poiSearch.searchPOIAsyn();
            return true;
        }
        return false;
    }

    @Override
    public void onLocationSuccess(AMapLocation aMapLocation,boolean isHistory) {
        latitude = aMapLocation.getLatitude();
        longitude = aMapLocation.getLongitude();
        startPoiSearch(aMapLocation.getLatitude(), aMapLocation.getLongitude(), isMore);
    }

    @Override
    public void onLocationDisable(boolean hasHistory) {
        if (!hasHistory) {
            progressLayout.showEmpty(null, "选择位置需要使用定位服务，请开启定位服务。", "", "前往开启", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                getLocation();
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivityForResult(intent, 0x56);
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LocationUtil.getInstance().removeLocationListener(this);
    }

    class AddressAdapter extends BaseQuickAdapter<PoiItem, BaseViewHolder> {

        AddressAdapter() {
            super(R.layout.item_select_location);
            setOnItemClickListener(new OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    PoiItem item = getData().get(position);
                    Intent intent = new Intent();
                    if (!"home".equals(item.getPoiId())) {
                        intent.putExtra(Constants.LocationConstants.LOCATION, item.getProvinceName() + item.getCityName() + item.getAdName() + item.getTitle());
                        intent.putExtra(Constants.LocationConstants.LATITUDE, item.getLatLonPoint().getLatitude());
                        intent.putExtra(Constants.LocationConstants.LONGITUDE, item.getLatLonPoint().getLongitude());
                    } else {
                        intent.putExtra(Constants.LocationConstants.LOCATION, item.getTitle());
                        intent.putExtra(Constants.LocationConstants.LATITUDE, item.getLatLonPoint().getLatitude());
                        intent.putExtra(Constants.LocationConstants.LONGITUDE, item.getLatLonPoint().getLongitude());
                    }
                    setResult(RESULT_OK, intent);
                    finish();
                }
            });
        }

        @Override
        protected void convert(BaseViewHolder helper, PoiItem item) {
            helper.setText(R.id.tv_address, item.getTitle());
        }
    }
}
