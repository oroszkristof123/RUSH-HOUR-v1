package rush.hour.service.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rush.hour.model.MapVO;
import rush.hour.service.exception.MapParserException;

class MapParserTest {
    private MapParser mapParser;

    @BeforeEach
    void setUp() {
        mapParser = new MapParser(6, 12, 2);
    }

    @Test
    void testParseValidMap() throws MapParserException {
        List<String> rawMap = List.of(
                "##############",
                "#....h.......#",
                "#....H.vV....#",
                "#.pP.........>",
                "<.........Ee.#",
                "#............#",
                "#........vV..#",
                "##############"
        );

        MapVO result = mapParser.parseMap(rawMap);

        assertEquals(6, result.getNumberOfRows());
        assertEquals(12, result.getNumberOfColumns());
        assertEquals(2, result.getPlayerCar().getHeadVerticalPosition());
        assertEquals(2, result.getPlayerCar().getHeadHorizontalPosition());
        assertEquals(3, result.getObstacles().size());
    }

    @Test
    void testParseInvalidMapThrowsException() {
        List<String> invalidRows = List.of("####", "####");
        assertThrows(MapParserException.class, () -> mapParser.parseMap(invalidRows));
    }
}