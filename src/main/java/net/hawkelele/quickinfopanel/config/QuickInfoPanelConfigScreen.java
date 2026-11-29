package net.hawkelele.quickinfopanel.config;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.tabs.ConfigTab;
import net.hawkelele.quickinfopanel.config.tabs.GeneralTab;
import net.hawkelele.quickinfopanel.config.tabs.PanelsTab;
//? if >=1.21.6
import net.hawkelele.quickinfopanel.config.tabs.WaypointsTab;
import net.hawkelele.quickinfopanel.config.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class QuickInfoPanelConfigScreen extends Screen {
    private final Screen parent;
    // The config as it was when the screen opened, restored by Cancel
    private final Config original;
    // Edited in place; every change is written right away, so the HUD behind the screen updates live
    private final Config config;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
    // Built once, so unsaved waypoint edits survive the screen being rebuilt on resize
    private final List<Tab> tabs = new ArrayList<>();
    private TabNavigationBar tabNavigationBar;
    private Button doneButton;
    private boolean openOnWaypoints = false;

    // Opens on the last tab, which is Waypoints
    public static QuickInfoPanelConfigScreen waypoints(Screen parent) {
        QuickInfoPanelConfigScreen screen = new QuickInfoPanelConfigScreen(parent);
        screen.openOnWaypoints = true;
        return screen;
    }

    public QuickInfoPanelConfigScreen(Screen parent) {
        super(Component.translatable("title." + Constants.MOD_ID + ".config"));
        this.parent = parent;
        this.original = copyOf(Config.read());
        this.config = copyOf(original);

        tabs.add(new GeneralTab(this, config, this::applyChanges));
        if (Config.isSingleElementHidingEnabled()) {
            tabs.add(new PanelsTab(config, this::applyChanges));
        }
        //? if >=1.21.6
        tabs.add(new WaypointsTab(this, this::validate));
    }

    @Override
    protected void init() {
        Tab[] tabArray = tabs.toArray(new Tab[0]);
        //? if >=26.2 {
        tabNavigationBar = net.minecraft.client.gui.components.tabs.MenuTabBar.builder(tabManager, this.width).addTabs(tabArray).build();
        //?} else {
        /*tabNavigationBar = TabNavigationBar.builder(tabManager, this.width).addTabs(tabArray).build();
        *///?}
        addRenderableWidget(tabNavigationBar);

        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        doneButton = footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> revertAndClose()).build());
        layout.visitWidgets(this::addRenderableWidget);

        tabNavigationBar.selectTab(openOnWaypoints ? tabs.size() - 1 : 0, false);
        repositionElements();
        validate();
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

    @Override
    public void tick() {
        super.tick();
        configTabs().forEach(ConfigTab::tick);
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
    //? if >=26.1 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft != null && this.minecraft.level != null) {
            extractTransparentBackground(graphics);
        } else {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }
    //?} else {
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
        configTabs().forEach(ConfigTab::save);
        ScreenUtils.open(parent);
    }

    @Override
    public void onFilesDrop(List<Path> files) {
        configTabs().forEach(tab -> tab.filesDropped(files));
    }

    private void validate() {
        if (doneButton != null) {
            doneButton.active = configTabs().stream().allMatch(ConfigTab::isValid);
        }
    }

    private List<ConfigTab> configTabs() {
        return tabs.stream().filter(tab -> tab instanceof ConfigTab).map(tab -> (ConfigTab) tab).toList();
    }

    private void revertAndClose() {
        write(original);
        ScreenUtils.open(parent);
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

    private static Config copyOf(Config source) {
        Config copy = new Config();
        copy.displayMainPanel = source.displayMainPanel;
        copy.displaySecondaryPanel = source.displaySecondaryPanel;
        copy.layout = source.layout;
        copy.showCompassAxis = source.showCompassAxis;
        copy.enableWaypoints = source.enableWaypoints;
        copy.showConvertedWaypoints = source.showConvertedWaypoints;
        copy.showSharedWaypoints = source.showSharedWaypoints;
        copy.shareLanWaypoints = source.shareLanWaypoints;
        copy.safeWaypointEditMode = source.safeWaypointEditMode;
        copy.debugBounds = source.debugBounds;
        copy.panels = new LinkedHashMap<>(source.panels);
        return copy;
    }
}
