package net.hawkelele.quickinfopanel.config;

// A vanilla screen: ModMenu opens it on Fabric, and NeoForge uses it before its own
// config screen exists (1.21)
//? if fabric || <1.21 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.Platform;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class QuickInfoPanelConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 220;
    private static final String SETTINGS = "settings." + Constants.MOD_ID + ".";

    // Panel key -> translation suffix of its description ("clock" is described as "time")
    private static final Map<String, String> PANEL_DESCRIPTIONS = Map.of(
            "coordinates", "coordinates",
            "compass", "compass",
            "clock", "time",
            "opposite", "opposite",
            "biome", "biome",
            "weather", "weather"
    );

    private final Screen parent;
    // The config as it was when the screen opened, restored by Cancel
    private final Config original;
    // Edited in place; every change is written right away, so the HUD behind the screen updates live
    private final Config config;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
    private TabNavigationBar tabNavigationBar;

    public QuickInfoPanelConfigScreen(Screen parent) {
        super(Component.translatable("title." + Constants.MOD_ID + ".config"));
        this.parent = parent;
        this.original = copyOf(Config.read());
        this.config = copyOf(original);
    }

    @Override
    protected void init() {
        List<TitledTab> tabs = new ArrayList<>();
        tabs.add(new GeneralTab());
        if (Config.isSingleElementHidingEnabled()) {
            tabs.add(new PanelsTab());
        }
        Tab[] tabArray = tabs.toArray(new Tab[0]);

        //? if >=26.4 {
        var tabBarBuilder = net.minecraft.client.gui.components.tabs.MenuTabBar.builder(tabManager, this.width);
        tabs.forEach(tab -> tabBarBuilder.addTab(tab.title, tab));
        tabNavigationBar = tabBarBuilder.build();
        //?} else if >=26.2 {
        /*tabNavigationBar = net.minecraft.client.gui.components.tabs.MenuTabBar.builder(tabManager, this.width).addTabs(tabArray).build();
        *///?} else {
        /*tabNavigationBar = TabNavigationBar.builder(tabManager, this.width).addTabs(tabArray).build();
        *///?}
        addRenderableWidget(tabNavigationBar);

        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> revertAndClose()).build());
        layout.visitWidgets(this::addRenderableWidget);

        tabNavigationBar.selectTab(0, false);
        repositionElements();
    }

    @Override
    public void repositionElements() {
        if (tabNavigationBar == null) {
            return;
        }
        //? if >=26.2 {
        tabNavigationBar.arrangeElements(this.width);
        //?} else if >=26.1 {
        /*tabNavigationBar.updateWidth(this.width);
        *///?} else {
        /*tabNavigationBar.setWidth(this.width);
        tabNavigationBar.arrangeElements();
        *///?}
        int tabBottom = tabNavigationBar.getRectangle().bottom();
        tabManager.setTabArea(new ScreenRectangle(0, tabBottom, this.width, this.height - layout.getFooterHeight() - tabBottom));
        layout.setHeaderHeight(tabBottom);
        layout.arrangeElements();
    }

    // Ctrl+Tab and Ctrl+number switch tabs, like the vanilla tabbed screens
    //? if >=1.21.9 {
    @Override
    public boolean keyPressed(KeyEvent event) {
        return tabNavigationBar.keyPressed(event) || super.keyPressed(event);
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return tabNavigationBar.keyPressed(keyCode) || super.keyPressed(keyCode, scanCode, modifiers);
    }
    *///?}

    // In a world, only dim the background instead of blurring it, so the panel stays readable
    // behind the screen while settings change
    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (this.minecraft != null && this.minecraft.level != null) {
            extractTransparentBackground(graphics);
        } else {
            super.extractBackground(graphics);
        }
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            extractTransparentBackground(graphics);
        } else {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }
    *///?} else {
    /*@Override
    public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            renderTransparentBackground(graphics);
        } else {
            super.renderBackground(graphics, mouseX, mouseY, partialTick);
        }
    }
    *///?}

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            //? if >=1.21.9 {
            this.minecraft.setScreenAndShow(parent);
            //?} else {
            /*this.minecraft.setScreen(parent);
            *///?}
        }
    }

    private void revertAndClose() {
        write(original);
        onClose();
    }

    private void applyChanges() {
        write(config);
    }

    private static void write(Config values) {
        try {
            // A copy, so the stored config never aliases the one this screen keeps editing
            Config.write(copyOf(values));
        } catch (IOException exception) {
            Constants.LOG.error("Failed to write config", exception);
        }
    }

    private static class TitledTab extends GridLayoutTab {
        final Component title;

        TitledTab(Component title) {
            //? if <26.4
            /*super(title);*/
            this.title = title;
        }
    }

    private class GeneralTab extends TitledTab {
        GeneralTab() {
            super(Component.translatable("modmenu." + Constants.MOD_ID + ".categories.general"));
            GridLayout.RowHelper rows = layout.rowSpacing(4).createRowHelper(1);
            rows.addChild(toggleButton(SETTINGS + "enable", SETTINGS + "enable.description",
                    () -> config.displayMainPanel, value -> config.displayMainPanel = value));
            rows.addChild(toggleButton(SETTINGS + "enable-alt-info", SETTINGS + "enable-alt-info.description",
                    () -> config.displaySecondaryPanel, value -> config.displaySecondaryPanel = value));
            rows.addChild(Button.builder(layoutLabel(), button -> {
                        config.layout = nextLayoutPreset().id();
                        button.setMessage(layoutLabel());
                        applyChanges();
                    })
                    .width(BUTTON_WIDTH)
                    .tooltip(Tooltip.create(Component.translatable("position." + Constants.MOD_ID + ".description")
                            .append("\n")
                            .append(Component.translatable("position." + Constants.MOD_ID + ".warning"))))
                    .build());
            rows.addChild(toggleButton(SETTINGS + "compass-axis", SETTINGS + "compass-axis.description",
                    () -> config.showCompassAxis, value -> config.showCompassAxis = value));
            if (Platform.isDevelopmentEnvironment()) {
                rows.addChild(toggleButton(SETTINGS + "debug", SETTINGS + "debug.description",
                        () -> config.debugBounds, value -> config.debugBounds = value));
            }
        }
    }

    private class PanelsTab extends TitledTab {
        PanelsTab() {
            super(Component.translatable(Constants.MOD_ID + ".configuration.panels"));
            GridLayout.RowHelper rows = layout.rowSpacing(4).createRowHelper(1);
            for (String key : Config.PANEL_KEYS) {
                rows.addChild(toggleButton(Constants.MOD_ID + ".configuration.panels." + key,
                        SETTINGS + "panels." + PANEL_DESCRIPTIONS.getOrDefault(key, key) + ".description",
                        () -> config.panels.getOrDefault(key, true), value -> config.panels.put(key, value)));
            }
        }
    }

    private Button toggleButton(String labelKey, String descriptionKey, BooleanSupplier getter, Consumer<Boolean> setter) {
        return Button.builder(toggleLabel(labelKey, getter.getAsBoolean()), button -> {
                    setter.accept(!getter.getAsBoolean());
                    button.setMessage(toggleLabel(labelKey, getter.getAsBoolean()));
                    applyChanges();
                })
                .width(BUTTON_WIDTH)
                .tooltip(Tooltip.create(Component.translatable(descriptionKey)))
                .build();
    }

    private static Component toggleLabel(String translationKey, boolean value) {
        return CommonComponents.optionNameValue(Component.translatable(translationKey), CommonComponents.optionStatus(value));
    }

    private Component layoutLabel() {
        return CommonComponents.optionNameValue(
                Component.translatable("position." + Constants.MOD_ID + ".label"),
                LayoutPreset.fromId(config.layout).getTranslatedName()
        );
    }

    private LayoutPreset nextLayoutPreset() {
        LayoutPreset[] values = LayoutPreset.values();
        LayoutPreset current = LayoutPreset.fromId(config.layout);
        return values[(current.ordinal() + 1) % values.length];
    }

    private static Config copyOf(Config source) {
        Config copy = new Config();
        copy.displayMainPanel = source.displayMainPanel;
        copy.displaySecondaryPanel = source.displaySecondaryPanel;
        copy.layout = source.layout;
        copy.showCompassAxis = source.showCompassAxis;
        copy.debugBounds = source.debugBounds;
        copy.panels = new LinkedHashMap<>(source.panels);
        return copy;
    }
}
//?}
