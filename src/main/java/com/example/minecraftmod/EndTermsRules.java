/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.builder.RequiredArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.ChatFormatting
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.arguments.IntegerArgument
 *  net.minecraft.commands.arguments.StringArgument
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.ClickEvent
 *  net.minecraft.network.chat.ClickEvent$RunCommand
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.chat.Style
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientboundOpenBookPacket
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.server.network.Filterable
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.item.component.CustomData
 *  net.minecraft.world.item.component.WrittenBookContent
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.block.Blocks
 */
package com.example.minecraftmod;

import com.example.minecraftmod.AdvancementRules;
import com.example.minecraftmod.CommandPermissionChecks;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.BitSet;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public final class EndTermsRules {
    private static final String[] PAGES = new String[]{"1/18 END KULLANIM\nKO\u015eULLARI\n\nEnd'e girmeden \u00f6nce\n\u015fartlar\u0131 okuman\u0131z\ngerekir.\nOkumak, anlamak\nde\u011fildir.\nAnlamamak da ret\nde\u011fildir.\nNether Y\u0131ld\u0131z\u0131 verildi.\nGeri d\u00f6n\u00fc\u015f yok.", "2/18 TANIMLAR\n\nEnd:\nGeri d\u00f6nmek\nisteyece\u011finiz yer.\n\nOyuncu:\nFazla u\u011fra\u015fan ki\u015fi.\n\nEnderman:\n\u00c7evre personeli.", "3/18 G\u0130R\u0130\u015e HAKKI\n\nNether Y\u0131ld\u0131z\u0131 teslimi\ngiri\u015f hakk\u0131 sa\u011flamaz.\nSadece ba\u015fvuruyu\na\u00e7ar.\n\n\u0130ade edilmez.\nDe\u011fi\u015ftirilmez.\nFener i\u00e7in geri\nal\u0131namaz.\n\nGe\u00e7mi\u015f olsun.", "4/18 PORTAL\nGARANT\u0130S\u0130\n\nPortal zaman\u0131nda\na\u00e7\u0131lmayabilir.\nA\u00e7\u0131k kalmayabilir.\nDo\u011fru yere\ng\u00f6t\u00fcrmeyebilir.\nMoralinizi korumas\u0131\ngaranti edilmez.\n\nPortal yakla\u015f\u0131k\n\u00e7al\u0131\u015f\u0131r.", "5/18 KAYIP E\u015eYALAR\n\nZ\u0131rh, silah, XP,\nNetherit, yiyecek,\nElitra, Shulker Kutusu\nve ya\u015fama sevinciniz\nkaybolabilir.\n\nY\u00f6netim sorumlu\nde\u011fildir.\n\nBo\u015flu\u011fa d\u00fc\u015fenler\nh\u00e2l\u00e2 d\u00fc\u015fmektedir.", "6/18 ENDERMAN\nPERSONEL\u0130\n\nEndermanlar sald\u0131rgan\nde\u011fildir.\nOnlara bakabilirsiniz.\nG\u00f6zlerinin i\u00e7ine de\nbakabilirsiniz.\nUzun uzun bile.\n\nGarip olmas\u0131 d\u0131\u015f\u0131nda\nbir yapt\u0131r\u0131m\u0131 yoktur.\nPersonel me\u015fguld\u00fcr.", "7/18 \u00c7EVRE\nD\u00dcZENLEME\n\nEnderman personeli\nbloklar\u0131 izinsiz\nkald\u0131rabilir.\n\nEvet.\nObsidiyen de dahil.", "8/18 S\u00d6K\u00dcLEN\nBLOKLAR\n\nAl\u0131nan bloklar k\u0131sa\nincelemeden sonra\nimha edilebilir.\nGeri yerle\u015ftirme\nyoktur.\n\n\"Tam alt\u0131mdaki blo\u011fu\nald\u0131.\" \u015fik\u00e2yeti h\u00e2l\u00e2\na\u00e7\u0131kt\u0131r.", "9/18 ENDERMAN\nG\u00dcVENL\u0130\u011e\u0130\n\nEski bilgiler\nge\u00e7ersizdir.\nOk art\u0131k Enderman'a\n\u00e7arpar.\n\nEnderman \u00f6ld\u00fcr\u00fcnce\nEnder incisi beklemeyin.\n\n\u015eiddet \u00e7\u00f6z\u00fcm de\u011fildir.", "10/18 TNT\nPROSED\u00dcR\u00dc\n\nAktif TNT yan\u0131nda\nEndermanlar\u0131n\ntoplanmas\u0131 normaldir.\n\nBu bir hata de\u011fildir.\nBu bir toplant\u0131d\u0131r.", "11/18 EJDERHA\n\nEnder Ejderhas\u0131\nk\u0131demli m\u00fc\u015fteri\nili\u015fkileri temsilcisidir.\n\nSizi hedefleyebilir.\n\u00dczerinize u\u00e7abilir.\nH\u00fccum edebilir.\nM\u00fc\u015fteri memnuniyeti\n\u00f6nceli\u011fimizdir.", "12/18 END KR\u0130STAL\u0130\n\nEnd Kristali k\u0131rmak\nyasak de\u011fildir.\nAncak tavsiye de\nedilmez.\n\nKristal kayb\u0131 ki\u015fisel\nalg\u0131lanmaktad\u0131r.", "13/18 \u00d6FKE\nS\u0130STEM\u0130\n\nHer k\u0131r\u0131lan kristal\nnefes sald\u0131r\u0131lar\u0131n\u0131\ns\u0131kla\u015ft\u0131rabilir.\n\n\u00c7ok fazla k\u0131r\u0131l\u0131rsa:\nNefes. Nefes. Nefes. Nefes.\n\nSistem \u00e7al\u0131\u015f\u0131yor.", "14/18 EJDERHA\nNEFES\u0130\n\nEjderha nefesi sadece\nzarar vermek i\u00e7in\nde\u011fildir.\nAyn\u0131 zamanda in\u015faat\nmalzemesidir.\nKa\u00e7\u0131\u015f\u0131n\u0131z\u0131, g\u00f6r\u00fc\u015f\u00fcn\u00fcz\u00fc\nve plan\u0131n\u0131z\u0131 kapat\u0131r.\n\n\u00dccretsizdir.", "15/18 SAVA\u015e\nG\u00dcVENL\u0130\u011e\u0130\n\nEjderha size sald\u0131rmak i\u00e7in y\u00f6n de\u011fi\u015ftirebilir.\n\nKristal k\u0131rmak sava\u015f\u0131\nkolayla\u015ft\u0131r\u0131rken ba\u015fka\nk\u0131s\u0131mlar\u0131 zorla\u015ft\u0131r\u0131r.\n\nBuna \"dinamik\nzorluk\" diyoruz.", "16/18 TEKN\u0130K\nDESTEK\n\nSorun ya\u015farsan\u0131z\nteknik deste\u011fe\nba\u015fvurabilirsiniz.\n\nHafta i\u00e7i: Kapal\u0131y\u0131z.\n\nHafta sonu: Yine kapal\u0131y\u0131z.", "17/18 SON\nH\u00dcK\u00dcMLER\n\nEnderman yap\u0131n\u0131z\u0131\ns\u00f6kebilir.\nEnder incisi vermek\nzorunda de\u011fildir.\n\nNether Y\u0131ld\u0131z\u0131 iadesi\nyoktur.", "18/18 ONAY\n\nDo\u011frudan son sayfaya\ngeldiyseniz:\nSizi tan\u0131yoruz.\n\nButona basarak t\u00fcm\nko\u015fullar\u0131 ve hen\u00fcz\nyazmad\u0131\u011f\u0131m\u0131z ko\u015fullar\u0131\nkabul edersiniz."};
    private static final int PAGE_COUNT = PAGES.length;
    private static final String[] PAGES_EN = loadEnglishPages();
    private static final String TERMS_BOOK_TAG = "minecraftmod_end_terms_book";
    private static final String TERMS_TOKEN_TAG = "minecraftmod_end_terms_token";
    private static final String TERMS_OPEN_PAGE_TAG = "minecraftmod_end_terms_open_page";
    private static final Map<UUID, TermsSession> SESSIONS = new ConcurrentHashMap<UUID, TermsSession>();
    private static final Map<UUID, PendingTermsStart> WAITING_FOR_SPACE = new ConcurrentHashMap<UUID, PendingTermsStart>();

    private EndTermsRules() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"kitap").requires(CommandPermissionChecks.GAMEMASTER)).executes(context -> EndTermsRules.startFromCommand((CommandSourceStack)context.getSource())));
        dispatcher.register((LiteralArgumentBuilder)Commands.literal((String)"minecraftmod_end_terms").then(((RequiredArgumentBuilder)Commands.argument((String)"page", (ArgumentType)IntegerArgument.integer((int)1, (int)PAGE_COUNT)).executes(context -> EndTermsRules.handlePage((CommandSourceStack)context.getSource(), IntegerArgument.getInteger((CommandContext)context, (String)"page"), ""))).then(Commands.argument((String)"token", (ArgumentType)StringArgument.word()).executes(context -> EndTermsRules.handlePage((CommandSourceStack)context.getSource(), IntegerArgument.getInteger((CommandContext)context, (String)"page"), StringArgument.getString((CommandContext)context, (String)"token"))))));
    }

    private static int startFromCommand(CommandSourceStack source) {
        Entity entity = source.getEntity();
        if (!(entity instanceof ServerPlayer)) {
            return 0;
        }
        ServerPlayer player = (ServerPlayer)entity;
        EndTermsRules.start(player, () -> EndTermsRules.openEndPortalAtPlayer(player));
        return 1;
    }

    public static void start(ServerPlayer player, Runnable onAccepted) {
        TermsSession oldSession = SESSIONS.remove(player.getUUID());
        if (oldSession != null) {
            EndTermsRules.clearTermsBook(player, oldSession.token);
        }
        WAITING_FOR_SPACE.remove(player.getUUID());
        int selectedSlot = player.getInventory().getSelectedSlot();
        ItemStack selectedStack = player.getInventory().getSelectedItem();
        if (!selectedStack.isEmpty()) {
            int freeSlot = EndTermsRules.findSafeFreeSlot(player, selectedSlot);
            if (freeSlot < 0) {
                WAITING_FOR_SPACE.put(player.getUUID(), new PendingTermsStart(System.identityHashCode(player.level().getServer()), onAccepted));
                player.sendSystemMessage(LocalizedText.component(player, "Sözleşme kitabı için envanterde boş yer açın.", "Make room in your inventory for the terms book."), false);
                return;
            }
            ItemStack preservedStack = selectedStack.copy();
            player.getInventory().setSelectedItem(ItemStack.EMPTY);
            player.getInventory().setItem(freeSlot, preservedStack);
        }
        TermsSession session = new TermsSession(selectedSlot, UUID.randomUUID().toString(), onAccepted);
        SESSIONS.put(player.getUUID(), session);
        EndTermsRules.openPage(player, 1);
    }

    public static void onDisconnect(ServerPlayer player) {
        TermsSession session = SESSIONS.remove(player.getUUID());
        if (session != null) {
            EndTermsRules.clearTermsBook(player, session.token);
        }
        WAITING_FOR_SPACE.remove(player.getUUID());
    }

    public static boolean isActive(ServerPlayer player) {
        return SESSIONS.containsKey(player.getUUID()) || EndTermsRules.isWaitingForSpace(player);
    }

    public static boolean isWaitingForSpace(ServerPlayer player) {
        PendingTermsStart pending = WAITING_FOR_SPACE.get(player.getUUID());
        return pending != null && pending.serverId == System.identityHashCode(player.level().getServer());
    }

    public static void retryIfWaitingForSpace(ServerPlayer player) {
        PendingTermsStart pending = WAITING_FOR_SPACE.get(player.getUUID());
        if (pending != null && pending.serverId == System.identityHashCode(player.level().getServer())) {
            EndTermsRules.start(player, pending.onAccepted);
        }
    }

    private static int handlePage(CommandSourceStack source, int page, String token) {
        Entity entity = source.getEntity();
        if (!(entity instanceof ServerPlayer)) {
            return 0;
        }
        ServerPlayer player = (ServerPlayer)entity;
        TermsSession session = SESSIONS.get(player.getUUID());
        if (session == null) {
            return 0;
        }
        if (!session.token.equals(token)) {
            player.sendSystemMessage(LocalizedText.component(player, "Lütfen sözleşmenin tamamını okuyunuz.", "Please read the entire agreement."), false);
            EndTermsRules.openPage(player, session.read.nextClearBit(0) + 1);
            return 0;
        }
        int expectedPage = session.read.nextClearBit(0) + 1;
        if (page != expectedPage) {
            player.sendSystemMessage(LocalizedText.component(player, "Lütfen sözleşmenin tamamını okuyunuz.", "Please read the entire agreement."), false);
            EndTermsRules.openPage(player, expectedPage);
            return 0;
        }
        if (page > 1 && !session.read.get(page - 2)) {
            player.sendSystemMessage(LocalizedText.component(player, "Lütfen sözleşmenin tamamını okuyunuz.", "Please read the entire agreement."), false);
            EndTermsRules.openPage(player, session.read.nextClearBit(0) + 1);
            return 0;
        }
        session.read.set(page - 1);
        if (page < PAGE_COUNT) {
            EndTermsRules.openPage(player, page + 1);
            return 1;
        }
        if (session.read.nextClearBit(0) < PAGE_COUNT) {
            player.sendSystemMessage(LocalizedText.component(player, "Lütfen sözleşmenin tamamını okuyunuz.", "Please read the entire agreement."), false);
            EndTermsRules.openPage(player, session.read.nextClearBit(0) + 1);
            return 0;
        }
        SESSIONS.remove(player.getUUID());
        WAITING_FOR_SPACE.remove(player.getUUID());
        EndTermsRules.clearTermsBook(player, session.token);
        AdvancementRules.grantReadAndAccepted(player);
        session.onAccepted.run();
        return 1;
    }

    private static void openPage(ServerPlayer player, int page) {
        TermsSession session = SESSIONS.get(player.getUUID());
        if (session == null) {
            return;
        }
        if (!EndTermsRules.prepareSelectedSlot(player, session)) {
            player.sendSystemMessage(LocalizedText.component(player, "Sözleşme kitabı için envanterde boş yer açın.", "Make room in your inventory for the terms book."), false);
            return;
        }
        player.getInventory().setSelectedSlot(session.selectedSlot);
        player.getInventory().setSelectedItem(EndTermsRules.bookFor(player, session.token, page));
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        player.connection.send((Packet)new ClientboundOpenBookPacket(InteractionHand.MAIN_HAND));
    }

    private static ItemStack bookFor(ServerPlayer player, String token, int openPage) {
        ItemStack book = new ItemStack((ItemLike)Items.WRITTEN_BOOK);
        ArrayList<Filterable<Component>> pages = new ArrayList<>();
        for (int i = 1; i <= PAGE_COUNT; ++i) {
            pages.add(Filterable.passThrough(EndTermsRules.pageComponent(player, i, token)));
        }
        String title = LocalizedText.isEnglish(player) ? "End Terms of Use" : "End Kullanım Koşulları";
        String author = LocalizedText.isEnglish(player) ? "End Administration" : "End Yönetimi";
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(title), author, 0, pages, true));
        CustomData.update((DataComponentType)DataComponents.CUSTOM_DATA, (ItemStack)book, tag -> {
            tag.putBoolean(TERMS_BOOK_TAG, true);
            tag.putString(TERMS_TOKEN_TAG, token);
            tag.putInt(TERMS_OPEN_PAGE_TAG, Math.max(1, Math.min(openPage, PAGE_COUNT)));
        });
        return book;
    }

    private static boolean prepareSelectedSlot(ServerPlayer player, TermsSession session) {
        ItemStack selectedStack = player.getInventory().getItem(session.selectedSlot);
        if (selectedStack.isEmpty() || EndTermsRules.isTermsBook(selectedStack, session.token)) {
            return true;
        }
        int freeSlot = EndTermsRules.findSafeFreeSlot(player, session.selectedSlot);
        if (freeSlot < 0) {
            return false;
        }
        player.getInventory().setItem(freeSlot, selectedStack.copy());
        player.getInventory().setItem(session.selectedSlot, ItemStack.EMPTY);
        return true;
    }

    private static int findSafeFreeSlot(ServerPlayer player, int selectedSlot) {
        for (int slot = 0; slot < 36; ++slot) {
            if (slot == selectedSlot || !player.getInventory().getItem(slot).isEmpty()) continue;
            return slot;
        }
        return -1;
    }

    private static Component pageComponent(ServerPlayer player, int page, String token) {
        String buttonText = LocalizedText.isEnglish(player) ? "\n[I Accept]" : "\n[Kabul Ediyorum]";
        MutableComponent button = Component.literal(buttonText).withStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GREEN).withBold(Boolean.valueOf(true)).withClickEvent((ClickEvent)new ClickEvent.RunCommand("/minecraftmod_end_terms " + page + " " + token)));
        String[] pages = LocalizedText.isEnglish(player) ? PAGES_EN : PAGES;
        return Component.literal((String)pages[page - 1]).append((Component)button);
    }

    private static String[] loadEnglishPages() {
        try (InputStream stream = EndTermsRules.class.getResourceAsStream("/minecraftmod/end_terms_en.txt")) {
            if (stream == null) {
                MinecraftMod.LOGGER.warn("English End terms resource is missing; using Turkish pages.");
                return PAGES;
            }
            String[] pages = new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\\R---PAGE---\\R", -1);
            if (pages.length != PAGE_COUNT) {
                MinecraftMod.LOGGER.warn("English End terms resource has {} pages; using Turkish pages.", pages.length);
                return PAGES;
            }
            return pages;
        } catch (IOException exception) {
            MinecraftMod.LOGGER.warn("Could not load English End terms pages; using Turkish pages.", exception);
            return PAGES;
        }
    }

    private static void clearTermsBook(ServerPlayer player, String token) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); ++slot) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!EndTermsRules.isTermsBook(stack, token)) continue;
            player.getInventory().setItem(slot, ItemStack.EMPTY);
        }
    }

    private static boolean isTermsBook(ItemStack stack, String token) {
        if (stack.isEmpty()) {
            return false;
        }
        CompoundTag probe = new CompoundTag();
        probe.putBoolean(TERMS_BOOK_TAG, true);
        if (token != null && !token.isBlank()) {
            probe.putString(TERMS_TOKEN_TAG, token);
        }
        return ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, (Object)CustomData.EMPTY)).matchedBy(probe);
    }

    private static void openEndPortalAtPlayer(ServerPlayer player) {
        ServerLevel serverLevel = player.level();
        if (!(serverLevel instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = serverLevel;
        BlockPos center = player.blockPosition();
        for (int x = -1; x <= 1; ++x) {
            for (int z = -1; z <= 1; ++z) {
                level.setBlock(center.offset(x, 0, z), Blocks.END_PORTAL.defaultBlockState(), 3);
            }
        }
        level.globalLevelEvent(1038, center, 0);
    }

    private static final class TermsSession {
        private final int selectedSlot;
        private final String token;
        private final Runnable onAccepted;
        private final BitSet read = new BitSet(PAGE_COUNT);

        private TermsSession(int selectedSlot, String token, Runnable onAccepted) {
            this.selectedSlot = selectedSlot;
            this.token = token;
            this.onAccepted = onAccepted;
        }
    }

    private record PendingTermsStart(int serverId, Runnable onAccepted) {
    }
}


