package com.timescape;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

final class TimeScapePanel extends PluginPanel {
	private static final String LOGGED_OUT_VIEW = "loggedOut";
	private static final String ONBOARDING_VIEW = "onboarding";
	private static final String TIMER_VIEW = "timer";

	private final CardLayout cardLayout = new CardLayout();
	private final JPanel content = new JPanel(cardLayout);
	private final JLabel modeLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel timeLabel = new JLabel("00:00:00", SwingConstants.CENTER);

	TimeScapePanel(Consumer<TimeScapeMode> selectMode, Runnable resetAccount) {
		setLayout(new BorderLayout(0, 12));
		setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

		JLabel title = new JLabel("TimeScape", SwingConstants.CENTER);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		add(title, BorderLayout.NORTH);

		content.add(createLoggedOutPanel(), LOGGED_OUT_VIEW);
		content.add(createOnboardingPanel(selectMode), ONBOARDING_VIEW);
		content.add(createTimerPanel(resetAccount), TIMER_VIEW);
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
		timerPanel.add(resetButton, BorderLayout.SOUTH);
		return timerPanel;
	}

	void update(boolean loggedIn, TimeScapeMode mode, TimeScapeStatus status, long remainingMillis) {
		if (!loggedIn && status == TimeScapeStatus.UNINITIALIZED) {
			cardLayout.show(content, LOGGED_OUT_VIEW);
			return;
		}

		if (status == TimeScapeStatus.UNINITIALIZED) {
			cardLayout.show(content, ONBOARDING_VIEW);
			return;
		}

		cardLayout.show(content, TIMER_VIEW);
		modeLabel.setText(mode.getDisplayName());
		timeLabel.setText(TimeScapeOverlay.formatTime(remainingMillis));
		timeLabel.setForeground(status == TimeScapeStatus.EXPIRED ? new Color(220, 70, 70) : Color.WHITE);
	}
}