package com.demo.junit.tripfee;

import com.demo.service.TripFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_12 - [EP, BVA, Negative] Kiem tra dau vao calculateFee (BR-FEE-01) va ma the sai (BR-FEE-03).
 * Loai: Negative / BVA.
 */
@DisplayName("TC_JU_12 - TripFeeService: kiem tra dau vao va ma the khong hop le")
class TC_JU_12_TripFeeInputValidationTest {

    private TripFeeService tripFeeService;

    @BeforeEach
    void setUp() {
        tripFeeService = new TripFeeService();
    }

    @ParameterizedTest(name = "rate = {0} phai nem IllegalArgumentException")
    @ValueSource(doubles = {0.0, -1.0, -100_000.0})
    @DisplayName("hourlyRate <= 0 phai bi tu choi")
    void nonPositiveRateThrows(double rate) {
        assertThrows(IllegalArgumentException.class, () -> tripFeeService.calculateFee(rate, 1, null));
    }

    @ParameterizedTest(name = "hours = {0} phai nem IllegalArgumentException")
    @ValueSource(ints = {0, -1, 73})
    @DisplayName("hours ngoai [1, 72] phai bi tu choi")
    void hoursOutOfRangeThrows(int hours) {
        assertThrows(IllegalArgumentException.class, () -> tripFeeService.calculateFee(100_000, hours, null));
    }

    @ParameterizedTest(name = "hours = {0} hop le")
    @ValueSource(ints = {1, 72})
    @DisplayName("hours bien 1 va 72 hop le")
    void hoursBoundaryAccepted(int hours) {
        assertDoesNotThrow(() -> tripFeeService.calculateFee(100_000, hours, null));
    }

    @ParameterizedTest(name = "passCode = \"{0}\" phai nem IllegalArgumentException")
    @ValueSource(strings = {"XYZ", "GREEN16", "CAMPUS", "GREEN 15"})
    @DisplayName("Ma the khong thuoc GREEN15/CAMPUS25 phai bi tu choi")
    void invalidPassCodeThrows(String passCode) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> tripFeeService.calculateFee(100_000, 1, passCode));
        assertTrue(ex.getMessage().contains("không hợp lệ"), "Thong bao: " + ex.getMessage());
    }
}