package com.crystaelix.simurail.api.math;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

import com.google.common.collect.Lists;

import it.unimi.dsi.fastutil.objects.ObjectDoublePair;

public class WeightedRandomListd<T> implements RandomList<T> {

	private static final WeightedRandomListd<?> EMPTY = new WeightedRandomListd<>(List.of());

	private final List<ObjectDoublePair<T>> entries;
	private final double totalWeight;

	private WeightedRandomListd(List<ObjectDoublePair<T>> entries) {
		this.entries = entries;
		totalWeight = entries.stream().mapToDouble(ObjectDoublePair::secondDouble).sum();
	}

	public static <T> WeightedRandomListd<T> of() {
		return (WeightedRandomListd<T>)EMPTY;
	}

	public static <T> WeightedRandomListd<T> of(List<ObjectDoublePair<T>> entries) {
		return new WeightedRandomListd<>(entries);
	}

	@Override
	public List<T> getItems() {
		return Lists.transform(entries, ObjectDoublePair::first);
	}

	@Override
	public boolean isEmpty() {
		return entries.isEmpty();
	}

	@Override
	public Optional<T> getRandom(RandomGenerator random) {
		if(entries.isEmpty() || totalWeight == 0) {
			return Optional.empty();
		}
		double rand = random.nextDouble(totalWeight);
		double currWeight = 0;
		for(ObjectDoublePair<T> entry : entries) {
			currWeight += entry.secondDouble();
			if(rand < currWeight) {
				return Optional.of(entry.first());
			}
		}
		return Optional.of(entries.getLast().first());
	}
}
