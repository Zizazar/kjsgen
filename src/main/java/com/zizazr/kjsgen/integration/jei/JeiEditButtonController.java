package com.zizazr.kjsgen.integration.jei;

// The per-recipe kjsgen buttons JEI draws through its public button API: IIconButtonController,
// available on JEI >= 19.27.0 (1.21+) and >= 15.38.0 (1.20.1). On older JEI 15 the mixins in
// ../mixin draw equivalent buttons instead — see KjsgenJeiPlugin and KjsJeiMixinPlugin.
import com.zizazr.kjsgen.KjsGen;
import com.zizazr.kjsgen.KjsGenClient;
import com.zizazr.kjsgen.core.RecipeInstance;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.buttons.IButtonState;
import mezz.jei.api.gui.buttons.IIconButtonController;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.recipe.advanced.IRecipeButtonControllerFactory;
import net.minecraft.network.chat.Component;

/**
 * The per-recipe "edit in kjsgen" button JEI draws next to each recipe layout.
 * Because JEI stacks extra buttons upward from the transfer button, this lands
 * directly above the bookmark ("favorites") button. Pressing it captures the
 * recipe shown in that layout into the current kjsgen project and opens the
 * vanilla editor on it (adding a new entry, or replacing an existing recipe of
 * the same type + output).
 *
 * @see JeiButtonSupport
 * @see KjsGenClient#openEditorWithCapturedRecipe(RecipeInstance)
 */
final class JeiEditButtonController implements IIconButtonController {
    private final IDrawable icon;
    private final IRecipeLayoutDrawable<?> layout;

    private JeiEditButtonController(IDrawable icon, IRecipeLayoutDrawable<?> layout) {
        this.icon = icon;
        this.layout = layout;
    }

    @Override
    public void initState(IButtonState state) {
        state.setIcon(icon);
    }

    @Override
    public void getTooltips(ITooltipBuilder tooltip) {
        tooltip.add(Component.translatable("kjsgen.jei.edit_button"));
    }

    @Override
    public boolean onPress(IJeiUserInput input) {
        // isSimulate() is the mouse-down probe: claim the click so JEI shows the pressed state.
        if (input.isSimulate()) {
            return true;
        }
        try {
            RecipeInstance recipe = JeiButtonSupport.capture(layout);
            if (recipe != null) {
                KjsGenClient.openEditorWithCapturedRecipe(recipe);
            }
        } catch (Exception e) {
            KjsGen.LOGGER.error("kjsgen: failed to open the editor from JEI", e);
        }
        return true;
    }

    /** Registered with JEI in {@code registerAdvanced}; makes one controller per recipe layout. */
    static final class Factory implements IRecipeButtonControllerFactory {
        private final IDrawable icon = new KjsEditIcon("jei_edit.png", 16);

        @Override
        public <T> IIconButtonController createButtonController(IRecipeLayoutDrawable<T> recipeLayoutDrawable) {
            // Only offer the button for categories a hand-authored kjsgen layout maps to;
            // returning null tells JEI not to draw a button for this recipe.
            if (JeiButtonSupport.mappedType(recipeLayoutDrawable).isEmpty()) {
                return null;
            }
            return new JeiEditButtonController(icon, recipeLayoutDrawable);
        }
    }
}
