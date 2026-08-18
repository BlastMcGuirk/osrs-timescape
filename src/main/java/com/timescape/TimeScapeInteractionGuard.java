package com.timescape;

import net.runelite.api.MenuAction;
import net.runelite.api.gameval.InterfaceID;

final class TimeScapeInteractionGuard {
	private TimeScapeInteractionGuard() {
	}

	static boolean shouldBlock(MenuAction action, int componentId) {
		return action != MenuAction.CANCEL
				&& !isRuneLiteAction(action)
				&& !isLogoutComponent(componentId);
	}

	static boolean shouldBlockLockedItem(MenuAction action, String option) {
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