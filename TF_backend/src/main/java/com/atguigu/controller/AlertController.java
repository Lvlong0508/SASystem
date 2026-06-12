package com.atguigu.controller;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.service.AlertService;
import com.atguigu.utils.ResponseMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/alert")
public class AlertController {
    @Autowired
    private AlertService alertService;

    @RequestMapping("/getRules")
    @ResponseBody
    public List<AlertRule> getRules() {
        List<AlertRule> rules = null;
        try {
            rules = alertService.getAllRules();
            if (rules != null) {
                log.info("获取所有预警规则成功: {}", rules);
            }else {
                log.info("无预警规则");
            }
        } catch (Exception e) {
            log.info("获取所有预警规则失败: {}", e.getMessage());
        }
        return rules;
    }

    @PostMapping("/addRule")
    @ResponseBody
    public ResponseMessage addRule(@RequestBody AlertRule alertRule) {
        try {
            alertService.addRule(alertRule);
            return new ResponseMessage(true, "添加预警规则成功", null);
        } catch (Exception e) {
            log.info(e.getMessage());
            return new ResponseMessage(false, "添加预警规则失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/updateRule")
    @ResponseBody
    public ResponseMessage updateRule(@RequestBody AlertRule alertRule) {
        try {
            alertService.updateRule(alertRule);
            return new ResponseMessage(true, "更新预警规则成功", null);
        } catch (Exception e) {
            return new ResponseMessage(false, "更新预警规则失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/deleteRule/{id}")
    @ResponseBody
    public ResponseMessage deleteRule(@PathVariable Integer id) {
        try {
            alertService.deleteRule(id);
            return new ResponseMessage(true, "删除预警规则成功", null);
        } catch (Exception e) {
            return new ResponseMessage(false, "删除预警规则失败：" + e.getMessage(), null);
        }
    }

    @RequestMapping("/getLogs")
    @ResponseBody
    public List<AlertLog> getLogs() {
        List<AlertLog> logs = null;
        try {
            logs = alertService.getAlertLogs();
            if(logs ==  null){
                log.info("无预警日志");
            }else {
                log.info("获取预警日志成功: {}", logs);
            }
        } catch (Exception e) {
            log.info("获取预警日志失败: {}", e.getMessage());
        }
        return logs;
    }

    @PostMapping("/updateLogStatus/{id}/{status}")
    @ResponseBody
    public ResponseMessage updateLogStatus(@PathVariable Integer id, @PathVariable Integer status) {
        try {
            alertService.updateAlertStatus(id, status);
            return new ResponseMessage(true, "更新预警状态成功", null);
        } catch (Exception e) {
            return new ResponseMessage(false, "更新预警状态失败: " + e.getMessage(), null);
        }
    }
}