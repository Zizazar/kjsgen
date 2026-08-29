package com.zizazr.kjsgen.integration.jei;

import com.zizazr.kjsgen.KjsGen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The kjsgen JEI plugin: captures the JEI runtime (so the recipe importer can read other mods'
 * categories) and registers the per-recipe "edit"/"remove" buttons.
 *
 * <p>The buttons go through JEI's public button API
 * ({@code IAdvancedRegistration#addRecipeButtonFactory}), which exists on JEI >= 19.27.0 (1.21+) and
 * JEI >= 15.38.0 (1.20.1). Older JEI 15 builds have no such API, so the call fails with a linkage
 * error, which is caught below and the mixins in {@code integration.jei.mixin} draw equivalent
 * buttons instead. Exactly one of the two paths is live: {@code KjsJeiMixinPlugin} disables the
 * mixins as soon as it sees the button API on the classpath.
 *
 * <p>This class is only ever classloaded by JEI itself (via the {@code @JeiPlugin} annotation scan),
 * so the hard references to the JEI API are safe.
 */
@JeiPlugin
public class KjsgenJeiPlugin implements IModPlugin {
    @Nullable
    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return KjsGen.rl("jei_plugin");
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        // Isolated in KjsJeiButtonRegistration so the button-API classes are resolved only inside this
        // try: on a JEI without the API (JEI 15 below 15.38.0) that throws NoSuchMethodError /
        // NoClassDefFoundError, which must not take the rest of the plugin down with it.
        try {
            KjsJeiButtonRegistration.register(registration);
        } catch (Throwable t) {
            KjsGen.LOGGER.info("kjsgen: JEI has no recipe-button API ({}), using the legacy mixin buttons",
                    t.toString());
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    @Nullable
    public static IJeiRuntime runtime() {
        return runtime;
    }
}
