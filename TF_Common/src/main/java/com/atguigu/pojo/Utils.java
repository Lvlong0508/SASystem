package com.atguigu.pojo;

import cn.hutool.crypto.SecureUtil;

import java.util.Random;

public class Utils {
    public static char[] hex={'0','1','2','3','4','5','6','7','8','9','a','b','c','d','e','f'};

    public static String salt(){
        Random random= new Random();
        StringBuffer sb=new StringBuffer();
        for(int i=0;i< sb.capacity();i++) {
            sb.append(hex[random.nextInt(16)]);
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        String salt = salt();
        System.out.println(salt);
        String pwd = "aa123456";
        System.out.println(SecureUtil.md5(salt));
        System.out.println(SecureUtil.md5(pwd + salt));
    }
}
