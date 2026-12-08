# Minecraft Hell Mode — Bedrock Add-On

Bu paket, Java modunun Bedrock Edition karşılığıdır. Java modunun `.jar` dosyası Bedrock'ta çalışmadığı için ayrı bir Behavior Pack + Resource Pack + Script API paketi olarak hazırlanmıştır.

## Hedef sürüm

- Minecraft Bedrock 26.60 ve üzeri
- 26.63 hotfix ile uyumlu hedef
- `@minecraft/server` 2.11.0 stable
- Beta API veya deneysel özellik gerektirmez

Bedrock sürüm numaraları Java tarafındaki `26.4` biçiminden farklıdır. Bu nedenle Bedrock hedefi manifestlerde `1.26.60` motor sürümü olarak yazılır.

## Kurulum

1. `minecraft-hell-mode-bedrock-1.0.0.mcaddon` dosyasına çift tıklayın.
2. Dünya ayarlarında hem **Minecraft Hell Mode - Behavior** hem de **Minecraft Hell Mode - Resources** paketini etkinleştirin.
3. Dünyaya girin. Deneysel özellikleri açmanız gerekmez.

## Taşınan mekanikler

- Hell Mode aşama sistemi ve Ender Dragon / Wither tamamlanma tetikleyicileri
- Zombi, iskelet, örümcek, creeper, blaze, ghast ve diğer düşmanlara aşama bazlı güçlendirme
- Enderman sayısı sınırı
- Oyuncu suya girdiğinde oksijen/çevre laneti
- Envanterde çim bloğu tutulduğunda gecikmeli çim laneti
- No-Mob modu
- Gecikmeli yıldırım dalgası ve aşama bazlı rastgele yıldırım olayı

## Yönetim komutları

Komutları oyun içi sohbetten çalıştırabilirsiniz:

```text
/scriptevent minecraftmod:status
/scriptevent minecraftmod:normal_complete
/scriptevent minecraftmod:hardcore_complete
/scriptevent minecraftmod:ultra_thunder
/scriptevent minecraftmod:nomob
```

`normal_complete` aşamayı 1'e, `hardcore_complete` aşamayı 2'ye çıkarır. `nomob` komutu komutu kullanan oyuncu için düşman spawnlarını açıp kapatır.

## Java sürümüyle farklar

Java tarafındaki mixin tabanlı HUD, özel ses ve bazı düşük seviye dünya kuralları Bedrock Script API'de birebir bulunmadığı için Bedrock'ta güvenli ve desteklenen eşdeğerleri kullanılmıştır. İki sürüm aynı oynanış fikrini taşır, fakat birbirinin dosyası değildir.
