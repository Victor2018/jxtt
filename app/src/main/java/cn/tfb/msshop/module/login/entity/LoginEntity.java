/* 
 * @Title:  CheckAppVersionResponseBody.java 
 * @Copyright:  XXX Co., Ltd. Copyright YYYY-YYYY,  All rights reserved 
 * @Description: 
 * @author:  ChenGuangChi
 * @data:  2015年7月28日 下午5:22:27 
 * @version:  V1.0 
 */
package cn.tfb.msshop.module.login.entity;

import android.text.TextUtils;

import cn.tfb.msshop.util.LoginHelper;

/**
 * 
 * @author ChenGuangChi
 * @data: 2015年7月28日 下午5:22:27
 * @version: V1.0
 */
public class LoginEntity {
	/**
	 * 用户id
	 */
	private String userId;
	private String realname;
	private String agentId;
	private String agentLevel;
	private String userName;
	private String loginToken;
	private String userLog;
	private String agentNo;

	/**
	 * 版本信息
	 */
	private String clearOldInfo;
	private String appNewVersion;
	private String appNewContent;
	private String appDownUrl;
	private String isWeixinAutoReg;
	private String isGaveRedEnvelope;

	public String getAgentNo() {
		return agentNo;
	}

	public void setAgentNo(String agentNo) {
		this.agentNo = agentNo;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getRealname() {
		if (TextUtils.isEmpty(realname)) {
			return "";
		}
		return realname;
	}

	public void setRealname(String realname) {
		this.realname = realname;
	}

	public String getAgentId() {
		if (TextUtils.isEmpty(agentId)) {
			return "";
		}
		return agentId;
	}

	public void setAgentId(String agentId) {
		if (TextUtils.isEmpty(agentId)) {
			this.agentId = "0";
		}
		this.agentId = agentId;
	}

	public String getAgentLevel() {
		if (TextUtils.isEmpty(agentLevel)) {
			return "";
		}
		return agentLevel;
	}

	public boolean isAgent() {
		if ("1".equals(LoginHelper.getLoginEntity().getAgentLevel())) {
			return true;
		} else if ("2".equals(LoginHelper.getLoginEntity().getAgentLevel())) {
			return true;
		} else if ("3".equals(LoginHelper.getLoginEntity().getAgentLevel())) {
			return true;
		} else {
			return false;
		}
	}

	public void setAgentLevel(String agentLevel) {
		this.agentLevel = agentLevel;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getLoginToken() {
		return loginToken;
	}

	public void setLoginToken(String loginToken) {
		this.loginToken = loginToken;
	}

	public String getUserLog() {
		if (TextUtils.isEmpty(userLog)) {
			return "";
		}
		return userLog;
	}

	public void setUserLog(String userLogo) {
		this.userLog = userLog;
	}

	public String getClearOldInfo() {
		return clearOldInfo;
	}

	public void setClearOldInfo(String clearOldInfo) {
		this.clearOldInfo = clearOldInfo;
	}

	public String getAppNewVersion() {
		return appNewVersion;
	}

	public void setAppNewVersion(String appNewVersion) {
		this.appNewVersion = appNewVersion;
	}

	public String getAppNewContent() {
		return appNewContent;
	}

	public void setAppNewContent(String appNewContent) {
		this.appNewContent = appNewContent;
	}

	public String getAppDownUrl() {
		return appDownUrl;
	}

	public void setAppDownUrl(String appDownUrl) {
		this.appDownUrl = appDownUrl;
	}

	public String getIsWeixinAutoReg() {
		return isWeixinAutoReg;
	}

	public void setIsWeixinAutoReg(String isWeixinAutoReg) {
		this.isWeixinAutoReg = isWeixinAutoReg;
	}

	public String getIsGaveRedEnvelope() {
		return isGaveRedEnvelope;
	}

	public void setIsGaveRedEnvelope(String isGaveRedEnvelope) {
		this.isGaveRedEnvelope = isGaveRedEnvelope;
	}
}
