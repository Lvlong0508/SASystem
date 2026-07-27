package com.atguigu.service;

import com.atguigu.mapper.AlertMapper;
import com.atguigu.mapper.GreenHouseMapper;
import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.pojo.Environment;
import com.atguigu.pojo.GreenHouse;
import com.atguigu.service.impl.AlertServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
class AlertE2ETest {

    @Autowired
    AlertMapper alertMapper;

    @Autowired
    GreenHouseMapper greenHouseMapper;

    @Autowired
    AlertServiceImpl alertService;

    private final List<Integer> cleanupLogIds = new ArrayList<>();
    private final List<Integer> cleanupRuleIds = new ArrayList<>();
    private final List<Integer> cleanupEnvIds = new ArrayList<>();
    private int ghId;

    @BeforeEach
    void setUp() {
        GreenHouse gh = new GreenHouse();
        gh.setName("E2E-GH");
        gh.setAddress("E2E测试地址");
        gh.setArea(BigDecimal.valueOf(100));
        gh.setStatus(GreenHouse.Status.OPEN);
        greenHouseMapper.addGreHou(gh);
        ghId = gh.getId();
    }

    @AfterEach
    void tearDown() {
        cleanupLogIds.forEach(id -> alertMapper.deleteLog(id));
        cleanupRuleIds.forEach(id -> alertMapper.deleteRule(id));
        cleanupEnvIds.forEach(id -> greenHouseMapper.deleteEnviById(id));
        greenHouseMapper.deleteGreHouWithEnvi(ghId);
        cleanupLogIds.clear();
        cleanupRuleIds.clear();
        cleanupEnvIds.clear();
    }

    // ===================== Helpers =====================

    private AlertRule insertRule(String name, String metric, double min, double max, String level, int enabled) {
        AlertRule rule = new AlertRule();
        rule.setRuleName(name);
        rule.setGreenhouseId(ghId);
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
        env.setGreenhouseId(ghId);
        if (temp != null) env.setTemp(BigDecimal.valueOf(temp));
        if (hum != null) env.setHum(BigDecimal.valueOf(hum));
        if (co2 != null) env.setCo2(BigDecimal.valueOf(co2));
        if (light != null) env.setLight(BigDecimal.valueOf(light));
        greenHouseMapper.addEnvi(env);
        cleanupEnvIds.add(env.getId());
        return env;
    }

    private void collectLogs(int envId, int ruleId) {
        for (AlertLog log : alertMapper.existsLog(envId, ruleId)) {
            if (!cleanupLogIds.contains(log.getId())) {
                cleanupLogIds.add(log.getId());
            }
        }
    }

    // ===================== Tests =====================

    @Test
    void noAlertWhenValueOutsideRange() {
        AlertRule rule = insertRule("e2e-outside", "temp", 30, 35, "YELLOW", 1);
        Environment env = insertEnv(28.5, null, null, null);

        alertService.checkEnviAlerts();

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).isEmpty();
    }

    @Test
    void shouldCreateAlertLogWhenValueInRange() {
        AlertRule rule = insertRule("e2e-inrange", "temp", 30, 35, "YELLOW", 1);
        Environment env = insertEnv(32.0, null, null, null);

        alertService.checkEnviAlerts();

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).isNotEmpty();
        collectLogs(env.getId(), rule.getId());
    }

    @Test
    void shouldNotDuplicateAlert() {
        AlertRule rule = insertRule("e2e-nodup", "temp", 30, 35, "YELLOW", 1);
        Environment env = insertEnv(32.0, null, null, null);

        alertService.checkEnviAlerts();
        alertService.checkEnviAlerts();

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).hasSize(1);
        collectLogs(env.getId(), rule.getId());
    }

    @Test
    void shouldReAlertAfterRecovery() throws Exception {
        AlertRule rule = insertRule("e2e-realert", "temp", 30, 35, "YELLOW", 1);

        Environment env1 = insertEnv(32.0, null, null, null);
        alertService.checkEnviAlerts();
        assertThat(alertMapper.existsLog(env1.getId(), rule.getId())).hasSize(1);
        collectLogs(env1.getId(), rule.getId());

        Thread.sleep(1100);
        Environment env2 = insertEnv(25.0, null, null, null);
        alertService.checkEnviAlerts();
        assertThat(alertMapper.existsLog(env2.getId(), rule.getId())).isEmpty();

        Thread.sleep(1100);
        Environment env3 = insertEnv(33.0, null, null, null);
        alertService.checkEnviAlerts();
        assertThat(alertMapper.existsLog(env3.getId(), rule.getId())).hasSize(1);
        collectLogs(env3.getId(), rule.getId());
    }

    @Test
    void disabledRuleShouldNotAlert() {
        AlertRule rule = insertRule("e2e-disabled", "temp", 30, 35, "YELLOW", 0);
        Environment env = insertEnv(32.0, null, null, null);

        alertService.checkEnviAlerts();

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).isEmpty();
    }

    @Test
    void multipleMetricsShouldAlert() {
        AlertRule r1 = insertRule("e2e-mm-temp", "temp", 20, 30, "YELLOW", 1);
        AlertRule r2 = insertRule("e2e-mm-hum", "hum", 50, 80, "ORANGE", 1);
        AlertRule r3 = insertRule("e2e-mm-co2", "co2", 400, 800, "RED", 1);
        AlertRule r4 = insertRule("e2e-mm-light", "light", 1000, 5000, "YELLOW", 1);

        Environment env = insertEnv(25.0, 65.0, 600.0, 3000.0);

        alertService.checkEnviAlerts();

        assertThat(alertMapper.existsLog(env.getId(), r1.getId())).isNotEmpty();
        assertThat(alertMapper.existsLog(env.getId(), r2.getId())).isNotEmpty();
        assertThat(alertMapper.existsLog(env.getId(), r3.getId())).isNotEmpty();
        assertThat(alertMapper.existsLog(env.getId(), r4.getId())).isNotEmpty();

        collectLogs(env.getId(), r1.getId());
        collectLogs(env.getId(), r2.getId());
        collectLogs(env.getId(), r3.getId());
        collectLogs(env.getId(), r4.getId());
    }
}
