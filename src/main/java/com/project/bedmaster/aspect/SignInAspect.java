package com.project.bedmaster.aspect;
import com.project.bedmaster.annotation.AuditSignIn;
import com.project.bedmaster.dto.LoginResponse;
import com.project.bedmaster.service.AuditService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import com.project.bedmaster.dto.UserRequest;

@Aspect
@Component
public class SignInAspect {
    @Autowired
    private AuditService auditService; // Inject your new Service

    @AfterReturning(pointcut = "@annotation(auditAnnotation)", returning = "result")
    public void logSignIn(JoinPoint joinPoint, AuditSignIn auditAnnotation, Object result) {

        // 1. Extract Request Data (Email/Name)
        Object[] args = joinPoint.getArgs();
        String email = "Unknown";
        String name = "Unknown";
        if (args.length > 0 && args[0] instanceof UserRequest request) {
            email = request.getEmail();
            name = request.getName();
        }

        // 2. Extract Response Data (UserID/Username)
        Long userIdFromResponse = null;
        String usernameFromResponse = "Unknown";

        if (result instanceof ResponseEntity<?> responseEntity) {
            Object body = responseEntity.getBody();

            if (body instanceof LoginResponse loginBody) {
                usernameFromResponse = loginBody.getUsername();
                // Crucial: Get the ID to satisfy your AuditLog entity UserID requirement
                userIdFromResponse = loginBody.getUserId();
            }
        }

        // 3. Prepare Metadata for DB (Clean and Queryable)
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("email", email);
        metadata.put("name", name);
        metadata.put("username", usernameFromResponse);
        metadata.put("status", "SUCCESS");

        // 4. Delegate to Service for DB Storage
        // This keeps the Aspect clean and handles the transaction/async logic
        auditService.saveAuditLog(
                userIdFromResponse,
                "SIGN_IN",
                "IAM_MODULE",
                metadata
        );

        // Optional: Keep your console print for local debugging
        System.out.println("--- SECURITY AUDIT SAVED TO DB ---");
        System.out.println("User ID: " + userIdFromResponse);
        System.out.println("Event: Successful Login for " + email);
        System.out.println("----------------------------------");
    }
}
