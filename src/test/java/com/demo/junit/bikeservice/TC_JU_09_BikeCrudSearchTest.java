package com.demo.junit.bikeservice;

import com.demo.model.Bike;
import com.demo.repository.DataStore;
import com.demo.service.BikeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC_JU_09 - [EP, Negative] CRUD va tim kiem xe (BR-BIKE-07).
 * Loai: Positive / Negative.
 */
@DisplayName("TC_JU_09 - BikeService: CRUD va tim kiem xe")
class TC_JU_09_BikeCrudSearchTest {

    private BikeService bikeService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bikeService = new BikeService();
    }

    @Test
    @DisplayName("Tao xe roi tim lai theo id")
    void createThenFindById() {
        Bike created = bikeService.create("BK-CRU1", "Xe CRUD", 10000, 80, "Tram A");
        assertTrue(created.getId() > 0);

        Bike found = bikeService.findById(created.getId());
        assertNotNull(found);
        assertEquals("BK-CRU1", found.getCode());
    }

    @Test
    @DisplayName("Cap nhat xe giu nguyen ma cu (khac hoa thuong) duoc phep, khong tao ban ghi moi")
    void updateSameBikeKeepingCodeIsAllowed() {
        Bike first = bikeService.findAll().get(0);
        int id = first.getId();
        String originalCode = first.getCode();
        int sizeBefore = bikeService.findAll().size();

        Bike updated = assertDoesNotThrow(() ->
                bikeService.update(id, originalCode.toLowerCase(), "Xe cap nhat", 20000, 50, "Tram B"));

        assertEquals(id, updated.getId());
        assertEquals(originalCode, updated.getCode());
        assertEquals("Xe cap nhat", updated.getName());
        assertEquals(sizeBefore, bikeService.findAll().size(), "Cap nhat khong duoc tao them xe");
    }

    @Test
    @DisplayName("Cap nhat sang ma cua xe khac phai bi tu choi va xe giu nguyen")
    void updateToOtherBikeCodeIsRejected() {
        List<Bike> all = bikeService.findAll();
        Bike a = all.get(0);
        Bike b = all.get(1);
        String codeA = a.getCode();
        String codeB = b.getCode();

        assertThrows(IllegalArgumentException.class,
                () -> bikeService.update(a.getId(), codeB, "Xe A", 10000, 80, "Tram A"));
        assertEquals(codeA, bikeService.findById(a.getId()).getCode());
    }

    @Test
    @DisplayName("Cap nhat xe khong ton tai phai nem IllegalArgumentException")
    void updateNonExistingThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> bikeService.update(9999, "BK-X999", "Xe ma", 10000, 80, "Tram A"));
    }

    @Test
    @DisplayName("Xoa xe ton tai thi xe bien mat khoi danh sach")
    void deleteExistingBike() {
        int id = bikeService.findAll().get(0).getId();
        bikeService.delete(id);
        assertNull(bikeService.findById(id));
    }

    @Test
    @DisplayName("Xoa xe khong ton tai phai nem IllegalArgumentException")
    void deleteNonExistingThrows() {
        assertThrows(IllegalArgumentException.class, () -> bikeService.delete(9999));
    }

    static Stream<Arguments> emptyKeywords() {
        return Stream.of(
                Arguments.of("(a) null", (Object) null),
                Arguments.of("(b) rong", ""),
                Arguments.of("(c) khoang trang", "   ")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("emptyKeywords")
    @DisplayName("Tu khoa rong tra ve toan bo danh sach")
    void emptyKeywordReturnsAll(String label, String keyword) {
        assertEquals(bikeService.findAll().size(), bikeService.search(keyword).size());
    }

    static Stream<Arguments> searchCases() {
        return Stream.of(
                Arguments.of("(d) theo ten, chu thuong", "alpha", true),
                Arguments.of("(e) theo ten, chu hoa", "ALPHA", true),
                Arguments.of("(f) theo ten, co khoang trang thua", "  alpha  ", true),
                Arguments.of("(g) theo ma xe", "bk-srch", true),
                Arguments.of("(h) theo tram do, co khoang trang o giua", "tram test", true),
                Arguments.of("(i) khong khop", "zzz-khong-co", false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("searchCases")
    @DisplayName("Tim kiem theo ma, ten, tram (khong phan biet hoa thuong)")
    void searchByCodeNameStation(String label, String keyword, boolean expectedFound) {
        bikeService.create("BK-SRCH", "Xe Alpha Search", 10000, 80, "Tram Test Alpha");

        boolean found = bikeService.search(keyword).stream()
                .anyMatch(b -> "BK-SRCH".equals(b.getCode()));
        assertEquals(expectedFound, found);
    }
}