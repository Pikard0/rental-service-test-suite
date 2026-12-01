package ua.course.rental;

import net.jqwik.api.Arbitrary;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Lab 12: property-based and fuzz testing at the Service level.
 * Every property uses generated data; no production functionality is changed.
 */
class RentalServicePropertyTest {
    private final RentalService service = new RentalService(
            mock(EquipmentRepository.class),
            mock(RentalRepository.class),
            (equipment, quantity, days) -> true
    );

    /** Custom generator: valid rental scenarios with boundary values included. */
    @Provide
    Arbitrary<RentalScenario> rentalScenarios() {
        Arbitrary<Long> rates = Arbitraries.longs().between(100, 1_000_000);
        Arbitrary<Integer> quantities = Arbitraries.integers().between(1, 20);
        Arbitrary<Integer> days = Arbitraries.integers().between(1, 30);
        Arbitrary<Boolean> premium = Arbitraries.of(true, false);
        return Combinators.combine(rates, quantities, days, premium).as(RentalScenario::new);
    }

    /** Property 1: total is non-negative and follows the pricing invariant. */
    @Property(tries = 250, seed = "20261201")
    void totalIsNonNegativeAndMatchesPriceFormula(@ForAll("rentalScenarios") RentalScenario scenario) {
        long total = service.calculateTotal(scenario.dailyRate(), scenario.quantity(), scenario.days());

        assertTrue(total >= 0);
        assertEquals(scenario.dailyRate() * scenario.quantity() * scenario.days(), total);
    }

    /** Property 2: a premium customer never pays a larger late fee than a regular one. */
    @Property(tries = 250, seed = "20261202")
    void premiumLateFeeNeverExceedsRegularLateFee(@ForAll("rentalScenarios") RentalScenario scenario,
                                                  @ForAll @IntRange(min = 0, max = 36500) int overdueDays) {
        long regularFee = service.calculateLateFee(
                scenario.dailyRate(), scenario.quantity(), scenario.days(), overdueDays, false);
        long premiumFee = service.calculateLateFee(
                scenario.dailyRate(), scenario.quantity(), scenario.days(), overdueDays, true);

        assertTrue(regularFee >= 0);
        assertTrue(premiumFee >= 0);
        assertTrue(premiumFee <= regularFee);
    }

    /** Property 3 / personal business rule: rental limits are quantity 1..20 and days 1..30. */
    @Property(tries = 250, seed = "20261203")
    void personalRentalLimitsAcceptOnlyAllowedBounds(
            @ForAll @IntRange(min = -1, max = 21) int quantity,
            @ForAll @IntRange(min = -1, max = 31) int days) {
        boolean allowed = quantity >= 1 && quantity <= 20 && days >= 1 && days <= 30;

        if (allowed) {
            assertTrue(service.calculateTotal(1_000, quantity, days) > 0);
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> service.calculateTotal(1_000, quantity, days));
        }
    }

    /**
     * Fuzz target: dirty numeric input must either be handled or rejected as a business/input error;
     * it must never produce an unexpected exception or corrupt state.
     */
    @Property(tries = 300, seed = "20261204")
    void fuzzDirtyNumericInputHasNoUnexpectedCrash(
            @ForAll @IntRange(min = -2_000_000, max = 2_000_000) int dailyRate,
            @ForAll @IntRange(min = -100, max = 100) int quantity,
            @ForAll @IntRange(min = -100, max = 100) int days) {
        boolean valid = dailyRate >= 100 && dailyRate <= 1_000_000
                && quantity >= 1 && quantity <= 20
                && days >= 1 && days <= 30;

        if (valid) {
            assertTrue(service.calculateTotal(dailyRate, quantity, days) >= 0);
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> service.calculateTotal(dailyRate, quantity, days));
        }
    }

    /** Deterministic regression/boundary test for the smallest valid input. */
    @Test
    void boundaryMinimumValidRentalIsDeterministic() {
        assertEquals(100, service.calculateTotal(100, 1, 1));
    }

    record RentalScenario(long dailyRate, int quantity, int days, boolean premium) {}
}
