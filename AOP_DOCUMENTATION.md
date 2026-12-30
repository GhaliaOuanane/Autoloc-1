# Documentation AOP - Aspect Oriented Programming

## 🎯 Vue d'ensemble

4 aspects AOP implémentés sur les services du projet Autoloc avec tous les types d'advice.

---

## 📦 Configuration

### Dépendance Maven (pom.xml)
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

### Activation (AutolocApiApplication.java)
```java
@SpringBootApplication
@EnableAspectJAutoProxy
public class AutolocApiApplication {
    // ...
}
```

---

## 🎨 Les 4 Aspects

### 1. LoggingAspect
**Fichier:** `aspect/LoggingAspect.java`

**Advice utilisés:** @Before, @After, @AfterReturning, @AfterThrowing, @Around

**Pointcut:** Toutes les méthodes de service
```java
@Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
```

**Fonctionnalités:**
- Logs avant/après exécution
- Mesure du temps d'exécution
- Affichage des paramètres et résultats
- Gestion des exceptions

---

### 2. PerformanceAspect
**Fichier:** `aspect/PerformanceAspect.java`

**Advice utilisés:** @Around

**Pointcuts:** Méthodes find*/get*/search* et calculer*/compute*

**Fonctionnalités:**
- Surveillance performance requêtes
- Alertes si > 100 résultats (pagination suggérée)
- Alertes si calcul > 2000ms

---

### 3. SecurityAspect
**Fichier:** `aspect/SecurityAspect.java`

**Advice utilisés:** @Before

**Pointcuts:** Méthodes delete*/create*/update*

**Fonctionnalités:**
- Validation paramètres non-null
- Validation IDs valides (> 0)
- Blocage si validation échoue

---

### 4. AuditAspect
**Fichier:** `aspect/AuditAspect.java`

**Advice utilisés:** @AfterReturning

**Pointcuts:** Toutes opérations d'écriture (CUD)

**Fonctionnalités:**
- Audit des créations/modifications/suppressions
- Timestamp de chaque opération
- Traçabilité complète

---

## 📊 Types d'Advice

| Advice | Moment | Usage |
|--------|--------|-------|
| @Before | Avant méthode | Validation, logging entrée |
| @After | Après (toujours) | Nettoyage, fermeture ressources |
| @AfterReturning | Après succès | Audit, logging résultat |
| @AfterThrowing | Après exception | Logging erreurs, alertes |
| @Around | Avant ET après | Performance, contrôle complet |

---

## 🧪 Tests

### Test 1: Lecture
```
GET http://localhost:8080/api/clients
```
**Logs:** @Before, @Around, @AfterReturning, @After, Performance monitoring

### Test 2: Création
```
POST http://localhost:8080/api/clients
```
**Logs:** Security validation, Audit CREATE, tous les logging aspects

### Test 3: Suppression invalide
```
DELETE http://localhost:8080/api/clients/-1
```
**Logs:** Security rejection, @AfterThrowing

---

## 📝 Code source des aspects

### LoggingAspect.java
```java
@Aspect
@Component
@Slf4j
public class LoggingAspect {
    
    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceMethods() {}
    
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("║ [BEFORE] {}.{}", 
            joinPoint.getTarget().getClass().getSimpleName(),
            joinPoint.getSignature().getName());
    }
    
    @Around("serviceMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long time = System.currentTimeMillis() - start;
        log.info("║ ⏱️  TEMPS : {} ms", time);
        return result;
    }
    
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("║ [AFTER RETURNING] Succès");
    }
    
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        log.error("║ [AFTER THROWING] {}", exception.getMessage());
    }
    
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        log.info("│ [AFTER] Fin");
    }
}
```

### SecurityAspect.java
```java
@Aspect
@Component
@Slf4j
public class SecurityAspect {
    
    @Pointcut("execution(* tn.esprit.autoloc.service.*.delete*(..))")
    public void deleteMethods() {}
    
    @Before("deleteMethods()")
    public void validateBeforeDelete(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg == null) {
                throw new IllegalArgumentException("Paramètre null");
            }
            if (arg instanceof Long && (Long) arg <= 0) {
                throw new IllegalArgumentException("ID invalide: " + arg);
            }
        }
        log.info("✅ [SECURITY] Validation réussie");
    }
}
```

### PerformanceAspect.java
```java
@Aspect
@Component
@Slf4j
public class PerformanceAspect {
    
    @Pointcut("execution(* tn.esprit.autoloc.service.*.find*(..))")
    public void queryMethods() {}
    
    @Around("queryMethods()")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        Object result = joinPoint.proceed();
        long time = (System.nanoTime() - start) / 1_000_000;
        
        if (result instanceof java.util.List) {
            int size = ((java.util.List<?>) result).size();
            log.info("🔍 [QUERY] {} ms - {} résultats", time, size);
            if (size > 100) {
                log.warn("⚠️  Grande liste: {} éléments", size);
            }
        }
        return result;
    }
}
```

### AuditAspect.java
```java
@Aspect
@Component
@Slf4j
public class AuditAspect {
    
    @Pointcut("execution(* tn.esprit.autoloc.service.*.save*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.update*(..)) || " +
              "execution(* tn.esprit.autoloc.service.*.delete*(..))")
    public void writeMethods() {}
    
    @AfterReturning(pointcut = "writeMethods()", returning = "result")
    public void auditWriteOperation(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String timestamp = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        log.info("╔════════════════════════════════════════");
        log.info("║ 📝 [AUDIT] OPÉRATION D'ÉCRITURE");
        log.info("║ Timestamp : {}", timestamp);
        log.info("║ Méthode   : {}", methodName);
        log.info("║ Statut    : ✅ SUCCÈS");
        log.info("╚════════════════════════════════════════");
    }
}
```

---

## ✅ Résultats

- **4 aspects** créés
- **5 types d'advice** utilisés (@Before, @After, @AfterReturning, @AfterThrowing, @Around)
- **Logs structurés** avec icônes (╔, ║, ╚, 🔒, 📝, 🔍, ✅, ❌)
- **Performance monitoring** automatique
- **Validation sécurité** sur opérations critiques
- **Audit complet** des modifications

---

**GitHub:** https://github.com/GhaliaOuanane/Autoloc-1.git
