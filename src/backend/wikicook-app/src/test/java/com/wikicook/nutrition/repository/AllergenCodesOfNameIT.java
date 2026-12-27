package com.wikicook.nutrition.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.support.AbstractPostgresIT;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** V509 {@code allergen_codes_of}: the allergens of imported ingredients, by real names of the catalogue. */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class AllergenCodesOfNameIT extends AbstractPostgresIT {

    @Autowired
    JdbcTemplate jdbc;

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "Đậu phộng rang|PEANUT", "Lạc rang|PEANUT", "Bơ đậu phộng|PEANUT",
        "Hạnh nhân lát|TREE_NUT", "Hạt điều rang|TREE_NUT", "Hạt hồ trăn|TREE_NUT", "Hạt hỗn hợp sấy khô|TREE_NUT",
        "Sữa đặc|MILK", "Bơ lạt|MILK", "Whipping cream|MILK", "Phô mai con bò cười|MILK", "Socola đen|MILK",
        "Mứt hạt dẻ Nutella|MILK TREE_NUT",
        "Trứng cút|EGG", "LÒNG ĐỎ TRỨNG GÀ|EGG", "Sốt mayonnaise|EGG",
        "Nước mắm|FISH", "Cá lóc|FISH", "Trứng cá hồi|FISH", "Lươn|FISH",
        "Tôm khô|CRUSTACEAN", "Mắm tôm|CRUSTACEAN", "Cua đồng|CRUSTACEAN", "Thanh cua|CRUSTACEAN FISH",
        "Dầu hào|MOLLUSC", "Mực ống trứng|MOLLUSC", "Hàu sữa|MOLLUSC", "Bạch tuột|MOLLUSC",
        "Đậu hũ|SOY", "Chao đỏ|SOY", "Tương hột|SOY", "Sữa đậu nành|SOY", "Sườn non chay|SOY", "Chả lụa chay|SOY",
        "Dầu mè|SESAME", "Vừng trắng|SESAME",
        "Bột mì đa dụng|GLUTEN", "Bột chiên giòn|GLUTEN", "Mì gói|GLUTEN", "Bia|GLUTEN", "Hạt couscous|GLUTEN",
        "Nước tương|GLUTEN SOY", "Bánh Oreo|GLUTEN SOY", "Bánh sampa|EGG GLUTEN", "Bánh sủi cảo|GLUTEN",
        "Mè rang/ đậu phộng rang|PEANUT SESAME", "Kem tươi hoặc sữa tươi không đường|MILK",
        "Hải sản|CRUSTACEAN FISH MOLLUSC"})
    void namesHoldingAllergens(String name, String codes) {
        assertThat(codesOf(name)).containsExactlyInAnyOrder(codes.split(" "));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Nước mắm chay", "Rau diếp cá", "Cà chua", "Cà rốt", "Bột rau câu con cá", "Khoai mì", "Mì chính", "Mì quảng",
        "Nấm bào ngư", "Nấm đùi gà/ bào ngư", "Nấm hải sản", "Dầu hào chay", "Bơ sáp", "Trái bơ chín", "Sữa mẹ",
        "Cream of tartar", "Kem dừa", "Rau càng cua", "Tép tỏi", "Hạt điều màu", "Dầu hạt điều", "Lá vừng",
        "Đậu xanh", "Bò băm", "Tương ớt", "Tương cà", "Gốc hành lá", "Thịt bò", "Gia vị thông dụng",
        "Muối hạt", "Bột năng", "Lá chuối và dây lạc hoặc dây ni lông"})
    void lookAlikesHoldNone(String name) {
        assertThat(codesOf(name)).isEmpty();
    }

    private Object[] codesOf(String name) {
        return jdbc.queryForList("SELECT allergen_codes_of(?)", String.class, name).toArray();
    }
}
