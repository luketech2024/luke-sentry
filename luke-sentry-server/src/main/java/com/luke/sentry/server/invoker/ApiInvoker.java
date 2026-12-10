package com.luke.sentry.server.invoker;

import com.alibaba.fastjson.JSON;
import com.luke.sentry.server.entity.RespCodeEnum;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Collection;
import java.util.Set;
import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.HibernateValidator;

/**
 * 目标接口调用
 */
@Slf4j
public class ApiInvoker implements Invoker<Result> {

    private static final ValidatorFactory validatorFactory = Validation.byProvider(HibernateValidator.class)
            .configure().addProperty("hibernate.validator.fail_fast", "true")
            .buildValidatorFactory();

    /**
     * 目标对象
     */
    private Object targetObj;

    /**
     * 目标方法
     */
    private Method method;


    public ApiInvoker(Object targetObj, Method method) {
        this.targetObj = targetObj;
        this.method = method;
    }

    /**
     * 接口-方法调用
     * @param args
     * @return
     */
    public Result execute(Object args) {
        Parameter[] parameters = method.getParameters();
        RespResultWrap resultObj;
        if (parameters.length == 0) {
            // 没有参数，直接调用
            resultObj = new RespResultWrap(invokeMethod());
        } else if (parameters.length == 1){
            // 参数转换
            Object parameterObj = parameterconvert(parameters[0], args);
            // 参数校验
            if (parameterObj != null) {
                String errorMsg = parameterValidator(parameterObj);
                if (errorMsg != null) {
                    resultObj = new RespResultWrap(RespCodeEnum.PARAMETER_ERROR.instanceException(":".concat(errorMsg)));
                } else {
                    resultObj = new RespResultWrap(invokeMethod(parameterObj));
                }
            } else {
                resultObj = new RespResultWrap(RespCodeEnum.PARAMETER_ERROR.instanceException(":参数不能为空"));
            }
        } else {
            resultObj = new RespResultWrap(RespCodeEnum.API_NOT_FOUND.instanceException());
        }
        return resultObj;
    }

    /**
     * 参数校验
     * @param obj
     * @return
     */
    public String parameterValidator(Object obj) {
        Validator validator = validatorFactory.getValidator();
        if (validator.getConstraintsForClass(obj.getClass()).isBeanConstrained()) {
            Set<ConstraintViolation<Object>> validate = validator.validate(obj);
            if (!validate.isEmpty()) {
                StringBuilder errorMessageBuilder = new StringBuilder();
                validate.forEach(item -> {
                    if (errorMessageBuilder.length() > 1) {
                        errorMessageBuilder.append(";");
                    }
                    errorMessageBuilder.append(item.getMessage());
                });
                return errorMessageBuilder.toString();
            }
        }
        return null;
    }

    /**
     * 参数转换
     * @param parameter
     * @param args
     * @return
     */
    private Object parameterconvert(Parameter parameter, Object args) {
        Class<?> parameterType = parameter.getType();
        Object parameterObj;
        if (Collection.class.isAssignableFrom(parameterType)) {
            // 集合类处理
            try {
                Class originType = Class.forName(removeSymbol(parameter.getParameterizedType().getTypeName()));
                parameterObj = JSON.parseArray(String.valueOf(args), originType);
            } catch (ClassNotFoundException e) {
                log.error("接口调用，参数转换异常", e);
                parameterObj = null;
            }
        } else if (String.class.isAssignableFrom(parameterType)) {
            parameterObj = args.toString();
        } else {
            parameterObj = JSON.parseObject(String.valueOf(args), parameterType);
        }
        return parameterObj;
    }


    private Object invokeMethod(Object ...args) {
        Object returnObj;
        try {
            returnObj = method.invoke(targetObj, args);
        } catch (Exception e) {
            if (e instanceof InvocationTargetException) {
                returnObj = ((InvocationTargetException) e).getTargetException();
            } else {
                returnObj = e;
            }
            log.error("api请求执行异常", e);
        }
        return returnObj;
    }


    private String removeSymbol(String parameterType){
        if (parameterType.contains("<")) {
            int index = parameterType.indexOf("<") + 1;
            int endex = parameterType.indexOf(">");
            parameterType = parameterType.substring(index, endex);
        }
        return parameterType;
    }
}
