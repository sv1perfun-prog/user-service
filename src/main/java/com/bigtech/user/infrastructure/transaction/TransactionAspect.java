package com.bigtech.user.infrastructure.transaction;

import java.lang.reflect.Method;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import com.bigtech.user.application.ReadOnly;

/**
 * Runs every method of the service interfaces of the {@code application} layer in one
 * transaction. Methods marked with {@link ReadOnly} get a read-only transaction. An exception
 * rolls the transaction back. A call made inside another service call joins its transaction.
 */
@Aspect
@Component
public class TransactionAspect {

    private static final String SERVICES_POINTCUT =
            "execution(public * com.bigtech.user.application.*Service.*(..))";

    private final PlatformTransactionManager transactionManager;
    private final TransactionDefinition readWrite = new DefaultTransactionDefinition();
    private final TransactionDefinition readOnly = readOnlyDefinition();

    public TransactionAspect(final PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Around(SERVICES_POINTCUT)
    public Object runInTransaction(final ProceedingJoinPoint joinPoint) throws Throwable {
        final Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        // The marker sits on the interface method, which may differ from the method of the proxied class.
        final boolean readsOnly = AnnotatedElementUtils.hasAnnotation(method, ReadOnly.class);
        final TransactionStatus status = transactionManager.getTransaction(readsOnly ? readOnly : readWrite);
        final Object result;
        try {
            result = joinPoint.proceed();
        } catch (final Throwable e) {
            transactionManager.rollback(status);
            throw e;
        }
        transactionManager.commit(status);
        return result;
    }

    private static TransactionDefinition readOnlyDefinition() {
        final DefaultTransactionDefinition definition = new DefaultTransactionDefinition();
        definition.setReadOnly(true);
        return definition;
    }
}
