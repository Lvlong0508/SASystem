package com.atguigu.controller;

import com.atguigu.pojo.Environment;
import com.atguigu.service.GreHouWithEnviService;
import com.atguigu.utils.EnviDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/Envi")
public class EnvironmentController {
    @Autowired
    private GreHouWithEnviService greHouWithEnvi;

    @GetMapping("/getAllEnvi")
    public List<Environment> getAllEnvi(){
        List<Environment> environmentList = null;
        try {
            environmentList = greHouWithEnvi.getAllEnvi();
            if(environmentList == null){
                log.info("无环境数据");
            }else {
                log.info("环境数据:{}", environmentList);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("查询环境数据失败:{}",e.getMessage());
        }
        return environmentList;
    }

    @GetMapping("/getNewEnviByGreHouId/{id}")
    public Environment getNewEnviByGreHouId(@PathVariable("id") Integer id){
        Environment environment = null;
        try {
            // 接收前端传来的大棚id来获取该大棚最新的环境信息
            environment = greHouWithEnvi.getNewEnviByGreHouId(id);
            if(environment == null){
                log.info("无最新环境数据，大棚ID: {}", id);
            } else {
                log.info("最新环境数据: {}", environment);
            }
        } catch (Exception e) {
            log.error("查询最新环境数据失败，大棚ID: {}，错误: {}", id, e.getMessage());
        }
        return environment;
    }

    @GetMapping("/getEnviById/{id}")
    public Environment getEnviById(@PathVariable("id") Integer id){
        Environment environment = null;
        try {
            environment = greHouWithEnvi.getEnviById(id);
            if(environment == null){
                log.info("无环境数据");
            }else {
                log.info("环境数据:{}", environment);
            }
        } catch (Exception e) {
            log.error("查询环境数据失败:{}",e.getMessage());
        }
        return environment;
    }

    @GetMapping("/getAllEnviByGreHouId/{gh_id}")
    public List<Environment> getAllEnviByGreHouId(@PathVariable("gh_id") Integer gh_id){
        List<Environment> environmentList = null;
        try {
            environmentList = greHouWithEnvi.getAllEnviByGreHouId(gh_id);
            if(environmentList == null){
                log.info("无环境数据");
            }else {
                log.info("环境数据:{}", environmentList);
            }
        } catch (Exception e) {
            log.error("查询环境数据失败:{}",e.getMessage());
        }
        return environmentList;
    }

    @PostMapping("/addEnvi")
    public void addEnvi(@RequestBody EnviDTO request){
        Environment environment = new Environment();
        environment.setTemp(request.getTemp());
        environment.setHum(request.getHum());
        environment.setCo2(request.getCo2());
        environment.setLight(request.getLight());
        environment.setGreenhouseId(request.getGreenhouseId());
        try {
            greHouWithEnvi.addEnvi(environment);
        } catch (Exception e) {
            log.error("添加环境数据失败:{}",e.getMessage());
        }
    }

    @GetMapping("/deleteEnvi/{envi_id}")
    public void deleteEnvi(@PathVariable("envi_id") Integer envi_id){
        try {
            greHouWithEnvi.deleteEnviById(envi_id);
        } catch (Exception e) {
            log.error("删除环境数据失败:{}",e.getMessage());
        }
    }
}
