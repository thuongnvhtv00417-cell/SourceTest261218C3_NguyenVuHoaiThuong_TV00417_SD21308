package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_03 - [Negative] Tai khoan bi khoa (active=false): dung mat khau -> nem IllegalStateException;
 * sai mat khau -> tra ve null (BR-AUTH-01). Loai: Negative.
 */
@DisplayName("TC_JU_03 - AuthService.login: tai khoan bi khoa")
class TC_JU_03_LoginLockedAccountTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> lockedCases() {
        return Stream.of(
                Arguments.of("(a) locked / Locked123 -> IllegalStateException", "locked", "Locked123"),
                Arguments.of("(b) LOCKED viet hoa / Locked123 -> IllegalStateException", "LOCKED", "Locked123"),
                Arguments.of("(c) '  locked  ' co khoang trang / Locked123 -> IllegalStateException", "  locked  ", "Locked123")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("lockedCases")
    @DisplayName("Tai khoan bi khoa dung mat khau phai nem IllegalStateException")
    void loginLockedThrows(String label, String username, String password) {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> authService.login(username, password));
        assertTrue(ex.getMessage().toLowerCase().contains("khóa"),
                "Thong bao loi thuc te: " + ex.getMessage());
    }

    static Stream<Arguments> lockedWrongPasswordCases() {
        return Stream.of(
                Arguments.of("(d) locked / sai mat khau -> tra ve null (khong nem ngoai le)", "locked", "Wrong123")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("lockedWrongPasswordCases")
    @DisplayName("Tai khoan bi khoa nhung sai mat khau tra ve null")
    void loginLockedWrongPasswordReturnsNull(String label, String username, String password) {
        assertNull(assertDoesNotThrow(() -> authService.login(username, password)));
    }
}
