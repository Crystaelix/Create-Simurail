package com.crystaelix.simurail.api.math;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

public interface RandomList<T> {

	List<T> getItems();

	boolean isEmpty();

	Optional<T> getRandom(RandomGenerator random);
}
