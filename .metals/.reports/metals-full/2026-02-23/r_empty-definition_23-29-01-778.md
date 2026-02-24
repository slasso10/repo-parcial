error id: file:///C:/workspace/Semestre%206/Compunet-II/Repo%20Parcial/Versiones/Device.java:
file:///C:/workspace/Semestre%206/Compunet-II/Repo%20Parcial/Versiones/Device.java
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 1530
uri: file:///C:/workspace/Semestre%206/Compunet-II/Repo%20Parcial/Versiones/Device.java
text:
```scala
package Versiones;

package co.icesi.model;

import java.util.ArrayList;
import java.util.List;

/**
 * MODELO: solo datos, sin anotaciones Spring.
 *
 * TRUCO NOMBRES RAROS DEL EXAMEN:
 *   - El profe pidió "Ubicación" → en Java: ubicacion (sin tilde, campo privado)
 *   - El profe pidió "Estate"    → en Java: estate
 *   El UML dice location/status pero el texto pide nombres distintos. SIEMPRE sigue el texto.
 *
 * CÓMO ADAPTARLO CUANDO CAMBIEN EL ENUNCIADO:
 *   Simplemente cambia los campos aquí. El resto del código solo usa getters/setters.
 */
public class Device {

    private Integer id;
    private String name;
    private String serialNumber;
    private String ubicacion;   // el examen dijo "Ubicación"
    private String type;
    private String estate;      // el examen dijo "Estate" (no "status")

    // Lista de mediciones de este dispositivo
    // Lazy init: devuelve lista vacía en vez de null (patrón del profesor)
    private List<Measurement> measurements;

    public Device() {}

    public Device(Integer id, String name, String serialNumber,
                  String ubicacion, String type, String estate) {
        this.id = id;
        this.name = name;
        this.serialNumber = serialNumber;
        this.ubicacion = ubicacion;
        this.type = type;
        this.estate = estate;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public@@ void setName(String name) { this.name = name; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getEstate() { return estate; }
    public void setEstate(String estate) { this.estate = estate; }

    public List<Measurement> getMeasurements() {
        if (measurements == null) measurements = new ArrayList<>();
        return measurements;
    }
    public void setMeasurements(List<Measurement> measurements) {
        this.measurements = measurements;
    }

    @Override
    public String toString() {
        return "Device [id=" + id + ", name=" + name + ", serialNumber=" + serialNumber
                + ", ubicacion=" + ubicacion + ", type=" + type + ", estate=" + estate + "]";
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: 