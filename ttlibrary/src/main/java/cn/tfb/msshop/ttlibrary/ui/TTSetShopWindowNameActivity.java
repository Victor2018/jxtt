package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.widget.ToolBarView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTShopWindowPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.KeywordUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTShopWindowView;

/**
 * @author AJY
 * @date 2019/11/14
 * @description
 */
public class TTSetShopWindowNameActivity extends BaseActivity<TTShopWindowPresenterImpl> implements ITTShopWindowView {


    private ToolBarView toolBarView;
    private EditText etNikeName;
    private ImageView ivNikeNameDelete;


    public static void start(Activity context, String name, int requestCode) {
        Intent starter = new Intent(context, TTSetShopWindowNameActivity.class);
        starter.putExtra("data",name);
        context.startActivityForResult(starter,requestCode);
    }

    @Override
    protected TTShopWindowPresenterImpl createPresenter() {
        return new TTShopWindowPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_activity_set_shop_window_name_layout;
    }

    @Override
    protected void initView() {
        toolBarView = findViewById(R.id.toolBarView_setNikeName);
        etNikeName = findViewById(R.id.et_myMsg_nickname);
        ivNikeNameDelete = findViewById(R.id.iv_myMsg_nickname_delete);
        ivNikeNameDelete.setOnClickListener(this);
    }

    @Override
    protected void initToolBar() {
        toolBarView.getRightView().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nickname = etNikeName.getText().toString();
                if (KeywordUtil.checkSymbol(nickname) || TextUtils.isEmpty(nickname)) {
                    ToastUtils.show(TTSetShopWindowNameActivity.this, R.string.tt_nike_name_input);
                    return;
                }
                mBasePresenter.modifyShopWindowName(nickname);
            }
        });
    }

    @Override
    protected void initData() {
        String nickName = getIntent().getStringExtra("data");
        if (!TextUtils.isEmpty(nickName)) {
            ivNikeNameDelete.setVisibility(View.VISIBLE);
            etNikeName.setText(nickName);
        } else {
            ivNikeNameDelete.setVisibility(View.GONE);
        }
        EdUtils.setDisableEmoji(etNikeName);
        etNikeName.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
    }

    @Override
    protected void registerListener() {

    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_myMsg_nickname_delete) {
            etNikeName.setText("");
        }
    }


    @Override
    public void onShopWindowInfo(TTShopWindowInfo info) {

    }

    @Override
    public void onShopWindowInfoFail() {

    }

    @Override
    public void onProductList(ListEntity<TTShopWindowProductInfo> entity, boolean isMore) {

    }

    @Override
    public void onProductListFail(boolean isMore) {

    }

    @Override
    public void onModifyName() {
        toast("修改成功");
        Intent in = new Intent();
        in.putExtra("data",etNikeName.getText().toString());
        setResult(RESULT_OK,in);
        finish();
    }

    @Override
    public void onModifyNameFail() {

    }

    @Override
    public void onAddProduct(TTShopWindowProductInfo info) {

    }

    @Override
    public void onDelProduct() {

    }
}
