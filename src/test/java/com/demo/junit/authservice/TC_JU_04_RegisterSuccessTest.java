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
 * TC_JU_04 - [EP, BVA] Dang ky thanh cong: bien min (username 3, password 6),
 * bien max (username 20, password 32), trim username/email, mac dinh role=USER, active=true
 * (BR-AUTH-02, BR-AUTH-03). Loai: Positive.
 */
@DisplayName("TC_JU_04 - AuthService.register: dang ky thanh cong va gia tri bien")
class TC_JU_04_RegisterSuccessTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("(a) chuan hop le", "rider_01", "rider01@evbike.vn", "Pass123", "Pass123", "rider_01", "rider01@evbike.vn"),
                Arguments.of("(b) bien min: username=3, password=6", "ab1", "a@b.vn", "abc123", "abc123", "ab1", "a@b.vn"),
                Arguments.of("(c) bien max: username=20, password=32",
                        "user_123456789012345", "max@evbike.vn",
                        "Abcdef12345678901234567890123456", "Abcdef12345678901234567890123456",
                        "user_123456789012345", "max@evbike.vn"),
                Arguments.of("(d) trim khoang trang o username va email",
                        "  new_member  ", "  new_member@evbike.vn  ", "Pass123", "Pass123",
                        "new_member", "new_member@evbike.vn")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("Dang ky hop le tra ve User role=USER, active=true va dang nhap lai duoc")
    void registerSuccess(String label, String username, String email, String password, String confirm,
                         String expectedUsername, String expectedEmail) {
        User created = assertDoesNotThrow(() -> authService.register(username, email, password, confirm));

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(expectedUsername, created.getUsername());
        assertEquals(expectedEmail, created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        User loggedIn = authService.login(expectedUsername, password);
        assertNotNull(loggedIn, "Tai khoan vua dang ky phai dang nhap duoc ngay");
        assertEquals(created.getId(), loggedIn.getId());
    }
}
