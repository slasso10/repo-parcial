package Versiones;



import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import co.icesi.model.Measurement;

/**
 * Repository de Measurement — SIN anotaciones Spring (configurado por XML).
 * SIMPLE: no tiene dependencias de otros repositories.
 */
public class MeasurementRepository {

    private List<Measurement> measurements = new ArrayList<>();
    private Integer currentId = 0;

    /**
     * Precarga 2 mediciones asociadas a los dispositivos del DeviceRepository.init()
     * Device id=1 → measurements de temperatura
     * Device id=2 → measurement de presión
     */
    public void init() {
        save(new Measurement(null, "2026-02-24T08:00:00", 23.5, "°C", 1));
        save(new Measurement(null, "2026-02-24T08:00:00", 2.1, "bar", 2));
        System.out.println("MeasurementRepository inicializado con " + measurements.size() + " mediciones");
    }

    public Measurement save(Measurement measurement) {
        Optional<Measurement> existing = findById(measurement.getId());
        if (existing.isEmpty()) {
            currentId++;
            measurement.setId(currentId);
            measurements.add(measurement);
        } else {
            measurements.remove(existing.get());
            measurements.add(measurement);
        }
        return measurement;
    }

    public Optional<Measurement> findById(Integer id) {
        if (id == null) return Optional.empty();
        return measurements.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    public List<Measurement> findAll() {
        return measurements;
    }

    // Buscar todas las mediciones de un dispositivo por assetId
    public List<Measurement> findByAssetId(Integer assetId) {
        return measurements.stream()
                .filter(m -> m.getAssetId().equals(assetId))
                .collect(Collectors.toList());
    }
}