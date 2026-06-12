package com.atguigu.utils;

public enum API_KEY {
    // 枚举常量（合法标识符），通过构造方法传入对应的字符串值"11"
    API_KEY_11("sk-1d24fbc5354b4d4180879a45b605e2a1"),
    ;

    // 成员变量：存储枚举对应的字符串值
    private final String keyValue;

    // 私有构造方法：枚举构造方法必须是private（默认也为private，显式声明更清晰）
    API_KEY(String keyValue) {
        this.keyValue = keyValue;
    }

    // 获取枚举对应的字符串值的方法
    public String getKeyValue() {
        return keyValue;
    }
}