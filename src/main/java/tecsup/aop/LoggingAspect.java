package tecsup.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* tecsup..*(..))")
    public void before(JoinPoint jp) {
        System.out.println("[AOP] -> Entrando: " + jp.getSignature());
    }

    @AfterReturning("execution(* tecsup..*(..))")
    public void after(JoinPoint jp) {
        System.out.println("[AOP] <- Saliendo: " + jp.getSignature());
    }
}