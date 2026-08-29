package com.zizazr.kjsgen.integration.jei.mixin;

// Decides whether the legacy JEI recipe-button mixins apply at all. They do only when JEI is
// installed AND it is old enough to lack the public button API — from JEI 15.38.0 the buttons are
// registered through IAdvancedRegistration instead (see KjsgenJeiPlugin), and applying these on top
// would double every button. Both checks read a classpath RESOURCE (not Class.forName) so we neither
// load the target early nor depend on the mod list being ready this early in startup. Loader-agnostic.
//? if <1.21 {
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class KjsJeiMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LogManager.getLogger("kjsgen-mixin");
    private static final String JEI_MARKER = "mezz/jei/gui/recipes/RecipeLayoutWithButtons.class";
    // JEI >= 15.38.0 has a public recipe-button API, which KjsgenJeiPlugin registers against. When it
    // is there these mixins must NOT also draw buttons (that would double them up), and their target
    // has changed anyway — 15.40.0.176 added a 4th component to the RecipeLayoutWithButtons record.
    private static final String JEI_BUTTON_API =
            "mezz/jei/api/recipe/advanced/IRecipeButtonControllerFactory.class";

    @Override
    public void onLoad(String mixinPackage) {
        LOGGER.info("kjsgen JEI mixin config loaded (package {})", mixinPackage);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        ClassLoader loader = getClass().getClassLoader();
        boolean jeiPresent = loader.getResource(JEI_MARKER) != null;
        boolean buttonApi = loader.getResource(JEI_BUTTON_API) != null;
        boolean apply = jeiPresent && !buttonApi;
        LOGGER.info("kjsgen shouldApplyMixin target={} mixin={} jeiPresent={} buttonApi={} apply={}",
                targetClassName, mixinClassName, jeiPresent, buttonApi, apply);
        return apply;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
//?}
