package com.mvp.base.bean;/**
 * Created by fengyin on 7/18/16.
 */

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-18 09:57
 * @package com.ccb.svca.bean
 * @description ReponseBaseBean
 * @params
 */
public class ReponseBaseBean {
    private String rsp_code;
    private String ctfn_rsp_dsc;

    public String getCtfn_rsp_dsc() {
        return ctfn_rsp_dsc;
    }

    public String getRsp_code() {
        return rsp_code;
    }

    public void setCtfn_rsp_dsc(String ctfn_rsp_dsc) {
        this.ctfn_rsp_dsc = ctfn_rsp_dsc;
    }

    public void setRsp_code(String rsp_code) {
        this.rsp_code = rsp_code;
    }

    @Override
    public String toString() {
        return "ReponseBaseBean{" +
                "rsp_code='" + rsp_code + '\'' +
                ", ctfn_rsp_dsc='" + ctfn_rsp_dsc + '\'' +
                '}';
    }
}
