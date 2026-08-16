package com.timescape;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import net.runelite.client.ui.PluginPanel;

final class TimeScapePanel extends PluginPanel
{
	private final JLabel timeLabel = new JLabel("02:00:00", SwingConstants.CENTER);

	TimeScapePanel(Runnable resetTimer)
	{
		setLayout(new BorderLayout(0, 12));
		setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

		JLabel title = new JLabel("TimeScape", SwingConstants.CENTER);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
		add(title, BorderLayout.NORTH);

		timeLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
		JPanel timerPanel = new JPanel(new BorderLayout());
		timerPanel.add(timeLabel, BorderLayout.NORTH);

		JButton resetButton = new JButton("Reset timer");
		resetButton.addActionListener(event -> resetTimer.run());
		timerPanel.add(resetButton, BorderLayout.SOUTH);
		add(timerPanel, BorderLayout.CENTER);
	}

	void updateTime(long remainingMillis)
	{
		timeLabel.setText(TimeScapeOverlay.formatTime(remainingMillis));
		timeLabel.setForeground(remainingMillis == 0L ? new Color(220, 70, 70) : Color.WHITE);
	}
}