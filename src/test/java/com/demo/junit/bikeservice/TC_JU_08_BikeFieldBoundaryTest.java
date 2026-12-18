package com.demo.junit.bikeservice;

import com.demo.model.Bike;
import com.demo.repository.DataStore;
import com.demo.service.BikeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC_JU_08 - [EP, BVA, Negative] Gia tri bien cho name (2-100), hourlyRate (>0, <=5.000.000),
 * batteryLevel (0-100), station (2-50). BR-BIKE-03, 04, 05, 06. Loai: Positive / Negative.
 */
@DisplayName("TC_JU_08 - BikeService: gia tri bien cua name, hourlyRate, batteryLevel, station")
class TC_JU_08_BikeFieldBoundaryTest {

    private BikeService bikeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bikeService = new BikeService();
    }

    // ---------- name: 2..100 ----------
    static Stream<Arguments> validNames() {
        return Stream.of(
                Arguments.of("(a) min 2 ky tu", "Xe"),
                Arguments.of("(b) max 100 ky tu", "X".repeat(100)),
                Arguments.of("(c) trim '  Xe Dien  '", "  Xe Dien  ")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validNames")
    @DisplayName("Ten xe hop le duoc chap nhan va trim")
    void validNameAccepted(String label, String name) {
        Bike bike = assertDoesNotThrow(() -> bikeService.create("BK-N01", name, 10000, 80, "Tram A"));
        assertEquals(name.trim(), bike.getName());
    }

    static Stream<Arguments> invalidNames() {
        return Stream.of(
                Arguments.of("(d) null", (Object) null),
                Arguments.of("(e) toan khoang trang", "   "),
                Arguments.of("(f) 1 ky tu (min-1)", "X"),
                Arguments.of("(g) 101 ky tu (max+1)", "X".repeat(101))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidNames")
    @DisplayName("Ten xe sai bien phai nem IllegalArgumentException")
    void invalidNameThrows(String label, String name) {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create("BK-N02", name, 10000, 80, "Tram A"));
    }

    // ---------- hourlyRate: >0 and <=5.000.000 ----------
    static Stream<Arguments> validRates() {
        return Stream.of(
                Arguments.of("(a) min duong 0.01", 0.01),
                Arguments.of("(b) max 5.000.000", 5_000_000.0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validRates")
    @DisplayName("Gia thue hop le duoc chap nhan")
    void validRateAccepted(String label, double rate) {
        assertDoesNotThrow(() -> bikeService.create("BK-R01", "Xe gia", rate, 80, "Tram A"));
    }

    static Stream<Arguments> invalidRates() {
        return Stream.of(
                Arguments.of("(c) = 0", 0.0),
                Arguments.of("(d) am -1", -1.0),
                Arguments.of("(e) vuot max 5.000.000.5", 5_000_000.5)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRates")
    @DisplayName("Gia thue sai bien phai nem IllegalArgumentException")
    void invalidRateThrows(String label, double rate) {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create("BK-R02", "Xe gia", rate, 80, "Tram A"));
    }

    // ---------- batteryLevel: 0..100 ----------
    static Stream<Arguments> validBattery() {
        return Stream.of(
                Arguments.of("(a) min 0 (dang sac)", 0),
                Arguments.of("(b) max 100", 100)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validBattery")
    @DisplayName("Muc pin bien hop le duoc chap nhan")
    void validBatteryAccepted(String label, int battery) {
        assertDoesNotThrow(() -> bikeService.create("BK-B01", "Xe pin", 10000, battery, "Tram A"));
    }

    static Stream<Arguments> invalidBattery() {
        return Stream.of(
                Arguments.of("(c) am -1", -1),
                Arguments.of("(d) vuot 101", 101)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBattery")
    @DisplayName("Muc pin sai bien phai nem IllegalArgumentException")
    void invalidBatteryThrows(String label, int battery) {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create("BK-B02", "Xe pin", 10000, battery, "Tram A"));
    }

    // ---------- station: 2..50 ----------
    static Stream<Arguments> validStations() {
        return Stream.of(
                Arguments.of("(a) min 2 ky tu", "Tr"),
                Arguments.of("(b) max 50 ky tu", "S".repeat(50))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validStations")
    @DisplayName("Tram do hop le duoc chap nhan")
    void validStationAccepted(String label, String station) {
        assertDoesNotThrow(() -> bikeService.create("BK-S01", "Xe tram", 10000, 80, station));
    }

    static Stream<Arguments> invalidStations() {
        return Stream.of(
                Arguments.of("(c) null", (Object) null),
                Arguments.of("(d) toan khoang trang", "   "),
                Arguments.of("(e) 1 ky tu (min-1)", "A"),
                Arguments.of("(f) 51 ky tu (max+1)", "S".repeat(51))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidStations")
    @DisplayName("Tram do sai bien phai nem IllegalArgumentException")
    void invalidStationThrows(String label, String station) {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create("BK-S02", "Xe tram", 10000, 80, station));
    }
}