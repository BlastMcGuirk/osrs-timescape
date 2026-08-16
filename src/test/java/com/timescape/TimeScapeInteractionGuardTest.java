package com.timescape;

import net.runelite.api.MenuAction;
import net.runelite.api.gameval.InterfaceID;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TimeScapeInteractionGuardTest
{
	@Test
	public void blocksGameplayActions()
	{
		assertTrue(TimeScapeInteractionGuard.shouldBlock(MenuAction.WALK, 0));
		assertTrue(TimeScapeInteractionGuard.shouldBlock(MenuAction.NPC_FIRST_OPTION, 0));
		assertTrue(TimeScapeInteractionGuard.shouldBlock(MenuAction.GAME_OBJECT_FIRST_OPTION, 0));
		assertTrue(TimeScapeInteractionGuard.shouldBlock(MenuAction.GROUND_ITEM_FIRST_OPTION, 0));
		assertTrue(TimeScapeInteractionGuard.shouldBlock(MenuAction.WIDGET_FIRST_OPTION, 0));
		assertTrue(TimeScapeInteractionGuard.shouldBlock(MenuAction.WIDGET_TARGET, 0));
	}

	@Test
	public void allowsClientControlsAndLogout()
	{
		assertFalse(TimeScapeInteractionGuard.shouldBlock(MenuAction.CANCEL, 0));
		assertFalse(TimeScapeInteractionGuard.shouldBlock(MenuAction.RUNELITE, 0));
		assertFalse(TimeScapeInteractionGuard.shouldBlock(MenuAction.RUNELITE_WIDGET, 0));
		assertFalse(TimeScapeInteractionGuard.shouldBlock(MenuAction.RUNELITE_OVERLAY, 0));
		assertFalse(TimeScapeInteractionGuard.shouldBlock(MenuAction.CC_OP, InterfaceID.Logout.LOGOUT));
		assertFalse(TimeScapeInteractionGuard.shouldBlock(MenuAction.CC_OP, InterfaceID.ToplevelOsm.LOGOUT_CONTAINER));
	}
}