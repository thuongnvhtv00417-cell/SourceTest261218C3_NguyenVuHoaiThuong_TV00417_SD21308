package com.demo.junit.authservice;

import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * TC_JU_05 - [EP, BVA, Negative] Dang ky voi username/email sai dinh dang, vuot bien hoac trung
 * -> nem IllegalArgumentException va khong luu user moi vao DataStore (BR-AUTH-03). Loai: Negative.
 */
@DisplayName("TC_JU_05 - AuthService.register: username/email sai hoac trung")
class TC_JU_05_RegisterInvalidUsernameEmailTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) username null", null, "u1@evbike.vn"),
                Arguments.of("(b) username rong", "   ", "u2@evbike.vn"),
                Arguments.of("(c) username 2 ky tu (min-1)", "ab", "u3@evbike.vn"),
                Arguments.of("(d) username 21 ky tu (max+1)", "a12345678901234567890", "u4@evbike.vn"),
                Arguments.of("(e) username chua dau gach ngang '-'", "user-01", "u5@evbike.vn"),
                Arguments.of("(f) username chua khoang trang", "user 01", "u6@evbike.vn"),
                Arguments.of("(g) username trung 'admin'", "admin", "u7@evbike.vn"),
                Arguments.of("(h) username trung khong phan biet hoa/thuong 'ADMIN'", "ADMIN", "u8@evbike.vn"),
                Arguments.of("(i) email null", "valid_u9", null),
                Arguments.of("(j) email rong", "valid_u10", "   "),
                Arguments.of("(k) email thieu '@'", "valid_u11", "userevbike.vn"),
                Arguments.of("(l) email thieu dau cham ten mien", "valid_u12", "user@evbike"),
                Arguments.of("(m) email chua khoang trang", "valid_u13", "user 1@evbike.vn"),
                Arguments.of("(n) email trung 'admin@evbike.vn'", "valid_u14", "admin@evbike.vn"),
                Arguments.of("(o) email trung khong phan biet hoa/thuong 'ADMIN@EVBIKE.VN'", "valid_u15", "ADMIN@EVBIKE.VN")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Username/email sai hoac trung phai nem IllegalArgumentException")
    void registerInvalidUsernameOrEmailThrows(String label, String username, String email) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, email, "Pass123", "Pass123"));

        if (username != null && !username.trim().isEmpty() && !username.trim().equalsIgnoreCase("admin")) {
            assertNull(DataStore.getInstance().findUserByUsername(username.trim()),
                    "Khong duoc luu user khi dang ky that bai");
        }
    }
}
