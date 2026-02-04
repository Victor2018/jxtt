package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * @author XiangBill
 * @date 2019-3-24
 * @description 话题分享
 * @params
 */
public class TopicShareInfoEntity implements Serializable {

    private String shareName;
    private String shareLogo;
    private String shareUrl;
    private String shareDesc;

    public String getShareName() {
        return shareName;
    }

    public void setShareName(String shareName) {
        this.shareName = shareName;
    }

    public String getShareLogo() {
        return shareLogo;
    }

    public void setShareLogo(String shareLogo) {
        this.shareLogo = shareLogo;
    }

    public String getShareUrl() {
        return shareUrl;
    }

    public void setShareUrl(String shareUrl) {
        this.shareUrl = shareUrl;
    }

    public String getShareDesc() {
        return shareDesc;
    }

    public void setShareDesc(String shareDesc) {
        this.shareDesc = shareDesc;
    }
}
