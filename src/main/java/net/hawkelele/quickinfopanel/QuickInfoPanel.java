package net.hawkelele.quickinfopanel;

import net.hawkelele.quickinfopanel.registry.HudRegistry;
import net.hawkelele.quickinfopanel.registry.CommandsRegistry;
import net.hawkelele.quickinfopanel.registry.KeybindsRegistry;
//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.registry.SharingRegistry;
import net.hawkelele.quickinfopanel.registry.WaypointsRegistry;
//?}
//? if fabric {
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
//?} else {
/*import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.ConfigStore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.hawkelele.quickinfopanel.config.QuickInfoPanelConfigScreen;
//? if >=1.20.5 {
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//?} else {
/^import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.ConfigScreenHandler;
^///?}
*///?}

//? if fabric {
public class QuickInfoPanel implements ModInitializer, ClientModInitializer {

    @Override
    public void onInitialize() {
        //? if >=1.21.6
        SharingRegistry.registerSharing();
    }

    @Override
    public void onInitializeClient() {
        init();
    }
//?} else {
/*@Mod(Constants.MOD_ID)
public class QuickInfoPanel {

    //? if >=1.20.5 {
    public QuickInfoPanel(IEventBus modBus, ModContainer modContainer) {
    //?} else {
    /^// The mod container can only be injected from 20.5; before, registration goes through ModLoadingContext
    public QuickInfoPanel(IEventBus modBus) {
    ^///?}
        Constants.LOG.info("Hello NeoForge world!");
        //? if >=1.20.5 {
        modContainer.registerConfig(ModConfig.Type.CLIENT, ConfigStore.spec());
        //?} else {
        /^ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ConfigStore.spec());
        ^///?}
        //? if >=1.20.5 {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (mc, parent) -> new QuickInfoPanelConfigScreen(parent));
        //?} else {
        /^ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new QuickInfoPanelConfigScreen(parent)));
        ^///?}
        modBus.addListener(this::onConfigEvent);
        //? if >=1.21.6
        SharingRegistry.registerSharing();
        //? if >=1.21.9 {
        if (FMLEnvironment.getDist().isClient()) {
        //?} else {
        /^if (FMLEnvironment.dist.isClient()) {
        ^///?}
            init();
        }
    }

    private void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getType() == ModConfig.Type.CLIENT) {
            Config.refresh(ConfigStore.snapshot());
        }
    }
*///?}

    private static void init() {
        HudRegistry.registerHud();
        KeybindsRegistry.registerKeybinds();
        CommandsRegistry.registerCommands();
        //? if >=1.21.6 {
        WaypointsRegistry.registerWaypointsRefreshCallback();
        WaypointsRegistry.registerWaypointsShortcut();
        SharingRegistry.registerSharingClient();
        //?}
    }
}
