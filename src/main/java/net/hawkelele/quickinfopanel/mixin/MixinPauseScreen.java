package net.hawkelele.quickinfopanel.mixin;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.gui.widgets.screen.WaypointsShortcut;
import net.minecraft.client.gui.components.AbstractWidget;
//?}
//? if >=26.2
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class MixinPauseScreen extends Screen {
    protected MixinPauseScreen(Component title) {
        super(title);
    }

    //? if >=26.2 {
    @Unique
    private LinearLayout quickInfoPanel$icons;

    @ModifyVariable(method = "createPauseMenu", at = @At("STORE"))
    private LinearLayout quickInfoPanel$keepIcons(LinearLayout icons) {
        quickInfoPanel$icons = icons;
        return icons;
    }

    @Inject(method = "createPauseMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout;arrangeElements()V"))
    private void quickInfoPanel$addWaypointsShortcut(CallbackInfo ci) {
        AbstractWidget shortcut = WaypointsShortcut.create(this);
        if (shortcut != null) {
            quickInfoPanel$icons.addChild(shortcut);
        }
    }
    //?} else if >=1.21.6 {
    /*// No icon row before 26.2, so it goes left of the Options button
    @Inject(method = "createPauseMenu", at = @At("TAIL"))
    private void quickInfoPanel$addWaypointsShortcut(CallbackInfo ci) {
        AbstractWidget shortcut = WaypointsShortcut.create(this);
        if (shortcut != null && WaypointsShortcut.placeBesideOptions(shortcut, children())) {
            addRenderableWidget(shortcut);
        }
    }
    *///?}
}
