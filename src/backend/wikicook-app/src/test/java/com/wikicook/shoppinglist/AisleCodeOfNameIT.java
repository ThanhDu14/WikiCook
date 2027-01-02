package com.wikicook.shoppinglist;

import static org.assertj.core.api.Assertions.assertThat;

import com.wikicook.support.AbstractPostgresIT;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** V510 {@code aisle_code_of}: the shopping aisle of imported ingredients, by real names of the catalogue. */
@SpringBootTest(properties = "wikicook.ai.nutrition.worker-enabled=false")
class AisleCodeOfNameIT extends AbstractPostgresIT {

    @Autowired
    JdbcTemplate jdbc;

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "PRODUCE|Bông thiên lý", "PRODUCE|Tỏi", "PRODUCE|GỪNG TƯƠI", "PRODUCE|Ớt", "PRODUCE|Hành khô", "PRODUCE|Cà rốt",
        "PRODUCE|Củ cải trắng", "PRODUCE|Dưa leo", "PRODUCE|Khoai mì", "PRODUCE|Nước cốt chanh", "PRODUCE|Đậu bắp",
        "PRODUCE|Nấm đùi gà", "PRODUCE|Nấm hải sản", "PRODUCE|Rau diếp cá", "PRODUCE|Rau càng cua", "PRODUCE|Tép tỏi",
        "PRODUCE|Trái bơ chín", "PRODUCE|Bắp cải", "PRODUCE|Hành lá/ ngò rí", "PRODUCE|Ít rau ngổ", "PRODUCE|Đậu hũ",
        "PRODUCE|Hành lá/ hành tím/ ngò rí/ hành phi",
        "MEAT_SEAFOOD|Thịt ba chỉ bò", "MEAT_SEAFOOD|Gà ta", "MEAT_SEAFOOD|Bắp bò", "MEAT_SEAFOOD|Cá lóc",
        "MEAT_SEAFOOD|Tôm tươi", "MEAT_SEAFOOD|Trứng cá hồi", "MEAT_SEAFOOD|Chả lụa", "MEAT_SEAFOOD|Bò viên",
        "MEAT_SEAFOOD|Mỡ heo", "MEAT_SEAFOOD|Tim heo", "MEAT_SEAFOOD|Phi lê cá hồi", "MEAT_SEAFOOD|Lá sách", "MEAT_SEAFOOD|Cuống họng heo",
        "DAIRY_EGGS|Trứng gà", "DAIRY_EGGS|Lòng đỏ trứng gà", "DAIRY_EGGS|Sữa tươi không đường", "DAIRY_EGGS|Bơ lạt",
        "DAIRY_EGGS|Phô mai con bò cười", "DAIRY_EGGS|Whipping cream",
        "PANTRY_SPICES|Dầu hào", "PANTRY_SPICES|Nước mắm", "PANTRY_SPICES|Nước tương", "PANTRY_SPICES|Mắm tôm",
        "PANTRY_SPICES|Gia vị thông dụng", "PANTRY_SPICES|Muối/ đường", "PANTRY_SPICES|Ớt bột Hàn Quốc",
        "PANTRY_SPICES|Tương ớt", "PANTRY_SPICES|Hành phi", "PANTRY_SPICES|Tôm khô", "PANTRY_SPICES|Nấm hương khô",
        "PANTRY_SPICES|Gạo tẻ", "PANTRY_SPICES|Bún tươi", "PANTRY_SPICES|Mì trứng", "PANTRY_SPICES|Đậu phộng rang",
        "PANTRY_SPICES|Bơ đậu phộng", "PANTRY_SPICES|Đậu xanh", "PANTRY_SPICES|Nước cốt dừa", "PANTRY_SPICES|Hạt nêm chay",
        "PANTRY_SPICES|Bột rau câu con cá", "PANTRY_SPICES|Nước dùng gà", "PANTRY_SPICES|Sườn non chay",
        "PANTRY_SPICES|Quế cây", "PANTRY_SPICES|Hoa hồi", "PANTRY_SPICES|Sốt mayonnaise",
        "FROZEN|Dâu tây đông lạnh"})
    void aisleByName(String aisle, String name) {
        assertThat(aisleOf(name)).isEqualTo(aisle);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Nước lọc", "Nước sôi", "Nước đá lạnh", "Đá viên", "Giấy nến", "Que xiên dài", "Topping", "Phần nhân"})
    void unknownNamesHaveNone(String name) {
        assertThat(aisleOf(name)).isNull();
    }

    private String aisleOf(String name) {
        return jdbc.queryForObject("SELECT aisle_code_of(?)", String.class, name);
    }
}
