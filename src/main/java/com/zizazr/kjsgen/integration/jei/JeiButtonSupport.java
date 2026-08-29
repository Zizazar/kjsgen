package com.zizazr.kjsgen.integration.jei;

// The one place the two JEI generations differ for the recipe buttons: which helper maps a JEI recipe
// layout to a kjsgen recipe type, and which one captures the shown recipe. JEI 19 (1.21+) has the
// layout importer and fluid-aware capture; JEI 15 (1.20.1) has the items-only capture in
// KjsJeiButtonFactory. Everything else about the buttons — the controllers, icons, registration — is
// shared, so this class exists purely to keep the version fork out of them.
import com.zizazr.kjsgen.core.RecipeInstance;
import com.zizazr.kjsgen.core.RecipeTypeDefinition;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

final class JeiButtonSupport {
    private JeiButtonSupport() {
    }

    //? if >=1.21 {
    /*static Optional<RecipeTypeDefinition> mappedType(IRecipeLayoutDrawable<?> layout) {
        return JeiLayoutImporter.mappedTypeFor(layout);
    }

    @Nullable
    static RecipeInstance capture(IRecipeLayoutDrawable<?> layout) {
        return JeiRecipeCapture.capture(layout);
    }
    *///?}

    //? if <1.21 {
    static Optional<RecipeTypeDefinition> mappedType(IRecipeLayoutDrawable<?> layout) {
        return KjsJeiButtonFactory.mappedTypeFor(layout);
    }

    @Nullable
    static RecipeInstance capture(IRecipeLayoutDrawable<?> layout) {
        return KjsJeiButtonFactory.capture(layout);
    }
    //?}
}
