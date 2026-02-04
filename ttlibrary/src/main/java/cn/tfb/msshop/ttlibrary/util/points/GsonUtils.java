package cn.tfb.msshop.ttlibrary.util.points;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.Expose;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import org.json.JSONObject;

import java.io.IOException;

/**
 * @author AJY
 * @date 2019/9/25
 * @description
 */
public class GsonUtils {

    private Gson gson;

    private static class Holder {
        public static final GsonUtils instance = new GsonUtils();
    }

    public static Gson gson() {
        return Holder.instance.gson;
    }


    private GsonUtils() {
        gson = new GsonBuilder()
                //添加序列化过滤方法
                .addSerializationExclusionStrategy(new ExclusionStrategy() {
                    //返回值表示  是否过滤
                    @Override
                    public boolean shouldSkipField(FieldAttributes fieldAttributes) {
                        Expose expose = fieldAttributes.getAnnotation(Expose.class);
                        if (expose != null && !expose.serialize()) {
                            return true;
                        }
                        return false;
                    }

                    //返回值表示 是否过滤   aClass 表示字段 类型
                    @Override
                    public boolean shouldSkipClass(Class<?> aClass) {
                        return false;
                    }
                })
                //添加反序列化过滤方法
                .addDeserializationExclusionStrategy(new ExclusionStrategy() {
                    //返回值表示  是否过滤
                    @Override
                    public boolean shouldSkipField(FieldAttributes fieldAttributes) {

                        Expose expose = fieldAttributes.getAnnotation(Expose.class);
                        if (expose != null && !expose.deserialize()) {
                            return true;
                        }
                        return false;
                    }


                    //返回值表示 是否过滤   aClass 表示字段 类型
                    @Override
                    public boolean shouldSkipClass(Class<?> aClass) {
                        return false;
                    }
                })
                //添加string  NULL值替换方法
                .registerTypeAdapter(String.class, new TypeAdapter<String>() {

                    //进行反序列化
                    @Override
                    public String read(JsonReader reader) {
                        try {
                            if (reader.peek() == JsonToken.NULL) {
                                reader.nextNull();
                                return null;
                            }
                            //要进行属性值的判断 若为 空字符串 则返回null 否则返回 本身的值
                            String result = reader.nextString();
                            return result.length() > 0 ? result : null;
                        } catch (Exception e) {
                            throw new JsonSyntaxException(e);
                        }
                    }

                    // 进行序列化
                    @Override
                    public void write(JsonWriter writer, String value) {
                        try {
                            if (value == null) {
                                writer.value("");
                                return;
                            }
                            writer.value(value);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                })
                .create();
    }
}
