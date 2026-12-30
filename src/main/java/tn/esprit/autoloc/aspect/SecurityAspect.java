package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspect pour la sécurité et la validation des paramètres
 * Vérifie les paramètres avant l'exécution des méthodes critiques
 */
@Aspect
@Component
@Slf4j
public class SecurityAspect {

    /**
     * Pointcut pour les méthodes de suppression
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.delete*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.remove*(..))")
    public void deleteMethods() {
        // Pointcut for delete operations
    }

    /**
     * Pointcut pour les méthodes de création
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.create*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.add*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.save*(..))")
    public void createMethods() {
        // Pointcut for create operations
    }

    /**
     * Pointcut pour les méthodes de mise à jour
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.update*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.modify*(..))")
    public void updateMethods() {
        // Pointcut for update operations
    }

    /**
     * Validation avant suppression
     */
    @Before("deleteMethods()")
    public void validateBeforeDelete(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.warn("🔒 [SECURITY - DELETE] Tentative de suppression via : {}", methodName);
        
        // Vérifier les paramètres
        if (args.length == 0) {
            log.error("❌ [SECURITY] Aucun paramètre fourni pour la suppression");
            throw new IllegalArgumentException("ID requis pour la suppression");
        }

        for (Object arg : args) {
            if (arg == null) {
                log.error("❌ [SECURITY] Paramètre null détecté pour la suppression");
                throw new IllegalArgumentException("Les paramètres de suppression ne peuvent pas être null");
            }
            
            if (arg instanceof Long && (Long) arg <= 0) {
                log.error("❌ [SECURITY] ID invalide détecté : {}", arg);
                throw new IllegalArgumentException("ID invalide pour la suppression: " + arg);
            }
        }

        log.info("✅ [SECURITY] Validation réussie pour la suppression");
    }

    /**
     * Validation avant création
     */
    @Before("createMethods()")
    public void validateBeforeCreate(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("🔒 [SECURITY - CREATE] Création via : {}", methodName);

        for (Object arg : args) {
            if (arg == null) {
                log.error("❌ [SECURITY] Tentative de création avec objet null");
                throw new IllegalArgumentException("L'objet à créer ne peut pas être null");
            }
        }

        log.info("✅ [SECURITY] Validation réussie pour la création");
    }

    /**
     * Validation avant mise à jour
     */
    @Before("updateMethods()")
    public void validateBeforeUpdate(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("🔒 [SECURITY - UPDATE] Mise à jour via : {}", methodName);

        boolean hasId = false;
        for (Object arg : args) {
            if (arg instanceof Long) {
                hasId = true;
                if ((Long) arg <= 0) {
                    log.error("❌ [SECURITY] ID invalide pour la mise à jour : {}", arg);
                    throw new IllegalArgumentException("ID invalide pour la mise à jour: " + arg);
                }
            }
        }

        if (!hasId) {
            log.warn("⚠️  [SECURITY] Aucun ID détecté pour la mise à jour");
        }

        log.info("✅ [SECURITY] Validation réussie pour la mise à jour");
    }
}
