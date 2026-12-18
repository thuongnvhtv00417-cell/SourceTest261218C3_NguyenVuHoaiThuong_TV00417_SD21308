package com.demo.junit.bikeservice;

import com.demo.repository.DataStore;
import com.demo.service.BikeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC_JU_07 - [EP, BVA, Negative] Ma xe: trim + upper, regex ^[A-Z0-9-]{3,15}$, khong trung (khong phan biet hoa/thuong).
 * BR-BIKE-02. Loai: Positive / Negative.
 */
@DisplayName("TC_JU_07 - BikeService: validate ma xe (code)")
class TC_JU_07_BikeCodeValidationTest {

    private BikeService bikeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bikeService = new BikeService();
    }

    static Stream<Arguments> validCodes() {
        return Stream.of(
                Arguments.of("(a) min 3 ky tu 'ab1' -> AB1", "ab1", "AB1"),
                Arguments.of("(b) max 15 ky tu", "ABCDEFGHIJKLMNO", "ABCDEFGHIJKLMNO"),
                Arguments.of("(c) co dau gach ngang 'ev-99'", "ev-99", "EV-99"),
                Arguments.of("(d) trim khoang trang", "  bk-010  ", "BK-010")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validCodes")
    @DisplayName("Ma xe hop le duoc chuan hoa thanh chu in hoa")
    void validCodeIsNormalized(String label, String input, String expected) {
        var bike = assertDoesNotThrow(() -> bikeService.create(input, "Xe test", 10000, 80, "Tram A"));
        assertEquals(expected, bike.getCode());
    }

    static Stream<Arguments> invalidCodes() {
        return Stream.of(
                Arguments.of("(a) null", null),
                Arguments.of("(b) rong", ""),
                Arguments.of("(c) toan khoang trang", "   "),
                Arguments.of("(d) 2 ky tu (min-1)", "AB"),
                Arguments.of("(e) 16 ky tu (max+1)", "ABCDEFGHIJKLMNOP"),
                Arguments.of("(f) co dau gach duoi 'BK_01'", "BK_01"),
                Arguments.of("(g) co khoang trang 'BK 01'", "BK 01"),
                Arguments.of("(h) ky tu dac biet 'BK@01'", "BK@01"),
                Arguments.of("(i) co dau cham 'BK.01'", "BK.01")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCodes")
    @DisplayName("Ma xe sai dinh dang phai nem IllegalArgumentException")
    void invalidCodeThrows(String label, String code) {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create(code, "Xe test", 10000, 80, "Tram A"));
    }

    @Test
    @DisplayName("Ma xe trung voi xe da co (khong phan biet hoa/thuong) phai bi tu choi")
    void duplicateCodeIgnoringCaseThrows() {
        String existing = bikeService.findAll().get(0).getCode();
        int sizeBefore = bikeService.findAll().size();

        assertThrows(IllegalArgumentException.class,
                () -> bikeService.create(existing.toLowerCase(), "Xe trung", 10000, 80, "Tram A"));
        assertEquals(sizeBefore, bikeService.findAll().size(), "Khong duoc them xe khi ma bi trung");
    }
}