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

		return !isAllowedLockedItemOption(option, true);
	}

	/** Returns whether an inventory option should be removed for a locked item. */
	public static boolean shouldHideLockedInventoryOption(MenuAction action, String option) {
		if (action == MenuAction.CANCEL || isRuneLiteAction(action)) {
			return false;
		}

		return !isAllowedLockedItemOption(option, false);
	}

	/**
	 * Returns whether a menu action is the standard interaction used to chop a
	 * tree.
	 */
	public static boolean isWoodcuttingAction(MenuAction action, String option) {
		if (!"chop down".equalsIgnoreCase(option)) {
			return false;
		}

		switch (action) {
			case GAME_OBJECT_FIRST_OPTION:
			case GAME_OBJECT_SECOND_OPTION:
			case GAME_OBJECT_THIRD_OPTION:
			case GAME_OBJECT_FOURTH_OPTION:
			case GAME_OBJECT_FIFTH_OPTION:
				return true;
			default:
				return false;
		}
	}

	private static boolean isAllowedLockedItemOption(String option, boolean allowTake) {
		if (option == null) {
			return false;
		}

		return (allowTake && "take".equalsIgnoreCase(option))
				|| "drop".equalsIgnoreCase(option)
				|| "destroy".equalsIgnoreCase(option)
				|| "examine".equalsIgnoreCase(option);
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