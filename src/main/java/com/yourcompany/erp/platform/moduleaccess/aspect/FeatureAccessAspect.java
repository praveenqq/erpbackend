package com.yourcompany.erp.platform.moduleaccess.aspect;

import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresFeature;
import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.platform.moduleaccess.application.EntitlementDecisionService;
import com.yourcompany.erp.tenancy.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
public class FeatureAccessAspect {

    private final EntitlementDecisionService entitlementDecisionService;

    @Around("@annotation(com.yourcompany.erp.platform.moduleaccess.annotation.RequiresFeature)")
    public Object enforceFeatureAccess(ProceedingJoinPoint joinPoint) throws Throwable {
        RequiresFeature requiresFeature = resolveFeatureAnnotation(joinPoint);
        RequiresModule requiresModule = resolveModuleAnnotation(joinPoint);
        if (requiresFeature != null && requiresModule != null) {
            var tenantId = TenantContextHolder.tenantId();
            String endpoint = joinPoint.getSignature().toShortString();
            entitlementDecisionService.assertModuleAccess(tenantId, requiresModule.value(),
                    requiresFeature.value(), null, endpoint);
        }
        return joinPoint.proceed();
    }

    private RequiresFeature resolveFeatureAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresFeature onMethod = AnnotationUtils.findAnnotation(method, RequiresFeature.class);
        return onMethod != null ? onMethod : AnnotationUtils.findAnnotation(signature.getDeclaringType(), RequiresFeature.class);
    }

    private RequiresModule resolveModuleAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresModule onMethod = AnnotationUtils.findAnnotation(method, RequiresModule.class);
        if (onMethod != null) {
            return onMethod;
        }
        return AnnotationUtils.findAnnotation(signature.getDeclaringType(), RequiresModule.class);
    }
}
