package cn.tfb.msshop.ttlibrary.widget.entity;

import java.io.Serializable;

public class TTChoosEvent implements Serializable {
    public int type;
    public int selectorSize;


    public TTChoosEvent(int type, int selectorSize) {
        this.type = type;
        this.selectorSize = selectorSize;
    }
}
