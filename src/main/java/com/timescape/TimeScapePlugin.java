package com.timescape;

import com.google.gson.Gson;
import com.timescape.account.CountdownTimer;
import com.timescape.account.SkillExperienceTracker;
import com.timescape.account.TimeScapeAccountState;
import com.timescape.account.TimeScapeMode;
import com.timescape.account.TimeScapeStateStore;
import com.timescape.account.TimeScapeStatus;
import com.timescape.interaction.TimeScapeInteractionGuard;
import com.timescape.item.ItemCatalog;
import com.timescape.item.ItemPurchase;
import com.timescape.item.TimeScapeItem;
import com.timescape.ui.LockedItemOverlay;
import com.timescape.ui.TimeScapeOverlay;
import com.timescape.ui.TimeScapePanel;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ChatMessageType;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.StatChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(name = "TimeScape", description = "A countdown to your character's death", tags = { "timer",
		"countdown", "timescape" })
/**
 * Coordinates RuneLite events, account state, purchases, persistence, and UI
 * updates.
 */
public class TimeScapePlugin extends Plugin {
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
	private Gson gson;

	@Inject
	private ItemManager itemManager;

	@Inject
	private TimeScapeOverlay overlay;

	@Inject
	private LockedItemOverlay lockedItemOverlay;

	private CountdownTimer countdownTimer;
	private volatile TimeScapeAccountState accountState = TimeScapeAccountState.uninitialized();
	private TimeScapeStateStore stateStore;
	private TimeScapePanel panel;
	private NavigationButton navigationButton;
	private Timer displayTimer;
	private String activeProfileKey;
	private long lastCheckpointMillis;
	private boolean expiredPersisted;
	private ItemCatalog itemCatalog;
	private volatile Set<Integer> purchasedItems = Collections.emptySet();
	private final SkillExperienceTracker skillExperienceTracker = new SkillExperienceTracker();
	private int unrewardedXp;
	private volatile boolean loggedIn;

	@Override
	protected void startUp() {
		stateStore = new TimeScapeStateStore(configManager);
		itemCatalog = ItemCatalog.load(gson);
		countdownTimer = new CountdownTimer(0L);
		panel = new TimeScapePanel(
				mode -> clientThread.invoke(() -> selectMode(mode)),
				() -> clientThread.invoke(this::resetAccount),
				itemCatalog,
				itemManager,
				itemId -> clientThread.invoke(() -> purchaseItem(itemId)));
		navigationButton = NavigationButton.builder()
				.tooltip("TimeScape")
				.icon(createNavigationIcon())
				.priority(5)
				.panel(panel)
				.build();

		overlayManager.add(overlay);
		overlayManager.add(lockedItemOverlay);
		clientToolbar.addNavigation(navigationButton);
		loggedIn = client.getGameState() == GameState.LOGGED_IN;
		if (loggedIn) {
			loadCurrentAccount();
		}

		displayTimer = new Timer(250, event -> refreshDisplay());
		displayTimer.start();
		refreshDisplay();
		log.debug("TimeScape started");
	}

	@Override
	protected void shutDown() {
		if (displayTimer != null) {
			displayTimer.stop();
		}
		if (countdownTimer != null) {
			countdownTimer.pause(System.currentTimeMillis());
			persistState();
		}
		overlayManager.remove(overlay);
		overlayManager.remove(lockedItemOverlay);
		if (navigationButton != null) {
			clientToolbar.removeNavigation(navigationButton);
		}
		log.debug("TimeScape stopped");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event) {
		long nowMillis = System.currentTimeMillis();
		if (event.getGameState() == GameState.LOGGED_IN) {
			loggedIn = true;
			if (!Objects.equals(configManager.getRSProfileKey(), activeProfileKey)) {
				loadCurrentAccount();
			} else if (getStatus() == TimeScapeStatus.ACTIVE) {
				initializeSkillXp();
				countdownTimer.start(nowMillis);
			} else {
				initializeSkillXp();
			}
		} else {
			loggedIn = false;
			countdownTimer.pause(nowMillis);
			persistState();
		}
		refreshDisplay();
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event) {
		if (client.getGameState() == GameState.LOGGED_IN && event.getNewProfile() != null) {
			countdownTimer.pause(System.currentTimeMillis());
			persistState();
			loadCurrentAccount();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event) {
		int earnedXp = skillExperienceTracker.record(event.getSkill(), event.getXp());
		if (earnedXp == 0 || getStatus() != TimeScapeStatus.ACTIVE) {
			return;
		}

		unrewardedXp += earnedXp;
		int intervals = unrewardedXp / TimeScapeMode.XP_REWARD_INTERVAL;
		if (intervals <= 0) {
			return;
		}

		unrewardedXp -= intervals * TimeScapeMode.XP_REWARD_INTERVAL;
		countdownTimer.add(intervals * accountState.getMode().getXpRewardMillis(), System.currentTimeMillis());
		persistState();
		refreshDisplay();
	}

	@Subscribe
	public void onActorDeath(ActorDeath event) {
		if (event.getActor() == client.getLocalPlayer() && getStatus() == TimeScapeStatus.ACTIVE) {
			countdownTimer.subtract(accountState.getMode().getDeathPenaltyMillis(), System.currentTimeMillis());
			persistState();
			refreshDisplay();
		}
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event) {
		if (getStatus() == TimeScapeStatus.EXPIRED
				&& TimeScapeInteractionGuard.shouldBlock(event.getMenuAction(), event.getParam1())) {
			event.consume();
			return;
		}

		if (getStatus() == TimeScapeStatus.ACTIVE
				&& isItemLocked(event.getItemId())
				&& TimeScapeInteractionGuard.shouldBlockLockedItem(
						event.getMenuAction(), event.getMenuOption())) {
			event.consume();
			client.addChatMessage(
					ChatMessageType.GAMEMESSAGE,
					"",
					"You have not unlocked this item yet.",
					null);
		}
	}

	public long getRemainingMillis() {
		return countdownTimer == null ? 0L
				: countdownTimer.getRemainingMillis(System.currentTimeMillis());
	}

	public TimeScapeStatus getStatus() {
		return accountState.getStatus(getRemainingMillis());
	}

	public boolean isItemLocked(int itemId) {
		if (itemCatalog == null) {
			return false;
		}

		return ItemPurchase.isLocked(itemId, itemCatalog, purchasedItems);
	}

	/** Refreshes Swing state and checkpoints active or newly expired profiles. */
	private void refreshDisplay() {
		long remainingMillis = getRemainingMillis();
		TimeScapeStatus status = accountState.getStatus(remainingMillis);
		if (panel != null) {
			Set<Integer> purchasedItemsSnapshot = purchasedItems;
			SwingUtilities.invokeLater(() -> panel.update(
					loggedIn, accountState.getMode(), status, remainingMillis, purchasedItemsSnapshot));
		}
		if (status == TimeScapeStatus.EXPIRED && !expiredPersisted) {
			expiredPersisted = true;
			persistState();
		} else if (status == TimeScapeStatus.ACTIVE
				&& System.currentTimeMillis() - lastCheckpointMillis >= CHECKPOINT_INTERVAL_MILLIS) {
			persistState();
		}
	}

	/** Replaces all in-memory state with the currently active RuneScape profile. */
	private void loadCurrentAccount() {
		String profileKey = configManager.getRSProfileKey();
		if (profileKey == null) {
			return;
		}

		activeProfileKey = profileKey;
		initializeSkillXp();
		unrewardedXp = 0;
		TimeScapeStateStore.StoredState storedState = stateStore.load(profileKey);
		accountState = storedState.getAccountState();
		purchasedItems = storedState.getPurchasedItems();
		long remainingMillis = storedState.getRemainingMillis();

		countdownTimer = new CountdownTimer(remainingMillis);
		expiredPersisted = remainingMillis == 0L && accountState.getMode() != null;
		if (getStatus() == TimeScapeStatus.ACTIVE) {
			countdownTimer.start(System.currentTimeMillis());
		} else if (getStatus() == TimeScapeStatus.UNINITIALIZED) {
			SwingUtilities.invokeLater(() -> clientToolbar.openPanel(navigationButton));
		}
		refreshDisplay();
	}

	private void initializeSkillXp() {
		skillExperienceTracker.reset();
	}

	private void selectMode(TimeScapeMode mode) {
		if (client.getGameState() != GameState.LOGGED_IN || accountState.getMode() != null) {
			return;
		}

		accountState = TimeScapeAccountState.active(mode);
		purchasedItems = Collections.emptySet();
		countdownTimer = new CountdownTimer(mode.getStartingMillis());
		countdownTimer.start(System.currentTimeMillis());
		expiredPersisted = false;
		unrewardedXp = 0;
		persistState();
		refreshDisplay();
	}

	private void resetAccount() {
		countdownTimer.pause(System.currentTimeMillis());
		stateStore.clear(activeProfileKey);
		accountState = TimeScapeAccountState.uninitialized();
		countdownTimer = new CountdownTimer(0L);
		purchasedItems = Collections.emptySet();
		expiredPersisted = false;
		unrewardedXp = 0;
		refreshDisplay();
	}

	/**
	 * Applies a purchase to a copy so readers always observe an immutable item set.
	 */
	private void purchaseItem(int itemId) {
		if (getStatus() != TimeScapeStatus.ACTIVE) {
			return;
		}

		TimeScapeItem item = itemCatalog.findById(itemId);
		if (item == null) {
			return;
		}

		Set<Integer> updatedPurchasedItems = new HashSet<>(purchasedItems);
		if (!ItemPurchase.tryPurchase(item, updatedPurchasedItems, countdownTimer, System.currentTimeMillis())) {
			return;
		}

		purchasedItems = Collections.unmodifiableSet(updatedPurchasedItems);
		persistState();
		refreshDisplay();
	}

	private void persistState() {
		if (stateStore == null || activeProfileKey == null || accountState.getMode() == null) {
			return;
		}
		stateStore.save(activeProfileKey, accountState, getRemainingMillis(), purchasedItems);
		lastCheckpointMillis = System.currentTimeMillis();
	}

	private static BufferedImage createNavigationIcon() {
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