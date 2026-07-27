package com.atguigu.mapper;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.pojo.Environment;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = "classpath:test-config.xml")
class AlertMapperTest {

    @Autowired
    AlertMapper alertMapper;

    @Autowired
    GreenHouseMapper greenHouseMapper;

    private final List<Integer> cleanupRuleIds = new ArrayList<>();
    private final List<Integer> cleanupLogIds = new ArrayList<>();
    private final List<Integer> cleanupEnvIds = new ArrayList<>();

    @AfterEach
    void tearDown() {
        cleanupLogIds.forEach(id -> alertMapper.deleteLog(id));
        cleanupRuleIds.forEach(id -> alertMapper.deleteRule(id));
        cleanupEnvIds.forEach(id -> greenHouseMapper.deleteEnviById(id));
        cleanupLogIds.clear();
        cleanupRuleIds.clear();
        cleanupEnvIds.clear();
    }

    // ===================== Helpers =====================

    private AlertRule insertRule(String ruleName, Integer greenhouseId, String metric,
                                  double min, double max, String level, int enabled) {
        AlertRule rule = new AlertRule();
        rule.setRuleName(ruleName);
        rule.setGreenhouseId(greenhouseId);
        rule.setMetric(metric);
        rule.setMin(BigDecimal.valueOf(min));
        rule.setMax(BigDecimal.valueOf(max));
        rule.setLevel(level);
        rule.setEnabled(enabled);
        alertMapper.addRule(rule);
        cleanupRuleIds.add(rule.getId());
        return rule;
    }

    private Environment insertEnv(Double temp, Double hum, Double co2, Double light) {
        Environment env = new Environment();
        env.setGreenhouseId(2);
        if (temp != null) env.setTemp(BigDecimal.valueOf(temp));
        if (hum != null) env.setHum(BigDecimal.valueOf(hum));
        if (co2 != null) env.setCo2(BigDecimal.valueOf(co2));
        if (light != null) env.setLight(BigDecimal.valueOf(light));
        greenHouseMapper.addEnvi(env);
        cleanupEnvIds.add(env.getId());
        return env;
    }

    // ===================== 1. getAllRules =====================

    @Test
    void shouldReturnAllRules() {
        int initialCount = alertMapper.getAllRules().size();

        insertRule("test-all-rules", 2, "temp", 20, 30, "YELLOW", 1);

        assertThat(alertMapper.getAllRules()).hasSize(initialCount + 1);
    }

    @Test
    void shouldNotReturnNullWhenEmpty() {
        assertThat(alertMapper.getAllRules()).isNotNull();
    }

    // ===================== 2. getAllEnabledRules =====================

    @Test
    void shouldReturnOnlyEnabledRules() {
        int initialCount = alertMapper.getAllEnabledRules().size();

        insertRule("enabled-1", 2, "temp", 20, 30, "YELLOW", 1);
        insertRule("enabled-2", 2, "hum", 40, 80, "ORANGE", 1);
        insertRule("disabled-1", 2, "co2", 300, 800, "RED", 0);

        assertThat(alertMapper.getAllEnabledRules()).hasSize(initialCount + 2);
    }

    @Test
    void shouldReturnEmptyWhenAllDisabled() {
        int initialCount = alertMapper.getAllEnabledRules().size();

        insertRule("all-disabled-1", 2, "temp", 20, 30, "YELLOW", 0);
        insertRule("all-disabled-2", 2, "hum", 40, 80, "ORANGE", 0);

        assertThat(alertMapper.getAllEnabledRules()).hasSize(initialCount);
    }

    // ===================== 3. addRule =====================

    @Test
    void shouldGenerateIdOnInsert() {
        assertThat(insertRule("id-gen", 2, "temp", 20, 30, "YELLOW", 1).getId()).isNotNull();
    }

    @Test
    void shouldSupportAllMetricTypes() {
        assertThat(insertRule("m-temp", 2, "temp", 20, 30, "YELLOW", 1).getId()).isNotNull();
        assertThat(insertRule("m-hum", 2, "hum", 40, 80, "ORANGE", 1).getId()).isNotNull();
        assertThat(insertRule("m-co2", 2, "co2", 300, 800, "RED", 1).getId()).isNotNull();
        assertThat(insertRule("m-light", 2, "light", 1000, 5000, "YELLOW", 1).getId()).isNotNull();
    }

    // ===================== 4. updateRule =====================

    @Test
    void shouldUpdateRule() {
        AlertRule rule = insertRule("update-test", 2, "temp", 20, 30, "YELLOW", 1);

        rule.setMin(BigDecimal.valueOf(25));
        rule.setMax(BigDecimal.valueOf(35));
        rule.setLevel("RED");
        alertMapper.updateRule(rule);

        AlertRule updated = alertMapper.getAllRules().stream()
                .filter(r -> r.getId().equals(rule.getId()))
                .findFirst().orElseThrow();
        assertThat(updated.getMin()).isEqualByComparingTo("25.00");
        assertThat(updated.getMax()).isEqualByComparingTo("35.00");
        assertThat(updated.getLevel()).isEqualTo("RED");
    }

    // ===================== 5. deleteRule =====================

    @Test
    void shouldDeleteRule() {
        int before = alertMapper.getAllRules().size();

        AlertRule rule = insertRule("delete-test", 2, "temp", 20, 30, "YELLOW", 1);
        assertThat(alertMapper.getAllRules()).hasSize(before + 1);

        alertMapper.deleteRule(rule.getId());
        cleanupRuleIds.remove(rule.getId());

        assertThat(alertMapper.getAllRules()).hasSize(before);
    }

    // ===================== 6. existsLog =====================

    @Test
    void shouldReturnLogWhenExists() {
        Environment env = insertEnv(25.0, 60.0, 400.0, 1000.0);
        AlertRule rule = insertRule("exists-has", 2, "temp", 20, 30, "YELLOW", 1);

        AlertLog log = new AlertLog();
        log.setEnvironmentId(env.getId());
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).isNotEmpty();
    }

    @Test
    void shouldReturnEmptyWhenNotExists() {
        Environment env = insertEnv(26.0, 65.0, 450.0, 1200.0);
        AlertRule rule = insertRule("exists-none", 2, "temp", 20, 30, "YELLOW", 1);

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).isEmpty();
    }

    // ===================== 7. addLog / getAllLogs =====================

    @Test
    void shouldGenerateLogIdOnInsert() {
        Environment env = insertEnv(27.0, 55.0, 500.0, 800.0);
        AlertRule rule = insertRule("log-id", 2, "temp", 20, 30, "YELLOW", 1);

        AlertLog log = new AlertLog();
        log.setEnvironmentId(env.getId());
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        assertThat(log.getId()).isNotNull();
    }

    @Test
    void shouldContainNewLogInGetAllLogs() {
        int before = alertMapper.getAllLogs().size();

        Environment env = insertEnv(28.0, 70.0, 350.0, 900.0);
        AlertRule rule = insertRule("getall-log", 2, "temp", 20, 30, "YELLOW", 1);

        AlertLog log = new AlertLog();
        log.setEnvironmentId(env.getId());
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        List<AlertLog> allLogs = alertMapper.getAllLogs();
        assertThat(allLogs).hasSize(before + 1);
        assertThat(allLogs).anyMatch(l -> l.getId().equals(log.getId()));
    }

    // ===================== 8. updateAlertStatus =====================

    @Test
    void shouldUpdateAlertStatus() {
        Environment env = insertEnv(29.0, 62.0, 380.0, 1100.0);
        AlertRule rule = insertRule("status-test", 2, "temp", 20, 30, "YELLOW", 1);

        AlertLog log = new AlertLog();
        log.setEnvironmentId(env.getId());
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        alertMapper.updateAlertStatus(log.getId(), 1);

        AlertLog updated = alertMapper.getAllLogs().stream()
                .filter(l -> l.getId().equals(log.getId()))
                .findFirst().orElseThrow();
        assertThat(updated.getIsResolved()).isEqualTo(1);
    }
}
