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
package net.ymate.platform.persistence.jdbc.transaction;

import net.ymate.platform.commons.util.ClassUtils;
import net.ymate.platform.core.persistence.AbstractTrade;
import net.ymate.platform.core.persistence.annotation.Transaction;
import net.ymate.platform.core.persistence.base.Type;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * JDBC数据库事务代理
 *
 * @author 刘镇 (suninformation@163.com) on 15/4/29 上午10:07
 */
@Aspect
@Component
public class TransactionProxy {

    @Pointcut("@annotation(net.ymate.platform.core.persistence.annotation.Transaction)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object doProxy(ProceedingJoinPoint pjp) throws Throwable {
        Type.TRANSACTION currentLevel = null;
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        if (ClassUtils.isNormalMethod(method)) {
            // 判断方法对象是否被声明@Transaction注解，否则忽略
            Transaction methodTransAnn = method.getAnnotation(Transaction.class);
            if (methodTransAnn != null) {
                currentLevel = methodTransAnn.value();
                // 如果事务级别为NONE，则分析targetClass是否存在@Transaction注解声明并尝试获取其事务级别设置
                if (Type.TRANSACTION.NONE.equals(currentLevel)) {
                    // 获取当前类声明的全局事务级别参数
                    Transaction classTransAnn = method.getDeclaringClass().getAnnotation(Transaction.class);
                    if (classTransAnn != null) {
                        currentLevel = classTransAnn.value();
                    }
                }
            }
        }
        // 如果事务级别非空，则开启事务
        if (currentLevel != null) {
            return Transactions.execute(currentLevel, new AbstractTrade<Object>() {
                @Override
                public Object dealing() throws Throwable {
                    return pjp.proceed();
                }
            });
        } else {
            return pjp.proceed();
        }
    }
}
