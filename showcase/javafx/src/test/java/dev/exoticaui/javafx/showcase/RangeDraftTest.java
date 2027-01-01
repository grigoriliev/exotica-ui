package dev.exoticaui.javafx.showcase;

import dev.exoticaui.javafx.radialgauge.RadialScale;
import dev.exoticaui.javafx.radialgauge.WarningZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RangeDraftTest {
    private static final RadialScale SCALE =
            new RadialScale(0, 100, -90, 180, 8, 4, List.of(new WarningZone(3, 4)));

    @ParameterizedTest
    @CsvSource({"' -2.5 ', +7.5, -2.5, 7.5", "+.25, 4e1, 0.25, 40", "-1E-2, 5., -0.01, 5"})
    void preservesScaleSettings(String min, String max, double low, double high) {
        assertEquals(new RadialScale(low, high, -90, 180, 8, 4, SCALE.warningZones()),
                RangeDraft.parse(min, max, SCALE));
    }

    @ParameterizedTest
    @CsvSource({"'', 5", "1, ' '", "., 5", "1, 5e", "'1,2', 5", "1, 5d", "0x1p0, 5",
            "NaN, 5", "1, Infinity", "-Infinity, 5", "1, 1e309", "5, 5", "10, 5",
            "-1e308, 1e308", "1, 1.0000000000000002", "0, 2"})
    void rejectsInvalidRange(String min, String max) {
        assertThrows(IllegalArgumentException.class, () -> RangeDraft.parse(min, max, SCALE));
    }
}
