package com.babalegends.domain;

import com.babalegends.entity.enums.VoteCategory;
import com.babalegends.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static com.babalegends.entity.enums.VoteCategory.DEFENDING;
import static com.babalegends.entity.enums.VoteCategory.DRIBBLING;
import static com.babalegends.entity.enums.VoteCategory.OVERALL;
import static com.babalegends.entity.enums.VoteCategory.PACE;
import static com.babalegends.entity.enums.VoteCategory.PASSING;
import static com.babalegends.entity.enums.VoteCategory.PHYSICALITY;
import static com.babalegends.entity.enums.VoteCategory.SHOOTING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CardRedistributorTest {

    private final CardRedistributor redistributor = new CardRedistributor();

    private static Map<VoteCategory, Integer> card(int pace, int shooting, int passing,
                                                   int dribbling, int defending, int physicality) {
        Map<VoteCategory, Integer> map = new EnumMap<>(VoteCategory.class);
        map.put(PACE, pace);
        map.put(SHOOTING, shooting);
        map.put(PASSING, passing);
        map.put(DRIBBLING, dribbling);
        map.put(DEFENDING, defending);
        map.put(PHYSICALITY, physicality);
        return map;
    }

    private static int computedOverall(Map<VoteCategory, Integer> card) {
        double avg = CardEvolutionCalculator.ATTRIBUTES.stream()
                .mapToInt(card::get)
                .average()
                .orElse(0);
        return (int) Math.round(avg);
    }

    @Test
    void uniformCardMovesAllAttributesToTargetOverall() {
        var current = card(50, 50, 50, 50, 50, 50);

        var updated = redistributor.redistributeByOverall(current, 75);

        for (VoteCategory category : VoteCategory.values()) {
            assertThat(updated.get(category)).isEqualTo(75);
        }
    }

    @Test
    void asymmetricCardCompensatesUpperClampViaWaterFilling() {
        // Initial average = 390 / 6 = 65. Naive +20 shift + clamp at 99 gives sum 487 (overall 81).
        // Water-filling redistributes the clamped overflow to the unclamped attributes so sum = 510 (overall 85).
        var current = card(90, 85, 50, 85, 30, 50);

        var updated = redistributor.redistributeByOverall(current, 85);

        assertThat(updated.get(PACE)).isEqualTo(99);
        assertThat(updated.get(SHOOTING)).isEqualTo(99);
        assertThat(updated.get(DRIBBLING)).isEqualTo(99);
        assertThat(updated.get(PASSING)).isBetween(0, 99);
        assertThat(updated.get(DEFENDING)).isBetween(0, 99);
        assertThat(updated.get(PHYSICALITY)).isBetween(0, 99);
        assertThat(updated.get(OVERALL)).isEqualTo(85);
        assertThat(computedOverall(updated)).isEqualTo(85);
    }

    @Test
    void asymmetricCardCompensatesLowerClampViaWaterFilling() {
        var current = card(10, 15, 50, 50, 50, 65);

        var updated = redistributor.redistributeByOverall(current, 15);

        assertThat(updated.get(PACE)).isEqualTo(0);
        assertThat(updated.get(SHOOTING)).isEqualTo(0);
        for (VoteCategory attribute : CardEvolutionCalculator.ATTRIBUTES) {
            assertThat(updated.get(attribute)).isBetween(0, 99);
        }
        assertThat(updated.get(OVERALL)).isEqualTo(15);
        assertThat(computedOverall(updated)).isEqualTo(15);
    }

    @Test
    void halfIntegerShiftRoundsToExactTargetOverall() {
        // Sum = 303, targetOverall = 60 -> targetSum = 360 -> delta = +9.5 across all 6.
        // Naive Math.round on each +0.5 would give sum = 363 -> overall 61 instead of 60.
        var current = card(50, 50, 50, 51, 51, 51);

        var updated = redistributor.redistributeByOverall(current, 60);

        assertThat(updated.get(OVERALL)).isEqualTo(60);
        assertThat(computedOverall(updated)).isEqualTo(60);
    }

    @Test
    void partialAttributesUpdateOnlySpecifiedOnesAndRecalculateOverall() {
        var current = card(50, 50, 50, 50, 50, 50);

        var updated = redistributor.applyPartialAttributes(current, Map.of(PACE, 80, SHOOTING, 74));

        assertThat(updated.get(PACE)).isEqualTo(80);
        assertThat(updated.get(SHOOTING)).isEqualTo(74);
        assertThat(updated.get(PASSING)).isEqualTo(50);
        assertThat(updated.get(DRIBBLING)).isEqualTo(50);
        assertThat(updated.get(DEFENDING)).isEqualTo(50);
        assertThat(updated.get(PHYSICALITY)).isEqualTo(50);
        // (80 + 74 + 200) / 6 = 354 / 6 = 59
        assertThat(updated.get(OVERALL)).isEqualTo(59);
    }

    @Test
    void partialAttributesRejectOverallKey() {
        var current = card(50, 50, 50, 50, 50, 50);

        assertThatThrownBy(() -> redistributor.applyPartialAttributes(current, Map.of(OVERALL, 80)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void boundariesAcceptZeroAndNinetyNineAndRejectOutOfRange() {
        var current = card(50, 50, 50, 50, 50, 50);

        var minOverall = redistributor.redistributeByOverall(current, 0);
        var maxOverall = redistributor.redistributeByOverall(current, 99);
        assertThat(minOverall.get(OVERALL)).isZero();
        assertThat(maxOverall.get(OVERALL)).isEqualTo(99);

        var partial = redistributor.applyPartialAttributes(current, Map.of(PACE, 0, SHOOTING, 99));
        assertThat(partial.get(PACE)).isZero();
        assertThat(partial.get(SHOOTING)).isEqualTo(99);

        assertThatThrownBy(() -> redistributor.redistributeByOverall(current, -1))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Value must be between 0 and 99");
        assertThatThrownBy(() -> redistributor.redistributeByOverall(current, 100))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Value must be between 0 and 99");
        assertThatThrownBy(() -> redistributor.applyPartialAttributes(current, Map.of(PACE, -1)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Value must be between 0 and 99");
        assertThatThrownBy(() -> redistributor.applyPartialAttributes(current, Map.of(PACE, 100)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Value must be between 0 and 99");
    }
}
