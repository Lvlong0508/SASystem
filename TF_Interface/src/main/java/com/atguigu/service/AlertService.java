package com.atguigu.service;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;

import java.util.List;

public interface AlertService {
    // 自动执行的报警
    public void checkEnviAlerts();

    // 查找所有报警信息
    public List<AlertLog> getAlertLogs();
    // 添加报警信息
    public void addAlertLog(AlertLog alertLog);
    // 获取所有预警规则
    public List<AlertRule> getAllRules();
    // 获取所有启用的报警规则
    public List<AlertRule> getAllEnabledRules();
    // 添加预警规则
    public void addRule(AlertRule alertRule);
    // 更新预警规则
    public void updateRule(AlertRule alertRule);
    // 删除预警规则
    public void deleteRule(Integer id);
    // 更新预警状态
    public void updateAlertStatus(Integer id, Integer status);
}