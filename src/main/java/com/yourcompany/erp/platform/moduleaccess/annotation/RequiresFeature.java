package com.yourcompany.erp.platform.moduleaccess.annotation;

import com.yourcompany.erp.platform.moduleaccess.domain.FeatureCode;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresFeature {
    FeatureCode value();
}
