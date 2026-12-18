package com.demo.junit.tripfee;

import com.demo.service.TripFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * TC_JU_11 - [EP, BVA, Negative] Ma the uu dai GREEN15 / CAMPUS25 (BR-FEE-03).
 * GREEN15: afterDuration >= 500.000, giam 15%, toi da 300.000.
 * CAMPUS25: giam 25%, toi da 600.000, khong co nguong.
 * Ca "GREEN15 nguong tren afterDuration" dung de phat hien Seeded Bug #1 (Fail mong doi).
 * Loai: Positive / Negative / BVA.
 */
@DisplayName("TC_JU_11 - TripFeeService: ma the uu dai GREEN15 / CAMPUS25")
class TC_JU_11_TripFeePassCodeTest {

    private TripFeeService tripFeeService;

    @BeforeEach
    void setUp() {
        tripFeeService = new TripFeeService();
    }

    static Stream<Arguments> noPassCodeCases() {
        return Stream.of(
                Arguments.of("(a) passCode null", (Object) null),
                Arguments.of("(b) passCode rong", ""),
                Arguments.of("(c) passCode toan khoang trang", "   ")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("noPassCodeCases")
    @DisplayName("Khong nhap ma the thi khong giam them")
    void noPassCodeNoExtraDiscount(String label, String passCode) {
        assertEquals(100_000.0, tripFeeService.calculateFee(100_000, 1, passCode), 0.001);
    }

    static Stream<Arguments> campus25Cases() {
        return Stream.of(
                Arguments.of("(d) CAMPUS25 1 gio: giam 25%", "CAMPUS25", 100_000.0, 1, 75_000.0),
                Arguments.of("(e) campus25 viet thuong + khoang trang", "  campus25  ", 100_000.0, 1, 75_000.0),
                Arguments.of("(f) CAMPUS25 cham tran 600.000 (BVA)", "CAMPUS25", 5_000_000.0, 8, 33_400_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("campus25Cases")
    @DisplayName("CAMPUS25 giam 25% va gioi han toi da 600.000")
    void campus25Applied(String label, String passCode, double rate, int hours, double expected) {
        assertEquals(expected, tripFeeService.calculateFee(rate, hours, passCode), 0.001);
    }

    static Stream<Arguments> green15EligibleCases() {
        return Stream.of(
                Arguments.of("(g) GREEN15, afterDuration 680.000 >= 500.000: giam 102.000", 100_000.0, 8, 578_000.0),
                Arguments.of("(h) GREEN15 cham tran 300.000 (BVA)", 1_000_000.0, 8, 6_500_000.0),
                Arguments.of("(i) GREEN15 bien duoi 500.000: afterDuration = 500.000 (dat nguong)", 500_000.0, 1, 425_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("green15EligibleCases")
    @DisplayName("GREEN15 ap dung khi afterDuration du nguong, giam 15% va toi da 300.000")
    void green15Applied(String label, double rate, int hours, double expected) {
        assertEquals(expected, tripFeeService.calculateFee(rate, hours, "GREEN15"), 0.001);
    }

    static Stream<Arguments> green15BelowThresholdCases() {
        return Stream.of(
                Arguments.of("(j) GREEN15 1 gio, subtotal 100.000 < 500.000: khong giam", 100_000.0, 1, 100_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("green15BelowThresholdCases")
    @DisplayName("GREEN15 khong ap dung khi duoi nguong")
    void green15BelowThresholdNoDiscount(String label, double rate, int hours, double expected) {
        assertEquals(expected, tripFeeService.calculateFee(rate, hours, "GREEN15"), 0.001);
    }

    /**
     * Ca phat hien Seeded Bug #1: subtotal = 520.000 (>= 500.000) nhung afterDuration = 442.000 (< 500.000).
     * Theo BR-FEE-03 phai KHONG giam them -> ket qua 442.000.
     * Code hien tai kiem tra tren subtotal nen giam them 66.300 -> 375.700 => Expected FAIL.
     */
    @Test
    @DisplayName("[BUG #1] GREEN15 phai kiem tra nguong tren afterDuration, khong phai subtotal")
    void green15ThresholdMustUseAfterDuration() {
        double fee = tripFeeService.calculateFee(65_000, 8, "GREEN15");
        assertEquals(442_000.0, fee, 0.001,
                "Theo BR-FEE-03: afterDuration = 442.000 < 500.000 nen khong duoc giam them");
    }
}