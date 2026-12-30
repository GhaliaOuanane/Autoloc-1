package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect pour la journalisation des méthodes de service
 * Utilise différents types d'advice : @Before, @After, @AfterReturning, @AfterThrowing, @Around
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Pointcut définissant toutes les méthodes des services
     * Cible : tous les packages tn.esprit.autoloc.service
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceMethods() {
        // Pointcut declaration
    }

    /**
     * @Before : S'exécute AVANT l'appel de la méthode
     * Utile pour : validation, logging des paramètres, vérification des permissions
     */
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        log.info("╔════════════════════════════════════════════════════════════════");
        log.info("║ [BEFORE] Appel de la méthode : {}.{}", className, methodName);
        
        if (args.length > 0) {
            log.info("║ Paramètres : {}", Arrays.toString(args));
        } else {
            log.info("║ Paramètres : Aucun");
        }
        log.info("╚════════════════════════════════════════════════════════════════");
    }

    /**
     * @After : S'exécute APRÈS l'exécution de la méthode (succès ou échec)
     * Utile pour : nettoyage, fermeture de ressources, logging de fin
     */
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        log.info("┌────────────────────────────────────────────────────────────────");
        log.info("│ [AFTER] Fin de l'exécution : {}.{}", className, methodName);
        log.info("└────────────────────────────────────────────────────────────────");
    }

    /**
     * @AfterReturning : S'exécute APRÈS le retour réussi de la méthode
     * Utile pour : logging du résultat, post-traitement, audit
     */
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        log.info("╔═══════════════════════════════════════════════════════════════");
        log.info("║ [AFTER RETURNING] Succès : {}.{}", className, methodName);
        
        if (result != null) {
            String resultType = result.getClass().getSimpleName();
            log.info("║ Type de retour : {}", resultType);
            
            // Log différent selon le type de résultat
            if (result instanceof java.util.List) {
                int size = ((java.util.List<?>) result).size();
                log.info("║ Résultat : Liste de {} élément(s)", size);
            } else {
                log.info("║ Résultat : {}", result.toString().length() > 100 
                        ? result.toString().substring(0, 100) + "..." 
                        : result.toString());
            }
        } else {
            log.info("║ Résultat : null");
        }
        log.info("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * @AfterThrowing : S'exécute APRÈS qu'une exception soit levée
     * Utile pour : logging des erreurs, alertes, récupération d'erreurs
     */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        log.error("╔═══════════════════════════════════════════════════════════════");
        log.error("║ [AFTER THROWING] Exception dans : {}.{}", className, methodName);
        log.error("║ Type d'exception : {}", exception.getClass().getSimpleName());
        log.error("║ Message : {}", exception.getMessage());
        log.error("╚═══════════════════════════════════════════════════════════════");
    }

    /**
     * @Around : S'exécute AUTOUR de la méthode (avant ET après)
     * C'est le plus puissant des advice - peut contrôler complètement l'exécution
     * Utile pour : mesure de performance, cache, transaction personnalisée, retry logic
     */
    @Around("serviceMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        // Mesure du temps d'exécution
        long startTime = System.currentTimeMillis();

        log.info("╔════════════════════════════════════════════════════════════════");
        log.info("║ [AROUND - AVANT] Début d'exécution : {}.{}", className, methodName);
        log.info("║ Timestamp début : {}", startTime);
        log.info("╠════════════════════════════════════════════════════════════════");

        Object result = null;
        try {
            // Exécution de la méthode cible
            result = joinPoint.proceed();
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            log.info("╠════════════════════════════════════════════════════════════════");
            log.info("║ [AROUND - APRÈS] Fin d'exécution : {}.{}", className, methodName);
            log.info("║ Timestamp fin : {}", endTime);
            log.info("║ ⏱️  TEMPS D'EXÉCUTION : {} ms", executionTime);
            
            // Alertes de performance
            if (executionTime > 1000) {
                log.warn("║ ⚠️  ATTENTION : Méthode lente détectée (> 1 seconde)");
            } else if (executionTime > 500) {
                log.warn("║ ⚠️  Performance moyenne (> 500 ms)");
            } else {
                log.info("║ ✅ Performance acceptable");
            }
            log.info("╚════════════════════════════════════════════════════════════════");

        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            log.error("╠════════════════════════════════════════════════════════════════");
            log.error("║ [AROUND - EXCEPTION] Erreur dans : {}.{}", className, methodName);
            log.error("║ Temps avant exception : {} ms", executionTime);
            log.error("╚════════════════════════════════════════════════════════════════");
            
            // Re-lancer l'exception
            throw e;
        }

        return result;
    }
}
