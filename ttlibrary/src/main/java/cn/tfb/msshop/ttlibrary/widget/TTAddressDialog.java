package cn.tfb.msshop.ttlibrary.widget;

import android.content.DialogInterface;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressBean;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressEvent;

public class TTAddressDialog extends BaseDialog implements View.OnClickListener {

    public static final int TYPE_PROVINCE = 0;
    public static final int TYPE_CITY = 1;
    public static final int TYPE_COUNTY = 2;
    public static final int TYPE_TOWN = 3;

    private boolean isFirst = true;

    ImageView ivCancel;
    TextView tvProvince;
    TextView tvCity;
    TextView tvArea;
    TextView tvStreet;
    RecyclerView commonListRv;
    ProgressActivity commonListProgress;

    private TownListAdapter mAdapter = new TownListAdapter();

    private List<AddressBean> provinceList;

    private List<AddressBean> cityList;

    private List<AddressBean> countyList;

    private List<AddressBean> townList;

    private AddressBean proince;
    private AddressBean city;
    private AddressBean county;
    private AddressBean town;

    private int type;

    private int code;

    @Override
    protected int bindDialogLayout() {
        return R.layout.dialog_tt_select_addres;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        ivCancel = view.findViewById(R.id.iv_cancel);
        tvProvince = view.findViewById(R.id.tv_province);
        tvCity = view.findViewById(R.id.tv_city);
        tvArea = view.findViewById(R.id.tv_area);
        tvStreet = view.findViewById(R.id.tv_street);
        commonListRv = view.findViewById(R.id.common_list_rv);
        commonListProgress = view.findViewById(R.id.common_list_progress);

        ivCancel.setOnClickListener(this);
        tvProvince.setOnClickListener(this);
        tvCity.setOnClickListener(this);
        tvArea.setOnClickListener(this);
        tvStreet.setOnClickListener(this);

        setGravity(Gravity.BOTTOM);
        RvUtils.with(getContext()).adapter(mAdapter).into(commonListRv);
        refreshSelector();
        if (isFirst) {
            isFirst = false;
            getAddressBeanList();
        }
        setAnimations(R.style.BottomDialog_Animation);
    }

    long lastClick;

    @Override
    public void onClick(View view) {
        if (System.currentTimeMillis()-lastClick<500) return;
        lastClick = System.currentTimeMillis();
        int i = view.getId();
        if (i == R.id.iv_cancel) {
            dismiss();
        } else if (i == R.id.tv_province) {
            commonListProgress.showLoading();
            type = TYPE_PROVINCE;
            code = 0;
            city = null;
            county = null;
            town = null;
            if (listener!=null) listener.onAddressSelected(TYPE_PROVINCE,"",false);
            refreshSelector();
            refreshAdapter();
        } else if (i == R.id.tv_city) {
            commonListProgress.showLoading();
            type = TYPE_CITY;
            code = proince.fd_area_code;
            county = null;
            town = null;
            if (listener!=null) listener.onAddressSelected(TYPE_CITY,"",false);
            refreshSelector();
            refreshAdapter();
        } else if (i == R.id.tv_area) {
            commonListProgress.showLoading();
            type = TYPE_COUNTY;
            code = city.fd_area_code;
            town = null;
            if (listener!=null) listener.onAddressSelected(TYPE_COUNTY,"",false);
            refreshSelector();
            refreshAdapter();
        } else if (i == R.id.tv_street) {
        }
    }

    private void refreshSelector() {
        tvProvince.setSelected(type == TYPE_PROVINCE);
        tvCity.setSelected(type == TYPE_CITY);
        tvArea.setSelected(type == TYPE_COUNTY);
        tvStreet.setSelected(type == TYPE_TOWN);

        tvCity.setVisibility(type >= 1 ? View.VISIBLE : View.INVISIBLE);
        tvArea.setVisibility(type >= 2 ? View.VISIBLE : View.INVISIBLE);
        tvStreet.setVisibility(type >= 3 ? View.VISIBLE : View.INVISIBLE);

        tvProvince.setText(proince == null ? "请选择" : proince.fd_area_name);
        tvCity.setText(city == null ? "请选择" : city.fd_area_name);
        tvArea.setText(county == null ? "请选择" : county.fd_area_name);
        tvStreet.setText(town == null ? "请选择" : town.fd_area_name);

    }


    private void refreshAdapter() {
        if (type == TYPE_PROVINCE) {
            if (provinceList == null || provinceList.size() < 1) {
                getAddressBeanList();
            } else {
                mAdapter.setNewData(provinceList);
                commonListRv.smoothScrollToPosition(0);
                commonListProgress.showContent();
            }
        } else {
            getAddressBeanList();
        }
    }

    private void getAddressBeanList() {
        HashMap<String, String> map = new HashMap<>();
        map.put("code", code+"");
        NetWorkRequest.getAddressList(getContext(), map, new IResponseListener<List<AddressBean>>() {
            @Override
            public void onSuccess(List<AddressBean> addressBeans) {
                if (addressBeans == null || addressBeans.size() < 1) {
                    setResult(type-1);
                    dismiss();
                    return;
                }
                if (type == TYPE_PROVINCE) {
                    provinceList = addressBeans;
                    mAdapter.setNewData(provinceList);
                } else if (type == TYPE_CITY) {
                    cityList = addressBeans;
                    mAdapter.setNewData(cityList);
                } else if (type == TYPE_COUNTY) {
                    countyList = addressBeans;
                    mAdapter.setNewData(countyList);
                } else if (type == TYPE_TOWN) {
                    townList = addressBeans;
                    mAdapter.setNewData(townList);
                }
                commonListRv.smoothScrollToPosition(0);
                commonListProgress.showContent();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                commonListProgress.showError(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        getAddressBeanList();
                    }
                });
            }
        });
    }

    public void  show(FragmentManager manager, int type){
        this.type = type;
        super.show(manager, "TTAddressDialog");
    }

    private void setResult(int level) {
        AddressEvent event = new AddressEvent();
        if (proince!=null) {
            event.province = proince.fd_area_name;
        }else{
            return;
        }
        if (city!=null) {
            event.city = city.fd_area_name;
        }
        if (county != null && !TextUtils.isEmpty(county.fd_area_name)){
            event.area = county.fd_area_name;
            event.areaId = county.fd_area_code;
        }else {
            event.area = "";
        }
        if (town != null && !TextUtils.isEmpty(town.fd_area_name)) {
            event.town = town.fd_area_name;
            event.townId = town.fd_area_code;
        } else {
            event.town = "";
        }
        if (proince!=null) {
            event.provinceId = proince.fd_area_code;
        }
        if (city!=null) {
            event.cityId = city.fd_area_code;
        }
        event.level = level;
        EventBus.getDefault().post(event);
    }

    private OnAddressSelectorListener listener;

    public void setOnAddressSelectorListener(OnAddressSelectorListener listener) {
        this.listener = listener;
    }

    class TownListAdapter extends BaseQuickAdapter<AddressBean, BaseViewHolder> {

        public TownListAdapter() {
            super(R.layout.tt_town_list_item_view);
            setOnItemClickListener(new OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                    if (System.currentTimeMillis()-lastClick<500) return;
                    lastClick = System.currentTimeMillis();
                    switch (type) {
                        case TYPE_PROVINCE:
                            proince = getData().get(position);
                            code = proince.fd_area_code;
                            tvProvince.setText(proince.fd_area_name);
                            if (listener!=null) listener.onAddressSelected(TYPE_PROVINCE,proince.fd_area_name,true);
                            break;
                        case TYPE_CITY:
                            city = getData().get(position);
                            code = city.fd_area_code;
                            tvCity.setText(city.fd_area_name);
                            if (listener!=null) listener.onAddressSelected(TYPE_CITY,city.fd_area_name,true);
                            break;
                        case TYPE_COUNTY:
                            county = getData().get(position);
                            code = county.fd_area_code;
                            tvArea.setText(county.fd_area_name);
                            if (listener!=null) listener.onAddressSelected(TYPE_COUNTY,county.fd_area_name,true);
                            break;
                        case TYPE_TOWN:
                            town = getData().get(position);
                            code = town.fd_area_code;
                            tvStreet.setText(town.fd_area_name);
                            if (listener!=null) listener.onAddressSelected(TYPE_TOWN,town.fd_area_name,true);
                            break;
                    }

                    if (type < 3) {
                        type++;
                        commonListProgress.showLoading();
                        getAddressBeanList();
                        refreshSelector();
                    } else {
                        setResult(type);
                        dismiss();
                    }
                }
            });
        }

        @Override
        protected void convert(BaseViewHolder helper, AddressBean item) {
            helper.setText(R.id.item_name, item.fd_area_name);
            AddressBean selector = null;
            boolean isSelector = false;

            switch (type) {
                case TYPE_PROVINCE:
                    selector = proince;
                    break;
                case TYPE_CITY:
                    selector = city;
                    break;
                case TYPE_COUNTY:
                    selector = county;
                    break;
                case TYPE_TOWN:
                    selector = town;
                    break;
            }

            if (selector != null) {
                if (item.fd_area_code == selector.fd_area_code)
                    isSelector = true;
            }

            helper.getView(R.id.item_name).setSelected(isSelector);
        }
    }

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        setResult(type);
    }

    public interface OnAddressSelectorListener{
        void onAddressSelected(int type, String name, boolean isNew);
    }
}
