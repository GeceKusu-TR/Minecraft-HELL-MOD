package com.example.minecraftmod;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DifficultyScalingRulesFuzzTest {
	@FuzzTest(maxDuration = "10s")
	void integerScalingPreservesPositiveBounds(FuzzedDataProvider input) {
		int base = input.consumeInt();
		int scenario = Math.floorMod(input.consumeInt(), 3);
		try {
			switch (scenario) {
				case 1 -> DifficultyScalingRules.activateNormalEscalation();
				case 2 -> DifficultyScalingRules.activateHardcoreEscalation();
				default -> DifficultyScalingRules.reset();
			}

			int damage = DifficultyScalingRules.more(base);
			int interval = DifficultyScalingRules.sooner(base);

			assertTrue(damage >= 1, "scaled damage must retain the minimum of one");
			assertTrue(interval >= 1, "scaled interval must retain the minimum of one");
			if (base > 0) {
				assertTrue(damage >= base, "escalation must not reduce positive damage");
				assertTrue(interval <= base, "escalation must not lengthen positive intervals");
			} else {
				assertEquals(1, damage, "non-positive damage input must clamp to one");
				assertEquals(1, interval, "non-positive interval input must clamp to one");
			}
		} finally {
			DifficultyScalingRules.reset();
		}
	}
}
