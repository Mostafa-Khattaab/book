package com.global.book.aspect;

import lombok.extern.log4j.Log4j2;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Log4j2
public class LoggingAspect {

    @Pointcut("execution(* com.global.book.service..*(..)) || execution(* com.global.book.base.BaseService.*(..))")
    public void serviceLayerPointcut() {
    }


    @Before("serviceLayerPointcut()")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();
        log.info("==> Entering: {} with arguments: {}", methodName, Arrays.toString(args));
    }

    @Around("serviceLayerPointcut()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long timeTaken = System.currentTimeMillis() - startTime;
        log.info("<== Executed: {} in {} ms", joinPoint.getSignature().toShortString(), timeTaken);

        return result;
    }

    @AfterThrowing(pointcut = "serviceLayerPointcut()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        log.error("!!! Exception in {}: {}", joinPoint.getSignature().toShortString(), ex.getMessage());
    }
}
