package cn.tfb.msshop.ttlibrary.widget;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.support.v4.app.FragmentManager;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.widget.entity.CommentEvent;

/**
 * @author AJY
 * @date 2019/4/19
 * @description
 */
public class TTCommentMenuDialog extends BaseDialog implements View.OnClickListener {
    private TextView mReplyBtn;
    private TextView mCopyBtn;
    private ImageView mCloseBtn;

    private CommentEvent event;

    private View.OnClickListener onClickListener;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_dialog_comment_menu_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        mReplyBtn = view.findViewById(R.id.reply_btn);
        mCopyBtn = view.findViewById(R.id.copy_btn);
        mCloseBtn = view.findViewById(R.id.close_btn);
        mReplyBtn.setOnClickListener(onClickListener);
        mCloseBtn.setOnClickListener(this);
        mCopyBtn.setOnClickListener(this);
    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.close_btn){
            dismiss();
        }else if (id == R.id.copy_btn){
            ClipboardManager systemService = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            if (systemService!=null) {
                systemService.setPrimaryClip(ClipData.newPlainText("", event.contextString));
                PromptHelper.showToast(getContext(),"复制成功");
            }
            dismiss();
        }
    }

    public void show(FragmentManager manager, CommentEvent event, View.OnClickListener clickListener) {
        this.event = event;
        this.onClickListener = clickListener;
        super.show(manager, "commentMenuDialog");
    }
}
