package cn.tfb.msshop.ttlibrary.fragment;

import android.os.Bundle;
import android.support.v4.app.Fragment;

import com.mvp.base.fragment.BaseFragment;
import com.mvp.base.presenter.BasePresenterImpl;

import cn.tfb.msshop.ttlibrary.R;


public class BringGoodsMoneyFrag extends BaseFragment<BasePresenterImpl> {

    public static Fragment newInstance(int tabType) {
        BringGoodsMoneyFrag bringGoodsMoneyFrag = new BringGoodsMoneyFrag();
        Bundle args = new Bundle();
//        args.putInt(GiftGivingActivity.INTENT_TYPE, intentType);
        bringGoodsMoneyFrag.setArguments(args);
        return bringGoodsMoneyFrag;
    }

    @Override
    protected void initView() {

    }

    @Override
    protected int getLayoutId() {
        return R.layout.frag_bring_goods_money_layout;
    }

    @Override
    protected BasePresenterImpl createPresenter() {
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
}
