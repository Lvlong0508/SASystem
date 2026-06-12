package com.atguigu.mapper;

import com.atguigu.pojo.Environment;
import com.atguigu.pojo.GreenHouse;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface GreenHouseMapper {
    // 添加环境信息·
    void addEnvi(Environment environment);
    // 添加大棚
    void addGreHou(GreenHouse greenHouse);
    // 添加温室大棚和其环境信息
    void addGreHouWithEnvi(
            @Param("gh_name") String name,
            @Param("gh_address") String address,
            @Param("gh_area") BigDecimal area,
            @Param("gh_status") String status,
            @Param("en_temp") BigDecimal temp,
            @Param("en_hum") BigDecimal hum,
            @Param("en_co2") BigDecimal co2,
            @Param("en_light") BigDecimal light,
            @Param("new_gh_id") Integer id  // OUT参数
    );

    // 通过大棚id来找到历史全部环境信息
    List<Environment> getAllEnviByGreHouId(@Param("gh_id") Integer gh_id);
    // 通过大棚id来找到最新的环境信息
    Environment getNewEnviByGreHouId(@Param("gh_id") Integer gh_id);
    // 通过大棚id来找到大棚信息
    GreenHouse getGreHouById(@Param("gh_id") Integer gh_id);
    // 查找所有大棚
    List<GreenHouse> getAllGreHou();
    // 查找所有环境信息
    List<Environment> getAllEnvi();
    // 通过环境信息id来查找环境信息
    Environment getEnviById(@Param("en_id") Integer en_id);
    // 查找最新环境信息
    List<Environment> getLatestEnvi();

    // 通过大棚id来删除大棚和其环境信息
    void deleteGreHouWithEnvi(@Param("gh_id") Integer gh_id);
    // 通过环境信息id来删除环境信息
    void deleteEnviById(@Param("en_id") Integer en_id);

    // 通过大棚id来更新大棚信息
    void updateGreHouById(GreenHouse greenHouse);
}
