package si.uni.lj.fri.plantcare.services;

/** An external API (PlantNet, Perenual) answered with an error status. */
public class ExternalApiException extends RuntimeException {
    private final int status;

    public ExternalApiException(int status, Throwable cause) {
        super("External API error: HTTP " + status, cause);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
