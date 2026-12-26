package com.falchus.lib.minecraft.spigot.player.elements.impl;

import java.util.function.Supplier;

import org.bukkit.entity.Player;

import com.falchus.lib.minecraft.spigot.player.elements.PlayerElement;
import com.falchus.lib.minecraft.spigot.utils.PlayerUtils;

import lombok.NonNull;

public class Nametag extends PlayerElement {
	
	private Supplier<String> prefixSupplier;
	private Supplier<String> suffixSupplier;
	private Supplier<String> tablistPrefixSupplier;
	private Supplier<String> tablistSuffixSupplier;
	private Supplier<Integer> sortSupplier;
	
	private Nametag(@NonNull Player player) {
		super(player, true);
	}

	public void send(@NonNull Supplier<String> prefix, @NonNull Supplier<String> suffix, Supplier<String> tablistPrefix, Supplier<String> tablistSuffix, @NonNull Supplier<Integer> sort) {
		prefixSupplier = prefix;
		suffixSupplier = suffix;
		tablistPrefixSupplier = tablistPrefix;
		tablistSuffixSupplier = tablistSuffix;
		sortSupplier = sort;
		
		updateRunnable = () -> {
			String newPrefix = prefixSupplier.get();
			String newSuffix = suffixSupplier.get();
			int newSort = sortSupplier.get();
			
	        PlayerUtils.sendNametag(player, newPrefix, newSuffix, newSort);
	        
	        if (tablistPrefixSupplier != null || tablistSuffixSupplier != null) {
	        	newPrefix = tablistPrefixSupplier != null ? tablistPrefixSupplier.get() : newPrefix;
	        	newSuffix = tablistSuffixSupplier != null ? tablistSuffixSupplier.get() : newSuffix;
	        	player.setPlayerListName(newPrefix + player.getName() + newSuffix);
	        }
		};
		update();
	}
	
	public void sendUpdating(long intervalTicks, @NonNull Supplier<String> prefix, Supplier<String> suffix, Supplier<String> tablistPrefix, Supplier<String> tablistSuffix, @NonNull Supplier<Integer> sort) {
		super.sendUpdating(intervalTicks, () ->
			send(
				prefix,
				suffix,
				tablistPrefix,
				tablistSuffix,
				sort
			)
		);
	}
	
	public void remove() {
		super.remove();
		
		PlayerUtils.removeNametag(player);
	}
	
	public void setPrefix(String prefix) {
		send(
			() -> prefix,
			suffixSupplier,
			tablistPrefixSupplier,
			tablistSuffixSupplier,
			sortSupplier
		);
	}
	
	public void setSuffix(String suffix) {
		send(
			prefixSupplier,
			() -> suffix,
			tablistPrefixSupplier,
			tablistSuffixSupplier,
			sortSupplier
		);
	}
	
	public void setTablistPrefix(String tablistPrefix) {
		send(
			prefixSupplier,
			suffixSupplier,
			() -> tablistPrefix,
			tablistSuffixSupplier,
			sortSupplier
		);
	}

	public void setTablistSuffix(String tablistSuffix) {
		send(
			prefixSupplier,
			suffixSupplier,
			tablistPrefixSupplier,
			() -> tablistSuffix,
			sortSupplier
		);
	}
	
	public void setSort(int sort) {
		send(
			prefixSupplier,
			suffixSupplier,
			tablistPrefixSupplier,
			tablistSuffixSupplier,
			() -> sort
		);
	}
}