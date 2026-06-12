package com.atguigu.utils;

// Jackson 可以直接序列化带有 public 字段或 getter/setter 的类
public class ResponseMessage {
    public boolean success; // 登录是否成功
    public String message;  // 提示信息
    public String url;      // 成功后跳转的URL (可选)

    // Jackson 需要一个默认构造函数
    public ResponseMessage() {}

    public ResponseMessage(boolean success, String message, String url) {
        this.success = success;
        this.message = message;
        this.url = url;
    }
}