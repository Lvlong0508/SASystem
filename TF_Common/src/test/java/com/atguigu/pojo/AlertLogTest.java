package com.atguigu.pojo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class AlertLogTest {

    @Test
    void shouldSetAlertLevelToYellow() {
        AlertLog log = new AlertLog();
        log.setAlertLevel("YELLOW");
        assertThat(log.getAlertLevel()).isEqualTo("YELLOW");
    }

    @Test
    void shouldSetAlertLevelToOrange() {
        AlertLog log = new AlertLog();
        log.setAlertLevel("ORANGE");
        assertThat(log.getAlertLevel()).isEqualTo("ORANGE");
    }

    @Test
    void shouldSetAlertLevelToRed() {
        AlertLog log = new AlertLog();
        log.setAlertLevel("RED");
        assertThat(log.getAlertLevel()).isEqualTo("RED");
    }

    @Test
    void shouldIgnoreCaseForAlertLevel() {
        AlertLog log = new AlertLog();
        log.setAlertLevel("orange");
        assertThat(log.getAlertLevel()).isEqualTo("ORANGE");
    }

    @Test
    void shouldSetUnknownForInvalidAlertLevel() {
        AlertLog log = new AlertLog();
        log.setAlertLevel("INVALID");
        assertThat(log.getAlertLevel()).isEqualTo("Unknown");
    }

    @Test void shouldSetUnknownForNullAlertLevel() {
        AlertLog log = new AlertLog(); log.setAlertLevel(null);
        assertThat(log.getAlertLevel()).isEqualTo("Unknown");
    }

    @Test
    void shouldSetIsResolvedTo1() {
        AlertLog log = new AlertLog();
        log.setIsResolved(1);
        assertThat(log.getIsResolved()).isEqualTo(1);
    }

    @Test
    void shouldSetIsResolvedTo0() {
        AlertLog log = new AlertLog();
        log.setIsResolved(0);
        assertThat(log.getIsResolved()).isEqualTo(0);
    }

    @Test
    void shouldSetIsResolvedToNegative1ForInvalidValue() {
        AlertLog log = new AlertLog();
        log.setIsResolved(99);
        assertThat(log.getIsResolved()).isEqualTo(-1);
    }
}
