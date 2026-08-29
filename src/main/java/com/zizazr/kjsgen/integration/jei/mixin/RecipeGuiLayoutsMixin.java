package com.zizazr.kjsgen.integration.jei.mixin;

// LEGACY path, paired with RecipeLayoutWithButtonsMixin (off from JEI 15.38.0 — see KjsJeiMixinPlugin).
// Draws kjsgen's buttons in JEI's own recipe-draw loop: after JEI has drawn each recipe (and its
// bookmark/transfer buttons), ask each recipe to draw its kjsgen buttons on top, positioned relative
// to the bookmark button.
//? if <1.21 {
import com.zizazr.kjsgen.integration.jei.KjsRecipeButtonHolder;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.gui.recipes.RecipeGuiLayouts;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

// remap = false: target + @Inject method + @Shadow field are all JEI's own (not Minecraft), so keep
// them out of the MC refmap. MC calls in the injected body are handled by the normal jar reobfuscation.
@Mixin(value = RecipeGuiLayouts.class, remap = false)
public class RecipeGuiLayoutsMixin {
    // Declared as List<?>: JEI 15.40.0.176 retyped this field to List<IRecipeLayoutWithButtons<?>>,
    // and Mixin only validates the erased descriptor (Ljava/util/List;), so the wildcard matches both
    // shapes without an implicit checkcast on the newer one.
    @Shadow
    @Final
    private List<?> recipeLayoutsWithButtons;

    @Inject(method = "draw", at = @At("TAIL"))
    private void kjsgen$drawButtons(GuiGraphics graphics, int mouseX, int mouseY,
                                    CallbackInfoReturnable<Optional<IRecipeLayoutDrawable<?>>> cir) {
        for (Object layout : recipeLayoutsWithButtons) {
            // The layout mixin makes RecipeLayoutWithButtons implement the interface at runtime, so
            // this is the only way to reach the buttons it created.
            if (layout instanceof KjsRecipeButtonHolder holder) {
                holder.kjsgen$drawButtons(graphics, mouseX, mouseY);
            }
        }
    }
}
//?}
