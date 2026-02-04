package cn.tfb.msshop.ttlibrary.ui.dialog;

import android.support.v4.app.FragmentManager;
import android.view.View;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.widget.BaseDialog;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author AJY
 * @date 2019/7/23
 * @description
 */
public class VideoGiftShareDialog extends BaseDialog {
    private int videoId;


    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_video_gift_share_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        view.findViewById(R.id.btn_share).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new TopicShareDialog().show(getChildFragmentManager(),TopicShareDialog.SHARE_VIDEO,videoId);
            }
        });
    }

    public void show(FragmentManager manager,int id) {
        this.videoId = id;
        super.show(manager, "videoGiftShareDialog");
    }
}
