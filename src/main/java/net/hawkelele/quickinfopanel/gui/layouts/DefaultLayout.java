package net.hawkelele.quickinfopanel.gui.layouts;

import net.hawkelele.quickinfopanel.gui.core.elements.Layout;
import net.hawkelele.quickinfopanel.gui.core.properties.Alignment;
import net.hawkelele.quickinfopanel.gui.core.properties.Direction;
import net.hawkelele.quickinfopanel.gui.core.properties.Justifying;
import net.hawkelele.quickinfopanel.gui.panels.MainPanel;
import net.hawkelele.quickinfopanel.gui.panels.SecondaryPanel;
import net.hawkelele.quickinfopanel.gui.utils.HudUtils;

public class DefaultLayout extends Layout {
    @Override
    public void render(int x, int y) {
        Layout stack = new Layout()
                .gap(2)
                .direction(Direction.VERTICAL)
                .align(Alignment.CENTER)
                .size(HudUtils.screenWidth(), -1)
                .children(
                        new SecondaryPanel()
                                .gap(5)
                                .justify(Justifying.SPACE_BETWEEN)
                                .size(160, -1),
                        new MainPanel()
                                .gap(5)
                                .justify(Justifying.SPACE_BETWEEN)
                                .size(160, -1)
                );
        stack.render(0, HudUtils.aboveHud(stack.getHeight()));
    }
}
