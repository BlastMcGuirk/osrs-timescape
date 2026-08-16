package com.timescape;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "TimeScape",
	description = "A countdown to your character's death",
	tags = {"timer", "countdown", "timescape"}
)
public class TimeScapePlugin extends Plugin
{
	private static final long CHECKPOINT_INTERVAL_MILLIS = 30_000L;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private TimeScapeOverlay overlay;

	private CountdownTimer countdownTimer;
	private volatile TimeScapeAccountState accountState = TimeScapeAccountState.uninitialized();
	private TimeScapeStateStore stateStore;
	private TimeScapePanel panel;
	private NavigationButton navigationButton;
	private Timer displayTimer;
	private String activeProfileKey;
	private long lastCheckpointMillis;
	private boolean expiredPersisted;

	@Override
	protected void startUp()
	{
		stateStore = new TimeScapeStateStore(configManager);
		countdownTimer = new CountdownTimer(0L);
		panel = new TimeScapePanel(
			mode -> clientThread.invoke(() -> selectMode(mode)),
			() -> clientThread.invoke(this::resetAccount));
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
			loadCurrentAccount();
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
			persistState();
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
			if (!Objects.equals(configManager.getRSProfileKey(), activeProfileKey))
			{
				loadCurrentAccount();
			}
			else if (getStatus() == TimeScapeStatus.ACTIVE)
			{
				countdownTimer.start(nowMillis);
			}
		}
		else
		{
			countdownTimer.pause(nowMillis);
			persistState();
		}
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		if (client.getGameState() == GameState.LOGGED_IN && event.getNewProfile() != null)
		{
			countdownTimer.pause(System.currentTimeMillis());
			persistState();
			loadCurrentAccount();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (getStatus() != TimeScapeStatus.ACTIVE)
		{
			return;
		}

		int levelsGained = accountState.recordSkillLevel(event.getSkill(), event.getLevel());
		applyReward(levelsGained, accountState.getMode().getLevelRewardMillis());
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (getStatus() != TimeScapeStatus.ACTIVE)
		{
			return;
		}

		if (event.getVarpId() == VarPlayerID.QP)
		{
			int pointsGained = accountState.recordQuestPoints(client.getVarpValue(VarPlayerID.QP));
			applyReward(pointsGained, accountState.getMode().getQuestPointRewardMillis());
		}
		else if (event.getVarpId() == VarPlayerID.COLLECTION_COUNT)
		{
			int unlocks = accountState.recordCollectionCount(client.getVarpValue(VarPlayerID.COLLECTION_COUNT));
			applyReward(unlocks, accountState.getMode().getCollectionRewardMillis());
		}
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (event.getActor() == client.getLocalPlayer() && getStatus() == TimeScapeStatus.ACTIVE)
		{
			countdownTimer.subtract(accountState.getMode().getDeathPenaltyMillis(), System.currentTimeMillis());
			persistState();
			refreshDisplay();
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (getStatus() == TimeScapeStatus.EXPIRED
			&& TimeScapeInteractionGuard.shouldBlock(event.getMenuAction(), event.getParam1()))
		{
			event.consume();
		}
	}

	long getRemainingMillis()
	{
		return countdownTimer == null ? 0L
			: countdownTimer.getRemainingMillis(System.currentTimeMillis());
	}

	TimeScapeStatus getStatus()
	{
		return accountState.getStatus(getRemainingMillis());
	}

	private void refreshDisplay()
	{
		long remainingMillis = getRemainingMillis();
		TimeScapeStatus status = accountState.getStatus(remainingMillis);
		if (panel != null)
		{
			SwingUtilities.invokeLater(() -> panel.update(accountState.getMode(), status, remainingMillis));
		}
		if (status == TimeScapeStatus.EXPIRED && !expiredPersisted)
		{
			expiredPersisted = true;
			persistState();
		}
		else if (status == TimeScapeStatus.ACTIVE
			&& System.currentTimeMillis() - lastCheckpointMillis >= CHECKPOINT_INTERVAL_MILLIS)
		{
			persistState();
		}
	}

	private void loadCurrentAccount()
	{
		String profileKey = configManager.getRSProfileKey();
		if (profileKey == null)
		{
			return;
		}

		activeProfileKey = profileKey;
		TimeScapeStateStore.StoredState storedState = stateStore.load(profileKey);
		accountState = storedState.getAccountState();
		long remainingMillis = storedState.getRemainingMillis();
		if (accountState.getMode() == null)
		{
			Long legacyRemainingMillis = stateStore.getLegacyRemainingMillis();
			if (legacyRemainingMillis != null)
			{
				accountState = createActiveState(TimeScapeMode.NORMAL);
				remainingMillis = legacyRemainingMillis;
				countdownTimer = new CountdownTimer(remainingMillis);
				persistState();
				stateStore.clearLegacyRemainingMillis();
			}
		}

		countdownTimer = new CountdownTimer(remainingMillis);
		expiredPersisted = remainingMillis == 0L && accountState.getMode() != null;
		if (getStatus() == TimeScapeStatus.ACTIVE)
		{
			countdownTimer.start(System.currentTimeMillis());
		}
		else if (getStatus() == TimeScapeStatus.UNINITIALIZED)
		{
			SwingUtilities.invokeLater(() -> clientToolbar.openPanel(navigationButton));
		}
		refreshDisplay();
	}

	private void selectMode(TimeScapeMode mode)
	{
		if (client.getGameState() != GameState.LOGGED_IN || accountState.getMode() != null)
		{
			return;
		}

		accountState = createActiveState(mode);
		countdownTimer = new CountdownTimer(mode.getStartingMillis());
		countdownTimer.start(System.currentTimeMillis());
		expiredPersisted = false;
		persistState();
		refreshDisplay();
	}

	private TimeScapeAccountState createActiveState(TimeScapeMode mode)
	{
		Map<Skill, Integer> skillLevels = new EnumMap<>(Skill.class);
		for (Skill skill : Skill.values())
		{
			skillLevels.put(skill, client.getRealSkillLevel(skill));
		}
		return TimeScapeAccountState.active(
			mode,
			skillLevels,
			client.getVarpValue(VarPlayerID.QP),
			client.getVarpValue(VarPlayerID.COLLECTION_COUNT));
	}

	private void resetAccount()
	{
		countdownTimer.pause(System.currentTimeMillis());
		stateStore.clear(activeProfileKey);
		accountState = TimeScapeAccountState.uninitialized();
		countdownTimer = new CountdownTimer(0L);
		expiredPersisted = false;
		refreshDisplay();
	}

	private void applyReward(int count, long rewardMillis)
	{
		if (count > 0)
		{
			countdownTimer.add(saturatedMultiply(count, rewardMillis), System.currentTimeMillis());
		}
		persistState();
		refreshDisplay();
	}

	private void persistState()
	{
		if (stateStore == null || activeProfileKey == null || accountState.getMode() == null)
		{
			return;
		}
		stateStore.save(activeProfileKey, accountState, getRemainingMillis());
		lastCheckpointMillis = System.currentTimeMillis();
	}

	private static long saturatedMultiply(int count, long value)
	{
		return count > 0 && value > Long.MAX_VALUE / count ? Long.MAX_VALUE : count * value;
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