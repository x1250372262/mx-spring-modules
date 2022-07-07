package com.mx.jdbc.ymate;

import cn.hutool.extra.spring.SpringUtil;
import com.mx.jdbc.ymate.config.JdbcProperties;
import net.ymate.platform.persistence.jdbc.JDBC;

/**
 * @Author: 徐建鹏.
 * @create: 2022-06-27 17:50
 * @Description:
 */
public class Jdbc {

    public static JDBC jdbc = SpringUtil.getBean(JDBC.class);

    public static JdbcProperties jdbcProperties = SpringUtil.getBean(JdbcProperties.class);

}
