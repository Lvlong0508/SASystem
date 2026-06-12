package com.atguigu.service.impl;

import com.atguigu.mapper.AlertMapper;
import com.atguigu.mapper.GreenHouseMapper;
import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.pojo.Environment;
import com.atguigu.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertServiceImpl implements AlertService {

    private int port = -1;

    @Autowired
    private GreenHouseMapper greenHouseMapper;

    @Autowired
    private AlertMapper alertMapper;

    @Scheduled(fixedRate = 10000) // 每10秒执行一次
    @Transactional
    public void checkEnviAlerts() {
        System.out.println("run checkEnviAlerts()");
        // 获取所有规则
        List<AlertRule> alertRules = getAllEnabledRules();

        for (AlertRule rule : alertRules) {
            Environment env = greenHouseMapper.getNewEnviByGreHouId(rule.getGreenhouseId()); // 获取最新环境数据
            if (env == null){
                continue;
            }

            boolean isAlert = false;
            String currentValue = "";

            // 根据指标类型判断
            switch (rule.getMetric()) {
                case "temp":
                    isAlert = env.getTemp().compareTo(rule.getMin()) >= 0 && env.getTemp().compareTo(rule.getMax()) <= 0;
                    currentValue = String.valueOf(env.getTemp());
                    break;
                case "hum":
                    isAlert = env.getHum().compareTo(rule.getMin()) >= 0 && env.getHum().compareTo(rule.getMax()) <= 0;
                    currentValue = String.valueOf(env.getHum());
                    break;
                case "co2":
                    isAlert = env.getCo2().compareTo(rule.getMin()) >= 0 && env.getCo2().compareTo(rule.getMax()) <= 0;
                    currentValue = String.valueOf(env.getCo2());
                    break;
                case "light":
                    isAlert = env.getLight().compareTo(rule.getMin()) >= 0 && env.getLight().compareTo(rule.getMax()) <= 0;
                    currentValue = String.valueOf(env.getLight());
                    break;
            }

            // 4. 如果触发预警，创建预警记录
            if (isAlert) {
                // 检查是否已存在相同预警
                if (alertMapper.existsLog(env.getId(), rule.getId()).isEmpty()) {
                    AlertLog alertLog = new AlertLog();
                    alertLog.setEnvironmentId(env.getId());
                    alertLog.setRuleId(rule.getId());
                    alertLog.setAlertLevel(rule.getLevel());
                    addAlertLog(alertLog);

                    // 5. 发送预警通知
                    sendAlertNotification(env, rule, currentValue);
                }
            }
        }
    }

    private void sendAlertNotification(Environment env, AlertRule rule, String currentValue) {
        // 这里可以实现短信、邮件、系统通知等多种方式
        String metricName = "";
        switch (rule.getMetric()) {
            case "temp":
                metricName = "温度";
                break;
            case "hum":
                metricName = "湿度";
                break;
            case "co2":
                metricName = "二氧化碳";
                break;
            case "light":
                metricName = "光照";
                break;
        }
        String message = String.format("%s --  %s 超出范围[%.2f, %.2f], 当前值%.2f, 级别:%s",
                greenHouseMapper.getGreHouById(env.getGreenhouseId()).getAddress(), metricName, rule.getMin(), rule.getMax(),
                Double.parseDouble(currentValue), rule.getLevel());

        // 发生系统通知
        WebSocketService.broadcast(message);
    }

    @Override
    public List<AlertLog> getAlertLogs() {
        System.out.println("run alertLogMapper.getAllLogs()");
        return alertMapper.getAllLogs();
    }

    @Override
    public void addAlertLog(AlertLog alertLog) {
        System.out.println("run alertLogMapper.addAlertLog(alertLog)");
        alertMapper.addLog(alertLog);
    }

    @Override
    public List<AlertRule> getAllRules() {
        System.out.println("run alertRuleMapper.getAllRules()");
        return alertMapper.getAllRules();
    }

    @Override
    public List<AlertRule> getAllEnabledRules() {
        System.out.println("run alertRuleMapper.getAllEnabledRules()");
        return alertMapper.getAllEnabledRules();
    }

    @Override
    public void addRule(AlertRule alertRule) {
        System.out.println("run alertRuleMapper.addRule(alertRule)");
        alertMapper.addRule(alertRule);
    }

    @Override
    public void updateRule(AlertRule alertRule) {
        System.out.println("run alertRuleMapper.updateRule(alertRule)");
        alertMapper.updateRule(alertRule);
    }

    @Override
    public void deleteRule(Integer id) {
        System.out.println("run alertRuleMapper.deleteRule(id)");
        alertMapper.deleteRule(id);
    }

    @Override
    public void updateAlertStatus(Integer id, Integer status) {
        System.out.println("run alertLogMapper.updateAlertStatus(id, status)");
        alertMapper.updateAlertStatus(id, status);
    }
}