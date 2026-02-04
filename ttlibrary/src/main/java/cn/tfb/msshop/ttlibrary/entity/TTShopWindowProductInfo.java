package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

import cn.tfb.msshop.ttlibrary.util.LogUtils;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public class TTShopWindowProductInfo implements Serializable {
        public int id;
        public int userId;
        public int relResId;            //资源编码 ,  SKUID
        public int relResTyp;           //资源类型 0、商品 1、服务 ,
        public int isDel;               //是否删除 0、未删除 1、已删除 ,
        public String relResTitle;      //关联资源标题 ,
        public String relMainPic;       // 关联资源主图 ,
        public int relResIsShelf;       //关联资源0下架 1上架 ,
        public String mproMallPrice;    //商品价格 ,
        public double pmdAmount;           //pmd分润金额 ,
        public String relResShortTitle; // 关联资源短标题 ,
        public String relResUrl;        //关联资源url ,
        public int mproId;           //商品ID

        public TTShopWindowProductInfo() {
        }

        public TTShopWindowProductInfo(TTShopWindowProductInfo info) {
                this.id = info.id;
                this.userId = info.userId;
                this.relResId = info.relResId;
                this.relResTyp = info.relResTyp;
                this.isDel = info.isDel;
                this.relResTitle = info.relResTitle;
                this.relResIsShelf = info.relResIsShelf;
                this.relMainPic = info.relMainPic;
                this.mproMallPrice = info.mproMallPrice;
                this.pmdAmount = info.pmdAmount;
                this.relResShortTitle = info.relResShortTitle;
                this.relResUrl = info.relResUrl;
                this.mproId = info.mproId;
        }

        @Override
        public boolean equals(Object obj) {
                if (obj instanceof TTShopWindowProductInfo){
                        return id == ((TTShopWindowProductInfo) obj).id;
                }
                return super.equals(obj);
        }
}
