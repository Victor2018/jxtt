package cn.tfb.msshop.ttlibrary.widget;

import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.TTFullProtocolActivity;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

public class TTAgreementDialog extends BaseDialog implements View.OnClickListener {

    private ImageView ivCheck;
    private TextView tvCheck;
    private boolean isCheck = true;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_agreement_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        setGravity(Gravity.BOTTOM);
        TextView tvMsg =  view.findViewById(R.id.tv_msg);
        ivCheck = view.findViewById(R.id.iv_check);
        tvCheck = view.findViewById(R.id.tv_check);

        view.findViewById(R.id.btn_full).setOnClickListener(this);
        view.findViewById(R.id.check_layout).setOnClickListener(this);
        view.findViewById(R.id.iv_close).setOnClickListener(this);
        view.findViewById(R.id.btn_agree).setOnClickListener(this);
        tvMsg.setText(getString());
        setCheck();
        setAnimations(R.style.BottomDialog_Animation);
    }

    private String getString(){
        try {
            InputStream is =  getContext().getResources().getAssets().open("tt_file/agreement.txt");
            InputStreamReader isr = new InputStreamReader(is);
            BufferedReader br = new BufferedReader(isr);
            String line;
            StringBuilder sb = new StringBuilder();
            while ( (line = br.readLine())!=null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    private void setCheck(){
        ivCheck.setSelected(isCheck);
        tvCheck.setSelected(isCheck);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_close){
            dismiss();
        }else if (id == R.id.btn_agree){
            if (isCheck){
                setRead();
            }
        }else if (id == R.id.check_layout){
            isCheck = !isCheck;
            setCheck();
        }else if (id == R.id.btn_full){
            //查看完整的
            startActivity(new Intent(getContext(),TTFullProtocolActivity.class));
        }
    }

    private void setRead(){
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.readAgreement(getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                TTConfig.userAccount.setIsRead(1);
                dismiss();
                if (listener!=null) listener.agree();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(),retMsg);
            }
        });
    }

    private OnAgreeListener listener;

    public void setListener(OnAgreeListener listener) {
        this.listener = listener;
    }

    public interface OnAgreeListener{
        void agree();
    }
}
