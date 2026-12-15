package com.example.minecraftmod;

import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

public final class HyperthermiaEnchantmentRules {
	public static final ResourceKey<Enchantment> HEAT_PROTECTION_ENCHANTMENT =
		ResourceKey.create(Registries.ENCHANTMENT, MinecraftMod.id("isi_korumasi"));

	private HyperthermiaEnchantmentRules() {
	}

	public static ItemStack createBook(HolderLookup.Provider holders, int level) {
		ItemStack book = findEnchantment(holders)
			.map(enchantment -> EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, Math.max(1, Math.min(3, level)))))
			.orElseGet(() -> new ItemStack(Items.ENCHANTED_BOOK));
		book.set(DataComponents.ITEM_NAME, Component.translatable("enchantment.minecraftmod.isi_korumasi")
			.append(" ")
			.append(romanNumeral(Math.max(1, Math.min(3, level)))));
		book.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return book;
	}

	private static Optional<Holder<Enchantment>> findEnchantment(HolderLookup.Provider holders) {
		return holders.lookupOrThrow(Registries.ENCHANTMENT)
			.get(HEAT_PROTECTION_ENCHANTMENT)
			.map(holder -> (Holder<Enchantment>)holder);
	}

	private static String romanNumeral(int level) {
		return switch (level) {
			case 1 -> "I";
			case 2 -> "II";
			default -> "III";
		};
	}
}
