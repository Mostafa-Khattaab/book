package com.global.book.aspect;

import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Log4j2
public class ExecutionTimeAspect {

    @Around("@annotation(logExecutionTime)")
    public Object trackTime(ProceedingJoinPoint joinPoint, LogExecutionTime logExecutionTime) throws Throwable {
        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - startTime;
        String methodName = joinPoint.getSignature().toShortString();

        if (logExecutionTime.thresholdMs() > 0 && duration > logExecutionTime.thresholdMs()) {
            log.warn("SLOW METHOD: {} took {} ms (threshold: {} ms)",
                    methodName, duration, logExecutionTime.thresholdMs());
        } else {
            log.info("TIMING: {} executed in {} ms", methodName, duration);
        }

        return result;
    }
}