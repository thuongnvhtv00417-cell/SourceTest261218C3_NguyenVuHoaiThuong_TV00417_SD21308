package com.demo.junit.tripfee;

import com.demo.service.TripFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_JU_10 - [EP, BVA] Giam gia theo thoi luong thue (0% / 10% / 15%) va lam tron ket qua,
 * khong dung ma the. BR-FEE-02, BR-FEE-04. Loai: Positive.
 */
@DisplayName("TC_JU_10 - TripFeeService: giam gia theo thoi luong")
class TC_JU_10_TripFeeDurationTest {

    private TripFeeService tripFeeService;

    @BeforeEach
    void setUp() {
        tripFeeService = new TripFeeService();
    }

    static Stream<Arguments> durationCases() {
        return Stream.of(
                Arguments.of("(a) 1 gio, 0%", 100_000.0, 1, 100_000.0),
                Arguments.of("(b) 3 gio (bien tren nhom 0%), 0%", 100_000.0, 3, 300_000.0),
                Arguments.of("(c) 4 gio (bien duoi nhom 10%), giam 10%", 100_000.0, 4, 360_000.0),
                Arguments.of("(d) 7 gio (bien tren nhom 10%), giam 10%", 100_000.0, 7, 630_000.0),
                Arguments.of("(e) 8 gio (bien duoi nhom 15%), giam 15%", 100_000.0, 8, 680_000.0),
                Arguments.of("(f) 72 gio (bien max), giam 15%", 100_000.0, 72, 6_120_000.0),
                Arguments.of("(g) lam tron 10001 x 1 gio", 10_001.0, 1, 10_001.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("durationCases")
    @DisplayName("Phi thue sau giam gia thoi luong dung voi BR-FEE-02")
    void durationDiscountApplied(String label, double rate, int hours, double expected) {
        assertEquals(expected, tripFeeService.calculateFee(rate, hours, null), 0.001);
    }
}