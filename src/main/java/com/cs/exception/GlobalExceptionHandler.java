package com.cs.exception;

import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataAccessException.class)
    @ResponseBody
    public Result<String> handleDataAccessException(DataAccessException e) {
        // 记录日志
        log.error("数据库操作异常", e);
        //会将异常的完整堆栈信息输出到日志文件（或控制台），开发者可以随时查看。
        // 返回统一错误响应
        return Result.fail(HttpStatusEnum.BUSINESS_ERROR.getCode(), "数据库操作失败，请稍后重试");
    }

}