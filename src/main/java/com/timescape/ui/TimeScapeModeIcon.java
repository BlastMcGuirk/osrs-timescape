package com.timescape.ui;

import com.timescape.account.TimeScapeMode;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

/**
 * Draws compact mode-specific icons without requiring additional image
 * resources.
 */
final class TimeScapeModeIcon {
    private static final int SIZE = 28;

    private static final Color GOLD = new Color(220, 180, 90);
    private static final Color STEEL = new Color(200, 205, 215);
    private static final Color BLOOD = new Color(190, 55, 45);
    private static final Color OUTLINE = new Color(30, 25, 20);

    private TimeScapeModeIcon() {
    }

    static ImageIcon of(TimeScapeMode mode) {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        switch (mode) {
            case NORMAL:
                drawClock(graphics);
                break;
            case HARDMODE:
                drawSwords(graphics);
                break;
            case IMPOSSIBLE:
                drawSkull(graphics);
                break;
        }
        graphics.dispose();
        return new ImageIcon(image);
    }

    private static void drawClock(Graphics2D graphics) {
        graphics.setColor(GOLD);
        graphics.fillOval(3, 3, 22, 22);
        graphics.setColor(OUTLINE);
        graphics.setStroke(new BasicStroke(2f));
        graphics.drawOval(3, 3, 22, 22);
        graphics.drawLine(14, 14, 14, 8);
        graphics.drawLine(14, 14, 19, 17);
    }

    private static void drawSwords(Graphics2D graphics) {
        graphics.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        graphics.setColor(STEEL);
        graphics.drawLine(6, 22, 21, 6);
        graphics.drawLine(22, 22, 7, 6);
        graphics.setColor(GOLD);
        graphics.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        graphics.drawLine(4, 18, 10, 24);
        graphics.drawLine(18, 24, 24, 18);
    }

    private static void drawSkull(Graphics2D graphics) {
        graphics.setColor(BLOOD);
        graphics.fillRoundRect(5, 4, 18, 16, 12, 12);
        graphics.fillRoundRect(9, 15, 10, 9, 4, 4);
        graphics.setColor(OUTLINE);
        graphics.fillOval(8, 9, 6, 6);
        graphics.fillOval(15, 9, 6, 6);
        graphics.fillRect(13, 16, 2, 3);
        graphics.setStroke(new BasicStroke(1f));
        graphics.drawLine(11, 20, 11, 24);
        graphics.drawLine(14, 20, 14, 24);
        graphics.drawLine(17, 20, 17, 24);
    }
}
