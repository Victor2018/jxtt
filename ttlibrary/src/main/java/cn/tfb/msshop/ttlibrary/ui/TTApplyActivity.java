package cn.tfb.msshop.ttlibrary.ui;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.widget.ToolBarView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.TTAddressDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAgreementDialog;
import cn.tfb.msshop.ttlibrary.widget.TTSelectAddressDialog;

public class TTApplyActivity extends BaseActivity<BasePresenter> {

    ToolBarView toolBarView;
    TextView provinceTv;
    TextView cityTv;
    TextView countyTv;
    TextView townTv;
    Button submitBtn;
    TextView msgTv;
    CheckBox checkBox;

    private TTAddressDialog dialog;

    public static void start(Context context) {
        Intent starter = new Intent(context, TTApplyActivity.class);
        context.startActivity(starter);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_apply_layout;
    }

    @Override
    protected void initView() {
        toolBarView = findViewById(R.id.toolBarView);
        provinceTv = findViewById(R.id.province_tv);
        cityTv = findViewById(R.id.city_tv);
        countyTv = findViewById(R.id.county_tv);
        townTv = findViewById(R.id.town_tv);
        submitBtn = findViewById(R.id.submit_btn);
        msgTv = findViewById(R.id.msg_tv);
        checkBox = findViewById(R.id.check_box);

        provinceTv.setOnClickListener(this);
        cityTv.setOnClickListener(this);
        countyTv.setOnClickListener(this);
        townTv.setOnClickListener(this);
        submitBtn.setOnClickListener(this);
        findViewById(R.id.agreement_tv).setOnClickListener(this);

        provinceTv.setSelected(true);
        dialog = new TTAddressDialog();
        dialog.setOnAddressSelectorListener(new TTAddressDialog.OnAddressSelectorListener() {
            @Override
            public void onAddressSelected(int type, String name, boolean isNew) {
                setLeveSelector(type,name);
            }
        });
    }


    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {

    }

    private void setLeveSelector(int level,String s){
        provinceTv.setSelected(level == 0);
        cityTv.setSelected(level == 1);
        countyTv.setSelected(level == 2);
        townTv.setSelected(level == 3);

        if (level == 0){
            if (!TextUtils.isEmpty(s))
                provinceTv.setText(s);
            cityTv.setText("");
            countyTv.setText("");
            townTv.setText("");
        }
        if (level == 1){
            if (!TextUtils.isEmpty(s))
                cityTv.setText(s);
            countyTv.setText("");
            townTv.setText("");
        }
        if (level == 2){
            if (!TextUtils.isEmpty(s))
                countyTv.setText(s);
            townTv.setText("");
        }
        if (level == 3){
            if (!TextUtils.isEmpty(s))
                townTv.setText(s);
        }
    }

    @Override
    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.province_tv) {
            setLeveSelector(0,"");
            dialog.show(getSupportFragmentManager(),"address_dialog");
        } else if (i == R.id.city_tv) {
            setLeveSelector(1,"");
            dialog.show(getSupportFragmentManager(),"address_dialog");
        } else if (i == R.id.county_tv) {
            setLeveSelector(2,"");
            dialog.show(getSupportFragmentManager(),"address_dialog");
        } else if (i == R.id.town_tv) {
            setLeveSelector(3,"");
            dialog.show(getSupportFragmentManager(),"address_dialog");
        } else if (i == R.id.submit_btn) {

        }else if (i == R.id.agreement_tv){
            //协议
            showAgreementDialog();
        }
    }

    private TTAgreementDialog mAgreementDialog;

    private void showAgreementDialog() {
        if (mAgreementDialog == null){
            mAgreementDialog = new TTAgreementDialog();
        }
        mAgreementDialog.show(getSupportFragmentManager(),"AgreementDialog");
    }
}
