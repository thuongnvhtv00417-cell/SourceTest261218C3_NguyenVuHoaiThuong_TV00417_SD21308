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

/**
 * TC_JU_02 - [EP, Negative] Dang nhap that bai (null, rong, khong ton tai, sai mat khau)
 * phai tra ve null va khong nem ngoai le (BR-AUTH-01). Loai: Negative.
 */
@DisplayName("TC_JU_02 - AuthService.login: dang nhap that bai tra ve null")
class TC_JU_02_LoginFailTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) username null", null, "Admin123"),
                Arguments.of("(b) username rong", "", "Admin123"),
                Arguments.of("(c) username toan khoang trang", "   ", "Admin123"),
                Arguments.of("(d) password null", "admin", null),
                Arguments.of("(e) password rong", "admin", ""),
                Arguments.of("(f) tai khoan khong ton tai", "ghost_user", "Admin123"),
                Arguments.of("(g) sai mat khau", "admin", "Wrong123"),
                Arguments.of("(h) mat khau sai hoa/thuong (admin123)", "admin", "admin123"),
                Arguments.of("(i) mat khau du khoang trang (' Admin123 ')", "admin", " Admin123 ")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Thong tin sai hoac thieu phai tra ve null")
    void loginFailReturnsNull(String label, String username, String password) {
        assertNull(assertDoesNotThrow(() -> authService.login(username, password)));
    }
}
