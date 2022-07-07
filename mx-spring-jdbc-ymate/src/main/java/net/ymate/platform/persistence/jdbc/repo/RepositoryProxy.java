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
package net.ymate.platform.persistence.jdbc.repo;

import com.mx.jdbc.ymate.config.JdbcProperties;
import com.mx.jdbc.ymate.xml.IConfigFileParser;
import com.mx.jdbc.ymate.xml.XMLConfigFileParser;
import net.ymate.platform.commons.util.ClassUtils;
import net.ymate.platform.commons.util.RuntimeUtils;
import net.ymate.platform.core.persistence.Page;
import net.ymate.platform.core.persistence.base.IEntity;
import net.ymate.platform.persistence.jdbc.IDatabaseSession;
import net.ymate.platform.persistence.jdbc.JDBC;
import net.ymate.platform.persistence.jdbc.base.IResultSetHandler;
import net.ymate.platform.persistence.jdbc.base.impl.ArrayResultSetHandler;
import net.ymate.platform.persistence.jdbc.base.impl.BeanResultSetHandler;
import net.ymate.platform.persistence.jdbc.base.impl.EntityResultSetHandler;
import net.ymate.platform.persistence.jdbc.query.SQL;
import net.ymate.platform.persistence.jdbc.repo.annotation.Repository;
import org.apache.commons.lang.NullArgumentException;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.*;

/**
 * JDBC存储器代理
 *
 * @author 刘镇 (suninformation@163.com) on 16/4/22 下午2:06
 */
@Aspect
@Component
public class RepositoryProxy {

    private static final Log LOG = LogFactory.getLog(RepositoryProxy.class);

    @Autowired
    private JDBC jdbc;
    @Autowired
    private JdbcProperties jdbcProperties;

    private IDatabaseSession doOpenSession(Class<?> classes, Repository repositoryAnn) throws Exception {
        IDatabaseSession session = null;
        if (repositoryAnn != null) {
            if (StringUtils.isNotBlank(repositoryAnn.dsName())) {
                session = jdbc.openSession(repositoryAnn.dsName());
            } else {
                repositoryAnn = classes.getAnnotation(Repository.class);
                if (repositoryAnn != null) {
                    if (StringUtils.isNotBlank(repositoryAnn.dsName())) {
                        session = jdbc.openSession(repositoryAnn.dsName());
                    } else {
                        session = jdbc.openSession();
                    }
                }
            }
        }
        return session;
    }

    private SQL doCreateSQL(String targetSql, Method targetMethod, Object[] params, boolean page, boolean filter) {
        Map<String, Object> paramMap = new HashMap<>(params.length);
        String[] paramNames = ClassUtils.getMethodParamNames(targetMethod);
        if (ArrayUtils.isNotEmpty(paramNames)) {
            for (int idx = 0; idx < paramNames.length - (page ? (filter ? 2 : 1) : (filter ? 1 : 0)); idx++) {
                paramMap.put(paramNames[idx], params[idx]);
            }
        }
        return SQL.create(jdbc, targetSql, paramMap);
    }

    @Pointcut("@annotation(net.ymate.platform.persistence.jdbc.repo.annotation.Repository)")
    public void pointCut() {
    }

    private String configFile(Method method) {
        Repository repositoryAnn = method.getAnnotation(Repository.class);
        if (StringUtils.isBlank(repositoryAnn.configFile())) {
            repositoryAnn = method.getDeclaringClass().getAnnotation(Repository.class);
            if (repositoryAnn != null && StringUtils.isNotBlank(repositoryAnn.configFile())) {
                return repositoryAnn.configFile();
            }
        }
        return null;
    }

    @Around("pointCut()")
    public Object doProxy(ProceedingJoinPoint pjp) throws Throwable {
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        Repository repositoryAnn = method.getAnnotation(Repository.class);
        if (repositoryAnn != null && ClassUtils.isNormalMethod(method)) {
            try (IDatabaseSession session = doOpenSession(method.getDeclaringClass(), repositoryAnn)) {
                IRepositoryScriptProcessor processor = null;
                ParamsWrapper paramsWrapper = new ParamsWrapper(repositoryAnn, pjp.getArgs());
                String sqlStr = repositoryAnn.value();
                if (StringUtils.isBlank(sqlStr)) {
                    String configFile = configFile(method);
                    if (StringUtils.isBlank(configFile)) {
                        throw new RuntimeException("value和configFile不能同时为空");
                    }
                    try {
                        String keyStr = repositoryAnn.item();
                        InputStream inputStream = this.getClass().getResourceAsStream(jdbcProperties.getRepositoryXmlPath() + configFile + ".xml");
                        XMLConfigFileParser configFileParser = new XMLConfigFileParser(inputStream);
                        configFileParser.load(true);
                        IConfigFileParser.Category category = configFileParser.getDefaultCategory();
                        if (category == null) {
                            throw new NullArgumentException(keyStr);
                        }
                        IConfigFileParser.Property property = category.getProperty(keyStr);
                        if (property == null) {
                            throw new NullArgumentException(keyStr);
                        } else {
                            sqlStr = property.getContent();
                        }
                        String languageType = property.getAttribute("language").getValue();
                        if (StringUtils.isNotBlank(languageType)) {
                            processor = IRepositoryScriptProcessor.Manager.getScriptProcessor(languageType);
                            if (processor != null) {
                                processor.initialize(sqlStr);
                                sqlStr = processor.process(repositoryAnn.item(), paramsWrapper.getParams());
                            }
                        }
                    } catch (Exception e) {
                        if (LOG.isWarnEnabled()) {
                            LOG.warn(StringUtils.EMPTY, RuntimeUtils.unwrapThrow(e));
                        }
                    }
                }
                if (StringUtils.isNotBlank(sqlStr)) {
                    if (repositoryAnn.update()) {
                        return session.executeForUpdate(doCreateSQL(sqlStr, method, pjp.getArgs(), repositoryAnn.page(), repositoryAnn.useFilter()));
                    } else {
                        Object result = session.find(doCreateSQL(sqlStr, method, pjp.getArgs(), repositoryAnn.page(), repositoryAnn.useFilter()), paramsWrapper.getResultSetHandler(), paramsWrapper.getPage());
                        if (processor != null && processor.isFilterable()) {
                            result = processor.filter(result);
                        }
                        if (repositoryAnn.useFilter()) {
                            paramsWrapper.doSetResultParam(pjp.getArgs(), result);
                        } else {
                            return result;
                        }
                    }
                }
            }
        }
        return pjp.proceed();
    }

    static class ParamsWrapper {

        List<Object> params;

        Page page;

        IResultSetHandler<?> resultSetHandler;

        @SuppressWarnings({"unchecked", "rawtypes"})
        ParamsWrapper(Repository repositoryAnn, Object[] params) {
            if (params != null && params.length > 0) {
                this.params = new ArrayList<>(Arrays.asList(params));
                if (repositoryAnn.useFilter()) {
                    this.params.remove(this.params.size() - 1);
                }
                if (!this.params.isEmpty() && repositoryAnn.page()) {
                    page = (Page) this.params.remove(this.params.size() - 1);
                }
            }
            if (!repositoryAnn.resultClass().equals(Void.class)) {
                if (ClassUtils.isInterfaceOf(repositoryAnn.resultClass(), IEntity.class)) {
                    resultSetHandler = new EntityResultSetHandler<>((Class<? extends IEntity>) repositoryAnn.resultClass());
                } else {
                    resultSetHandler = new BeanResultSetHandler<>(repositoryAnn.resultClass());
                }
            } else {
                resultSetHandler = new ArrayResultSetHandler();
            }
        }

        public Object[] getParams() {
            return params == null ? null : params.toArray();
        }

        public void doSetResultParam(Object[] originParams, Object result) {
            if (result != null) {
                // 将执行结果赋予目标方法的最后一个参数
                int position = originParams.length - 1;
                Class<?> paramType = originParams[position] == null ? null : originParams[position].getClass();
                if (paramType != null && paramType.isArray()) {
                    originParams[position] = ArrayUtils.add((Object[]) originParams[position], result);
                } else {
                    originParams[position] = result;
                }
            }
        }

        public Page getPage() {
            return page;
        }

        public IResultSetHandler<?> getResultSetHandler() {
            return resultSetHandler;
        }
    }
}
