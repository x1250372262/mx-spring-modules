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
import net.ymate.platform.commons.IPasswordProcessor;
import net.ymate.platform.commons.impl.DefaultPasswordProcessor;
import net.ymate.platform.commons.util.ClassUtils;
import net.ymate.platform.commons.util.RuntimeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * @author 刘镇 (suninformation@163.com) on 2019-08-01 10:51
 * @since 2.1.0
 */
@SuppressWarnings("rawtypes")
public abstract class AbstractDataSourceAdapter implements IDataSourceAdapter {

    private static final Log LOG = LogFactory.getLog(AbstractDataSourceAdapter.class);

    private DataSourceConfig dataSourceConfig;

    private boolean initialized;

    @Override
    @SuppressWarnings("unchecked")
    public void initialize(DataSourceConfig dataSourceConfig) throws Exception {
        if (!initialized) {
            this.dataSourceConfig = dataSourceConfig;
            doInitialize(dataSourceConfig);
            //
            initialized = true;
        }
    }

    /**
     * 由子类实现具体初始化逻辑
     *
     * @param dataSourceConfig 数据源配置对象
     * @throws Exception 可能产生的任何异常
     */
    protected abstract void doInitialize(DataSourceConfig dataSourceConfig) throws Exception;

    @Override
    public boolean initializeIfNeed() throws Exception {
        if (!initialized) {
            try {
                doInitialize(dataSourceConfig);
                initialized = true;
            } catch (Exception e) {
                if (LOG.isWarnEnabled()) {
                    LOG.warn(String.format("Data source '%s' initialization failed...", dataSourceConfig.getName()), RuntimeUtils.unwrapThrow(e));
                }
            }
        }
        return initialized;
    }

    @Override
    public DataSourceConfig getDataSourceConfig() {
        return dataSourceConfig;
    }

    @Override
    public void close() throws Exception {
        if (initialized) {
            initialized = false;
            doClose();
            dataSourceConfig = null;
        }
    }

    /**
     * 由子类实现具体关闭逻辑
     *
     * @throws Exception 可能产生的任何异常
     */
    protected abstract void doClose() throws Exception;

    protected boolean isInitialized() {
        return initialized;
    }

    protected String decryptPasswordIfNeed() throws Exception {
        return decryptPasswordIfNeed(dataSourceConfig.getPassword());
    }

    protected String decryptPasswordIfNeed(String password) throws Exception {
        if (StringUtils.isNotBlank(password) && dataSourceConfig.isPasswordEncrypted()) {
            IPasswordProcessor passwordProcessor = null;
            if (StringUtils.isNotBlank(dataSourceConfig.getPasswordClass())) {
                passwordProcessor = ClassUtils.impl(dataSourceConfig.getPasswordClass(), IPasswordProcessor.class, this.getClass());
            }
            if (passwordProcessor == null) {
                passwordProcessor = new DefaultPasswordProcessor();
            }
            return passwordProcessor.decrypt(password);
        }
        return password;
    }
}
