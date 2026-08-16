package com.timescape;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.runelite.client.ui.PluginPanel;

final class TimeScapePanel extends PluginPanel
{
	private static final String ONBOARDING_VIEW = "onboarding";
	private static final String TIMER_VIEW = "timer";

	private final CardLayout cardLayout = new CardLayout();
	private final JPanel content = new JPanel(cardLayout);
	private final JLabel modeLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel timeLabel = new JLabel("00:00:00", SwingConstants.CENTER);

	TimeScapePanel(Consumer<TimeScapeMode> selectMode, Runnable resetAccount)
	{
		setLayout(new BorderLayout(0, 12));
		setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

		JLabel title = new JLabel("TimeScape", SwingConstants.CENTER);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		add(title, BorderLayout.NORTH);

		content.add(createOnboardingPanel(selectMode), ONBOARDING_VIEW);
		content.add(createTimerPanel(resetAccount), TIMER_VIEW);
		add(content, BorderLayout.CENTER);
	}

	private JPanel createOnboardingPanel(Consumer<TimeScapeMode> selectMode)
	{
		JPanel onboardingPanel = new JPanel(new BorderLayout(0, 12));
		onboardingPanel.add(new JLabel("Choose your mode", SwingConstants.CENTER), BorderLayout.NORTH);

		JPanel choices = new JPanel(new GridLayout(0, 1, 0, 8));
		for (TimeScapeMode mode : TimeScapeMode.values())
		{
			JButton button = new JButton(String.format(
				"<html><b>%s</b><br>%s starting time</html>",
				mode.getDisplayName(),
				TimeScapeOverlay.formatTime(mode.getStartingMillis())));
			button.addActionListener(event -> selectMode.accept(mode));
			choices.add(button);
		}
		onboardingPanel.add(choices, BorderLayout.CENTER);
		return onboardingPanel;
	}

	private JPanel createTimerPanel(Runnable resetAccount)
	{
		JPanel timerPanel = new JPanel(new BorderLayout(0, 10));
		JPanel labels = new JPanel(new GridLayout(0, 1, 0, 4));
		modeLabel.setFont(modeLabel.getFont().deriveFont(Font.BOLD, 16f));
		labels.add(modeLabel);
		labels.add(statusLabel);

		timeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
		labels.add(timeLabel);
		timerPanel.add(labels, BorderLayout.NORTH);

		JButton resetButton = new JButton("Reset account");
		resetButton.addActionListener(event ->
		{
			int result = JOptionPane.showConfirmDialog(
				this,
				"This permanently resets your TimeScape mode and progress. Continue?",
				"Reset TimeScape account",
				JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);
			if (result == JOptionPane.YES_OPTION)
			{
				resetAccount.run();
			}
		});
		timerPanel.add(resetButton, BorderLayout.SOUTH);
		return timerPanel;
	}

	void update(TimeScapeMode mode, TimeScapeStatus status, long remainingMillis)
	{
		if (status == TimeScapeStatus.UNINITIALIZED)
		{
			cardLayout.show(content, ONBOARDING_VIEW);
			return;
		}

		cardLayout.show(content, TIMER_VIEW);
		modeLabel.setText(mode.getDisplayName());
		statusLabel.setText(status == TimeScapeStatus.EXPIRED ? "Expired" : "Active");
		timeLabel.setText(TimeScapeOverlay.formatTime(remainingMillis));
		timeLabel.setForeground(status == TimeScapeStatus.EXPIRED ? new Color(220, 70, 70) : Color.WHITE);
	}
}