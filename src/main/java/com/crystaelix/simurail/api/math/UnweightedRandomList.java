package com.crystaelix.simurail.api.math;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public class UnweightedRandomList<T> implements RandomList<T> {

	private static final UnweightedRandomList<?> EMPTY = new UnweightedRandomList<>(List.of());

	private final List<T> items;

	private UnweightedRandomList(List<T> items) {
		this.items = items;
	}

	public static <T> UnweightedRandomList<T> of() {
		return (UnweightedRandomList<T>)EMPTY;
	}

	public static <T> UnweightedRandomList<T> of(T item) {
		return new UnweightedRandomList<>(List.of(item));
	}

	public static <T> UnweightedRandomList<T> of(T... items) {
		return new UnweightedRandomList<>(List.of(items));
	}

	public static <T> UnweightedRandomList<T> of(List<T> items) {
		return new UnweightedRandomList<>(List.copyOf(items));
	}

	@Override
	public List<T> getItems() {
		return items;
	}

	@Override
	public boolean isEmpty() {
		return items.isEmpty();
	}

	@Override
	public Optional<T> getRandom(RandomGenerator random) {
		return items.isEmpty() ? Optional.empty() : Optional.of(items.get(random.nextInt(items.size())));
	}
}
