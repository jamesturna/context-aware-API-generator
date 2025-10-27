package ${basePackage}.audit;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Aspect
@Component
public class ${entity.name}AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(${entity.name}AuditAspect.class);

    @AfterReturning("execution(* ${basePackage}.controller.${entity.name}Controller.*(..))")
    public void afterControllerCall(JoinPoint jp) {
        log.info("[AUDIT] ${entity.name} controller called: {}", jp.getSignature());
    }
}
