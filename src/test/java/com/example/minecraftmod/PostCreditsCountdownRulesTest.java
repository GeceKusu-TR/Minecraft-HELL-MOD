package com.example.minecraftmod;

import org.junit.jupiter.api.Test;

import static com.example.minecraftmod.PostCreditsCountdownRules.CancelResult.CANCELLED;
import static com.example.minecraftmod.PostCreditsCountdownRules.CancelResult.NOT_ACTIVE;
import static com.example.minecraftmod.PostCreditsCountdownRules.CancelResult.UNLOCKED;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PostCreditsCountdownRulesTest {
	@Test
	void absentOrElapsedCountdownDoesNotReportCancellation() {
		assertEquals(NOT_ACTIVE, PostCreditsCountdownRules.cancelResult(false, -1L));
		assertEquals(NOT_ACTIVE, PostCreditsCountdownRules.cancelResult(false, 0L));
	}

	@Test
	void activeCountdownCanBeCancelledThroughItsLastTick() {
		assertEquals(CANCELLED, PostCreditsCountdownRules.cancelResult(false, 1L));
	}

	@Test
	void finishedCountdownUnlocksSpectatorModeInsteadOfReportingCancellation() {
		assertEquals(UNLOCKED, PostCreditsCountdownRules.cancelResult(true, -1L));
	}
}
