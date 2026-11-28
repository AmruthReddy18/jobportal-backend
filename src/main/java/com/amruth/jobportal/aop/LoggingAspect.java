package com.amruth.jobportal.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.info("Start {}", method);
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() -start;   // your line: time taken in ms
            log.info("END   {} ({} ms)", method, elapsed);
            return result;
        } catch (Throwable ex) {
            log.warn("FAIL  {} threw {}", method, ex.getClass().getSimpleName());
            throw ex;
        }

    }

}
