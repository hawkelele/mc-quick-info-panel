package net.hawkelele.quickinfopanel.config.tabs;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.gui.widgets.screen.SettingsList;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class SettingsTab extends GridLayoutTab implements ConfigTab {
    protected static final String SETTINGS = "settings." + Constants.MOD_ID + ".";
    protected static final int VALUE_WIDTH = 60;

    protected final SettingsList list = new SettingsList(Minecraft.getInstance());
    protected final Runnable onChange;
    private final Component title;
    private final List<Runnable> enabledChecks = new ArrayList<>();

    protected SettingsTab(Component title, Runnable onChange) {
        //? if <26.4
        /*super(title);*/
        this.title = title;
        this.onChange = onChange;
        layout.addChild(list, 0, 0);
    }

    @Override
    public Component title() {
        return title;
    }

    @Override
    public void doLayout(ScreenRectangle rectangle) {
        Graphics.resizeList(list, rectangle.width(), rectangle.height(), rectangle.top());
        // Also runs when the tab is shown, so settings changed in another tab are picked up
        refreshEnabled();
    }

    protected <T extends AbstractWidget> T enabledWhen(T widget, BooleanSupplier condition) {
        Runnable check = () -> widget.active = condition.getAsBoolean();
        enabledChecks.add(check);
        check.run();
        return widget;
    }

    protected void refreshEnabled() {
        enabledChecks.forEach(Runnable::run);
    }

    protected Button toggle(String descriptionKey, BooleanSupplier getter, Consumer<Boolean> setter) {
        return Button.builder(CommonComponents.optionStatus(getter.getAsBoolean()), button -> {
                    setter.accept(!getter.getAsBoolean());
                    button.setMessage(CommonComponents.optionStatus(getter.getAsBoolean()));
                    refreshEnabled();
                    onChange.run();
                })
                .width(VALUE_WIDTH)
                .tooltip(Tooltip.create(Component.translatable(descriptionKey)))
                .build();
    }
}
