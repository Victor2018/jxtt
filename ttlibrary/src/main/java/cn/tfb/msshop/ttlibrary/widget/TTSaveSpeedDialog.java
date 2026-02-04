package cn.tfb.msshop.ttlibrary.widget;

import android.support.v4.app.FragmentManager;
import android.view.View;
import android.widget.RadioButton;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;

/**
 * @author AJY
 * @date 2019/3/21
 * @description
 */
public class TTSaveSpeedDialog extends BaseDialog{

    private int level = 1;

    private RadioButton radio1,radio2,radio3;


    private TTVideoInfo info;

    @Override
    protected int bindDialogLayout() {
        return R.layout.tt_save_speed_dialog_layout;
    }

    @Override
    protected int dialogType() {
        return NONE;
    }

    @Override
    protected void initSet(View view) {
        level = 1;
        radio1 = view.findViewById(R.id.radio1);
        radio2 = view.findViewById(R.id.radio2);
        radio3 = view.findViewById(R.id.radio3);
        view.findViewById(R.id.btn_save).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (radio1.isChecked()) {
                    level = 1;
                }else if (radio2.isChecked()){
                    level = 2;
                }else{
                    level = 3;
                }
                if (onSelecterLevel!=null)
                    onSelecterLevel.selecterLevel(level,info);
                dismiss();
            }
        });
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    public void show(FragmentManager manager, TTVideoInfo info) {
        this.info = info;
        super.show(manager, "TTSaveVideoSpeedDialog");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        onSelecterLevel = null;
    }

    private OnSelecterLevel onSelecterLevel;

    public void setOnSelecterLevel(OnSelecterLevel onSelecterLevel) {
        this.onSelecterLevel = onSelecterLevel;
    }

    public interface OnSelecterLevel{
        void selecterLevel(int level,TTVideoInfo info);
    }
}
