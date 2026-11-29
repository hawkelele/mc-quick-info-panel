package net.hawkelele.quickinfopanel;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Constants {
    public static final String MOD_ID = "quickinfopanel";
    public static final String MOD_NAME = "Quick Info Panel";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);
    public static final boolean ENABLE_SINGLE_ELEMENT_HIDING = true;

    public static Identifier id(String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
        //?} else {
        /*return new Identifier(MOD_ID, path);
        *///?}
    }
}
