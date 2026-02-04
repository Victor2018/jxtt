package com.mvp.base.bean;/**
 * Created by fengyin on 7/18/16.
 */

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-18 09:41
 * @package com.ccb.svca.bean
 * @description BaseBean
 * @params
 */
public class RequestBaseBean {
    private String vno;
    private String svc_nm;
    private String txn_itt_chnl_id;
    private String au_txn_sn;
    private String txn_tm;

    public RequestBaseBean(){
        setVno("1.0");
        setTxn_itt_chnl_id("86022000001");
        setAu_txn_sn("1111111111");
        setTxn_tm("2016-07-18 11:36:30");
    }


    public String getVno() {
        return vno;
    }

    public void setVno(String vno) {
        this.vno = vno;
    }

    public String getSvc_nm() {
        return svc_nm;
    }

    public void setSvc_nm(String svc_nm) {
        this.svc_nm = svc_nm;
    }

    public String getTxn_itt_chnl_id() {
        return txn_itt_chnl_id;
    }

    public void setTxn_itt_chnl_id(String txn_itt_chnl_id) {
        this.txn_itt_chnl_id = txn_itt_chnl_id;
    }

    public String getAu_txn_sn() {
        return au_txn_sn;
    }

    public void setAu_txn_sn(String au_txn_sn) {
        this.au_txn_sn = au_txn_sn;
    }

    public String getTxn_tm() {
        return txn_tm;
    }

    public void setTxn_tm(String txn_tm) {
        this.txn_tm = txn_tm;
    }
}
