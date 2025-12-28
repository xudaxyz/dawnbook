package com.dawnbook.xxd.serializer;

import com.dawnbook.xxd.service.MinioService;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 头像URL序列化器, 自动将短路径转换为完整的预签名URL
 */
@Component
@RequiredArgsConstructor
public class AvatarUrlSerializer extends JsonSerializer<String> {

    private final MinioService minioService;

    @Override
    public void serialize(String objectName, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (objectName == null || objectName.isEmpty()) {
            jsonGenerator.writeString(objectName);
            return;
        }
        
        // 检查是否已经是完整URL, 如果是则直接返回
        if (objectName.startsWith("http://") || objectName.startsWith("https://")) {
            jsonGenerator.writeString(objectName);
            return;
        }
        
        // 转换为预签名URL
        String url = minioService.getPreSignedUrl(objectName);
        jsonGenerator.writeString(url);
    }
}