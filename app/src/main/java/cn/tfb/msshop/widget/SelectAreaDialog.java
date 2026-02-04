package cn.tfb.msshop.widget;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;


import com.mvp.base.widget.ProgressActivity;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import cn.tfb.msshop.R;
import cn.tfb.msshop.net.listener.IResponseListener;
import cn.tfb.msshop.net.netWork.NetWorkRequest;
import cn.tfb.msshop.widget.adapter.SelectAreaAdapter;
import cn.tfb.msshop.widget.entity.AddressEvent;
import cn.tfb.msshop.widget.entity.CodeAreaEntity;
import cn.tfb.msshop.widget.entity.FourLevelCityEntity;
import cn.tfb.msshop.widget.entity.FourLevelCountyEntity;
import cn.tfb.msshop.widget.entity.FourLevelEntity;

/**
 * <p>地址选择组件</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/7/17)
 */

public class SelectAreaDialog extends Dialog implements DialogInterface.OnDismissListener, SelectAreaAdapter.OnItemClickInteractor {

    @BindView(R.id.tv_province)
    TextView tvProvince;
    @BindView(R.id.tv_city)
    TextView tvCity;
    @BindView(R.id.tv_area)
    TextView tvCounty;
    @BindView(R.id.tv_street)
    TextView tvTown;
    @BindView(R.id.common_list_rv)
    RecyclerView commonListRv;
    @BindView(R.id.common_list_progress)
    ProgressActivity commonListProgress;

    private Context context;
    private LinkedList<FourLevelEntity> province = new LinkedList<>();//省
    private LinkedList<FourLevelCityEntity> city;//市
    private LinkedList<FourLevelCountyEntity> county;//区
    private LinkedList<CodeAreaEntity> codeAreaEntities;//县
    private List<String> mDatas = new ArrayList<>();

    private SelectAreaAdapter selectAreaAdapter;

    private boolean isSelectProvince;
    private boolean isSelectCity;
    private boolean isSelectArea;

    private String mProvince;
    private String mCity;
    private String mArea;
    private String mProvinceId;
    private String mCityId;
    private String mAreaId;
    private String townId;
    private String townName;

    public SelectAreaDialog(Context context) {
        super(context, R.style.BottomDialog);
        this.context = context;
        View view = View.inflate(context, R.layout.dialog_tt_select_addres, null);
        setContentView(view);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        params.width = context.getResources().getDisplayMetrics().widthPixels;
        view.setLayoutParams(params);
        setCanceledOnTouchOutside(true);
        getWindow().setGravity(Gravity.BOTTOM);
        getWindow().setWindowAnimations(R.style.BottomDialog_Animation);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        init(view);
        registerListener();
    }

    @Override
    public void show() {
        super.show();
        initData();
    }

    private void init(View view) {
        ButterKnife.bind(this, view);
        //省
        selectAreaAdapter = new SelectAreaAdapter(context, mDatas);
        commonListRv.setLayoutManager(new LinearLayoutManager(context));
        commonListRv.addItemDecoration(new SpacesItemDecoration(1, context.getResources().getDimensionPixelSize(R.dimen.dp_1), false));
        selectAreaAdapter.setOnItemClickInteractor(this);
        commonListRv.setAdapter(selectAreaAdapter);
    }

    private void registerListener() {
        setOnDismissListener(this);
    }

    private void initData() {
        commonListProgress.showLoading();
        NetWorkRequest.getProvince(context, null, responseListener);
    }

    private IResponseListener responseListener = new IResponseListener<LinkedList<FourLevelEntity>>() {
        @Override
        public void onSuccess(LinkedList<FourLevelEntity> entities) {
            if (entities == null || entities.size() == 0) {
                return;
            }

            province.clear();
            province.addAll(entities);
            mDatas.clear();
            for (FourLevelEntity entity : entities) {
                mDatas.add(entity.provincename);
            }
            selectAreaAdapter.notifyDataSetChanged();
            tvProvince.setSelected(true);
            commonListProgress.showContent();
        }

        @Override
        public void onFail(String retMsg, String retCode) {
            commonListProgress.showError(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    initData();
                }
            });
        }
    };

    private void getArea(final String code) {
        Map params = new HashMap();
        params.put("code", code);
        NetWorkRequest.getCodeArea(this.getContext(), params, new IResponseListener<LinkedList<CodeAreaEntity>>() {
            @Override
            public void onSuccess(LinkedList<CodeAreaEntity> entities) {
                if (entities == null || entities.size() == 0) {
                    setResult();
                    dismiss();
                    return;
                }

                codeAreaEntities = entities;
                mDatas.clear();
                for (CodeAreaEntity areaEntity : codeAreaEntities) {
                    mDatas.add(areaEntity.value);
                }

                tvTown.setVisibility(View.VISIBLE);
                tvCounty.setSelected(false);
                tvTown.setSelected(true);
                isSelectArea = true;
                selectAreaAdapter.notifyDataSetChanged();
                commonListRv.smoothScrollToPosition(0);
                commonListProgress.showContent();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                commonListProgress.showError(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        commonListProgress.showLoading();
                        getArea(code);
                    }
                });

            }
        });
    }

    @Override
    public void onDismiss(DialogInterface dialogInterface) {

    }

    @OnClick(R.id.iv_cancel)
    public void onClick() {
        dismiss();
    }

    @Override
    public void onItemClick(View v, int position) {
        if (!isSelectProvince) {
            FourLevelEntity entity = province.get(position);
            mProvinceId = entity.provinceid;
            mProvince = entity.provincename;
            isSelectProvince = true;
            city = entity.city;
            mDatas.clear();
            for (FourLevelCityEntity cityEntity : city) {
                mDatas.add(cityEntity.cityname);
            }
            selectAreaAdapter.setProvinceSel(mProvince);
            selectAreaAdapter.notifyDataSetChanged();
            tvProvince.setText(entity.provincename);
            tvProvince.setSelected(false);
            tvCity.setVisibility(View.VISIBLE);
            tvCity.setSelected(true);
            commonListRv.smoothScrollToPosition(0);
            return;
        }

        if (!isSelectCity) {
            FourLevelCityEntity entity = city.get(position);
            mCityId = entity.cityid;
            mCity = entity.cityname;
            isSelectCity = true;
            county = entity.county;
            mDatas.clear();
            for (FourLevelCountyEntity areaEntity : county) {
                mDatas.add(areaEntity.countyname);
            }
            selectAreaAdapter.setCitySel(mCity);
            selectAreaAdapter.notifyDataSetChanged();
            tvCity.setText(entity.cityname);
            tvCity.setSelected(false);
            tvCounty.setVisibility(View.VISIBLE);
            tvCounty.setSelected(true);
            commonListRv.smoothScrollToPosition(0);
            return;
        }

        if (!isSelectArea) {
            FourLevelCountyEntity entity = county.get(position);
            mAreaId = entity.countyid;
            mArea = entity.countyname;
            selectAreaAdapter.setCountySel(mArea);
            selectAreaAdapter.notifyDataSetChanged();
            tvCounty.setText(entity.countyname);
            getArea(mAreaId);
            return;
        }

        CodeAreaEntity entity = codeAreaEntities.get(position);
        townId = entity.id;
        townName = entity.value;
        tvTown.setText(townName);
        tvTown.setSelected(false);
        selectAreaAdapter.setTownSel(townName);
        selectAreaAdapter.notifyDataSetChanged();
        setResult();
        dismiss();
    }

    void setResult() {
        AddressEvent event = new AddressEvent();
        event.province = mProvince;
        event.city = mCity;
        event.area = mArea;
        if (!TextUtils.isEmpty(townName)) {
            event.town = townName;
        } else {
            event.town = "";
        }
        event.provinceId = mProvinceId;
        event.cityId = mCityId;
        event.areaId = mAreaId;
        event.townId = townId;
        EventBus.getDefault().post(event);
    }

    @OnClick({R.id.tv_province, R.id.tv_city, R.id.tv_area})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_province:
                mDatas.clear();
                for (FourLevelEntity entity : province) {
                    mDatas.add(entity.provincename);
                }
                selectAreaAdapter.setEmpty();
                selectAreaAdapter.notifyDataSetChanged();
                tvCity.setVisibility(View.INVISIBLE);
                tvCounty.setVisibility(View.INVISIBLE);
                tvTown.setVisibility(View.GONE);
                tvProvince.setText("请选择");
                tvProvince.setSelected(true);
                tvCity.setSelected(false);
                tvCounty.setSelected(false);
                tvTown.setSelected(false);
                tvCity.setText("请选择");
                tvCounty.setText("请选择");
                tvTown.setText("请选择");
                isSelectProvince = false;
                isSelectCity = false;
                isSelectArea = false;
                commonListRv.smoothScrollToPosition(0);
                break;
            case R.id.tv_city:
                mDatas.clear();
                for (FourLevelCityEntity entity : city) {
                    mDatas.add(entity.cityname);
                }
                selectAreaAdapter.setCitySel("");
                selectAreaAdapter.setCountySel("");
                selectAreaAdapter.setTownSel("");
                selectAreaAdapter.notifyDataSetChanged();
                tvCounty.setVisibility(View.INVISIBLE);
                tvTown.setVisibility(View.GONE);
                tvCity.setSelected(true);
                tvCounty.setSelected(false);
                tvTown.setSelected(false);
                tvCity.setText("请选择");
                tvCounty.setText("请选择");
                tvTown.setText("请选择");
                isSelectCity = false;
                isSelectArea = false;
                commonListRv.smoothScrollToPosition(0);
                break;
            case R.id.tv_area:
                mDatas.clear();
                for (FourLevelCountyEntity entity : county) {
                    mDatas.add(entity.countyname);
                }
                selectAreaAdapter.setCountySel("");
                selectAreaAdapter.setTownSel("");
                selectAreaAdapter.notifyDataSetChanged();
                tvTown.setVisibility(View.GONE);
                tvCounty.setSelected(true);
                tvTown.setSelected(false);
                tvCounty.setText("请选择");
                tvTown.setText("请选择");
                isSelectArea = false;
                commonListRv.smoothScrollToPosition(0);
                break;
        }
    }
}
