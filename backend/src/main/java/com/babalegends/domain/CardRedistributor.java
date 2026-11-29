package com.babalegends.domain;

import com.babalegends.entity.enums.VoteCategory;
import com.babalegends.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Pure domain component that computes updated card attributes when a group admin
 * edits either the target overall (redistributing across the six attributes with
 * water-filling clamp compensation) or specific individual attributes.
 */
@Component
public class CardRedistributor {

    private static final List<VoteCategory> ATTRIBUTES = CardEvolutionCalculator.ATTRIBUTES;
    private static final int ATTRIBUTE_COUNT = ATTRIBUTES.size();

    public Map<VoteCategory, Integer> redistributeByOverall(Map<VoteCategory, Integer> currentAttributes,
                                                            int targetOverall) {
        validateRange(targetOverall);

        double[] initial = new double[ATTRIBUTE_COUNT];
        for (int i = 0; i < ATTRIBUTE_COUNT; i++) {
            initial[i] = currentAttributes.get(ATTRIBUTES.get(i));
        }

        double targetSum = ATTRIBUTE_COUNT * (double) targetOverall;
        double[] continuous = Arrays.copyOf(initial, ATTRIBUTE_COUNT);
        boolean[] fixed = new boolean[ATTRIBUTE_COUNT];

        for (int iter = 0; iter < ATTRIBUTE_COUNT; iter++) {
            double fixedSum = 0;
            double unfixedInitialSum = 0;
            int unfixedCount = 0;

            for (int i = 0; i < ATTRIBUTE_COUNT; i++) {
                if (fixed[i]) {
                    fixedSum += continuous[i];
                } else {
                    unfixedInitialSum += initial[i];
                    unfixedCount++;
                }
            }

            if (unfixedCount == 0) {
                break;
            }

            double delta = (targetSum - fixedSum - unfixedInitialSum) / unfixedCount;
            boolean clampedAny = false;

            for (int i = 0; i < ATTRIBUTE_COUNT; i++) {
                if (fixed[i]) {
                    continue;
                }
                double candidate = initial[i] + delta;
                if (candidate > CardEvolutionCalculator.MAX_ATTRIBUTE) {
                    continuous[i] = CardEvolutionCalculator.MAX_ATTRIBUTE;
                    fixed[i] = true;
                    clampedAny = true;
                } else if (candidate < CardEvolutionCalculator.MIN_ATTRIBUTE) {
                    continuous[i] = CardEvolutionCalculator.MIN_ATTRIBUTE;
                    fixed[i] = true;
                    clampedAny = true;
                } else {
                    continuous[i] = candidate;
                }
            }

            if (!clampedAny) {
                break;
            }
        }

        int[] rounded = new int[ATTRIBUTE_COUNT];
        int floorSum = 0;
        for (int i = 0; i < ATTRIBUTE_COUNT; i++) {
            rounded[i] = clamp((int) Math.floor(continuous[i] + 1e-9));
            floorSum += rounded[i];
        }

        int deficit = (ATTRIBUTE_COUNT * targetOverall) - floorSum;
        if (deficit > 0) {
            List<Integer> order = IntStream.range(0, ATTRIBUTE_COUNT)
                    .filter(i -> rounded[i] < CardEvolutionCalculator.MAX_ATTRIBUTE)
                    .boxed()
                    .sorted(Comparator
                            .comparingDouble((Integer i) -> continuous[i] - rounded[i]).reversed()
                            .thenComparing(Comparator.comparingDouble((Integer i) -> initial[i]).reversed())
                            .thenComparingInt(Integer::intValue))
                    .toList();

            for (int k = 0; k < Math.min(deficit, order.size()); k++) {
                rounded[order.get(k)]++;
            }
        }

        Map<VoteCategory, Integer> updated = new EnumMap<>(VoteCategory.class);
        for (int i = 0; i < ATTRIBUTE_COUNT; i++) {
            updated.put(ATTRIBUTES.get(i), rounded[i]);
        }
        updated.put(VoteCategory.OVERALL, targetOverall);
        return updated;
    }

    public Map<VoteCategory, Integer> applyPartialAttributes(Map<VoteCategory, Integer> currentAttributes,
                                                             Map<VoteCategory, Integer> updates) {
        if (updates == null || updates.isEmpty()) {
            throw new BadRequestException("At least one attribute must be provided.");
        }

        Map<VoteCategory, Integer> updated = new EnumMap<>(VoteCategory.class);
        for (VoteCategory attribute : ATTRIBUTES) {
            updated.put(attribute, currentAttributes.get(attribute));
        }

        updates.forEach((category, value) -> {
            if (!category.isAttribute()) {
                throw new BadRequestException("'" + category + "' is not an attribute; use the 'overall' field");
            }
            if (value == null) {
                throw new BadRequestException("Attribute value is required.");
            }
            validateRange(value);
            updated.put(category, value);
        });

        double mean = ATTRIBUTES.stream().mapToInt(updated::get).average().orElse(0);
        updated.put(VoteCategory.OVERALL, clamp((int) Math.round(mean)));
        return updated;
    }

    private static void validateRange(int value) {
        if (value < CardEvolutionCalculator.MIN_ATTRIBUTE || value > CardEvolutionCalculator.MAX_ATTRIBUTE) {
            throw new BadRequestException("Value must be between 0 and 99");
        }
    }

    private static int clamp(int value) {
        return Math.max(CardEvolutionCalculator.MIN_ATTRIBUTE, Math.min(CardEvolutionCalculator.MAX_ATTRIBUTE, value));
    }
}
