package com.timescape;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.swing.Timer;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "TimeScape",
	description = "A two-hour logged-in play session countdown",
	tags = {"timer", "countdown", "timescape"}
)
public class TimeScapePlugin extends Plugin
{
	private static final String CONFIG_GROUP = "timescape";
	private static final String REMAINING_KEY = "remainingMillis";

	@Inject
	private Client client;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private TimeScapeOverlay overlay;

	private CountdownTimer countdownTimer;
	private TimeScapePanel panel;
	private NavigationButton navigationButton;
	private Timer displayTimer;
	private boolean expiryPersisted;

	@Override
	protected void startUp()
	{
		Long savedMillis = configManager.getConfiguration(CONFIG_GROUP, REMAINING_KEY, Long.class);
		countdownTimer = new CountdownTimer(savedMillis == null ? CountdownTimer.STARTING_MILLIS : savedMillis);
		expiryPersisted = savedMillis != null && savedMillis == 0L;
		panel = new TimeScapePanel(this::resetTimer);
		navigationButton = NavigationButton.builder()
			.tooltip("TimeScape")
			.icon(createNavigationIcon())
			.priority(5)
			.panel(panel)
			.build();

		overlayManager.add(overlay);
		clientToolbar.addNavigation(navigationButton);
		if (client.getGameState() == GameState.LOGGED_IN)
		{
			countdownTimer.start(System.currentTimeMillis());
		}

		displayTimer = new Timer(250, event -> refreshDisplay());
		displayTimer.start();
		refreshDisplay();
		log.debug("TimeScape started");
	}

	@Override
	protected void shutDown()
	{
		if (displayTimer != null)
		{
			displayTimer.stop();
		}
		if (countdownTimer != null)
		{
			countdownTimer.pause(System.currentTimeMillis());
			persistRemaining();
		}
		overlayManager.remove(overlay);
		if (navigationButton != null)
		{
			clientToolbar.removeNavigation(navigationButton);
		}
		log.debug("TimeScape stopped");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		long nowMillis = System.currentTimeMillis();
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			countdownTimer.start(nowMillis);
		}
		else
		{
			countdownTimer.pause(nowMillis);
			persistRemaining();
		}
	}

	long getRemainingMillis()
	{
		return countdownTimer == null ? CountdownTimer.STARTING_MILLIS
			: countdownTimer.getRemainingMillis(System.currentTimeMillis());
	}

	private void resetTimer()
	{
		countdownTimer.reset(System.currentTimeMillis());
		expiryPersisted = false;
		persistRemaining();
		refreshDisplay();
	}

	private void refreshDisplay()
	{
		long remainingMillis = getRemainingMillis();
		if (panel != null)
		{
			panel.updateTime(remainingMillis);
		}
		if (remainingMillis == 0L && !expiryPersisted)
		{
			expiryPersisted = true;
			persistRemaining();
		}
	}

	private void persistRemaining()
	{
		configManager.setConfiguration(CONFIG_GROUP, REMAINING_KEY, getRemainingMillis());
	}

	private static BufferedImage createNavigationIcon()
	{
		BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = icon.createGraphics();
		graphics.setColor(new Color(190, 145, 55));
		graphics.fillOval(1, 1, 14, 14);
		graphics.setColor(Color.BLACK);
		graphics.drawLine(8, 8, 8, 4);
		graphics.drawLine(8, 8, 11, 10);
		graphics.dispose();
		return icon;
	}
}