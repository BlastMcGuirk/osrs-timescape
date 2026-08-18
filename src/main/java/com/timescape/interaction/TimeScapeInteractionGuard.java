package com.timescape.interaction;

import net.runelite.api.MenuAction;
import net.runelite.api.gameval.InterfaceID;

/**
 * Decides which menu actions remain available when TimeScape restricts
 * gameplay.
 */
public final class TimeScapeInteractionGuard {
	private TimeScapeInteractionGuard() {
	}

	/**
	 * Allows client controls and logout while blocking gameplay after time expires.
	 */
	public static boolean shouldBlock(MenuAction action, int componentId) {
		return action != MenuAction.CANCEL
				&& !isRuneLiteAction(action)
				&& !isLogoutComponent(componentId);
	}

	/**
	 * Allows locked items to be picked up or discarded, but not equipped, sold, or
	 * used.
	 */
	public static boolean shouldBlockLockedItem(MenuAction action, String option) {
		if (action == MenuAction.CANCEL || isRuneLiteAction(action)) {
			return false;
		}

		return !"take".equalsIgnoreCase(option) && !"drop".equalsIgnoreCase(option);
	}

	private static boolean isRuneLiteAction(MenuAction action) {
		switch (action) {
			case RUNELITE_WIDGET:
			case RUNELITE_HIGH_PRIORITY:
			case RUNELITE:
			case RUNELITE_OVERLAY:
			case RUNELITE_OVERLAY_CONFIG:
			case RUNELITE_PLAYER:
			case RUNELITE_INFOBOX:
			case RUNELITE_LOW_PRIORITY:
				return true;
			default:
				return false;
		}
	}

	private static boolean isLogoutComponent(int componentId) {
		return componentId >>> 16 == InterfaceID.LOGOUT
				|| componentId == InterfaceID.ToplevelOsm.LOGOUT_CONTAINER;
	}
}