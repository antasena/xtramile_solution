package com.antasena.common.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.Signature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("execution(* com.antasena..service.*.*(..))")
    public Object logServiceMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = methodName(joinPoint.getSignature());
        long startedAt = System.nanoTime();
        log.info("Started {}", method);
        try {
            Object result = joinPoint.proceed();
            log.info("Completed {} in {} ms", method, elapsedMillis(startedAt));
            return result;
        } catch (RuntimeException ex) {
            log.warn("Failed {} after {} ms with {}", method, elapsedMillis(startedAt), ex.getClass().getSimpleName());
            throw ex;
        }
    }

    private String methodName(Signature signature) {
        return signature.getDeclaringType().getSimpleName() + "." + signature.getName();
    }

    private long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
