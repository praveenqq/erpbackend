package com.yourcompany.erp.platform.moduleaccess.application;

import com.yourcompany.erp.platform.moduleaccess.domain.ModuleCode;

import java.util.EnumSet;
import java.util.Set;

/**
 * Maps product modules to frontend navigation paths. Container modules (HCM, FINANCE)
 * are excluded because they do not have standalone workspace screens.
 */
public final class ModuleNavigationPathMapper {

    private static final Set<ModuleCode> NON_NAVIGABLE = EnumSet.of(ModuleCode.HCM, ModuleCode.FINANCE);

    private ModuleNavigationPathMapper() {
    }

    public static boolean isNavigable(ModuleCode moduleCode) {
        return moduleCode != null && !NON_NAVIGABLE.contains(moduleCode);
    }

    public static String pathFor(ModuleCode moduleCode) {
        return "/modules/" + moduleCode.name().toLowerCase().replace('_', '-');
    }
}
