package cn.tfb.msshop.ttlibrary.entity;

import java.util.List;

/**
 * @author AJY
 * @date 2019/11/19
 * @description
 */
public class TTTownInfo {

    /**
     * areaCode : 440305002
     * areaName : 南山街道
     * levelName1 : 广东省
     * levelName2 : 深圳市
     * levelName3 : 南山区
     * levelName4 : 南山街道
     * level : 4
     * contents : 南山街道办事处        广东省深圳市南山区南山街道办事处成立于1983年10月。南山街道位于南山区南部，南头半岛中部，东至南海大道，与粤海街道接壤，西濒珠江口，与大铲岛相望，南接大、小南山，与招商街道毗邻，北至学府路，与南头街道相连。辖区总面积23.9平方公里，下辖南园、南山、南光、向南、北头、荔芳、登良、荔林、荔湾、月亮湾、学府、风华、阳光棕榈13个社区和南源、荔源、南岗、向南、北头5家农城化股份公司，街道办驻常兴路一号顺天大厦。        中文名称：南山街道行政区类别：街道所属地区：广东省深圳市南山区面    积：23.9平方公里人    口：152312人（2010年）
     * contentsHtml : <h3>南山街道办事处</h3><br />
             广东省深圳市南山区南山街道办事处成立于1983年10月。南山街道位于南山区南部，南头半岛中部，东至南海大道，与粤海街道接壤，西濒珠江口，与大铲岛相望，南接大、小南山，与招商街道毗邻，北至学府路，与南头街道相连。辖区总面积23.9平方公里，下辖南园、南山、南光、向南、北头、荔芳、登良、荔林、荔湾、月亮湾、学府、风华、阳光棕榈13个社区和南源、荔源、南岗、向南、北头5家农城化股份公司，街道办驻常兴路一号顺天大厦。<br />
             <br />
     中文名称：南山街道<br />
     行政区类别：街道<br />
     所属地区：广东省深圳市南山区<br />
     面    积：23.9平方公里<br />
     人    口：152312人（2010年）<br />

     */

    public String areaCode;     //当前城市编码
    public String areaName;     //当前城市名称
    public String levelName1 = "";   //省
    public String levelName2 = "";   //市
    public String levelName3 = "";   //县
    public String levelName4 = "";   //镇
    public String levelName5 = "";   //村
    public int level;           //当前等级
    public String contents;     //内容 （过滤HTML标签后）
    public String contentsHtml; //内容 （未过滤标签）
    public List<TTTownDynamicInfo> jxdt; //家乡动态
}
