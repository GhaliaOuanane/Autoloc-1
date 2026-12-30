package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Aspect pour l'audit des opérations critiques
 * Enregistre toutes les modifications de données (CUD - Create, Update, Delete)
 */
@Aspect
@Component
@Slf4j
public class AuditAspect {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Pointcut pour toutes les opérations d'écriture (Create, Update, Delete)
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.save*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.create*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.update*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.delete*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.add*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.remove*(..))")
    public void writeMethods() {
        // Pointcut for write operations
    }

    /**
     * Pointcut spécifique pour les affectations
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.AffectationServiceImpl.*(..))")
    public void affectationMethods() {
        // Pointcut for affectation operations
    }

    /**
     * Audit après succès d'une opération d'écriture
     */
    @AfterReturning(pointcut = "writeMethods()", returning = "result")
    public void auditWriteOperation(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String timestamp = LocalDateTime.now().format(formatter);
        Object[] args = joinPoint.getArgs();

        log.info("╔════════════════════════════════════════════════════════════════");
        log.info("║ 📝 [AUDIT] OPÉRATION D'ÉCRITURE");
        log.info("╠════════════════════════════════════════════════════════════════");
        log.info("║ Timestamp    : {}", timestamp);
        log.info("║ Service      : {}", className);
        log.info("║ Méthode      : {}", methodName);
        log.info("║ Opération    : {}", determineOperationType(methodName));
        log.info("║ Paramètres   : {} argument(s)", args.length);
        
        if (result != null) {
            log.info("║ Résultat ID  : {}", extractId(result));
        }
        
        log.info("║ Statut       : ✅ SUCCÈS");
        log.info("╚════════════════════════════════════════════════════════════════");
    }

    /**
     * Audit spécifique pour les affectations
     */
    @AfterReturning(pointcut = "affectationMethods()", returning = "result")
    public void auditAffectation(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String timestamp = LocalDateTime.now().format(formatter);

        log.info("╔════════════════════════════════════════════════════════════════");
        log.info("║ 🔗 [AUDIT - AFFECTATION]");
        log.info("╠════════════════════════════════════════════════════════════════");
        log.info("║ Timestamp       : {}", timestamp);
        log.info("║ Affectation     : {}", formatMethodName(methodName));
        log.info("║ Statut          : ✅ AFFECTATION RÉUSSIE");
        log.info("╚════════════════════════════════════════════════════════════════");
    }

    /**
     * Détermine le type d'opération basé sur le nom de la méthode
     */
    private String determineOperationType(String methodName) {
        String lower = methodName.toLowerCase();
        
        if (lower.contains("save") || lower.contains("create") || lower.contains("add")) {
            return "CREATE (Création)";
        } else if (lower.contains("update") || lower.contains("modify")) {
            return "UPDATE (Modification)";
        } else if (lower.contains("delete") || lower.contains("remove")) {
            return "DELETE (Suppression)";
        } else {
            return "WRITE (Écriture)";
        }
    }

    /**
     * Extrait l'ID du résultat si possible
     */
    private String extractId(Object result) {
        if (result == null) {
            return "N/A";
        }

        // Essayer d'extraire l'ID via réflexion
        try {
            var method = result.getClass().getMethod("getId");
            Object id = method.invoke(result);
            return id != null ? id.toString() : "N/A";
        } catch (Exception e) {
            // Si pas de méthode getId(), essayer avec getIdXXX()
            try {
                for (var method : result.getClass().getMethods()) {
                    if (method.getName().startsWith("getId") && method.getParameterCount() == 0) {
                        Object id = method.invoke(result);
                        return id != null ? id.toString() : "N/A";
                    }
                }
            } catch (Exception ex) {
                // Ignore
            }
            
            return result.getClass().getSimpleName();
        }
    }

    /**
     * Formate le nom de méthode pour l'affichage
     */
    private String formatMethodName(String methodName) {
        // Transformer camelCase en mots lisibles
        return methodName
                .replaceAll("([A-Z])", " $1")
                .toLowerCase()
                .trim();
    }
}
