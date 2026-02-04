package cn.tfb.msshop.ttlibrary.widget;

import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.ui.BringGoodsPreviewActivity;
import cn.tfb.msshop.ttlibrary.ui.VideoGoodsActivity;
import cn.tfb.msshop.ttlibrary.ui.WebActivity2;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

/**
 * @author AJY
 * @date 2019/10/17
 * @description
 */
public class TTUnableAddProductDialog extends BaseDialog implements View.OnClickListener {
    private Button mBtnBuy;
    private Button mBtnCancel;
    private ControlDrawableTextView mTvLookStrategy;


    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_unable_add_product_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        mBtnBuy = view.findViewById(R.id.btn_buy);
        mBtnCancel = view.findViewById(R.id.btn_cancel);
        mTvLookStrategy = view.findViewById(R.id.tv_look_strategy);
        mBtnBuy.setOnClickListener(this);
        mBtnCancel.setOnClickListener(this);
        mTvLookStrategy.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_buy){
            if (TTConfig.switchBuyTakeGoods){
//                String url = TTConfig.encryptUserInfoIntoURL(getContext(),TTConstant.BUY_VIP_URL);
                Map<String,String> params = new HashMap<>();
                params.put("userId",TTConfig.getUserId());
                params.put("loginToken",TTConfig.getUserLoginToken());
                String url = TTNetWork.addParamsToUrl(TTConstant.BUY_VIP_URL,params);
                Log.e("buyVipUrl","url:"+url);
                TTConfig.openWebView(getContext(),url);
            }else{
                VideoGoodsActivity.start(getActivity());
            }
            dismiss();
        }else if (id == R.id.btn_cancel){
            dismiss();
        }else if (id == R.id.tv_look_strategy){
            WebActivity2.newInstance(getContext(), "带货攻略", TTNetWork.getWebUrl(TTConstant.TT_TAKE_GOODS_PSP,null));
        }
    }

    @Override
    public void setLayoutParams(WindowManager.LayoutParams lp) {
        lp.width = ScreenUtil.getScreenWidth() * 7 / 10;
    }
}
