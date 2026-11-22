package tn.esprit.autoloc.web.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gestionnaire global des exceptions pour l'ensemble de l'application.
 * Intercepte et formate les exceptions levées par les contrôleurs.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Gère les erreurs de validation des données (@Valid).
     * Retourne un message d'erreur détaillé pour chaque champ invalide.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        log.error("Erreur de validation: {}", ex.getMessage());
        
        Map<String, String> erreurs = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null 
                                ? fieldError.getDefaultMessage() 
                                : "Valeur invalide",
                        (existing, replacement) -> existing + "; " + replacement
                ));
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("statut", HttpStatus.BAD_REQUEST.value());
        errorResponse.put("erreur", "Erreur de validation");
        errorResponse.put("message", "Les données fournies sont invalides");
        errorResponse.put("details", erreurs);
        errorResponse.put("horodatage", LocalDateTime.now());
        errorResponse.put("path", request.getDescription(false).replace("uri=", ""));
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Gère les IllegalArgumentException (données métier invalides).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        log.error("Argument invalide: {}", ex.getMessage());
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("statut", HttpStatus.BAD_REQUEST.value());
        errorResponse.put("erreur", "Données invalides");
        errorResponse.put("message", ex.getMessage());
        errorResponse.put("horodatage", LocalDateTime.now());
        errorResponse.put("path", request.getDescription(false).replace("uri=", ""));
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Gère les ressources non trouvées (404).
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            RuntimeException ex, WebRequest request) {
        
        if (ex.getMessage() != null && ex.getMessage().contains("introuvable")) {
            log.error("Ressource introuvable: {}", ex.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("statut", HttpStatus.NOT_FOUND.value());
            errorResponse.put("erreur", "Ressource introuvable");
            errorResponse.put("message", ex.getMessage());
            errorResponse.put("horodatage", LocalDateTime.now());
            errorResponse.put("path", request.getDescription(false).replace("uri=", ""));
            
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
        
        log.error("Erreur serveur: {}", ex.getMessage(), ex);
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("statut", HttpStatus.INTERNAL_SERVER_ERROR.value());
        errorResponse.put("erreur", "Erreur serveur interne");
        errorResponse.put("message", "Une erreur inattendue s'est produite");
        errorResponse.put("details", ex.getMessage());
        errorResponse.put("horodatage", LocalDateTime.now());
        errorResponse.put("path", request.getDescription(false).replace("uri=", ""));
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Gère toutes les autres exceptions non gérées.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex, WebRequest request) {
        
        log.error("Erreur inattendue: {}", ex.getMessage(), ex);
        
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("statut", HttpStatus.INTERNAL_SERVER_ERROR.value());
        errorResponse.put("erreur", "Erreur serveur");
        errorResponse.put("message", "Une erreur inattendue s'est produite");
        errorResponse.put("horodatage", LocalDateTime.now());
        errorResponse.put("path", request.getDescription(false).replace("uri=", ""));
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
