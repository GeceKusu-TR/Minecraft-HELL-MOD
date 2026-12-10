import { system, world } from "@minecraft/server";

const MESSAGES = {
  "Ghast Lav Ateş Topu": [
    "Ghast'ın ateş topu patlamadı; yere lav bıraktı.",
    "Gökyüzünden gelen ateş topunu küçümsedin; lav seni ciddiye aldı.",
    "Ghast seni nişan aldı, lav da iniş noktasını hazırladı."
  ],
  "Lav": [
    "Lav seni yakmadı; kararlarını eritti.",
    "Lav yavaş görünüyordu, ölümün o kadar yavaş değildi.",
    "Nether'da güvenli zemin aradın, lav buldun."
  ],
  "Düşme": [
    "Yüksekten düştün; yer seni bekliyordu.",
    "Bir blok daha aşağı indin ve bu kez geri dönüş olmadı.",
    "Yerçekimi, kaçış planından daha ikna ediciydi."
  ],
  "Boğulma": [
    "Nefes barını izlemek yerine manzarayı izledin.",
    "Yüzeye birkaç blok kalmıştı; birkaç blok yeterli olmadı.",
    "Su sakin görünüyordu, ciğerlerin aynı fikirde değildi."
  ],
  "Patlama": [
    "Patlama başladı, plan bitti.",
    "TNT'yi kontrol ettiğini sandın; son sözü patlama söyledi.",
    "Fitili yaktın, mesafeyi unuttun."
  ],
  "Ateş": [
    "Ateşle oynadın; ateş oyunu kazandı.",
    "Sıcak bir hata yaptın.",
    "Alevleri hafife aldın; alevler bunu unutmadı."
  ],
  "End Boşluğu": [
    "Bir blok daha koyabilirdin; koymadın.",
    "End taşlarının bittiği yerde umutların da bitti.",
    "Köprü kurmayı erteledin; boşluk ertelemedi."
  ],
  "Zombi": [
    "Zombiyi hafife aldın; zombi bu yanlış bilgiyi düzeltti.",
    "Zombi seni gördü, sen de zombiyle fazla yakından tanıştın."
  ],
  "İskelet": [
    "Okların yönünü gördün; kaçış yönünü bulamadın.",
    "İskeletin nişanı senden daha hazırdı."
  ],
  "Örümcek": [
    "Örümceği küçük sandın; zehri aynı fikirde değildi.",
    "Duvarlarda yürüyen tehlikeyi biraz fazla yakından gördün."
  ],
  "Kaktüs": [
    "Kaktüs sabit duruyordu; yine de son sözü o söyledi.",
    "Dikenleri görmezden geldin, kaktüs bunu kişisel algıladı."
  ],
  "Yıldırım": [
    "Gökyüzü seni seçti; itiraz hakkı verilmedi.",
    "Yıldırım dalgası geldi ve saç modelini kalıcı yaptı."
  ],
  "Sıkışma": [
    "İki blok arasındaki planın üçüncü bir sonucu oldu.",
    "Duvarla arandaki mesafe artık sıfır."
  ],
  "Zehir": [
    "Zehir etkisini gösterdi; panzehir etkisini gösteremedi.",
    "Yeşil parçacıkları fazla ciddiye almadın."
  ],
  "Oksijensizlik": [
    "Oksijen bitti; deri kask da bu konuşmayı kurtaramadı.",
    "Yükseklerde nefes almak hâlâ ücretsiz değil."
  ],
  "Açlık": [
    "Çantanda yiyecek vardı; elin zamanında gitmedi.",
    "Açlık barı son uyarıyı verdi, sen okumadın."
  ],
  "Wither": [
    "Wither etkisi bittiğinde sen de bittin.",
    "Kafatası koleksiyonunun son parçası sendin."
  ],
  "Hayvan": [
    "Masum görünen hayvanın saldırı menzili sandığından uzundu.",
    "Çiftlik hayvanı seni besin zincirine ekledi."
  ],
  "Köylü": [
    "Köylülerin sabrı tükenmişti; senin canın da öyle.",
    "Hııııı yerine bu kez trident geldi."
  ],
  "Kar Golemi": [
    "Kar topunu hafife aldın; sonuncusu dört kalp sürdü.",
    "Yüksekte kar yağmıyordu, saldırı yağıyordu."
  ],
  "Magma": [
    "Magma bloğunu zemin sandın; zemin seni reddetti.",
    "Sıcaklık kontrolünü magma yaptı."
  ],
  "Wither Ejderha": [
    "Ejderhanın nefesi, kaçış planından hızlıydı.",
    "End'de ejderhaya bakmak serbest, hayatta kalmak değil."
  ],
  "Boşluk": [
    "Boşlukta son basamak yoktu.",
    "End'in zemini bitince hikâyen de bitti."
  ],
  "Sonic Boom": [
    "Warden seni gördü; duvarlar bile seni kurtaramadı.",
    "Sessizlik bozuldu, can barı da."
  ],
  "Örs": [
    "Örs aşağı indi; sen yukarı çıkamadın.",
    "Demir, planından daha ağır çıktı."
  ],
  "Bilinmeyen": [
    "Ne olduğunu bilmiyoruz; ama hayatta olmadığın kesin.",
    "Bir şey oldu, canın bitti ve kayıt kapandı.",
    "Ölüm sebebini araştırmak için artık biraz geç."
  ]
};

function formatTime(ticks) {
  const seconds = Math.max(0, Math.floor(ticks / 20));
  const minutes = Math.floor(seconds / 60);
  return minutes + " dakika " + (seconds % 60) + " saniye";
}

function pick(list) {
  return list[Math.floor(Math.random() * list.length)];
}

function categoryFor(event) {
  const cause = String(event?.damageSource?.cause || "");
  const source = event?.damageSource?.damagingEntity?.typeId || "";
  const projectile = event?.damageSource?.damagingProjectile;
  const projectileOwner = projectile?.getComponent?.("minecraft:projectile")?.owner?.typeId || "";

  if (source === "minecraft:ghast" || projectileOwner === "minecraft:ghast" || source === "minecraft:fireball") return "Ghast Lav Ateş Topu";
  if (source === "minecraft:zombie" || source === "minecraft:zombie_villager") return "Zombi";
  if (source === "minecraft:skeleton" || source === "minecraft:stray" || source === "minecraft:wither_skeleton") return "İskelet";
  if (source === "minecraft:spider" || source === "minecraft:cave_spider") return "Örümcek";
  if (source === "minecraft:wither") return "Wither";
  if (source === "minecraft:ender_dragon") return "Wither Ejderha";
  if (source === "minecraft:villager") return "Köylü";
  if (source === "minecraft:snow_golem") return "Kar Golemi";
  if (source === "minecraft:enderman") return "End Boşluğu";
  if (event?.damageSource?.damagingEntity?.hasTag?.("minecraftmod_animal_attacker")) return "Hayvan";

  if (cause === "contact" && event?.damageSource?.damagingEntity?.typeId === "minecraft:cactus") return "Kaktüs";
  if (cause === "lightning") return "Yıldırım";
  if (cause === "suffocation" || cause === "inWall") return "Sıkışma";
  if (cause === "magic") return "Zehir";
  if (cause === "freezing" || cause === "temperature") return "Oksijensizlik";
  if (cause === "starve") return "Açlık";
  if (cause === "magma") return "Magma";
  if (cause === "sonicBoom") return "Sonic Boom";
  if (cause === "anvil" || cause === "fallingBlock" || cause === "stalactite") return "Örs";
  if (cause === "lava") return "Lav";
  if (cause === "drowning") return "Boğulma";
  if (cause === "fall") return "Düşme";
  if (cause === "void") return "Boşluk";
  if (cause === "entityExplosion" || cause === "blockExplosion") return "Patlama";
  if (cause === "fire" || cause === "fireTick" || cause === "campfire") return "Ateş";
  return "Bilinmeyen";
}

function messageFor(event) {
  const category = categoryFor(event);
  return {
    category,
    text: pick(MESSAGES[category] || MESSAGES["Bilinmeyen"])
  };
}

function showDeathReport(player, report) {
  try {
    player.onScreenDisplay.setTitle("§cÖLDÜN!", {
      subtitle: report.text,
      fadeInDuration: 0,
      stayDuration: 100,
      fadeOutDuration: 20
    });
  } catch {
    // The native death screen can temporarily invalidate the display.
  }
  try {
    player.sendMessage("§c[HELL]§r Oyunda " + report.elapsed + " dayanabildin. " + report.text);
  } catch {
    // The player may have left before respawning.
  }
}

export function createDeathRules(subscribe, log) {
  const pending = new Map();
  const lifeStarts = new Map();

  subscribe(world.afterEvents?.entityDie, (event) => {
    try {
      const player = event.deadEntity;
      if (player.typeId !== "minecraft:player") return;
      const start = lifeStarts.get(player.id) ?? system.currentTick;
      const report = {
        category: categoryFor(event),
        text: pick(MESSAGES[categoryFor(event)] || MESSAGES["Bilinmeyen"]),
        elapsed: formatTime(system.currentTick - start)
      };
      pending.set(player.id, report);
      showDeathReport(player, report);
    } catch (error) {
      log("Death report failed: " + error);
    }
  }, "death report");

  return {
    onPlayerSpawn(event) {
      try {
        const player = event.player;
        if (event.initialSpawn) {
          lifeStarts.set(player.id, system.currentTick);
          return;
        }
        const report = pending.get(player.id);
        lifeStarts.set(player.id, system.currentTick);
        if (!report) return;
        pending.delete(player.id);
        system.runTimeout(() => showDeathReport(player, report), 5);
      } catch (error) {
        log("Death respawn report failed: " + error);
      }
    },
    onPlayerLeave(playerId) {
      pending.delete(playerId);
      lifeStarts.delete(playerId);
    }
  };
}
