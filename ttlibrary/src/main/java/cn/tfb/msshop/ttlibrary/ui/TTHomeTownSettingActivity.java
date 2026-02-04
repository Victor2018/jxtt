package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.presenter.TTSetHomeTownPresenter;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSetHomeTownPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.view.ISettingAddressView;
import cn.tfb.msshop.ttlibrary.widget.MyTitleBarView;
import cn.tfb.msshop.ttlibrary.widget.TTAddressDialog;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressEvent;

public class TTHomeTownSettingActivity extends BaseActivity<TTSetHomeTownPresenter> implements ISettingAddressView {

    TextView mTvAddress;
    MyTitleBarView titleBar;
    EditText etAddressDetails;
    TextView myTownTv;

    private AddressEvent event;

    TTAddressDialog addressDialog;

    public static void start(Context context) {
        Intent starter = new Intent(context, TTHomeTownSettingActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected TTSetHomeTownPresenter createPresenter() {
        return new TTSetHomeTownPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_hometown_address_setting;
    }

    @Override
    protected void initView() {
        mTvAddress = findViewById(R.id.tv_address);
        titleBar = findViewById(R.id.mBar_view);
        etAddressDetails = findViewById(R.id.et_address_details);
        myTownTv = findViewById(R.id.my_town_tv);
        titleBar.init("设置家乡地址", "保存", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (event != null) {
                    if (event.isDetail()) {
                        String address = event.province + event.city + event.area + event.town;
                        Log.i("", "选择的地址:" + address);
//                        showProgress("玩命加载中");
                        mBasePresenter.setHomeAddress(event.province, event.provinceId, event.city, event.cityId, event.area, event.areaId, event.town, event.townId, address);
                    }else{
                        toast("请设置详细的家乡地址");
                    }
                } else {
                    toast("请设置家乡地址");
                }
            }
        }, true, this);
        titleBar.setRightTvEnabed(false);
        titleBar.setRightTvColorRes(R.drawable.tt_title_bar_right_text_color_selector);
        EventBus.getDefault().register(this);
        addressDialog = new TTAddressDialog();
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int i = v.getId();
        if (i == R.id.rl_address_setting || i == R.id.my_town_tv) {
//            selectAreaDialog.show();
            addressDialog.show(getSupportFragmentManager(), event == null?0:event.level);
        }
    }

    @Subscribe
    public void onEvent(AddressEvent event) {
        this.event = event;
        //在这里获取你需要的数据
        titleBar.getRightTv().setEnabled(true);
        myTownTv.setText(event.getTownAddress());

    }

    @Override
    protected void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        mBasePresenter.getHomeAddress();
    }

    @Override
    protected void registerListener() {
    }

    @Override
    public void setHomeAddressSuccess(String address, boolean isGet) {
//        hideProgress();
        toast("设置成功");
        myTownTv.setText(address);
        sendBroadcast(BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS);
        DataObservable.getInstance().setData(Constant.Action.CLOSE_MYPAGE_MENU);//通知个人主页刷新UI
        finish();
    }

    @Override
    public void getHomeAddressSuccess(AddressInfo address) {
        if (address != null && address.isSet == 0) {
            if (TTConfig.userAccount == null){
                toast("账户异常，请重新登陆。");
                return;
            }
            TTConfig.userAccount.setIsSetAddress(1);
            TTConfig.setUserHomeTown(address);
            myTownTv.setText(address.province + address.city + address.area + address.town);
            sendBroadcast(TTConstant.UPDATE_HOME_TOWN);
        }
    }

    @Override
    public void getHomeAddressFailed(String msg) {
        toast(msg);
    }

    @Override
    public void setHomeAddressFailed(String msg) {
        hideProgress();
        toast(msg);
    }
}
