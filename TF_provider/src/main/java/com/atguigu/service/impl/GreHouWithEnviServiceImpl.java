package com.atguigu.service.impl;

import com.atguigu.mapper.GreenHouseMapper;
import com.atguigu.pojo.Environment;
import com.atguigu.pojo.GreenHouse;
import com.atguigu.service.GreHouWithEnviService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GreHouWithEnviServiceImpl implements GreHouWithEnviService {
    @Autowired
    private GreenHouseMapper greenHouseMapper;

    // 添加大棚信息
    @Override
    public void addGreHou(GreenHouse greenHouse) {
        greenHouseMapper.addGreHou(greenHouse);
        System.out.println("执行greenHouseMapper.addGreHou(greenHouse)");
    }

    // 添加环境信息
    @Override
    public void addEnvi(Environment environment) {
        greenHouseMapper.addEnvi(environment);
        System.out.println("执行greenHouseMapper.addEnvi(environment)");
    }

    // 添加温室大棚和其环境信息
    @Override
    public void addGreHouWithEnvi(GreenHouse greenHouse, Environment environment, Integer new_gh_id) {
        greenHouseMapper.addGreHouWithEnvi(
                greenHouse.getName(),
                greenHouse.getAddress(),
                greenHouse.getArea(),
                String.valueOf(greenHouse.getStatus()),
                environment.getTemp(),
                environment.getHum(),
                environment.getCo2(),
                environment.getLight(),
                new_gh_id
        );
        System.out.println("成功执行GreHouWithEnviImpl.addGreHouWithEnvi");
    }

    // 通过大棚id来找到历史全部环境信息
    @Override
    public List<Environment> getAllEnviByGreHouId(Integer gh_id) {
        List<Environment> allEnvi = new ArrayList<>();
        allEnvi = greenHouseMapper.getAllEnviByGreHouId(gh_id);
        System.out.println("执行greenHouseMapper.getAllEnviByGreHouId(gh_id)");
        return allEnvi;
    }

    // 通过大棚id来找到最新的环境信息
    @Override
    public Environment getNewEnviByGreHouId(Integer gh_id) {
        Environment environment = new Environment();
        environment = greenHouseMapper.getNewEnviByGreHouId(gh_id);
        System.out.println("执行greenHouseMapper.getNewEnviByGreHouId(gh_id)");
        return environment;
    }

    // 通过大棚id来找到大棚信息
    @Override
    public GreenHouse getGreHouById(Integer gh_id) {
        GreenHouse greenHouse = new GreenHouse();
        greenHouse = greenHouseMapper.getGreHouById(gh_id);
        System.out.println("执行greenHouseMapper.getGreHouById(gh_id)");
        return greenHouse;
    }

    // 查找所有大棚
    @Override
    public List<GreenHouse> getAllGreHou(){
        List<GreenHouse> allGreHou = new ArrayList<>();
        allGreHou = greenHouseMapper.getAllGreHou();
        System.out.println("执行greenHouseMapper.getAllGreHou()");
        return allGreHou;
    }

    // 查找环境信息
    @Override
    public List<Environment> getAllEnvi(){
        List<Environment> allEnvi = new ArrayList<>();
        allEnvi = greenHouseMapper.getAllEnvi();
        System.out.println("执行greenHouseMapper.getAllEnvi();");
        return allEnvi;
    }

    @Override
    public Environment getEnviById(Integer envi_id){
        System.out.println("执行greenHouseMapper.getEnviById(envi_id)");
        return greenHouseMapper.getEnviById(envi_id);
    }

    // 删除大棚
    @Override
    public void deleteGreHouWithEnvi(Integer gh_id){
        greenHouseMapper.deleteGreHouWithEnvi(gh_id);
        System.out.println("执行greenHouseMapper.deleteGreHouWithEnvi(gh_id)");
    }

    // 通过环境信息id删除环境信息
    public void deleteEnviById(Integer envi_id){
        greenHouseMapper.deleteEnviById(envi_id);
        System.out.println("执行greenHouseMapper.deleteEnviById(envi_id)");
    }

    // 通过大棚id来更新大棚信息
    public void updateGreHouById(GreenHouse greenHouse){
        greenHouseMapper.updateGreHouById(greenHouse);
        System.out.println("执行greenHouseMapper.updateGreHouById(greenHouse)");
    }
}
