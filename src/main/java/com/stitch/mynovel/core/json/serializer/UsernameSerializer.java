package com.stitch.mynovel.core.json.serializer;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * 用户名序列化器（敏感信息，不应该在页面上完全显示）
 *
 * @author xiongxiaoyang
 * @date 2022/5/20
 */
public class UsernameSerializer extends JsonSerializer<String> {
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (StrUtil.isBlank(value)) {
            gen.writeString("");
            return;
        }
        int len = value.length();
        if (len == 1) {
            gen.writeString("*");
        } else if (len == 11 && StrUtil.isNumeric(value)) {
            gen.writeString(DesensitizedUtil.mobilePhone(value));
        } else {
            gen.writeString(StrUtil.hide(value, 1, len));
        }
    }
}

