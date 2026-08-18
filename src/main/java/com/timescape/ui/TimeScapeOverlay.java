package com.timescape.ui;

import com.timescape.TimeScapePlugin;
import com.timescape.account.TimeScapeStatus;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Renders the active countdown or a full-canvas expired-state warning. */
public final class TimeScapeOverlay extends Overlay {
	private static final Color BACKGROUND = new Color(12, 12, 12, 205);
	private static final Color EXPIRED_BACKGROUND = new Color(80, 0, 0, 175);
	private static final Color WARNING = new Color(255, 190, 60);
	private static final int PADDING = 10;

	private final Client client;
	private final TimeScapePlugin plugin;

	@Inject
	public TimeScapeOverlay(Client client, TimeScapePlugin plugin) {
		this.client = client;
		this.plugin = plugin;
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
	}

	@Override
	public Dimension render(Graphics2D graphics) {
		TimeScapeStatus status = plugin.getStatus();
		if (status == TimeScapeStatus.UNINITIALIZED) {
			return null;
		}

		long remainingMillis = plugin.getRemainingMillis();
		if (status == TimeScapeStatus.EXPIRED) {
			return renderExpired(graphics);
		}

		String text = formatTime(remainingMillis);
		graphics.setFont(FontManager.getRunescapeBoldFont());
		FontMetrics metrics = graphics.getFontMetrics();
		int width = metrics.stringWidth(text) + PADDING * 2;
		int height = metrics.getHeight() + PADDING * 2;
		graphics.setColor(BACKGROUND);
		graphics.fillRect(0, 0, width, height);
		graphics.setColor(remainingMillis <= 10L * 60L * 1000L ? WARNING : Color.WHITE);
		graphics.drawString(text, PADDING, PADDING + metrics.getAscent());
		return new Dimension(width, height);
	}

	private Dimension renderExpired(Graphics2D graphics) {
		int width = client.getCanvasWidth();
		int height = client.getCanvasHeight();
		String text = "TIME EXPIRED";
		graphics.setColor(EXPIRED_BACKGROUND);
		graphics.fillRect(0, 0, width, height);
		graphics.setFont(FontManager.getRunescapeBoldFont().deriveFont(32f));
		FontMetrics metrics = graphics.getFontMetrics();
		graphics.setColor(Color.WHITE);
		graphics.drawString(text, (width - metrics.stringWidth(text)) / 2, height / 2);
		return new Dimension(width, height);
	}

	/** Formats milliseconds as a ceiling-rounded {@code HH:mm:ss} countdown. */
	static String formatTime(long remainingMillis) {
		long totalSeconds = (remainingMillis + 999L) / 1000L;
		long hours = totalSeconds / 3600L;
		long minutes = totalSeconds % 3600L / 60L;
		long seconds = totalSeconds % 60L;
		return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	}
}