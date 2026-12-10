package net.hawkelele.quickinfopanel.config;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.tabs.WaypointSettingsTab;
import net.hawkelele.quickinfopanel.config.utils.ScreenUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;

public class WaypointSettingsScreen extends Screen {
    private final Screen parent;
    private final WaypointSettingsTab tab;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public WaypointSettingsScreen(Screen parent, Config config, Runnable onChange) {
        this(parent, new WaypointSettingsTab(config, onChange));
    }

    private WaypointSettingsScreen(Screen parent, WaypointSettingsTab tab) {
        super(tab.title());
        this.parent = parent;
        this.tab = tab;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(this.title, this.font);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        tab.visitChildren(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        tab.doLayout(new ScreenRectangle(0, layout.getHeaderHeight(), this.width, layout.getContentHeight()));
    }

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
        ScreenUtils.open(parent);
    }
}
//?}
