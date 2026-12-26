package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspecto para logging de requisicoes criticas.
 * Registra identificador, operacao, duracao e tipo de erro, sem argumentos,
 * payloads ou mensagens de excecao.
 */
@Aspect
@Component
@Slf4j
public class CriticalOperationsLoggingAspect {

    @Pointcut("execution(* br.com.iraquitantunoda.livrariatunoda.application.usecase.CreatePaymentUseCase.execute(..))")
    public void createPayment() {}

    @Pointcut("execution(* br.com.iraquitantunoda.livrariatunoda.application.usecase.ProcessPaymentUseCase.execute(..))")
    public void processPayment() {}

    @Pointcut("execution(* br.com.iraquitantunoda.livrariatunoda.application.usecase.CalculateShippingUseCase.execute(..))")
    public void calculateShipping() {}

    @Pointcut("execution(* br.com.iraquitantunoda.livrariatunoda.application.usecase.SelectShippingOptionUseCase.execute(..))")
    public void selectShipping() {}

    @Around("createPayment() || processPayment() || calculateShipping() || selectShipping()")
    public Object logCriticalOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();

        log.info("Iniciando operação crítica: {}.{}", className, methodName);

        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;

            log.info("Operação crítica concluída com sucesso: {}.{} em {}ms",
                className, methodName, duration);

            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;

            log.error("Erro na operação crítica: {}.{} após {}ms - error={}",
                className, methodName, duration, e.getClass().getSimpleName());

            throw e;
        }
    }
}

