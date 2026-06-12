package com.atguigu.service;

import com.atguigu.pojo.Environment;
import com.atguigu.pojo.GreenHouse;

import java.util.List;

public interface GreHouWithEnviService {
    // 添加环境信息
    public void addEnvi(Environment environment);
    // 添加大棚
    public void addGreHou(GreenHouse greenHouse);
    // 添加温室大棚和其环境信息
    public void addGreHouWithEnvi(GreenHouse greenHouse, Environment environment, Integer new_gh_id);

    // 通过大棚id来找到历史全部环境信息
    public List<Environment> getAllEnviByGreHouId(Integer gh_id);
    // 通过大棚id来找到最新的环境信息
    public Environment getNewEnviByGreHouId(Integer gh_id);
    // 通过大棚id来找到大棚信息
    public GreenHouse getGreHouById(Integer gh_id);
    // 查找所有大棚
    public List<GreenHouse> getAllGreHou();
    // 查找所有环境信息
    public List<Environment> getAllEnvi();
    // 根据id查找环境信息
    public Environment getEnviById(Integer envi_id);

    // 删除大棚及其环境信息
    public void deleteGreHouWithEnvi(Integer gh_id);
    // 通过环境信息id删除环境信息
    public void deleteEnviById(Integer envi_id);

    // 通过大棚id来更新大棚信息
    public void updateGreHouById(GreenHouse greenHouse);
}
