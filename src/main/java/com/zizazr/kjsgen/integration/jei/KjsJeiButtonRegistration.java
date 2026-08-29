package com.zizazr.kjsgen.integration.jei;

// Deliberately a separate class: it is the only place that touches JEI's recipe-button API
// (IAdvancedRegistration#addRecipeButtonFactory, IRecipeButtonControllerFactory), so those classes
// are resolved only when this class is loaded. KjsgenJeiPlugin calls register() inside a try/catch,
// which means a JEI too old to have the API fails HERE (NoClassDefFoundError / NoSuchMethodError)
// instead of aborting the whole kjsgen plugin — and the legacy mixin buttons take over.
import mezz.jei.api.registration.IAdvancedRegistration;

final class KjsJeiButtonRegistration {
    private KjsJeiButtonRegistration() {
    }

    static void register(IAdvancedRegistration registration) {
        registration.addRecipeButtonFactory(new JeiEditButtonController.Factory());
        registration.addRecipeButtonFactory(new JeiDeleteButtonController.Factory());
    }
}
