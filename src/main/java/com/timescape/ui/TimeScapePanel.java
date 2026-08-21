package com.timescape.ui;

import com.timescape.account.TimeScapeMode;
import com.timescape.account.TimeScapeStatus;
import com.timescape.item.ItemCatalog;
import com.timescape.item.TimeScapeItem;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.game.ItemManager;

/**
 * Provides onboarding, countdown controls, and the searchable item catalog
 * sidebar.
 */
public final class TimeScapePanel extends PluginPanel {
	private static final String LOGGED_OUT_VIEW = "loggedOut";
	private static final String ONBOARDING_VIEW = "onboarding";
	private static final String TIMER_VIEW = "timer";
	private static final String CATALOG_VIEW = "catalog";
	private static final Color PURCHASED_BACKGROUND = new Color(47, 57, 47);

	private final CardLayout cardLayout = new CardLayout();
	private final JPanel content = new JPanel(cardLayout);
	private final JLabel modeLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel timeLabel = new JLabel("00:00:00", SwingConstants.CENTER);
	private final JTextField searchField = new JTextField();
	private final JPanel resultsPanel = new ViewportWidthPanel();
	private final JScrollPane catalogScrollPane = new JScrollPane(resultsPanel);
	private final ItemCatalog itemCatalog;
	private final ItemManager itemManager;
	private final IntConsumer purchaseItem;
	private Set<Integer> purchasedItems = Collections.emptySet();
	private long remainingMillis;
	private boolean catalogVisible;
	private String lastRenderedQuery;
	private Set<Integer> lastRenderedPurchases = Collections.emptySet();
	private Set<Integer> lastRenderedAffordableItems = Collections.emptySet();

	public TimeScapePanel(
			Consumer<TimeScapeMode> selectMode,
			Runnable resetAccount,
			ItemCatalog itemCatalog,
			ItemManager itemManager,
			IntConsumer purchaseItem) {
		super(false);
		this.itemCatalog = itemCatalog;
		this.itemManager = itemManager;
		this.purchaseItem = purchaseItem;
		setLayout(new BorderLayout(0, 12));
		setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

		JLabel title = new JLabel("TimeScape", SwingConstants.CENTER);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		add(title, BorderLayout.NORTH);

		content.add(createLoggedOutPanel(), LOGGED_OUT_VIEW);
		content.add(createOnboardingPanel(selectMode), ONBOARDING_VIEW);
		content.add(createTimerPanel(resetAccount), TIMER_VIEW);
		content.add(createCatalogPanel(), CATALOG_VIEW);
		add(content, BorderLayout.CENTER);
	}

	private JPanel createLoggedOutPanel() {
		JPanel loggedOutPanel = new JPanel(new BorderLayout(0, 12));
		JLabel description = new JLabel("<html><div style='text-align: center;'>"
				+ "TimeScape turns your account into a race against the clock.<br><br>"
				+ "Pick a mode and the countdown runs while you are logged in. "
				+ "Earning experience adds time, dying takes it away, and when the "
				+ "timer hits zero your character is retired.<br><br>"
				+ "<b>Please log in to start.</b>"
				+ "</div></html>", SwingConstants.CENTER);
		loggedOutPanel.add(description, BorderLayout.NORTH);
		return loggedOutPanel;
	}

	private JPanel createOnboardingPanel(Consumer<TimeScapeMode> selectMode) {
		JPanel onboardingPanel = new JPanel(new BorderLayout(0, 12));
		JLabel prompt = new JLabel("Choose your mode", SwingConstants.CENTER);
		prompt.setFont(FontManager.getRunescapeBoldFont());
		onboardingPanel.add(prompt, BorderLayout.NORTH);

		JPanel choices = new JPanel(new GridLayout(0, 1, 0, 10));
		for (TimeScapeMode mode : TimeScapeMode.values()) {
			choices.add(createModeCard(mode, selectMode));
		}
		onboardingPanel.add(choices, BorderLayout.CENTER);
		return onboardingPanel;
	}

	private JPanel createModeCard(TimeScapeMode mode, Consumer<TimeScapeMode> selectMode) {
		JPanel card = new JPanel(new BorderLayout(0, 6));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setCursor(new Cursor(Cursor.HAND_CURSOR));
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 1, 1, 1, ColorScheme.MEDIUM_GRAY_COLOR),
				BorderFactory.createEmptyBorder(10, 10, 10, 10)));

		JLabel title = new JLabel(mode.getDisplayName(), TimeScapeModeIcon.of(mode), SwingConstants.LEFT);
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(modeColor(mode));
		title.setIconTextGap(8);
		card.add(title, BorderLayout.NORTH);

		JPanel stats = new JPanel(new GridLayout(0, 1, 0, 2));
		stats.setOpaque(false);
		stats.add(createStatLabel(
				formatMinutes(mode.getStartingMillis()) + " starting time",
				ColorScheme.LIGHT_GRAY_COLOR));
		stats.add(createStatLabel(
				"+" + (mode.getXpRewardMillis() / 1000L) + " sec per 1,000 xp",
				ColorScheme.PROGRESS_COMPLETE_COLOR));
		stats.add(createStatLabel(
				"-" + formatMinutes(mode.getDeathPenaltyMillis()) + " on death",
				ColorScheme.PROGRESS_ERROR_COLOR));
		card.add(stats, BorderLayout.CENTER);

		card.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent event) {
				selectMode.accept(mode);
			}

			@Override
			public void mouseEntered(MouseEvent event) {
				card.setBackground(ColorScheme.DARKER_GRAY_HOVER_COLOR);
			}

			@Override
			public void mouseExited(MouseEvent event) {
				card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
			}
		});
		return card;
	}

	private static JLabel createStatLabel(String text, Color color) {
		JLabel label = new JLabel(text);
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(color);
		return label;
	}

	private static Color modeColor(TimeScapeMode mode) {
		switch (mode) {
			case HARDMODE:
				return new Color(200, 205, 215);
			case IMPOSSIBLE:
				return new Color(200, 70, 60);
			default:
				return ColorScheme.BRAND_ORANGE;
		}
	}

	private static String formatMinutes(long millis) {
		return (millis / 60_000L) + " min";
	}

	private JPanel createTimerPanel(Runnable resetAccount) {
		JPanel timerPanel = new JPanel(new BorderLayout(0, 10));
		JPanel labels = new JPanel(new GridLayout(0, 1, 0, 4));
		modeLabel.setFont(modeLabel.getFont().deriveFont(Font.BOLD, 16f));
		labels.add(modeLabel);

		timeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
		labels.add(timeLabel);
		timerPanel.add(labels, BorderLayout.NORTH);

		JPanel controls = new JPanel(new GridLayout(0, 1, 0, 6));
		JButton catalogButton = new JButton("Item catalog");
		catalogButton.addActionListener(event -> {
			catalogVisible = true;
			cardLayout.show(content, CATALOG_VIEW);
			searchField.requestFocusInWindow();
			invalidateCatalogResults();
			refreshCatalogResults();
			resetCatalogScrollPosition();
		});
		controls.add(catalogButton);

		JButton resetButton = new JButton("Reset account");
		resetButton.addActionListener(event -> {
			int result = JOptionPane.showConfirmDialog(
					this,
					"This permanently resets your TimeScape mode and progress. Continue?",
					"Reset TimeScape account",
					JOptionPane.YES_NO_OPTION,
					JOptionPane.WARNING_MESSAGE);
			if (result == JOptionPane.YES_OPTION) {
				resetAccount.run();
			}
		});
		controls.add(resetButton);
		timerPanel.add(controls, BorderLayout.SOUTH);
		return timerPanel;
	}

	private JPanel createCatalogPanel() {
		JPanel catalogPanel = new JPanel(new BorderLayout(0, 8));
		JPanel header = new JPanel(new BorderLayout(6, 6));
		JButton backButton = new JButton("Back");
		backButton.addActionListener(event -> {
			catalogVisible = false;
			cardLayout.show(content, TIMER_VIEW);
		});
		header.add(backButton, BorderLayout.WEST);
		searchField.setToolTipText("Search items");
		header.add(searchField, BorderLayout.CENTER);
		catalogPanel.add(header, BorderLayout.NORTH);

		resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
		catalogScrollPane.setBorder(BorderFactory.createEmptyBorder());
		catalogScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		catalogScrollPane.getVerticalScrollBar().setUnitIncrement(16);
		catalogPanel.add(catalogScrollPane, BorderLayout.CENTER);

		searchField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent event) {
				searchChanged();
			}

			@Override
			public void removeUpdate(DocumentEvent event) {
				searchChanged();
			}

			@Override
			public void changedUpdate(DocumentEvent event) {
				searchChanged();
			}
		});
		return catalogPanel;
	}

	private void searchChanged() {
		invalidateCatalogResults();
		refreshCatalogResults();
		resetCatalogScrollPosition();
	}

	private void resetCatalogScrollPosition() {
		SwingUtilities.invokeLater(() -> catalogScrollPane.getViewport().setViewPosition(new Point(0, 0)));
	}

	/**
	 * Forces the next refresh to rebuild rows even when other cached inputs are
	 * unchanged.
	 */
	private void invalidateCatalogResults() {
		lastRenderedQuery = null;
	}

	/**
	 * Rebuilds catalog rows only when the query, purchases, or affordability
	 * changes.
	 */
	private void refreshCatalogResults() {
		if (!catalogVisible) {
			return;
		}

		String query = searchField.getText().trim();
		List<TimeScapeItem> matchingItems = itemCatalog.search(query);
		Set<Integer> affordableItems = new HashSet<>();
		for (TimeScapeItem item : matchingItems) {
			if (item.getCost() <= remainingMillis / 1_000L) {
				affordableItems.add(item.getCanonicalId());
			}
		}
		if (query.equals(lastRenderedQuery)
				&& purchasedItems.equals(lastRenderedPurchases)
				&& affordableItems.equals(lastRenderedAffordableItems)) {
			return;
		}

		resultsPanel.removeAll();
		if (query.isEmpty()) {
			JLabel prompt = new JLabel("Search for an item", SwingConstants.CENTER);
			prompt.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			prompt.setAlignmentX(CENTER_ALIGNMENT);
			resultsPanel.add(Box.createVerticalStrut(12));
			resultsPanel.add(prompt);
		} else {
			for (TimeScapeItem item : matchingItems) {
				resultsPanel.add(createItemRow(item));
				resultsPanel.add(Box.createVerticalStrut(4));
			}
			if (resultsPanel.getComponentCount() == 0) {
				JLabel noResults = new JLabel("No matching items", SwingConstants.CENTER);
				noResults.setAlignmentX(CENTER_ALIGNMENT);
				resultsPanel.add(noResults);
			}
		}

		lastRenderedQuery = query;
		lastRenderedPurchases = new HashSet<>(purchasedItems);
		lastRenderedAffordableItems = affordableItems;
		resultsPanel.revalidate();
		resultsPanel.repaint();
	}

	private JPanel createItemRow(TimeScapeItem item) {
		boolean purchased = purchasedItems.contains(item.getCanonicalId());
		long costMillis = item.getCost() > Long.MAX_VALUE / 1_000L
				? Long.MAX_VALUE
				: item.getCost() * 1_000L;
		boolean affordable = remainingMillis >= costMillis;
		JPanel row = new JPanel(new BorderLayout(8, 0)) {
			@Override
			public Dimension getMaximumSize() {
				return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
			}
		};
		row.setBackground(purchased ? PURCHASED_BACKGROUND : ColorScheme.DARKER_GRAY_COLOR);
		row.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));
		row.setMinimumSize(new Dimension(0, 0));

		JLabel imageLabel = new JLabel();
		imageLabel.setPreferredSize(new Dimension(36, 36));
		itemManager.getImage(item.getCanonicalId()).addTo(imageLabel);
		row.add(imageLabel, BorderLayout.WEST);

		JTextArea nameLabel = new JTextArea(item.getName());
		nameLabel.setFont(FontManager.getRunescapeBoldFont());
		nameLabel.setEditable(false);
		nameLabel.setFocusable(false);
		nameLabel.setLineWrap(true);
		nameLabel.setWrapStyleWord(true);
		nameLabel.setOpaque(false);
		nameLabel.setBorder(null);
		nameLabel.setMinimumSize(new Dimension(0, 0));
		nameLabel.setToolTipText(item.getExamine());
		row.add(nameLabel, BorderLayout.CENTER);

		JPanel purchasePanel = new JPanel();
		purchasePanel.setOpaque(false);
		purchasePanel.setLayout(new BoxLayout(purchasePanel, BoxLayout.Y_AXIS));
		JButton purchaseButton = new JButton(purchased ? createCheckIcon() : createBuyIcon());
		purchaseButton.setToolTipText(purchased ? "Purchased" : "Buy " + item.getName());
		purchaseButton.setEnabled(!purchased && affordable);
		purchaseButton.setAlignmentX(CENTER_ALIGNMENT);
		purchaseButton.setPreferredSize(new Dimension(30, 26));
		purchaseButton.addActionListener(event -> purchaseItem.accept(item.getCanonicalId()));
		purchasePanel.add(purchaseButton);

		JLabel priceLabel = new JLabel(TimeScapeOverlay.formatTime(costMillis), SwingConstants.CENTER);
		priceLabel.setFont(FontManager.getRunescapeSmallFont());
		priceLabel.setForeground(purchased
				? ColorScheme.PROGRESS_COMPLETE_COLOR
				: affordable ? ColorScheme.LIGHT_GRAY_COLOR : ColorScheme.PROGRESS_ERROR_COLOR);
		priceLabel.setAlignmentX(CENTER_ALIGNMENT);
		purchasePanel.add(priceLabel);
		row.add(purchasePanel, BorderLayout.EAST);
		return row;
	}

	private static ImageIcon createBuyIcon() {
		BufferedImage image = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setColor(Color.WHITE);
		graphics.drawLine(2, 3, 4, 3);
		graphics.drawLine(4, 3, 5, 9);
		graphics.drawRect(5, 5, 7, 4);
		graphics.fillOval(5, 11, 2, 2);
		graphics.fillOval(10, 11, 2, 2);
		graphics.dispose();
		return new ImageIcon(image);
	}

	private static ImageIcon createCheckIcon() {
		BufferedImage image = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.setColor(ColorScheme.PROGRESS_COMPLETE_COLOR);
		graphics.drawLine(2, 7, 6, 11);
		graphics.drawLine(6, 11, 12, 3);
		graphics.dispose();
		return new ImageIcon(image);
	}

	/**
	 * Applies a plugin-state snapshot and selects the corresponding sidebar view.
	 */
	public void update(
			boolean loggedIn,
			TimeScapeMode mode,
			TimeScapeStatus status,
			long remainingMillis,
			Set<Integer> purchasedItems) {
		this.remainingMillis = remainingMillis;
		this.purchasedItems = purchasedItems;
		if (!loggedIn && status == TimeScapeStatus.UNINITIALIZED) {
			catalogVisible = false;
			cardLayout.show(content, LOGGED_OUT_VIEW);
			return;
		}

		if (status == TimeScapeStatus.UNINITIALIZED) {
			catalogVisible = false;
			cardLayout.show(content, ONBOARDING_VIEW);
			return;
		}

		cardLayout.show(content, catalogVisible ? CATALOG_VIEW : TIMER_VIEW);
		modeLabel.setText(mode.getDisplayName());
		timeLabel.setText(TimeScapeOverlay.formatTime(remainingMillis));
		timeLabel.setForeground(status == TimeScapeStatus.EXPIRED ? new Color(220, 70, 70) : Color.WHITE);
		refreshCatalogResults();
	}

	private static final class ViewportWidthPanel extends JPanel implements Scrollable {
		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
			return Math.max(16, visibleRect.height - 16);
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
	}
}