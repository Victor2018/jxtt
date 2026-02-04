package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * @author XiangBill
 * @date 2020-1-7
 * @description 搜索商品类目
 * @params
 */

public class SearchShopOpenInfo implements Serializable {

    public SearchShopOpenInfo() {
    }

    public boolean matched;//匹配到,false:没有匹配到 ,

    public String matchedWord;//匹配到的具体文本 ,
}
