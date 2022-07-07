/*
 * Copyright 2007-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.ymate.platform.core.persistence;

import com.mx.jdbc.ymate.config.DataSourceConfig;

import java.sql.Connection;

/**
 * 基准数据源适配器接口
 *
 * @author 刘镇 (suninformation@163.com) on 2019-05-16 01:26
 * @since 2.1.0
 */
@SuppressWarnings("rawtypes")
public interface IDataSourceAdapter extends AutoCloseable {

    /**
     * 数据源适配器初始化
     *
     * @param dataSourceConfig 数据源配置参数
     * @throws Exception 可能产生的异常
     */
    void initialize(DataSourceConfig dataSourceConfig) throws Exception;

    /**
     * 判断是否已初始化, 若尚未执行则尝试初始化
     *
     * @return 返回true表示已初始化
     * @throws Exception 可能产生的异常
     */
    boolean initializeIfNeed() throws Exception;

    /**
     * 获取数据源配置
     *
     * @return 返回数据源配置
     */
    DataSourceConfig getDataSourceConfig();

    /**
     * 获取连接对象
     *
     * @return 返回连接对象
     * @throws Exception 可能产生的异常
     */
    Connection getConnection() throws Exception;
}
