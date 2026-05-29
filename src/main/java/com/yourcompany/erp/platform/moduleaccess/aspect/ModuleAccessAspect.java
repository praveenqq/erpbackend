package com.yourcompany.erp.platform.moduleaccess.aspect;

import com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule;
import com.yourcompany.erp.tenancy.guard.ModuleEntitlementGuard;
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
public class ModuleAccessAspect {

    private final ModuleEntitlementGuard moduleEntitlementGuard;

    @Around("@within(com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule)"
            + " || @annotation(com.yourcompany.erp.platform.moduleaccess.annotation.RequiresModule)")
    public Object enforceModuleAccess(ProceedingJoinPoint joinPoint) throws Throwable {
        RequiresModule requiresModule = resolveAnnotation(joinPoint);
        if (requiresModule != null) {
            moduleEntitlementGuard.assertModuleEnabled(requiresModule.value());
        }
        return joinPoint.proceed();
    }

    private RequiresModule resolveAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresModule onMethod = AnnotationUtils.findAnnotation(method, RequiresModule.class);
        if (onMethod != null) {
            return onMethod;
        }
        return AnnotationUtils.findAnnotation(signature.getDeclaringType(), RequiresModule.class);
    }
}
