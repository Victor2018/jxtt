package com.mvp.base.util;/**
 * Created by fengyin on 7/18/16.
 */

import android.text.TextUtils;
import android.util.Xml;

import com.mvp.base.bean.ReponseBaseBean;
import com.mvp.base.bean.RequestBaseBean;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlSerializer;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @author fengyin(email:594601408@qq.com)
 * @date 2016-07-18 09:26
 * @package com.ccb.svca.base.util
 * @description XmlUtil
 * @params
 */
public class XmlUtil {

    private static final String CHARSET = "utf-8";
    private static final String ROOT_TAG = "ECUAC";

    public static <T extends RequestBaseBean>  String createXML(T data){
        XmlSerializer serializer = Xml.newSerializer();
        StringWriter sw = new StringWriter();
        try {
            serializer.setOutput(sw);
            serializer.startDocument(CHARSET, null);
            serializer.startTag(null, ROOT_TAG);
            Field [] fields = data.getClass().getSuperclass().getDeclaredFields();
            for(Field field : fields){
                if(!field.isAccessible()){
                    field.setAccessible(true);
                }
                serializer.startTag(null, field.getName().toUpperCase());
                serializer.text(field.get(data) != null ? (String)field.get(data) : "");
                serializer.endTag(null, field.getName().toUpperCase());
            }
            fields = data.getClass().getDeclaredFields();
            for(Field field : fields){
                if(!field.isAccessible()){
                    field.setAccessible(true);
                }
                serializer.startTag(null, field.getName().toUpperCase());
                serializer.text(field.get(data) != null ? (String)field.get(data) : "");
                serializer.endTag(null, field.getName().toUpperCase());
            }
            serializer.endTag(null, ROOT_TAG);
            serializer.endDocument();
            return sw.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } finally {
            try {
                sw.close();
                sw = null;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static <T extends ReponseBaseBean> T parseXml(String xml, Class<T> clazz){
        XmlPullParser parser = Xml.newPullParser();
        ByteArrayInputStream bais = new ByteArrayInputStream(xml.getBytes());
        InputStreamReader isr = new InputStreamReader(bais);

        Map<String, Field> fieldMap = new HashMap<>();
        try {
            parser.setInput(isr);
            T result = clazz.newInstance();
            Field [] fields = result.getClass().getDeclaredFields();
            for(Field field : fields){
                if(!field.isAccessible()){
                    field.setAccessible(true);
                }

                fieldMap.put(field.getName(),field);
            }

            fields = result.getClass().getSuperclass().getDeclaredFields();
            for(Field field : fields){
                if(!field.isAccessible()){
                    field.setAccessible(true);
                }

                fieldMap.put(field.getName(),field);
            }

            int type = parser.getEventType();
            while(type != parser.END_DOCUMENT){
                switch (type){
                    case XmlPullParser.START_TAG:
                        Field field = fieldMap.get(parser.getName().toLowerCase());
                        if(field != null){
                            String tempStr = parser.nextText();
                            field.set(result, TextUtils.isEmpty(tempStr) ? "" : tempStr);
                        }
                        break;
                    case XmlPullParser.END_TAG:
                        break;
                }
                type = parser.next();
            }
            return result;
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (XmlPullParserException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
