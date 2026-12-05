package com.csu.campusloop.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 统一 Jackson ObjectMapper 工厂：注册 LocalDateTime / LocalDate 格式化器
 * （统一 yyyy-MM-dd HH:mm:ss 与 yyyy-MM-dd，不额外引入 jsr310 依赖）。
 */
public class CampusLoopObjectMapper extends ObjectMapper {

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public CampusLoopObjectMapper() {
        SimpleModule timeModule = new SimpleModule("CampusLoopTimeModule");
        timeModule.addSerializer(LocalDateTime.class, new JsonSerializer<LocalDateTime>() {
            @Override
            public void serialize(LocalDateTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeString(value != null ? value.format(DATE_TIME_FMT) : null);
            }
        });
        timeModule.addDeserializer(LocalDateTime.class, new JsonDeserializer<LocalDateTime>() {
            @Override
            public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String text = p.getText();
                return (text == null || text.isBlank()) ? null : LocalDateTime.parse(text.trim(), DATE_TIME_FMT);
            }
        });
        timeModule.addSerializer(LocalDate.class, new JsonSerializer<LocalDate>() {
            @Override
            public void serialize(LocalDate value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeString(value != null ? value.format(DATE_FMT) : null);
            }
        });
        timeModule.addDeserializer(LocalDate.class, new JsonDeserializer<LocalDate>() {
            @Override
            public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String text = p.getText();
                return (text == null || text.isBlank()) ? null : LocalDate.parse(text.trim(), DATE_FMT);
            }
        });
        registerModule(timeModule);
    }
}
