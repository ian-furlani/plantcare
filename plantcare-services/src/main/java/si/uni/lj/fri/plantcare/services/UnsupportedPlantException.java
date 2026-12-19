package si.uni.lj.fri.plantcare.services;

/* The plant was recognised, but we cannot get the data about its species. */
public class UnsupportedPlantException extends RuntimeException {
    public UnsupportedPlantException(String name) {
        super("Plant is not supported: " + name);
    }
}
