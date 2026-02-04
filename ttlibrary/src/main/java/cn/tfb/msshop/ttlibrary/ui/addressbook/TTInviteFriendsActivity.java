package cn.tfb.msshop.ttlibrary.ui.addressbook;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.widget.ToolBarView;


import cn.tfb.msshop.ttlibrary.R;

/**
 * @author XiangBill
 * @date 2019-3-1
 * @description 邀请好友
 * @params
 */
public class TTInviteFriendsActivity extends BaseActivity<BasePresenter> implements View.OnClickListener {

    private ToolBarView toolBarView;
    private TextView tvJxq;
    private TextView tvGift;
    private TextView tvNewGift;
    private int peopleNumber;//到场人数
    public static String PEOPLE_NUBMER = "peopleNumber";//到场人数Intent传递Key
    public static String GIFT_ID_KEY = "giftIdKey";//礼包Key

    public static void gotoInviteFriendsAct(Activity context, int peopleNumber) {
        Intent intent = new Intent(context, TTInviteFriendsActivity.class);
        Bundle bundle = new Bundle();
        bundle.putInt(PEOPLE_NUBMER, peopleNumber);
        intent.putExtras(bundle);
        context.startActivity(intent);
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tt_add_invite_friends;
    }

    @Override
    protected void initView() {
        tvJxq = findViewById(R.id.tv_addInviteFriends_jxq);
        tvGift = findViewById(R.id.tv_addInviteFriends_gift);
        tvNewGift = findViewById(R.id.tv_addInviteFriends_newGift);
    }

    @Override
    protected void initToolBar() {
        toolBarView = findViewById(R.id.toolBarView);
    }

    @Override
    protected void initData() {
        peopleNumber = getIntent().getIntExtra(PEOPLE_NUBMER, -1);
    }

    @Override
    protected void registerListener() {
        tvGift.setOnClickListener(this);
        tvJxq.setOnClickListener(this);
        tvNewGift.setOnClickListener(this);
        toolBarView.setOnRightClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.tv_addInviteFriends_jxq) {
            TTInviteFriendsJxqAct.gotoInviteFriendsAct(this, peopleNumber);
        } else if (viewId == R.id.tv_addInviteFriends_gift) {
            TTInviteFriendsGiftActivity.gotoInviteFriendsGiftAct(this);
        }else if(viewId == R.id.tv_addInviteFriends_newGift){
           TTInviteFriendsNewGfitAct.gotoInviteFriendsNewGiftAct(this);
        }
    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == 0x56) {
//            if (PermissionUtils.isGranted(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS, Manifest.permission.GET_ACCOUNTS)) {
//                Log.e("permission", "授予了权限:");
//                TTMailFriendsListActivity.start(TTInviteFriendsActivity.this, peopleNumber);
//            }
//        }
//    }
}
