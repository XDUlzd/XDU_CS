// ResponseMessage.java (位于 com.bus_safety_management.pojo 包)
package com.bus_safety_management.pojo;

import org.springframework.http.HttpStatus;

/**
 * 统一的API响应格式
 * @param <T> 数据类型
 */
public class ResponseMessage<T> {
    private Integer code;
    private String message;
    private T data;

    // 默认构造函数（供Jackson序列化使用）
    public ResponseMessage() {
    }

    public ResponseMessage(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 接口请求成功
    public static <T> ResponseMessage<T> success(T data){
        return new ResponseMessage<>(HttpStatus.OK.value(), "Success", data);
    }

    // 接口请求失败（可根据业务层抛出的异常类型进行自定义）
    public static <T> ResponseMessage<T> error(String message){
        return new ResponseMessage<>(HttpStatus.BAD_REQUEST.value(), message, null);
    }

    // 假设您使用 Lombok 或手动生成了 Getter/Setter
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}