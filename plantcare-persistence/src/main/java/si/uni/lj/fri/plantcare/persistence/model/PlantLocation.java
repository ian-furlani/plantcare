package si.uni.lj.fri.plantcare.persistence.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record PlantLocation(
        BigDecimal latitude,
        BigDecimal longitude
) {
    public static final int SCALE = 6;

    public PlantLocation {
        latitude = round(latitude);
        longitude = round(longitude);
    }

    private static BigDecimal round(BigDecimal coordinate) {
        return coordinate == null ? null : coordinate.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
