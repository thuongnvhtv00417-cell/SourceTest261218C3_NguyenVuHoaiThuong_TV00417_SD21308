package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * TC_JU_06 - [EP, BVA, Negative] Kiem tra quy tac mat khau (6-32 ky tu, khong khoang trang,
 * it nhat 1 chu cai va 1 chu so) va xac nhan mat khau khong khop (BR-AUTH-02, BR-AUTH-03). Loai: Negative.
 */
@DisplayName("TC_JU_06 - AuthService: mat khau sai quy tac va xac nhan khong khop")
class TC_JU_06_RegisterInvalidPasswordTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> invalidPasswordCases() {
        return Stream.of(
                Arguments.of("(a) password null", null),
                Arguments.of("(b) password rong", ""),
                Arguments.of("(c) password 5 ky tu (min-1)", "abc12"),
                Arguments.of("(d) password 33 ky tu (max+1)", "Abcdef123456789012345678901234567"),
                Arguments.of("(e) password thieu chu so (toan chu)", "abcdefg"),
                Arguments.of("(f) password thieu chu cai (toan so)", "1234567"),
                Arguments.of("(g) password chua dau cach", "abc 123"),
                Arguments.of("(h) password chua tab", "abc\t123")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPasswordCases")
    @DisplayName("isValidPassword=false va register nem IllegalArgumentException khi mat khau sai")
    void invalidPasswordThrows(String label, String password) {
        assertFalse(authService.isValidPassword(password));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_pw_u", "valid_pw_u@evbike.vn", password, password));
        assertNull(DataStore.getInstance().findUserByUsername("valid_pw_u"));
    }

    static Stream<Arguments> confirmMismatchCases() {
        return Stream.of(
                Arguments.of("(i) confirmPassword null", "Pass123", null),
                Arguments.of("(j) confirmPassword khong khop", "Pass123", "Pass999")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("confirmMismatchCases")
    @DisplayName("Xac nhan mat khau khong khop nem IllegalArgumentException")
    void confirmMismatchThrows(String label, String password, String confirm) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_cf_u", "valid_cf_u@evbike.vn", password, confirm));
        assertNull(DataStore.getInstance().findUserByUsername("valid_cf_u"));
    }
}
