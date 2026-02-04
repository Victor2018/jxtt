package cn.tfb.msshop.module.login.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.LinearInterpolator;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.UmengUtils;

import org.greenrobot.eventbus.EventBus;

import java.lang.reflect.Field;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import cn.tfb.msshop.MainActivity;
import cn.tfb.msshop.R;
import cn.tfb.msshop.constants.BroadcastAction;
import cn.tfb.msshop.constants.Constants;
import cn.tfb.msshop.module.login.entity.LoginEntity;
import cn.tfb.msshop.module.login.presenter.ILoginPresenter;
import cn.tfb.msshop.module.login.presenter.impl.LoginPresenterImpl;
import cn.tfb.msshop.module.login.view.ILoginView;
import cn.tfb.msshop.util.LoginHelper;
import cn.tfb.msshop.util.PromptHelper;
import cn.tfb.msshop.util.UserInfoCheckUtil;
import cn.tfb.msshop.util.cache.AppDataCache;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/10)
 */
public class LoginActivity extends BaseActivity<ILoginPresenter> implements ILoginView, RadioGroup.OnCheckedChangeListener, BaseActivity.OnReceiverCallbackListener, CompoundButton.OnCheckedChangeListener {

    @BindView(R.id.v_bg)
    View vBg;
    @BindView(R.id.iv_logo)
    ImageView ivLogo;
    @BindView(R.id.rb_pwd)
    RadioButton rbPwd;
    @BindView(R.id.rb_sms)
    RadioButton rbSms;
    @BindView(R.id.rg_type)
    RadioGroup rgType;
    @BindView(R.id.et_phone)
    EditText etPhone;
    @BindView(R.id.et_password)
    EditText etPassword;
    @BindView(R.id.cb_eye)
    CheckBox cbEye;
    @BindView(R.id.ll_pwd)
    LinearLayout llPwd;
    @BindView(R.id.et_sms_code)
    EditText etSmsCode;
    @BindView(R.id.tv_get_code)
    TextView tvGetCode;
    @BindView(R.id.ll_sms)
    LinearLayout llSms;
    @BindView(R.id.all_view)
    RelativeLayout allView;
    @BindView(R.id.ll_login)
    LinearLayout llLogin;

    private boolean isLoginToMain;
    private String mType = "";
    private boolean isGetSmsCode;
    private final static int SMS_CODE_TIME = 90 * 1000;
    private CountDownTimer countDownTimer;

    @Override
    protected ILoginPresenter createPresenter() {
        return new LoginPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_dg_login;
    }

    @Override
    protected void initView() {
        setTranslucentForImageViewInFragment();
        if (LoginHelper.isLogin()) {
            finish();
        }
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        isLoginToMain = getIntent().getBooleanExtra("logintomain", false);
        mType = getIntent().getStringExtra(Constants.TYPE);
        String loginName = AppDataCache.getInstance().getLoginname();
        if (!TextUtils.isEmpty(loginName)) {
            etPhone.setText(loginName);
            etPhone.clearFocus();
        }
        registerBoradcastReceiver(BroadcastAction.ACTION_BINDWX_SUCCESS, BroadcastAction.ACTION_REGISTER_LOGIN_SUCCESS);
        setReceiverListener(this);
    }

    @Override
    protected void registerListener() {
        allView.getViewTreeObserver().addOnGlobalLayoutListener(globalLayoutListener);
        rgType.setOnCheckedChangeListener(this);
        cbEye.setOnCheckedChangeListener(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // TODO: add setContentView(...) invocation
        ButterKnife.bind(this);
    }

    @OnClick({R.id.iv_back, R.id.btn_login, R.id.tv_get_code})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_back:
                finish();
                break;
            case R.id.btn_login:
                if (checkInput()) {
                    if (rbPwd.isChecked()) {
                        mBasePresenter.login();
                        break;
                    }

                    mBasePresenter.smsLogin();
                }
                break;

            case R.id.tv_get_code:
                if (checkPhone()) {
                    mBasePresenter.getSmsCode();
                }
                break;
        }
    }

    @Override
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        switch (i) {
            case R.id.rb_pwd:
                llPwd.setVisibility(View.VISIBLE);
                llSms.setVisibility(View.GONE);
                break;

            case R.id.rb_sms:
                llPwd.setVisibility(View.GONE);
                llSms.setVisibility(View.VISIBLE);
                break;
        }
    }

    @Override
    public void receiverUpdate(Intent intent) {
        if (intent.getAction().equals(BroadcastAction.ACTION_BINDWX_SUCCESS) ||
                intent.getAction().equals(BroadcastAction.ACTION_REGISTER_LOGIN_SUCCESS)) {
            finish();
        }
    }


    @Override
    public void loginSuccess(final LoginEntity loginEntity, String retCode) {
        if (loginEntity == null) {
            return;
        }

        saveUserInfo(loginEntity);

        /**
         * 发送登陆成功的广播
         */
        sendBroadcast(new Intent(BroadcastAction.ACTION_LOGIN_SUCCESS));
        EventBus.getDefault().post(BroadcastAction.ACTION_LOGIN_SUCCESS);
        finish();
    }

    @Override
    public void loginFail(String retMsg) {
        PromptHelper.showToast(this, retMsg);
        String true_name = etPhone.getText().toString();
        AppDataCache.getInstance().setLoginname(true_name);
    }

    @Override
    public void getSmsCodeSuccess() {
        initCountDownTimer();
    }

    @Override
    public void smsLoginSuccess(LoginEntity loginEntity, String retCode) {
        if (loginEntity == null) {
            return;
        }

        saveUserInfo(loginEntity);
        /**
         * 发送登陆成功的广播
         */
        sendBroadcast(new Intent(BroadcastAction.ACTION_LOGIN_SUCCESS));
        EventBus.getDefault().post(BroadcastAction.ACTION_LOGIN_SUCCESS);
        finish();
    }

    @Override
    public void smsLoginFail(String retMsg) {
        PromptHelper.showToast(this, retMsg);
        String true_name = etPhone.getText().toString();
        AppDataCache.getInstance().setLoginname(true_name);
    }

    @Override
    public String getPhone() {
        return etPhone.getText().toString();
    }

    @Override
    public String getPassword() {
        return etPassword.getText().toString();
    }

    @Override
    public String getSmsCode() {
        return etSmsCode.getText().toString();
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            setResult(101);
            finish();
            return true;
        }
        return false;
    }

    @Override
    public void finish() {
        super.finish();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    void initCountDownTimer() {
        if (countDownTimer != null) {
            tvGetCode.setEnabled(false);
            countDownTimer.start();
            return;
        }

        tvGetCode.setEnabled(false);
        countDownTimer = new CountDownTimer(SMS_CODE_TIME, 1000) {
            public void onTick(long millisUntilFinished) {
                tvGetCode.setEnabled(false);
                tvGetCode.setText(millisUntilFinished / 1000 + "");
                isGetSmsCode = true;
            }

            public void onFinish() {
                tvGetCode.setEnabled(true);
                tvGetCode.setText("获取验证码");
            }
        }.start();
    }

    private boolean checkInput() {
        if (rbPwd.isChecked()) {
            return checkPhone() && checkPassword();
        }

        if (!isGetSmsCode) {
            PromptHelper.showToast(this, "请先获取手机验证码");
            return false;
        }

        return checkPhone() && checkSmsCode();
    }

    private boolean checkPhone() {
        String true_name = etPhone.getText().toString();
        if (null == true_name || "".equals(true_name)) {
            PromptHelper.showToast(this, "请输入手机号码");
            return false;
        }

        if (!UserInfoCheckUtil.checkMobilePhone(true_name)) {
            PromptHelper.showToast(this,
                    "请输入正确的手机号码");
            return false;
        }
        return true;
    }

    private boolean checkPassword() {
        String login_pwd = etPassword.getText().toString();
        if (null == login_pwd || "".equals(login_pwd)) {
            PromptHelper.showToast(this,
                    "请输入密码");
            return false;
        }

        if (login_pwd.length() < 6 || login_pwd.length() > 20) {
            PromptHelper.showToast(this,
                    "登录密码至少输入6-20位数");
            return false;
        }

//        if (!UserInfoCheckUtil.checkPassword(login_pwd)) {
//            PromptHelper.showToast(this,
//                    "您输入的密码中存在非法字符");
//            return false;
//        }
        return true;
    }

    private boolean checkSmsCode() {
        String smsCode = etSmsCode.getText().toString();
        if (null == smsCode || "".equals(smsCode)) {
            PromptHelper.showToast(this, "请输入验证码");
            return false;
        }

        if (smsCode.length() < 6) {
            PromptHelper.showToast(this,
                    "请输入6位验证码");
            return false;
        }

        return true;
    }

    // 软键盘的显示状态
    private boolean showKeyboard;
    private ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {

        @Override
        public void onGlobalLayout() {
            // 应用可以显示的区域。此处包括应用占用的区域，包括标题栏不包括状态栏
            Rect r = new Rect();
            allView.getWindowVisibleDisplayFrame(r);
            // 键盘最小高度
            int minKeyboardHeight = 150;
            // 获取状态栏高度
            int statusBarHeight = getStatusBarHeight(LoginActivity.this);
            // 屏幕高度,不含虚拟按键的高度
            int screenHeight = allView.getRootView().getHeight();
            // 在不显示软键盘时，height等于状态栏的高度
            int height = screenHeight - (r.bottom - r.top);
            if (showKeyboard) {
                // 如果软键盘是弹出的状态，并且height小于等于状态栏高度，
                // 说明这时软键盘已经收起
                if (height - statusBarHeight < minKeyboardHeight) {
                    showKeyboard = false;
//					Toast.makeText(CardPayDepositActivity.this,"键盘隐藏了",Toast.LENGTH_SHORT).show();
                    hideKeyboardAnim();
                }
            } else {
                // 如果软键盘是收起的状态，并且height大于状态栏高度，
                // 说明这时软键盘已经弹出
                if (height - statusBarHeight > minKeyboardHeight) {
                    showKeyboard = true;
//					Toast.makeText(CardPayDepositActivity.this,"键盘显示了",Toast.LENGTH_SHORT).show();
                    showKeyboardAnim();
                }
            }
        }
    };

    /**
     * 获取状态栏高度
     */
    public static int getStatusBarHeight(Context context) {
        try {
            Class<?> c = Class.forName("com.android.internal.R$dimen");
            Object obj = c.newInstance();
            Field field = c.getField("status_bar_height");
            int x = Integer.parseInt(field.get(obj).toString());
            return context.getResources().getDimensionPixelSize(x);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * @param body
     * @return void
     * @Title: saveUserInfo
     * @Description: TODO(保存用户信息)
     */
    private void saveUserInfo(LoginEntity body) {
        if (body == null) {
            return;
        }

        String login_pwd = etPassword.getText().toString();
        LoginHelper.setLoginEntity(body);
        AppDataCache.getInstance().setLoginpwd(login_pwd);
        AppDataCache.getInstance().setLoginname(body.getUserName());
        AppDataCache.getInstance().setUserId(body.getUserId());
        AppDataCache.getInstance().setAgentid(body.getAgentId());
        AppDataCache.getInstance().setAgentLevel(body.getAgentLevel());
        AppDataCache.getInstance().setAgentNo(body.getAgentNo());
        if (!TextUtils.isEmpty(body.getRealname())) {
            AppDataCache.getInstance().setRealname(body.getRealname());
        }
        AppDataCache.getInstance().setLoginToken(body.getLoginToken());
        AppDataCache.getInstance().setLogo(body.getUserLog());
    }

    private void showKeyboardAnim() {
        ObjectAnimator logoStartZoomInXAn = ObjectAnimator.ofFloat(ivLogo, "scaleX", 1, 0.6f);
        ObjectAnimator logoStartZoomInYAn = ObjectAnimator.ofFloat(ivLogo, "scaleY", 1, 0.6f);
        ObjectAnimator trans = ObjectAnimator.ofFloat(ivLogo, "translationY", 0, -80f);
        ObjectAnimator trans2 = ObjectAnimator.ofFloat(vBg, "translationY", 0, -vBg.getHeight());
        ObjectAnimator trans3 = ObjectAnimator.ofFloat(llLogin, "translationY", 0, -vBg.getHeight());

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new LinearInterpolator());
        animatorSet.playTogether(trans, trans2, trans3, logoStartZoomInXAn, logoStartZoomInYAn);
        animatorSet.start();
    }

    private void hideKeyboardAnim() {
        ObjectAnimator logoStartZoomInXAn = ObjectAnimator.ofFloat(ivLogo, "scaleX", 0.6f, 1f);
        ObjectAnimator logoStartZoomInYAn = ObjectAnimator.ofFloat(ivLogo, "scaleY", 0.6f, 1f);
        ObjectAnimator trans = ObjectAnimator.ofFloat(ivLogo, "translationY", -80f, 0);
        ObjectAnimator trans2 = ObjectAnimator.ofFloat(vBg, "translationY", -vBg.getHeight(), 0);
        ObjectAnimator trans3 = ObjectAnimator.ofFloat(llLogin, "translationY", -vBg.getHeight(), 0);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new LinearInterpolator());
        animatorSet.playTogether(trans, trans2, trans3, logoStartZoomInXAn, logoStartZoomInYAn);
        animatorSet.start();
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
        switch (compoundButton.getId()) {
            case R.id.cb_eye:
                if (!isChecked) {
                    etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    String pwd = etPassword.getText().toString();
                    if (!TextUtils.isEmpty(pwd)) {
                        etPassword.setSelection(pwd.length());
                    }
                } else {
                    etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    String pwd = etPassword.getText().toString();
                    if (!TextUtils.isEmpty(pwd)) {
                        etPassword.setSelection(pwd.length());
                    }
                }
                break;
        }
    }
}
