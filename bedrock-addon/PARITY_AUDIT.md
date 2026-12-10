# Java ↔ Bedrock parity audit

Karşılaştırma doğrudan `src/main/java/com/example/minecraftmod` ve `src/client/java` ağacına göre yapıldı.

## Bu sürümde taşınanlar

- `GhastRules` + `GhastShootFireballGoalMixin`: Overworld Ghast doğumu, Nether doğum engeli, No-Mob filtresi.
- `LavaFireRules` + `LargeFireballLavaMixin`: ateş topu patlama iptali, hasar/yanma ve uygun koşulda lav.
- `OxygenRules` + `ServerPlayerOxygenMixin`: Y=190/200/210 oksijen eşikleri ve deri kask koruması.
- `EndCompletionRules` + `ServerPlayerEndTeleportMixin`: End çıkış portalından dönüşte aşama kaydı.
- `PerformanceRules` + `ServerLevelEntityLimitMixin`: yalnızca End'de Enderman sınırı.
- `DeathMessageRules` + `DeathScreenMixin`: Bedrock'ta hasar kategorili ölüm raporu, süre, `ÖLDÜN!` başlığı ve yeniden doğuş tekrarı.
- `HardModeHudMixin`: Bedrock aksiyon çubuğunda `[1.5x HARD]` / `[2x HARD]`.
- `AnimalAttackRules`: Bedrock'ta hayvanların oyuncuya yakın mesafede saldırması.
- `TaxRules`: Bedrock'ta su altında zamanlı su vergisi hasarı.
- `SkeletonLeaderRules`: Hardcore Overworld'de lider/guard etiketleri, güçlendirmeler ve formasyon düzeltmesi.
- `PlayerRules`: sprint cezası, düşüşte ek hasar/hızlanma ve sürekli ateş hasarı.
- `TaxRules`: su altında ekipman/envanter dayanıklılığı aşınması ve deri kask azaltması.
- `DirtRules` / `StoneRules`: kürek-kir kilometre taşı ve taş/deepslate kazma dayanıklılık cezası.
- `VillagerCombatMixin`: görüş alanı saldırısı ve köylü cinayeti tanık golem tepkisi.
- `WitherRules`: güçlendirme, son faz endermite dalgası ve ek ender inci ganimeti.
- `SnowRules` / `SnowGolemSnowballMixin`: yüksek irtifa hardcore savunması ve kar topu hasarı.
- `FishingRules` / `UnderwaterGoldenAppleMixin`: oltanın tehlikeli davranışı ve su altı büyülü altın elma etkileri.
- `UndeadFireMixin` / `SkeletonArrowRules`: undead ateş bağışıklığı ve iskelet ok hasar sınırı.

## Bu sürümde hâlâ birebir olmayanlar

- Java istemci `DeathScreen` düğmeleri ve native ekran çizimi: Bedrock Script API ile değiştirilemiyor; başlık/rapor eşdeğeri kullanılıyor.
- `AdvancementRules`: Bedrock'ta Java advancement ağacını üretip ilerletmek için eşdeğer public API yok.
- `EndPortalRitualRules`, `EndTermsRules`, `TestBookRules`: özel GUI/kitap/portal ritüeli ayrı Bedrock UI portu gerektiriyor.
- `Dragon`, `Piglin`, `Spear`, Enderman blok taşıma, su/lav chunk taraması, özel End ritüeli/kitabı ve Java advancement GUI'si: Bedrock public Script API ile birebir tamamlanmış port değil.
- Villager/Wither/Snow/Fishing davranışları burada oynanabilir script eşdeğeri olarak uygulanmıştır; Java'nın özel projectile/AI/mixin iç davranışları birebir değildir.

Bu liste eksik kalan Java sınıflarını saklamamak için pakete dahil edildi; yeni sürümlerde her madde ayrı test edilerek kapatılmalı.
