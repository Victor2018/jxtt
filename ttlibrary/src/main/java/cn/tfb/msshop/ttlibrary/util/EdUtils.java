package cn.tfb.msshop.ttlibrary.util;

import android.text.InputFilter;
import android.widget.EditText;

public class EdUtils {
    public static void setDisableEmoji(EditText et){


        //保留原有的exittext的filter
        InputFilter[] oldFilters = et.getFilters();
        int oldFiltersLength = oldFilters.length;
        InputFilter[] newFilters = new InputFilter[oldFiltersLength + 1];
        if (oldFiltersLength > 0) {
            System.arraycopy(oldFilters, 0, newFilters, 0, oldFiltersLength);
        }
        //添加新的过滤规则
        newFilters[oldFiltersLength] = new EmojiExcludeFilter();
        et.setFilters(newFilters);
    }
}
