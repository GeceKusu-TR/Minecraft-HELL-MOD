# Minecraft Hell Mode — Bedrock Add-On

Bu paket, Java modunun Bedrock Edition karşılığıdır. Java modunun `.jar` dosyası Bedrock'ta çalışmadığı için ayrı bir Behavior Pack + Resource Pack + Script API paketi olarak hazırlanmıştır.

## Hedef sürüm

- Minecraft Bedrock 26.60 ve üzeri
- 26.63 hotfix ile uyumlu hedef
- `@minecraft/server` 2.11.0 stable
- Beta API veya deneysel özellik gerektirmez

Bedrock sürüm numaraları Java tarafındaki `26.4` biçiminden farklıdır. Bu nedenle Bedrock hedefi manifestlerde `1.26.60` motor sürümü olarak yazılır.

## Kurulum

1. `minecraft-hell-mode-bedrock-1.5.0.mcaddon` dosyasına çift tıklayın.
2. Dünya ayarlarında **Minecraft Hell Mode 1.5.0 - Behavior** paketini etkinleştirin ve bununla birlikte **Minecraft Hell Mode 1.5.0 - Resources** paketinin de etkinleştiğini kontrol edin. Önceki sürüm etkinse yedek aldıktan sonra eski paketi devre dışı bırakın.
3. Dünyaya girin. Deneysel özellikleri açmanız gerekmez.

## Taşınan mekanikler

- Ender Dragon yenildikten sonra çıkış portalından dönüşte normal dünyada 1, hardcore dünyada 2. aşamaya geçiş
- Overworld'de açık alanda otomatik Ghast doğumu, Nether'da Ghast doğumunun engellenmesi ve lavlı ateş topları
- Y=190, 200 ve 210'da oksijen eşiği ve Y=210 altında deri kask koruması
- Yalnızca End'de Enderman sayısı sınırı ve Enderman ganimetinin kaldırılması
- Blaze'den en az bir Blaze Rod düşmesi ve bir çubuktan bir Blaze Powder çıkması
- Envanterde çim bloğu tutulduğunda gecikmeli çim laneti
- No-Mob modu
- Gecikmeli yıldırım dalgası ve aşama bazlı rastgele yıldırım olayı
- Java `DeathMessageRules` karşılığı: hasar türüne göre rastgele ölüm raporu, oyun süresi ve `ÖLDÜN!` başlığı
- Java `HardModeHudMixin` karşılığı: End tamamlandıktan sonra `[1.5x HARD]` veya `[2x HARD]` HUD eylem çubuğu etiketi
- Hardcore Overworld'de iskelet grubu lideri/guard etkileri
- Hayvanların oyuncuya saldırması ve su vergisi hasarı
- Java `PlayerRules`: uzun sprint sonrası yavaşlama, artan düşüş hasarı/hızlanması ve yanarken ek hasar
- Java `TaxRules`: su altında zırh, el ve envanter dayanıklılığı aşınması; deri kask azaltması
- Java `DirtRules` / `StoneRules`: kürek-kir advancement karşılığı ve taş/deepslate kazmalarına ek dayanıklılık hasarı
- Java `VillagerCombatMixin`: görüş alanındaki köylü saldırısı ve köylü cinayetinde tanık demir golem tepkisi
- Java `WitherRules`: güçlendirilmiş Wither, üçüncü faz endermite çağrısı ve ek ender inci ganimeti
- Java `SnowRules`: hardcore yüksek irtifa kar golemi dayanıklılığı ve kar topu hasarı
- Java `FishingRules` / `UnderwaterGoldenAppleMixin`: oltanın tehlikeli davranışı ve su altı büyülü altın elma etkileri
- Java `UndeadFireMixin` / `SkeletonArrowRules`: undead ateş bağışıklığı ve iskelet ok hasar sınırı

## Yönetim komutları

Komutları oyun içi sohbetten çalıştırabilirsiniz:

```text
/scriptevent minecraftmod:status check
/scriptevent minecraftmod:normal_complete run
/scriptevent minecraftmod:hardcore_complete run
/scriptevent minecraftmod:ultra_thunder run
/scriptevent minecraftmod:nomob toggle
```

`normal_complete` aşamayı 1'e, `hardcore_complete` aşamayı 2'ye çıkarır. `nomob` komutu komutu kullanan oyuncu için düşman spawnlarını açıp kapatır.

## Java sürümüyle farklar

Bedrock ghastları oyunun yerleşik hareket ve hedef alma davranışlarını kullanır. Lav yalnızca boş bir komşu blokta ve `mobGriefing` açıkken oluşur. Yüksek irtifa oksijensizliği, Bedrock'un boğulma hasar türünü ve aksiyon çubuğunu kullanır. Java'nın istemci tarafındaki ölüm ekranı düğmeleri ve native ekran arka planı Bedrock Script API ile değiştirilemez; bunun yerine ölüm anında ve yeniden doğuşta aynı ölüm raporu başlık olarak gösterilir. Dünya üretimi sırasında tüm yüklü chunk'ları tarayan su/lav mixin'leri, özel End ritüeli/kitabı, gerçek Java advancement GUI'si, Enderman'ın blok taşıma davranışı ve bazı Dragon/Piglin/Fishing/Spear mixin'leri Bedrock public API ile birebir eşdeğer değildir; bunlar `PARITY_AUDIT.md` içinde açıkça listelenmiştir.
