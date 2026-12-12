package si.uni.lj.fri.plantcare.api;

import si.uni.lj.fri.plantcare.model.AddPlantRequest;
import si.uni.lj.fri.plantcare.model.Plant;
import si.uni.lj.fri.plantcare.model.PlantStatus;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class PlantsResource implements PlantsApi {
    @Override
    public Plant addPlant(AddPlantRequest addPlantRequest) {
        return new Plant(
                UUID.fromString("b17ff5c0-8a10-41a6-bddc-0391aa88c866"),
                "Solanum lycopersicum",
                2,
                false
        );
    }

    @Override
    public PlantStatus fetchPlantStatus(UUID plantId) {
        return new PlantStatus(
                UUID.fromString("90f2c2d7-a8eb-4203-bc81-c340fabcfd71"),
                "Rastlina kaže znake dehidracje",
                UUID.fromString("b17ff5c0-8a10-41a6-bddc-0391aa88c866"),
                "Zalijte svojo rastlino",
                PlantStatus.ConditionEnum.CRITICAL
        );
    }

    @Override
    public List<Plant> listPlants() {
        return Arrays.asList(
                new Plant(
                        UUID.fromString("b17ff5c0-8a10-41a6-bddc-0391aa88c866"),
                        "Solanum lycopersicum",
                        2,
                        false
                ),
                new Plant(
                        UUID.fromString("c1a75390-8aed-4098-a04e-f08b15634825"),
                        "Helianthus annuus",
                        1,
                        false
                ),
                new Plant(
                        UUID.fromString("2a4280b7-beb1-4472-b822-da3385913eaf"),
                        "Lavandula angustifolia",
                        4,
                        true
                )
        );
    }

    @Override

    public PlantStatus requestPlantCheckup(File body) {
        return new PlantStatus(
                UUID.fromString("90f2c2d7-a8eb-4203-bc81-c340fabcfd71"),
                "Rastlina kaže znake dehidracje",
                UUID.fromString("b17ff5c0-8a10-41a6-bddc-0391aa88c866"),
                "Zalijte svojo rastlino",
                PlantStatus.ConditionEnum.CRITICAL
        );
    }
}
