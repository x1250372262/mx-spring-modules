package com.mx.spring.dev.support.ip2region;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.io.Serial;
import java.io.Serializable;


/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: ip地址显示结果类
 */
@Getter
public class IpRegionBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String country;

    private String province;

    private String city;

    private String isp;

    private static final String ZERO = "0";

    public IpRegionBean(String country, String province, String city, String isp) {
        this.country = normalize(country);
        this.province = normalize(province);
        this.city = normalize(city);
        this.isp = normalize(isp);
    }

    private String normalize(String value) {
        return StringUtils.isNotBlank(value) && !ZERO.equals(value) ? value : "未知";
    }

    public void setCountry(String country) {
        this.country = normalize(country);
    }


    public void setProvince(String province) {
        this.province = normalize(province);
    }


    public void setCity(String city) {
        this.city = normalize(city);
    }


    public void setIsp(String isp) {
        this.isp = normalize(isp);
    }
}
