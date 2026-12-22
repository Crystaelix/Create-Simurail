package com.crystaelix.simurail.api.bogey.menu;

import java.util.List;

import net.minecraft.network.chat.Component;

public abstract sealed class BogeyCategory<T extends BogeyMenuItem> extends BogeyMenuItem permits BogeyParentCategory, BogeyEntryCategory {

	private List<T> children;

	public BogeyCategory(Component displayName, List<T> children) {
		super(displayName);
		this.children = children.stream().distinct().toList();
	}

	public List<T> children() {
		return children;
	}

	public List<T> children(boolean inverted) {
		return inverted ? children().stream().filter(BogeyMenuItem::containsInvertible).toList() : children();
	}

	public boolean isDynamic() {
		return false;
	}

	@Override
	public boolean containsInvertible() {
		return children().stream().anyMatch(BogeyMenuItem::containsInvertible);
	}
}
