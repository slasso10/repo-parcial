package Versiones;



import java.util.List;
import java.util.Optional;

import co.icesi.model.Device;
import co.icesi.model.Measurement;
import co.icesi.repository.DeviceRepository;
import co.icesi.repository.MeasurementRepository;

/**
 * Service — TODA la lógica de negocio va aquí.
 * Los Servlets NO validan nada, solo llaman al Service.
 *
 * REGLAS DE NEGOCIO DEL EXAMEN (30% de la nota):
 *   a. No duplicar serialNumber
 *   b. Nombre no puede ser vacío ni nulo
 *   c. serialNumber mínimo 5 caracteres
 *   d. No eliminar si tiene mediciones asociadas
 *   e. (en alemán en el PDF!) serialNumber máximo 20 caracteres
 *
 * TRUCO: cuando cambien el enunciado, las reglas de negocio
 *        son lo que más cambia. Léelas todas con cuidado.
 *
 * INYECCIÓN: el Service recibe los repositories por setter (configurado en XML).
 * No usa @Autowired porque la configuración es XML en este proyecto.
 */
public class DeviceService {

    // Dependencias inyectadas por Spring (via XML <property> o <constructor-arg>)
    private DeviceRepository deviceRepository;
    private MeasurementRepository measurementRepository;

    // --- Setters para Setter Injection en XML ---
    public void setDeviceRepository(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }
    public void setMeasurementRepository(MeasurementRepository measurementRepository) {
        this.measurementRepository = measurementRepository;
    }

    // =====================================================================
    // MÉTODO PRINCIPAL: registrar dispositivo
    // Aplica TODAS las reglas antes de guardar
    // =====================================================================
    public Device addDevice(String name, String serialNumber,
                            String ubicacion, String type) {

        // REGLA b: nombre no puede ser vacío ni nulo
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del dispositivo no puede estar vacío");
        }

        // REGLA c: serialNumber mínimo 5 caracteres
        if (serialNumber == null || serialNumber.length() < 5) {
            throw new IllegalArgumentException("El serialNumber debe tener al menos 5 caracteres");
        }

        // REGLA e (estaba en alemán en el PDF): serialNumber máximo 20 caracteres
        if (serialNumber.length() > 20) {
            throw new IllegalArgumentException("El serialNumber no puede tener más de 20 caracteres");
        }

        // REGLA a: no puede haber duplicados de serialNumber
        Optional<Device> existing = deviceRepository.findBySerialNumber(serialNumber);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Ya existe un dispositivo con serialNumber: " + serialNumber);
        }

        // Todo OK → crear y guardar
        Device device = new Device(null, name.trim(), serialNumber, ubicacion, type, "ACTIVE");
        return deviceRepository.save(device);
    }

    // =====================================================================
    // Actualizar estado (Servlet 2)
    // Solo permite ACTIVE o INACTIVE
    // =====================================================================
    public Device updateStatus(Integer id, String newStatus) {
        if (!"ACTIVE".equals(newStatus) && !"INACTIVE".equals(newStatus)) {
            throw new IllegalArgumentException("Estado inválido. Debe ser ACTIVE o INACTIVE");
        }

        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dispositivo no encontrado: " + id));

        device.setEstate(newStatus);
        return deviceRepository.save(device);
    }

    // =====================================================================
    // Eliminar dispositivo
    // REGLA d: no eliminar si tiene mediciones asociadas
    // =====================================================================
    public void deleteDevice(Integer id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dispositivo no encontrado: " + id));

        // REGLA d: verificar si tiene mediciones
        List<Measurement> measurements = measurementRepository.findByAssetId(id);
        if (!measurements.isEmpty()) {
            throw new IllegalStateException(
                "No se puede eliminar el dispositivo porque tiene " + measurements.size() + " mediciones asociadas"
            );
        }

        deviceRepository.delete(id);
    }

    // =====================================================================
    // Registrar una medición para un dispositivo
    // =====================================================================
    public Measurement addMeasurement(Integer assetId, String timestamp, double value, String unit) {
        // Verificar que el dispositivo existe
        deviceRepository.findById(assetId)
                .orElseThrow(() -> new IllegalArgumentException("Dispositivo no encontrado: " + assetId));

        Measurement m = new Measurement(null, timestamp, value, unit, assetId);
        return measurementRepository.save(m);
    }

    // =====================================================================
    // Consultas (Servlet 3 - listar)
    // =====================================================================
    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    public List<Measurement> getMeasurementsByDevice(Integer assetId) {
        return measurementRepository.findByAssetId(assetId);
    }

    public List<Measurement> getAllMeasurements() {
        return measurementRepository.findAll();
    }
}