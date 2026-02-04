package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.widget.ToolBarView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMyMsgPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.EdUtils;
import cn.tfb.msshop.ttlibrary.util.KeywordUtil;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.view.ITTMyMsgView;

/**
 * @author XiangBill
 * @date 2019-9-20
 * @description 设置昵称
 * @params
 */

public class MyMsgNickNameSetActivity extends BaseActivity<TTMyMsgPresenterImpl> implements ITTMyMsgView {


    private ToolBarView toolBarView;
    private EditText etNikeName;
    private ImageView ivNikeNameDelete;

    public static void startReslut(Activity context, String nickname) {
        Intent starter = new Intent(context, MyMsgNickNameSetActivity.class);
//        starter.putExtra(MyMsgActivity.NIKE_NAME, nickname);
        context.startActivity(starter);
    }

    @Override
    protected TTMyMsgPresenterImpl createPresenter() {
        return new TTMyMsgPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.act_my_msg_set_nick_name;
    }

    @Override
    protected void initView() {
        toolBarView = findViewById(R.id.toolBarView_setNikeName);
        etNikeName = findViewById(R.id.et_myMsg_nickname);
        ivNikeNameDelete = findViewById(R.id.iv_myMsg_nickname_delete);
        String nickName = TTConfig.userAccount.getNickName();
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
    protected void initToolBar() {
        toolBarView.getRightView().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nickname = etNikeName.getText().toString();
                if (KeywordUtil.checkSymbol(nickname) || TextUtils.isEmpty(nickname)) {
                    ToastUtils.show(MyMsgNickNameSetActivity.this, R.string.tt_nike_name_input);
                    return;
                }
                mBasePresenter.modifyUserNickname(nickname);
            }
        });
    }

    @Override
    protected void initData() {
    }

    @Override
    protected void registerListener() {
        ivNikeNameDelete.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_myMsg_nickname_delete) {
            etNikeName.setText("");
        }
    }

    @Override
    public void modifyUserNickname() {
        finish();
    }

    @Override
    public void modifyUserHead(String headUrl) {

    }

    @Override
    public void getVideoGoodsData(VideoGoodsInfo videoGoodsInfo) {

    }

    @Override
    public void checkBlackList() {

    }

    @Override
    public void getVideoGoodsDataApply() {

    }

    @Override
    public void upLoadCancel() {

    }
}
