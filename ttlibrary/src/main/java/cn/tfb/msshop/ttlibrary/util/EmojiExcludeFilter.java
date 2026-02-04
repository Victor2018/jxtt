package cn.tfb.msshop.ttlibrary.util;

import android.text.InputFilter;
import android.text.Spanned;

import cn.tfb.msshop.ttlibrary.TTConfig;

/**
 * disable emoji and special symbol input
 */
public class EmojiExcludeFilter implements InputFilter {

    @Override
    public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
        for (int i = start; i < end; i++) {
            int type = Character.getType(source.charAt(i));
            if (type == Character.SURROGATE || type == Character.OTHER_SYMBOL) {
                PromptHelper.showToast(TTConfig.getApplication(),"暂不支持输入表情");
                return "";
            }
        }
        return null;
    }
}
