package com.luke.sentry.server.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通用的响应实体类
 * @param <T>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class ResponseEntity<T> implements Serializable {

    private static final long serialVersionUID = -1L;

    private static ObjectMapper mapper = new ObjectMapper();

    private String code;

    private String message;

    private Object data;

    public static ResponseEntity ok() {
        return new ResponseEntity(RespCodeEnum.SUCCESS.getCode(), RespCodeEnum.SUCCESS.getMsg(), null);
    }

    public static ResponseEntity error(String code, String message) {
        return new ResponseEntity(code, message, null);
    }

    public static  ResponseEntity error(RespCodeEnum respCodeEnum) {
        return new ResponseEntity(respCodeEnum.getCode(), respCodeEnum.getMsg(), null);
    }

    public void body(T body) {
        this.setData(body);
    }


    public String writeValueAsString() {
        String valueAsString = null;
        try {
            valueAsString = mapper.writeValueAsString(this);
        } catch (JsonProcessingException e) {
            log.error("ResponseEntity To Json Exception", e);
        }
        return valueAsString;
    }

    public byte[] writeValueAsBytes() {
        byte[] bytes = null;
        try {
            bytes = mapper.writeValueAsBytes(this);
        } catch (JsonProcessingException e) {
            log.error("ResponseEntity To Json Exception", e);
        }
        return bytes;
    }
}
