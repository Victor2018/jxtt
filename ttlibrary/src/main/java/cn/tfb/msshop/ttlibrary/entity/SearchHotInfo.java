package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;
import java.util.List;

/**
 * @author XiangBill
 * @date 2019-4-8
 * @description 熱搜搜索列表info
 * @params
 */

public class SearchHotInfo implements Serializable {

    public SearchHotInfo() {
    }

    private String word;//热搜名称

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }
}
