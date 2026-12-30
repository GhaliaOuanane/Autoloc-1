package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspect dédié à la surveillance des performances
 * Se concentre sur les méthodes potentiellement lentes (find, calculate, etc.)
 */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    /**
     * Pointcut pour les méthodes de recherche (find*, get*, search*)
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.find*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.get*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.search*(..))")
    public void queryMethods() {
        // Pointcut for query methods
    }

    /**
     * Pointcut pour les méthodes de calcul
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.calculer*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.compute*(..))")
    public void calculationMethods() {
        // Pointcut for calculation methods
    }

    /**
     * Surveillance de performance pour les requêtes
     */
    @Around("queryMethods()")
    public Object monitorQueryPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        
        long startTime = System.nanoTime();
        
        log.info("🔍 [QUERY] Début de requête : {}", methodName);
        
        try {
            Object result = joinPoint.proceed();
            
            long executionTime = (System.nanoTime() - startTime) / 1_000_000; // Convert to ms
            
            if (result instanceof java.util.List) {
                int size = ((java.util.List<?>) result).size();
                log.info("🔍 [QUERY] {} terminée en {} ms - {} résultat(s)", 
                        methodName, executionTime, size);
                
                if (size > 100) {
                    log.warn("⚠️  Grande liste retournée : {} éléments - Considérer la pagination", size);
                }
            } else {
                log.info("🔍 [QUERY] {} terminée en {} ms", methodName, executionTime);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("❌ [QUERY] Erreur dans {} après {} ms", 
                    methodName, (System.nanoTime() - startTime) / 1_000_000);
            throw e;
        }
    }

    /**
     * Surveillance de performance pour les calculs
     */
    @Around("calculationMethods()")
    public Object monitorCalculationPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        
        long startTime = System.nanoTime();
        
        log.info("🧮 [CALCUL] Début de calcul : {}", methodName);
        
        try {
            Object result = joinPoint.proceed();
            
            long executionTime = (System.nanoTime() - startTime) / 1_000_000;
            
            log.info("🧮 [CALCUL] {} terminé en {} ms - Résultat: {}", 
                    methodName, executionTime, result);
            
            if (executionTime > 2000) {
                log.error("🐌 Calcul très lent : {} a pris {} ms", methodName, executionTime);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("❌ [CALCUL] Erreur dans {}", methodName);
            throw e;
        }
    }
}
