package cn.tfb.msshop.widget;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import cn.tfb.msshop.R;
import cn.tfb.msshop.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (18/1/1)
 */
public class DGTipDialog extends Dialog {

    @BindView(R.id.title)
    RelativeLayout title;
    @BindView(R.id.iv_close)
    ImageView ivClose;
    @BindView(R.id.et_content)
    EditText etContent;
    @BindView(R.id.line)
    View line;
    private Context context;
    @BindView(R.id.tv_title)
    TextView tvTitle;
    @BindView(R.id.tv_hint)
    TextView tvHint;
    @BindView(R.id.dialog_btn_sure)
    Button btnSure;
    @BindView(R.id.dialog_btn_cancel)
    Button btnCancel;
    @BindView(R.id.ll_operate)
    View llOperate;
    @BindView(R.id.dialog_only_btn_sure)
    Button dialogOnlyBtnSure;

    onSureClickListener onSureClickListener;

    public DGTipDialog(Context context) {
        super(context, R.style.Alert_Dialog_Style);
        this.context = context;
    }

    public DGTipDialog builder() {
        View view = View.inflate(context, R.layout.dialog_dg_tip, null);
        setContentView(view);
        setCanceledOnTouchOutside(true);
        init(view);
        return this;
    }

    public DGTipDialog setTitle(String text) {
        if (TextUtils.isEmpty(text)) {
            return this;
        }
        setTitleLayoutVisibility(View.VISIBLE);
        this.tvTitle.setText(text);
        return this;
    }

    public DGTipDialog setMsg(String msg) {
        this.tvHint.setText(msg);
        setTextViewGravity(tvHint);
        return this;
    }

    /**
     * @param tv * 主要判断显示的TV 内容只为一行则居中显示，内容超过两行 则左对齐
     */
    public void setTextViewGravity(final TextView tv) {
        ViewTreeObserver vto = tv.getViewTreeObserver();
        vto.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (tv.getLineCount() == 1) {
                    tv.setGravity(Gravity.CENTER);
                } else {
                    tv.setGravity(Gravity.LEFT | Gravity.CENTER);
                }
                return true;
            }
        });
    }


    public DGTipDialog setPositiveButton(String text,
                                         final View.OnClickListener listener) {
        if (this.dialogOnlyBtnSure.getVisibility() == View.VISIBLE) {
            this.dialogOnlyBtnSure.setText(text);
            this.dialogOnlyBtnSure.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dismiss();
                    if (listener == null) {
                        return;
                    }

                    listener.onClick(view);
                }
            });
            return this;
        }

        this.btnSure.setText(text);
        this.btnSure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if (listener == null) {
                    return;
                }

                listener.onClick(view);
            }
        });
        return this;
    }

    public DGTipDialog setCancelButton(String text,
                                       final View.OnClickListener listener) {
        this.btnCancel.setText(text);
        this.btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if (listener == null) {
                    return;
                }
                listener.onClick(view);
            }
        });
        return this;
    }

    public DGTipDialog setOnSureClickListener(final String hint, final onSureClickListener listener) {
        this.btnSure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String content = etContent.getText().toString();
                if (TextUtils.isEmpty(content)) {
                    PromptHelper.showToast(context, hint);
                }
                dismiss();
                listener.onSureClick(content);
            }
        });
        return this;
    }


    public DGTipDialog setTitleLayoutVisibility(int visibility) {
        this.title.setVisibility(visibility);
        return this;
    }

    public DGTipDialog setCloseVisibility(int visibility) {
        this.ivClose.setVisibility(visibility);
        return this;
    }

    public DGTipDialog setEditVisibility(int visibility) {
        this.etContent.setVisibility(visibility);
        this.line.setVisibility(visibility);
        return this;
    }

    public DGTipDialog setPositiveButtonVisibility(int visibility) {
        this.btnSure.setVisibility(visibility);
        return this;
    }

    public DGTipDialog setCancelButtonVisibility(int visibility) {
        this.llOperate.setVisibility(visibility);
        dialogOnlyBtnSure.setVisibility(View.VISIBLE);
        return this;
    }

    public DGTipDialog setOperateVisibility(int visibility) {
        this.llOperate.setVisibility(visibility);
        return this;
    }

    public DGTipDialog setDialogCanceledOnTouchOutside(boolean cancel) {
        setCanceledOnTouchOutside(cancel);
        setCancelable(cancel);
        return this;
    }

    private void init(View view) {
        ButterKnife.bind(this, view);
    }

    @OnClick({R.id.iv_close, R.id.dialog_btn_sure, R.id.dialog_btn_cancel})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_close:
                dismiss();
                break;
            case R.id.dialog_btn_sure:
                dismiss();
                break;
            case R.id.dialog_btn_cancel:
                dismiss();
                break;
        }
    }

    public interface onSureClickListener {
        void onSureClick(String text);
    }
}
