package com.atguigu.mapper;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AlertMapper {
    // rule
    List<AlertRule> getAllRules();

    List<AlertRule> getAllEnabledRules();

    void addRule(AlertRule alertRule);

    void updateRule(AlertRule alertRule);

    void deleteRule(Integer id);

    // log
    List<AlertLog> getAllLogs();

    void addLog(AlertLog alertLog);

    List<AlertLog> existsLog(
            @Param("environmentId") Integer environmentId,
            @Param("ruleId") Integer ruleId
    );


    void updateAlertStatus(
            @Param("id") Integer id,
            @Param("status") Integer status);

    void deleteLog(Integer id);
}
