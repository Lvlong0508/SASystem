package com.atguigu.pojo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class AlertRuleTest {

    @Test
    void shouldSetMetricToTemp() {
        AlertRule rule = new AlertRule();
        rule.setMetric("temp");
        assertThat(rule.getMetric()).isEqualTo("temp");
    }

    @Test
    void shouldSetMetricToHum() {
        AlertRule rule = new AlertRule();
        rule.setMetric("hum");
        assertThat(rule.getMetric()).isEqualTo("hum");
    }

    @Test
    void shouldSetMetricToCo2() {
        AlertRule rule = new AlertRule();
        rule.setMetric("co2");
        assertThat(rule.getMetric()).isEqualTo("co2");
    }

    @Test
    void shouldSetMetricToLight() {
        AlertRule rule = new AlertRule();
        rule.setMetric("light");
        assertThat(rule.getMetric()).isEqualTo("light");
    }

    @Test
    void shouldSetUnknownForInvalidMetric() {
        AlertRule rule = new AlertRule();
        rule.setMetric("unknown_type");
        assertThat(rule.getMetric()).isEqualTo("Unknown");
    }

    @Test
    void shouldSetUnknownForEmptyMetric() {
        AlertRule rule = new AlertRule();
        rule.setMetric("");
        assertThat(rule.getMetric()).isEqualTo("Unknown");
    }

    @Test
    void shouldSetLevelToYellow() {
        AlertRule rule = new AlertRule();
        rule.setLevel("YELLOW");
        assertThat(rule.getLevel()).isEqualTo("YELLOW");
    }

    @Test
    void shouldSetLevelToOrange() {
        AlertRule rule = new AlertRule();
        rule.setLevel("ORANGE");
        assertThat(rule.getLevel()).isEqualTo("ORANGE");
    }

    @Test
    void shouldSetLevelToRed() {
        AlertRule rule = new AlertRule();
        rule.setLevel("RED");
        assertThat(rule.getLevel()).isEqualTo("RED");
    }

    @Test
    void shouldIgnoreCaseForLevel() {
        AlertRule rule = new AlertRule();
        rule.setLevel("yellow");
        assertThat(rule.getLevel()).isEqualTo("YELLOW");
    }

    @Test
    void shouldSetUnknownForInvalidLevel() {
        AlertRule rule = new AlertRule();
        rule.setLevel("INVALID");
        assertThat(rule.getLevel()).isEqualTo("Unknown");
    }

    @Test void shouldSetUnknownForNullMetric() {
        AlertRule rule = new AlertRule(); rule.setMetric(null);
        assertThat(rule.getMetric()).isEqualTo("Unknown");
    }

    @Test void shouldSetUnknownForNullLevel() {
        AlertRule rule = new AlertRule(); rule.setLevel(null);
        assertThat(rule.getLevel()).isEqualTo("Unknown");
    }

    @Test
    void shouldSetEnabledTo1() {
        AlertRule rule = new AlertRule();
        rule.setEnabled(1);
        assertThat(rule.getEnabled()).isEqualTo(1);
    }

    @Test
    void shouldSetEnabledTo0() {
        AlertRule rule = new AlertRule();
        rule.setEnabled(0);
        assertThat(rule.getEnabled()).isEqualTo(0);
    }

    @Test
    void shouldSetEnabledToNegative1ForInvalidValue() {
        AlertRule rule = new AlertRule();
        rule.setEnabled(99);
        assertThat(rule.getEnabled()).isEqualTo(-1);
    }
}
