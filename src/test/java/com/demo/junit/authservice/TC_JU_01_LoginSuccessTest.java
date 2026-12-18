package com.demo.junit.authservice;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_JU_01 - [EP] Dang nhap thanh cong voi tung vai tro; username khong phan biet hoa/thuong
 * va duoc trim (BR-AUTH-01). Loai: Positive.
 */
@DisplayName("TC_JU_01 - AuthService.login: dang nhap thanh cong")
class TC_JU_01_LoginSuccessTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) admin / Admin123 -> ADMIN", "admin", "Admin123", "admin", "ADMIN"),
                Arguments.of("(b) staff / Staff123 -> USER", "staff", "Staff123", "staff", "USER"),
                Arguments.of("(c) ADMIN viet hoa -> van nhan dung user admin", "ADMIN", "Admin123", "admin", "ADMIN"),
                Arguments.of("(d) '  staff  ' co khoang trang hai dau -> trim", "  staff  ", "Staff123", "staff", "USER")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Tai khoan hop le dang nhap thanh cong")
    void loginSuccess(String label, String username, String password, String expectedUsername, String expectedRole) {
        User user = assertDoesNotThrow(() -> authService.login(username, password));

        assertNotNull(user, "login phai tra ve User");
        assertEquals(expectedUsername, user.getUsername());
        assertEquals(expectedRole, user.getRole());
        assertTrue(user.isActive());
    }
}
