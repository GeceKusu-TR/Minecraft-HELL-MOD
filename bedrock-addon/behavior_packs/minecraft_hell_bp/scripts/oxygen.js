import { EntityDamageCause, EquipmentSlot } from "@minecraft/server";
import { isSurvivalTarget } from "./ghasts.js";

const stages = [
  { minY: 210, damage: 10, label: "OKSİJEN YOK!" },
  { minY: 200, damage: 6, label: "KRİTİK OKSİJEN YETERSİZLİĞİ!" },
  { minY: 190, damage: 4, label: "OKSİJEN YETERSİZ!" }
];

export function createOxygenRules(actionBar, log) {
  const active = new Map();

  return {
    reset(playerId) {
      active.delete(playerId);
    },

    tick(tick, multiplier, players) {
      const damageInterval = Math.floor(20 / multiplier);
      for (const player of players) {
        try {
          const stage = isSurvivalTarget(player)
            ? stages.find(({ minY }) => player.location.y >= minY)
            : undefined;
          if (!stage) {
            active.delete(player.id);
            continue;
          }
          let state = active.get(player.id);
          if (state?.stage !== stage) {
            state = { stage, since: tick, notified: tick };
            active.set(player.id, state);
            actionBar(player, stage.label);
          } else if (tick - state.notified >= 40) {
            actionBar(player, stage.label);
            state.notified = tick;
          }
          if (tick - state.since < damageInterval) continue;
          state.since = tick;
          const helmet = player.getComponent("minecraft:equippable")?.getEquipment(EquipmentSlot.Head);
          if (stage.minY < 210 && helmet?.typeId === "minecraft:leather_helmet") continue;
          // Bedrock does not expose Java's custom oxygen-deprivation damage type.
          player.applyDamage(stage.damage * multiplier, { cause: EntityDamageCause.drowning });
        } catch (error) {
          log(`Oxygen tick failed: ${error}`);
        }
      }
    }
  };
}
