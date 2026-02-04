package cn.tfb.msshop.ttlibrary.widget;

import android.support.v4.app.FragmentManager;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import java.text.DecimalFormat;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;

public class TTChannelShopSignSuccessDialog extends BaseDialog {

    private ShopDetailData mShopDetailData;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_channel_shop_sign_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        DecimalFormat df = new DecimalFormat("0.##");
        TextView tv = view.findViewById(R.id.tv_discounts);
        if (mShopDetailData!=null){
            if (mShopDetailData.cutdownType==1){
                tv.setText(String.format(getStr(R.string.tt_string_channel_shop_sing_discounts_value),df.format(mShopDetailData.discountValue)));
            }else if (mShopDetailData.cutdownType == 2){
                tv.setText(String.format(getStr(R.string.tt_string_channel_shop_sing_discounts_value_2),df.format(mShopDetailData.cutdownAmt)));
            }
        }
        MainHandler.get().postDelayed(runnable,3000);
    }

    private Runnable runnable = new Runnable() {
        @Override
        public void run() {
            dismiss();
        }
    };

    @Override
    public void setLayoutParams(WindowManager.LayoutParams lp) {
        super.setLayoutParams(lp);
        lp.width = (int) (ScreenUtil.getScreenWidth() / 3f * 2);
    }

    public void setShopDetailData(ShopDetailData mShopDetailData) {
        this.mShopDetailData = mShopDetailData;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        MainHandler.get().removeCallbacks(runnable);
    }
}
