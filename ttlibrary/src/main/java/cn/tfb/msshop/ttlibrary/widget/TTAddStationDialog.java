package cn.tfb.msshop.ttlibrary.widget;

import android.content.Intent;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.amap.api.maps.offlinemap.City;

import org.w3c.dom.Text;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.TTScorerData;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

public class TTAddStationDialog extends BaseDialog implements View.OnClickListener {

    private ImageView mIvClose;
    private EditText mEtPhone;
    private TextView mBtnSearch;
    private LinearLayout mLlContent;
    private TextView mTvName;
    private TextView mTvStatus;
    private TextView mTvAddress;
    private TextView mTvNoUser;

    private TTScorerData UserData;

    private String mobile;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_add_station_layout;
    }

    @Override
    protected int dialogType() {
        return MATCH_WIDTH;
    }

    @Override
    protected void initSet(View view) {
        mIvClose = view.findViewById(R.id.iv_close);
        mEtPhone = view.findViewById(R.id.et_phone);
        mBtnSearch = view.findViewById(R.id.btn_search);
        mLlContent = view.findViewById(R.id.ll_content);
        mTvName = view.findViewById(R.id.tv_name);
        mTvStatus = view.findViewById(R.id.tv_status);
        mTvAddress = view.findViewById(R.id.tv_address);
        mTvNoUser = view.findViewById(R.id.tv_no_user);

        mBtnSearch.setOnClickListener(this);
        view.findViewById(R.id.tt_dialog_tv_cancel).setOnClickListener(this);
        view.findViewById(R.id.tt_dialog_tv_confirm).setOnClickListener(this);
        mIvClose.setOnClickListener(this);
        setAnimations(R.style.contentDialog_Animation);
        mEtPhone.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        mEtPhone.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    searchPhoneData();
                    return true;
                }
                return false;
            }
        });
    }

    private void searchPhoneData() {
        if (TextUtils.isEmpty(mEtPhone.getText().toString())) {
            PromptHelper.showToast(getContext(), "请输入用户手机号码");
        } else {
            if (mEtPhone.getText().toString().length() < 11) {
                PromptHelper.showToast(getContext(), "请输入正确的手机号码");
            } else {
                searchUser();
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_search) {
            searchPhoneData();
        } else if (id == R.id.tt_dialog_tv_confirm) {
            if (TextUtils.isEmpty(mEtPhone.getText().toString())) {
                PromptHelper.showToast(getContext(), "请输入用户手机号码");
                return;
            }
            if (mEtPhone.getText().toString().length() < 11) {
                PromptHelper.showToast(getContext(), "请输入正确的手机号码");
                return;
            }
            if (TextUtils.isEmpty(mobile) || !mEtPhone.getText().toString().equals(mobile)) {
                searchUser();
                return;
            }
            if (UserData.headlineHomeAddress == null) {
                PromptHelper.showToast(getContext(), "该用户未设置家乡地址");
                return;
            }
//            if (UserData.)
//            if (UserData.headlineHomeAddress.townId != TTConfig.getUserHomeTown().townId) {
//                PromptHelper.showToast(getContext(), "记录员必须为你同家乡地址的人");
//                return;
//            }
            setScorer();
        } else if (id == R.id.tt_dialog_tv_cancel || id == R.id.iv_close) {
            dismiss();
        }
    }

    private void searchUser() {
        mobile = mEtPhone.getText().toString();
        UserData = null;
        Map map = new HashMap();
        map.put("mbphn", mobile);
        NetWorkRequest.getUserForPhone(getContext(), map, new IResponseListener<TTScorerData>() {
            @Override
            public void onSuccess(TTScorerData data) {
                if (data != null) {
                    mLlContent.setVisibility(View.VISIBLE);
                    mTvNoUser.setVisibility(View.GONE);
                    UserData = data;
                    mTvName.setText(data.truename);
                    if (data.ischeck == 0) {
                        mTvStatus.setText("未实名认证");
                    } else if (data.ischeck == 1) {
                        mTvStatus.setText("已实名");
                    } else if (data.ischeck == 2) {
                        mTvStatus.setText("实名认证审核中");
                    } else {
                        mTvStatus.setText("实名认证不通过");
                    }
                    String address ;
                    if (data.headlineHomeAddress!=null){
                        AddressInfo info = data.headlineHomeAddress;
                        address = info.province+info.city+info.area+info.town;
                        if (TextUtils.isEmpty(address)){
                            address = "未设置";
                        }
                    }else{
                        address = "未设置";
                    }
                    mTvAddress.setText(address);
                } else {
                    mLlContent.setVisibility(View.INVISIBLE);
                    mTvNoUser.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                mLlContent.setVisibility(View.INVISIBLE);
                mTvNoUser.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setScorer() {
        Map map = new HashMap();
        map.put("userId", UserData.userId);
        map.put("mbphn", mobile);
        map.put("parentUserId", TTConfig.getUserId());
        NetWorkRequest.setRegistrar(getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                if (listener != null) listener.addSuccess();
                dismiss();
                PromptHelper.showToast(getContext(), "添加成功");
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(getContext(), retMsg);
            }
        });
    }

    private OnAddListener listener;

    public TTAddStationDialog setOnAddListener(OnAddListener listener) {
        this.listener = listener;
        return this;
    }

    public interface OnAddListener {
        void addSuccess();
    }
}
