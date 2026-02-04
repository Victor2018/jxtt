/* 
 * @Title:  UserPersonalInfoData.java 
 * @Copyright:  XXX Co., Ltd. Copyright YYYY-YYYY,  All rights reserved 
 * @Description:  TODO<请描述此文件是做什么的> 
 * @author:  ChenGuangChi
 * @data:  2015年6月24日 下午1:40:26 
 * @version:  V1.0 
 */
package cn.tfb.msshop.ttlibrary.entity;

import java.io.Serializable;

/**
 * 登录用户关于收藏、订单的相关信息
 *
 * @author ChenGuangChi
 * @data: 2015年6月24日 下午1:40:26
 * @version: V1.0
 */
public class UserPersonalInfoData implements Serializable {

    private int mshopcollectnum;// 店铺收藏数量
    private int mprocollectnum;// 商品收藏数量
    private int newpronum;// 新上架商品数量
    private int waitpaynum;// 未付款订单数量
    private int waitoutnum;// 待发货订单数量
    private int waitovernum;// 已付款订单数量
    private int completenum;// 已完成订单数量
    private int menuagent;// 是否展示我是商家
    private String menuagenturl;// 我是商家url
    private int menushare;// 推广二维码开关
    private String menushareurl;// 推广二维码url
    private String qrCodeUrl;// 推广二维码url
    private int menurecommend;// 我的推荐开关
    private String menurecommendurl;// 我的推荐url
    private String menusunlapurl;// 我的晒单url
    // 新增字段
    private double wallet;// 钱包余额
    private double redWalletMoney;//红包金额
//    private int points;// 成长值
//    private String memberrank;// 代理商级别
    private String membercenterurl;// 会员中心地址
    private double profittoday;// 今日收益
    private double profittotal;// 总收益
    private int onebuycount;// 参与记录
    private int awardcount;// 中奖记录
    private int postcount;// 晒单记录
    private int noaddress;// 是否填写地址
    // 用户相关信息
//    private AuthorinfoData authorinfo;
    // 节省钱
    private String savingmoney;
    // 预收益
    private String predictProfit;
    // 今年收益
    private String predictYear;
    // 当月收益
    private String predictMonth;
    // 本区用户数
    private String loalUserNum;
    private String menutfburl;
    private String userId;
    private String username;
    private String realname;
    private String isrealcheck;
    private String walletMoney;
    private String cashBalance;
    private String authorPoints;//成长值
    private String agentLevel;
    private String userLog;
    private String agentid;
    private String isBindWeixin;// 是否绑定微信 0否 1是
    private String isNewRuleDefaultTwo;// 是否拥有新规则默认二级 0否 1是

    private String userLevel;//用户等级

    public String getIsNewRuleDefaultTwo() {
        return isNewRuleDefaultTwo;
    }

    public void setIsNewRuleDefaultTwo(String isNewRuleDefaultTwo) {
        this.isNewRuleDefaultTwo = isNewRuleDefaultTwo;
    }

    public String getIsBindWeixin() {
        return isBindWeixin;
    }

    public void setIsBindWeixin(String isBindWeixin) {
        this.isBindWeixin = isBindWeixin;
    }

    public String getAgentid() {
        return agentid;
    }

    public void setAgentid(String agentid) {
        this.agentid = agentid;
    }

    public String getPredictProfit() {
        return predictProfit;
    }

    public void setPredictProfit(String predictProfit) {
        this.predictProfit = predictProfit;
    }

    public String getPredictYear() {
        return predictYear;
    }

    public void setPredictYear(String predictYear) {
        this.predictYear = predictYear;
    }

    public String getPredictMonth() {
        return predictMonth;
    }

    public void setPredictMonth(String predictMonth) {
        this.predictMonth = predictMonth;
    }

    public String getLoalUserNum() {
        return loalUserNum;
    }

    public void setLoalUserNum(String loalUserNum) {
        this.loalUserNum = loalUserNum;
    }

    public double getRedWalletMoney() {
        return redWalletMoney;
    }

    public void setRedWalletMoney(double redWalletMoney) {
        this.redWalletMoney = redWalletMoney;
    }

    public String getCashBalance() {
        return cashBalance;
    }

    public void setCashBalance(String cashBalance) {
        this.cashBalance = cashBalance;
    }

    public String getUserLog() {
        return userLog;
    }

    public void setUserLog(String userLog) {
        this.userLog = userLog;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealname() {
        return realname;
    }

    public void setRealname(String realname) {
        this.realname = realname;
    }

    public String getIsrealcheck() {
        return isrealcheck;
    }

    public void setIsrealcheck(String isrealcheck) {
        this.isrealcheck = isrealcheck;
    }

    public String getWalletMoney() {
        return walletMoney;
    }

    public void setWalletMoney(String walletMoney) {
        this.walletMoney = walletMoney;
    }

    public String getAuthorPoints() {
        return authorPoints;
    }

    public void setAuthorPoints(String authorPoints) {
        this.authorPoints = authorPoints;
    }

    public String getAgentLevel() {
        return agentLevel;
    }

    public void setAgentLevel(String agentLevel) {
        this.agentLevel = agentLevel;
    }

    public int getMshopcollectnum() {
        return mshopcollectnum;
    }

    public void setMshopcollectnum(int mshopcollectnum) {
        this.mshopcollectnum = mshopcollectnum;
    }

    public int getMprocollectnum() {
        return mprocollectnum;
    }

    public void setMprocollectnum(int mprocollectnum) {
        this.mprocollectnum = mprocollectnum;
    }

    public int getNewpronum() {
        return newpronum;
    }

    public void setNewpronum(int newpronum) {
        this.newpronum = newpronum;
    }

    public int getWaitpaynum() {
        return waitpaynum;
    }

    public void setWaitpaynum(int waitpaynum) {
        this.waitpaynum = waitpaynum;
    }

    public int getWaitoutnum() {
        return waitoutnum;
    }

    public void setWaitoutnum(int waitoutnum) {
        this.waitoutnum = waitoutnum;
    }

    public int getWaitovernum() {
        return waitovernum;
    }

    public void setWaitovernum(int waitovernum) {
        this.waitovernum = waitovernum;
    }

    public int getCompletenum() {
        return completenum;
    }

    public void setCompletenum(int completenum) {
        this.completenum = completenum;
    }

    public int getMenuagent() {
        return menuagent;
    }

    public void setMenuagent(int menuagent) {
        this.menuagent = menuagent;
    }

    public String getMenuagenturl() {
        return menuagenturl;
    }

    public void setMenuagenturl(String menuagenturl) {
        this.menuagenturl = menuagenturl;
    }

    public int getMenushare() {
        return menushare;
    }

    public void setMenushare(int menushare) {
        this.menushare = menushare;
    }

    public String getMenushareurl() {
        return menushareurl;
    }

    public void setMenushareurl(String menushareurl) {
        this.menushareurl = menushareurl;
    }

    public String getQrCodeUrl() {
        return qrCodeUrl;
    }

    public void setQrCodeUrl(String qrCodeUrl) {
        this.qrCodeUrl = qrCodeUrl;
    }

    public int getMenurecommend() {
        return menurecommend;
    }

    public void setMenurecommend(int menurecommend) {
        this.menurecommend = menurecommend;
    }

    public String getMenurecommendurl() {
        return menurecommendurl;
    }

    public void setMenurecommendurl(String menurecommendurl) {
        this.menurecommendurl = menurecommendurl;
    }

    public double getWallet() {
        return wallet;
    }

    public void setWallet(double wallet) {
        this.wallet = wallet;
    }

//    public int getPoints() {
//        return points;
//    }
//
//    public void setPoints(int points) {
//        this.points = points;
//    }
//
//    public String getMemberrank() {
//        return memberrank;
//    }
//
//    public void setMemberrank(String memberrank) {
//        this.memberrank = memberrank;
//    }

    public String getMembercenterurl() {
        return membercenterurl;
    }

    public void setMembercenterurl(String membercenterurl) {
        this.membercenterurl = membercenterurl;
    }

    public double getProfittoday() {
        return profittoday;
    }

    public void setProfittoday(double profittoday) {
        this.profittoday = profittoday;
    }

    public double getProfittotal() {
        return profittotal;
    }

    public void setProfittotal(double profittotal) {
        this.profittotal = profittotal;
    }

    public int getOnebuycount() {
        return onebuycount;
    }

    public void setOnebuycount(int onebuycount) {
        this.onebuycount = onebuycount;
    }

    public int getAwardcount() {
        return awardcount;
    }

    public void setAwardcount(int awardcount) {
        this.awardcount = awardcount;
    }

    public int getPostcount() {
        return postcount;
    }

    public void setPostcount(int postcount) {
        this.postcount = postcount;
    }

    public int getNoaddress() {
        return noaddress;
    }

    public void setNoaddress(int noaddress) {
        this.noaddress = noaddress;
    }

    public String getSavingmoney() {
        return savingmoney;
    }

    public void setSavingmoney(String savingmoney) {
        this.savingmoney = savingmoney;
    }

    public String getMenusunlapurl() {
        return menusunlapurl;
    }

    public void setMenusunlapurl(String menusunlapurl) {
        this.menusunlapurl = menusunlapurl;
    }

    public String getMenutfburl() {
        return menutfburl;
    }

    public void setMenutfburl(String menutfburl) {
        this.menutfburl = menutfburl;
    }

    public String getUserLevel() {
        return userLevel;
    }

    public void setUserLevel(String userLevel) {
        this.userLevel = userLevel;
    }
}