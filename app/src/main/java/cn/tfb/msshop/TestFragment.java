package cn.tfb.msshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.mvp.base.activity.ActivityManager;
import com.mvp.base.fragment.BaseFragment;
import com.mvp.base.presenter.BasePresenter;

import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;

/**
 * @author AJY
 * @date 2019/11/7
 * @description
 */
public class TestFragment extends BaseFragment implements View.OnClickListener {
    @Override
    protected void initView() {
        mView.findViewById(R.id.send_btn).setOnClickListener(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.frag_test_layout;
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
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

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.send_btn){
            Bundle bundle = new Bundle();
            bundle.putInt(Constant.INTENT_ACTION_KEY,Constant.Action.AIRDROP_GIFT_SUCCESS);
            bundle.putString(Constant.GIFT_TYPE_KEY,"1");
            bundle.putString(Constant.GIFT_ID_KEY,"11");
            bundle.putString(Constant.GIFT_URL_KEY,"");
            sendGrantGiftSuccessBroadcast(bundle);
        }
    }

    /**
     * @param bundle
     * 发送礼包发送成功广播
     */
    private void sendGrantGiftSuccessBroadcast (Bundle bundle) {
        Intent intent = new Intent(BroadcastAction.ACTION_SWITCH_TT_SQUARE);
        intent.putExtras(bundle);
        getActivity().sendBroadcast(intent);
        try {
            Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
            ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            TTVideoActUtils.exitAll();
        }
    }
}
