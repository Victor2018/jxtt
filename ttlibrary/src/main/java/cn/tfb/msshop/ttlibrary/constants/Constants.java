package cn.tfb.msshop.ttlibrary.constants;


public class Constants {

	public static int LOG_LEVEL = android.util.Log.DEBUG;// 当前的开发模式
	public static String DBD_SHOP_ID = "";// 点宝店店铺id
	public static final String USUAL_TRANSER = "tfmg";// 转账汇款
	public static final String SUPER_TRANSER_T0 = "suptfmg";// 超级转账
	public static int SYS_MESSAGE_COUNT = 0;// 系统消息数量
	public static int IM_MESSAGE_COUNT = 0;// im消息数量

	/**
	 * 返回正常
	 */
	public static final String HEADER_SUCCESS = "0";//
	/** 时效错误码,'登录失效，请重新登录', */
	public static final String REAL_ERROR = "300";//
	public static final String ERROR_EXCUTE = "500";// '执行代码错误',
	public static final String ERROR_CLIENT = "600";// => '客户端调用错误',
	public static final String ERROR_DATABASE = "700";// => '数据库出错',
	public static final String ERROR_DELAY = "900";// => '引用延迟',
	public static final String ERROR_PAY = "800";// => '请求支付接口错误',
	public static final String ERROR_NO_POWER = "400";// => '商户权限不足',
	public static final String ERROR_NO_FIND = "404";// => '请求功能不存在',
	/** 自定义错误' */
	public static final String ERROR_USER_DEFINE = "200";// => '
	/*** 在异设备登录错误 */
	public static final String ERROR_LOGINED = "301";//

	/*** 规格选择界面的模式 */
	public static final String CARTBUYMODE = "cardbuymode";
	/** 购物车和购买界面 */
	public static final String CART_AND_BUY = "cart_and_buy";
	/** 购物车界面 **/
	public static final String CART = "cart";
	/** 购买界面 */
	public static final String BUY = "buy";
	/** 界面之间传递数据的键 **/
	public static final String DATA = "data";
	public static final String STRING = "string";
	public static final String INDEX = "index";
	public static final String ARRAY = "array";
	public static final String DOUBLE = "array";
	public static final String STR = "str";
	/** 界面之间传递实体数据的键 **/
	public static final String ENTITY = "entity";
	public static final String ENTITY_1 = "entity_1";
	/** 界面之间传递类型键 **/
	public static final String TYPE = "type";
	public static final String BOOLEAN = "boolean";
	/**
	 * 用于区分当前微信支付的调起界面
	 */
	public static final String WEIXINPAYPAGE = "weixinpaypage";


	/**
	 * 默认客服电话
	 */
	public static final String PHONE = "4006021199";

	/**
	 * 默认网络请求超时时间
	 */
	public static final int NET_TIME = 20 * 1000;

	/**
	 * 最长网络请求超时时间
	 */
	public static final int MAX_NET_TIME = 10 * 60 * 1000;

	// 保存收件人、收货地址、实付款等信息支付结果页展示
	public static final String PAY_RECEIVER = "pay_receiver";
	public static final String PAY_ADDRESS = "pay_address";
	public static final String PAY_MONEY = "pay_money";
	public static String sControltab = "0";
	public static String sIsHasJieshuan = "0";

	public static final class IntentConstants {
		public static final String sData_1 = "data_1";
		public static final String sData_2 = "data_2";
		public static final String sData_3 = "data_3";
		public static final String sData_4 = "data_4";
		public static final String sData_5 = "data_5";
		public static final String sData_6 = "data_6";
	}

	/**
	 * 我的-菜单
	 */
	public static final class MenuConstants {
		/*** 我的银行卡*/
		public static final String MENU_MINE_BANK_CARD = "myBankCard";
		/*** 实名认证*/
		public static final String MENU_VERIFIED = "verified";
		/*** 我的人人购*/
		public static final String MENU_MYONEBUY = "myOneBuy";
		/*** 信用卡申请*/
		public static final String MENU_CREDITCARD_APPLY = "信用卡申请";
		/*** 加盟代理*/
		public static final String MENU_AGENT1 = "agent1";
		/*** 直播*/
		public static final String MENU_VIDEOLIVE = "videoLive";
		/*** 一元店购特卖店*/
		public static final String MENU_ONEBUYSALE = "oneBuySale";
		/*** 通付宝*/
		public static final String MENU_TFB = "tfb";
		/*** 卡息宝*/
		public static final String MENU_KXB = "tfbcardmakemoney";
		/*** 钱包*/
		public static final String MENU_TFBWALLET = "tfbwallet";
		/*** 更多*/
		public static final String MENU_MOREICON = "moreIcon";
		/*** 我是商家*/
		public static final String MENU_MYSTORE = "myStore";
		/*** 开店预定*/
		public static final String MENU_KDYD = "kdyd";
		/*** 店主报表*/
		public static final String MENU_XDZBB = "xdzbb";
		/*** 店导报表*/
		public static final String MENU_DDBB = "ddbb";
		/*** 点宝店*/
		public static final String MENU_DBD = "dianshop";
		/*** 下属代理商*/
		public static final String MENU_SUBORDINATEAGENT = "subordinateAgent";
		/*** 卡息宝*/
		public static final String MENU_CARDLIST = "cardList";
		/*** 授权码*/
		public static final String MENU_AUTHCODE = "authCode";
		/*** 商城收款*/
		public static final String MENU_PLATFORMRECEIVABLES = "platformReceivables";
		/*** 默认二级*/
		public static final String MENU_DEFAULTSECOND = "defaultSecond";
		/*** 特产商城*/
		public static final String MENU_TECHAN = "techan";
		/*** 店铺*/
		public static final String MENU_SHOP = "shop";
		/*** 自营商城*/
		public static final String MENU_ZIYING = "ziying";
	}

	public static final class RongIMConstants {
		/*** 融云im token*/
		public static String sRONGIM_TOKEN = "";
	}

	public static final class LocationConstants {
		public static double sLatitude;
		public static double sLongitude;
		public static String sCity;
		public static String LATITUDE = "latitude";
		public static String LONGITUDE = "longitude";
		public static String LOCATION = "location";
		public static String CITY = "city";
	}

}
