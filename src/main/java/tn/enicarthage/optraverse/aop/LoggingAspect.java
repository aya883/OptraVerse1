package tn.enicarthage.optraverse.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    // ── Logging : avant chaque méthode des controllers ──────────────
    @Before("execution(* tn.enicarthage.optraverse.*.controller.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        logger.info("📥 Appel : {}.{}()",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName());
    }

    // ── Logging : après chaque méthode des controllers ──────────────
    @AfterReturning(
            pointcut = "execution(* tn.enicarthage.optraverse.*.controller.*.*(..))",
            returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        logger.info("✅ Retour : {}.{}() → {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result != null ? result.getClass().getSimpleName() : "null");
    }

    // ── Logging : en cas d'exception (controllers + services uniquement) ──
    @AfterThrowing(
            pointcut = "execution(* tn.enicarthage.optraverse.*.controller.*.*(..)) || " +
                    "execution(* tn.enicarthage.optraverse.*.service.*.*(..))",
            throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        logger.error("❌ Exception dans {}.{}() : {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                exception.getMessage());
    }

    // ── Performance : mesure le temps d'exécution des services ──────
    @Around("execution(* tn.enicarthage.optraverse.*.service.*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - startTime;
        logger.info("⏱️ Performance : {}.{}() → {} ms",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                duration);
        return result;
    }
}