package Versiones;

/**
 * MODELO Measurement.
 *
 * OJO: el examen pide "assetId" en vez de "deviceId"
 * SIEMPRE lee el enunciado con cuidado — a veces cambian nombres de campos.
 */
public class Measurement {

    private Integer id;
    private String timestamp;   // "Fecha y hora de registro"
    private double value;
    private String unit;
    private Integer assetId;    // el examen dijo "assetId" NO "deviceId"

    public Measurement() {}

    public Measurement(Integer id, String timestamp, double value, String unit, Integer assetId) {
        this.id = id;
        this.timestamp = timestamp;
        this.value = value;
        this.unit = unit;
        this.assetId = assetId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Integer getAssetId() { return assetId; }
    public void setAssetId(Integer assetId) { this.assetId = assetId; }

    @Override
    public String toString() {
        return "Measurement [id=" + id + ", timestamp=" + timestamp
                + ", value=" + value + ", unit=" + unit + ", assetId=" + assetId + "]";
    }
}