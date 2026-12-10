package com.luke.sentry.server.invoker;

import cn.hutool.http.ContentType;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.common.exception.ErrorCode;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.ResponseEntity;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;

import static com.luke.sentry.server.netty.head.HttpHeadParameter.JSON_CONTENT_TYPE;

/**
 * 结果包装
 */
@Slf4j
public class RespResultWrap implements Result<FullHttpResponse> {

    private Object returnVal;

    public RespResultWrap(Object returnVal) {
        this.returnVal = returnVal;
    }

    @Override
    public FullHttpResponse getValue() {
        FullHttpResponse response;
        if (returnVal instanceof FullHttpResponse){
            // 文件导出类型返回
            response = (FullHttpResponse) returnVal;
        }else {
            // 通用格式返回
            ResponseEntity responseEntity;
            if (returnVal instanceof Throwable) {
                // 异常类型
                if (returnVal instanceof SentryException) {
                    SentryException bfException = (SentryException) returnVal;
                    ErrorCode bfErrorCode = bfException.getErrorCode();
                    responseEntity = ResponseEntity.error(bfErrorCode.getCode(), bfException.getMessage());
                } else {
                    responseEntity = ResponseEntity.error(RespCodeEnum.SYSTEM_ERROR.getCode(), RespCodeEnum.SYSTEM_ERROR.getMsg());
                }
            } else if (returnVal instanceof ResponseEntity) {
                // 通用返回实体类型
                responseEntity = (ResponseEntity) returnVal;
            } else {
                // 其他类型返回值
                responseEntity = ResponseEntity.ok();
                responseEntity.setData(returnVal);
            }
            byte[] bytes = writeValueAsBytes(responseEntity);
            response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, Unpooled.wrappedBuffer(bytes));
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, JSON_CONTENT_TYPE);
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        }
        return response;
    }

    private byte[] writeValueAsBytes(Object obj) {
        byte[] bytes = null;
        try {
            bytes = JSON.toJSONBytes(obj);
        } catch (Exception e) {
            log.error("ResponseEntity To Json Exception", e);
        }
        return bytes;
    }
}
