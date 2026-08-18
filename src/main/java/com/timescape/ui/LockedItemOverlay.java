package com.timescape.ui;

import com.timescape.TimeScapePlugin;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** Shades locked items wherever RuneLite renders supported item widgets. */
public final class LockedItemOverlay extends WidgetItemOverlay {
    private static final Color LOCKED_MASK = new Color(0, 0, 0, 65);

    private final TimeScapePlugin plugin;

    @Inject
    public LockedItemOverlay(TimeScapePlugin plugin) {
        this.plugin = plugin;
        showOnInventory();
        showOnBank();
        showOnEquipment();
        showOnInterfaces(InterfaceID.SHOPMAIN);
    }

    @Override
    public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem) {
        if (!plugin.isItemLocked(itemId)) {
            return;
        }

        Rectangle bounds = widgetItem.getCanvasBounds();
        graphics.setColor(LOCKED_MASK);
        graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }
}