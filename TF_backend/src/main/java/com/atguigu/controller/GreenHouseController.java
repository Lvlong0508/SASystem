package com.atguigu.controller;

import com.atguigu.pojo.Environment;
import com.atguigu.pojo.GreenHouse;
import com.atguigu.service.GreHouWithEnviService;
import com.atguigu.utils.GHandEnviDTO;
import com.atguigu.utils.ResponseMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/GreHou")
public class GreenHouseController {
    @Autowired
    private GreHouWithEnviService greHouWithEnvi;

    @GetMapping("/getAllGreenHouse")
    public List<GreenHouse> getAllGreenHouse(){
        List<GreenHouse> greenHouseList = null;
        try {
            greenHouseList = greHouWithEnvi.getAllGreHou();
            if(greenHouseList == null){
                log.info("无大棚数据");
            }else {
                log.info("大棚数据:{}", greenHouseList);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("查询大棚数据失败:{}",e.getMessage());
        }
        return greenHouseList;
    }

    @GetMapping("/getAllGreenHouseIds")
    public List<Integer> getAllGreenHouseIds(){
        List<Integer> greenhouseIds = null;
        try {
            List<GreenHouse> greenHouseList = greHouWithEnvi.getAllGreHou();
            if(greenHouseList != null) {
                greenhouseIds = greenHouseList.stream()
                        .map(GreenHouse::getId)
                        .toList();
            }
            if(greenhouseIds == null || greenhouseIds.isEmpty()){
                log.info("无大棚数据");
            }else {
                log.info("大棚 ID 列表:{}", greenhouseIds);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("获取大棚 ID 列表失败:{}",e.getMessage());
        }
        return greenhouseIds;
    }
    
    @GetMapping("/getGreHouWithEnvi/{gh_id}")
    public Map<String, Object> getGreHouWithEnvi(@PathVariable("gh_id") Integer gh_id){
        Map<String, Object> result = new HashMap<>();
        try {
            GreenHouse greenHouse = greHouWithEnvi.getGreHouById(gh_id);
            result.put("greenHouse", greenHouse);
            Environment environment = greHouWithEnvi.getNewEnviByGreHouId(gh_id);
            result.put("environment", environment);
        } catch (Exception e) {
            e.printStackTrace();
            result.clear();
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/addGreenHouse")
    public ResponseMessage addGreenHouse(@RequestBody GHandEnviDTO request) {

        Integer new_gh_id = null;
        try {
            BigDecimal en_temp = request.getTemp();
            BigDecimal en_hum = request.getHum();
            BigDecimal en_co2 = request.getCo2();
            BigDecimal en_light = request.getLight();

            Environment environment = new Environment();
            environment.setTemp(en_temp);
            environment.setHum(en_hum);
            environment.setCo2(en_co2);
            environment.setLight(en_light);

            String gh_name = request.getName();
            String gh_address = request.getAddress();
            BigDecimal gh_area = request.getArea();
            String gh_status = request.getStatus();
            
            GreenHouse greenHouse = new GreenHouse();
            greenHouse.setName(gh_name);
            greenHouse.setAddress(gh_address);
            greenHouse.setArea(gh_area);
            if(gh_status.equals("OPEN")){
                greenHouse.setStatus(GreenHouse.Status.OPEN);
            }else {
                greenHouse.setStatus(GreenHouse.Status.CLOSED);
            }

            greHouWithEnvi.addGreHouWithEnvi(greenHouse, environment, new_gh_id);
        } catch (Exception e) {
            return new ResponseMessage(false,"添加失败:" + e,null);
        }
        return new ResponseMessage(true,"添加成功，新增大棚id为" + new_gh_id,null);
    }

    @DeleteMapping("/deleteGreenHouse/{gh_id}")
    public ResponseMessage deleteGreenHouse(@PathVariable("gh_id") Integer gh_id) {
        try {
            greHouWithEnvi.deleteGreHouWithEnvi(gh_id);
        } catch (Exception e) {
            return new ResponseMessage(false, "删除失败:" + e, null);
        }
        return new ResponseMessage(true, "删除大棚id:" + gh_id + " 成功", null);
    }

    @PostMapping("/updateGreenHouse/{gh_id}")
    public ResponseMessage updateGreenHouse(@RequestBody GHandEnviDTO request, @PathVariable("gh_id") Integer gh_id) {
        try {
            GreenHouse greenHouse = new GreenHouse();
            greenHouse.setId(gh_id);
            greenHouse.setName(request.getName());
            greenHouse.setAddress(request.getAddress());
            greenHouse.setArea(request.getArea());
            if(request.getStatus().equals("OPEN")){
                greenHouse.setStatus(GreenHouse.Status.OPEN);
            }else {
                greenHouse.setStatus(GreenHouse.Status.CLOSED);
            }
            greHouWithEnvi.updateGreHouById(greenHouse);
        } catch (Exception e) {
            return new ResponseMessage(false, "更新失败:" + e, null);
        }
        return new ResponseMessage(true, "更新大棚id:" + gh_id + " 成功", null);
    }

}
