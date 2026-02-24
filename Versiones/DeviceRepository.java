package Versiones;



import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import co.icesi.model.Device;
import co.icesi.model.Measurement;

/**
 * Repository de Device — SIN anotaciones Spring (configurado por XML).
 *
 * REGLA DEL EXAMEN: "Los repositorios deben iniciarse con al menos 2 registros asociados"
 * → El init-method precarga 2 devices Y 2 measurements relacionadas entre sí.
 *
 * CÓMO ADAPTARLO: cambia los datos del init() con los campos del nuevo enunciado.
 */
public class DeviceRepository {

    private List<Device> devices = new ArrayList<>();
    private Integer currentId = 0;

    /**
     * init-method en XML: se llama después de que Spring inyecta dependencias.
     * Precarga 2 dispositivos + sus mediciones (requerimiento del examen).
     * IMPORTANTE: los measurements también se guardan en MeasurementRepository
     *             desde el Service, no aquí directamente.
     */
    public void init() {
        Device d1 = new Device(null, "Sensor Temperatura Planta Norte",
                "SN-TMP-00123", "Planta Norte", "sensor de temperatura", "ACTIVE");
        save(d1);

        Device d2 = new Device(null, "Sensor Presión Reactor 2",
                "SN-PRS-00456", "Reactor 2", "sensor de presión", "ACTIVE");
        save(d2);

        System.out.println("DeviceRepository inicializado con " + devices.size() + " dispositivos");
    }

    public Device save(Device device) {
        Optional<Device> existing = findById(device.getId());
        if (existing.isEmpty()) {
            currentId++;
            device.setId(currentId);
            devices.add(device);
        } else {
            devices.remove(existing.get());
            devices.add(device);
        }
        return device;
    }

    public Optional<Device> findById(Integer id) {
        if (id == null) return Optional.empty();
        return devices.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    public Optional<Device> findBySerialNumber(String serialNumber) {
        return devices.stream()
                .filter(d -> d.getSerialNumber().equals(serialNumber))
                .findFirst();
    }

    public List<Device> findAll() {
        return devices;
    }

    public boolean delete(Integer id) {
        Optional<Device> device = findById(id);
        if (device.isPresent()) {
            devices.remove(device.get());
            return true;
        }
        return false;
    }
}