# 🧠 PROCESO MENTAL PASO A PASO - CÓMO RESUELVO UN EXAMEN SPRING

> Este documento muestra **EXACTAMENTE cómo pienso** al resolver un examen Spring. No es teórico, es mi pensamiento real paso a paso.

---

## FASE 0: LEO EL EXAMEN (5 minutos)

Cuando veo el examen por primera vez, hago esto:

### Paso 0.1: ¿Qué pide exactamente?

Leo con cuidado y me pregunto:
- ¿Qué sistema debo hacer?
- ¿Cuántas entidades hay?
- ¿Cuál es la relación entre entidades?
- ¿Cuántos servlets necesito?
- ¿Qué validaciones hay?

**EJEMPLO CON EL EXAMEN IoT:**
```
Leyendo... leyendo...

"Sistema de gestión de dispositivos IoT y mediciones"
  → OK, 2 entidades: Device y Measurement

"Cada dispositivo puede tener múltiples mediciones"
  → OK, relación 1-a-N

"Device tiene: id, nombre, numeroSerie, ubicacion, tipo, estate"
  → OK, 6 atributos

"Measurement tiene: id, fechaHoraRegistro, valor, unidad, assetId"
  → OK, 5 atributos

"Reglas de negocio:"
  → No duplicados por numeroSerie
  → Nombre no vacío
  → Serial 5-20 caracteres
  → No eliminar si tiene mediciones

"3 servlets: Add, Update, List"
  → OK, 3 endpoints
```

### Paso 0.2: Dibujo la relación

En un papel (o mentalmente), me pregunto:

```
¿Cuál es la estructura?

Device (Entidad Principal)
├─ id
├─ nombre
├─ numeroSerie ← ESTO ES CLAVE, debe ser único
├─ ubicacion
├─ tipo
└─ estate

       ↓ (relación 1-a-N)

Measurement (Entidad Secundaria)
├─ id
├─ fechaHoraRegistro
├─ valor
├─ unidad
└─ assetId ← APUNTA A Device

¿QUÉ SIGNIFICA?
- 1 Device puede tener N Measurements
- Cada Measurement pertenece a 1 Device
- NO puedo eliminar Device si tiene Measurements
```

### Paso 0.3: Identifico las validaciones

Me hago una lista mental:

```
VALIDACIONES EN EL SERVICE:
✓ nombre != null && !nombre.isEmpty()
✓ numeroSerie.length() >= 5 && <= 20
✓ !deviceRepository.findByNumeroSerie(numeroSerie).exists()
✓ No eliminar si measurementRepository.countByAssetId(deviceId) > 0
```

---

## FASE 1: DISEÑO LA ARQUITECTURA (5 minutos)

Ahora que entiendo qué pide, me pregunto: **¿CÓMO hago esto?**

### Paso 1.1: Identifico las capas

Siempre el mismo patrón:

```
CAPA 1: PRESENTACIÓN (Servlets)
├─ AddDeviceServlet (POST /add-device)
├─ UpdateStatusServlet (POST /update-status)
└─ ListDevicesServlet (GET /list-devices)

CAPA 2: LÓGICA DE NEGOCIO (Service)
└─ DeviceService
   ├─ createDevice() ← con validaciones
   ├─ updateStatus() ← con validaciones
   ├─ deleteDevice() ← con validaciones
   └─ getAll()

CAPA 3: ACCESO A DATOS (Repository)
├─ DeviceRepository
│  ├─ save()
│  ├─ findById()
│  ├─ findByNumeroSerie() ← para validar duplicados
│  └─ findAll()
└─ MeasurementRepository
   ├─ save()
   ├─ findById()
   ├─ findByAssetId() ← para saber si hay mediciones
   ├─ countByAssetId() ← para validación
   └─ findAll()

CAPA 4: ALMACENAMIENTO (Memoria)
├─ List<Device> en DeviceRepository
└─ List<Measurement> en MeasurementRepository
```

### Paso 1.2: Pienso en la inyección de dependencias

```
¿Quién depende de quién?

Service depende de:
  - DeviceRepository
  - MeasurementRepository

Servlet depende de:
  - DeviceService (obtiene del contexto Spring)

Spring se encarga de:
  - Crear instancias
  - Inyectar en los setters
  - Mantener el contexto vivo
```

### Paso 1.3: Pienso en el flujo de una petición

```
Usuario hace: POST /add-device con JSON
    ↓
Tomcat llama: AddDeviceServlet.doPost()
    ↓
Servlet obtiene contexto: WebApplicationContextUtils.getRequiredWebApplicationContext()
    ↓
Servlet obtiene bean: context.getBean(DeviceService.class)
    ↓
Servlet extrae parámetros del JSON
    ↓
Servlet llama: deviceService.createDevice(nombre, serial, ...)
    ↓
Service VALIDA:
  ¿nombre vacío? → return false
  ¿serial corto? → return false
  ¿serial existe? → repository.findByNumeroSerie() != null → return false
    ↓
Si TODO válido:
  Crea Device
  Llama: deviceRepository.save(device)
    ↓
Repository:
  Asigna ID: device.setId(++currentId)
  Guarda en List: devices.add(device)
    ↓
Service retorna: true
    ↓
Servlet retorna JSON: {"success": true, "message": "..."}
    ↓
Usuario recibe respuesta
```

---

## FASE 2: DECIDO EL ORDEN DE DESARROLLO (CRÍTICO)

**AQUÍ ES DONDE MUCHOS SE EQUIVOCAN**

### Paso 2.1: ¿Por dónde empiezo?

Me pregunto:
```
¿Puedo empezar por Servlets? 
  ❌ NO - Los servlets necesitan Service
  
¿Puedo empezar por XML?
  ❌ NO - El XML declara beans que aún no existen
  
¿Puedo empezar por Repository?
  ✅ MAYBE - Pero Service lo necesita
  
¿Puedo empezar por Models?
  ✅ SÍ - Todo lo demás depende de ellos
```

### Paso 2.2: Orden lógico de desarrollo

```
┌─────────────────────────────────────────┐
│ PASO 1: Modelos (Device, Measurement)  │ ← PRIMERO
│ - Sin esto, no puedo codificar nada    │
│ - Toma 10 minutos                      │
└─────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────┐
│ PASO 2: Repositories                    │ ← SEGUNDO
│ - Creo la capa de acceso a datos       │
│ - Sin esto, Service no tiene donde      │
│   guardar datos                         │
│ - Toma 30 minutos                      │
└─────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────┐
│ PASO 3: Service                         │ ← TERCERO
│ - Aquí van TODAS las validaciones      │
│ - Depende de Repositories              │
│ - Toma 20 minutos                      │
└─────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────┐
│ PASO 4: applicationContext.xml          │ ← CUARTO
│ - Ahora que existen las clases,        │
│   puedo declararlas como beans         │
│ - Configuro inyección                  │
│ - Toma 10 minutos                      │
└─────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────┐
│ PASO 5: Initializer.java                │ ← QUINTO
│ - Ahora puedo inicializar Spring       │
│ - en el contexto web                   │
│ - Toma 5 minutos                       │
└─────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────┐
│ PASO 6: Servlets                        │ ← SEXTO
│ - Ahora todo existe:                   │
│   - Modelos ✓                          │
│   - Repositories ✓                     │
│   - Service ✓                          │
│   - XML ✓                              │
│   - Initializer ✓                      │
│ - Los servlets solo usan el Service    │
│ - Toma 30 minutos                      │
└─────────────────────────────────────────┘
```

**¿POR QUÉ ESTE ORDEN?**

Porque cada capa DEPENDE de la anterior:

```
Servlets USAN Service
   ↑
Service USA Repository
   ↑
Repository GUARDA Modelos
   ↑
Modelos son la BASE
```

Si hago el orden inverso:
- Comienzo servlets → necesito Service → necesito Repository → necesito Modelos
- Pierdo tiempo refactorizando

---

## FASE 3: DESARROLLO REAL - PASO A PASO

Ahora que entiendo el orden, comienzo:

### PASO 1: Creo los Modelos

**Archivo: Device.java**

Pienso:
```
¿Qué necesito?
- Atributos privados (id, nombre, numeroSerie, ubicacion, tipo, estate)
- Constructor por defecto (Spring lo necesita)
- Constructor completo (para facilitarme la vida)
- Getters y setters (para asignación de valores)
- toString() (para debugging)

¿Lógica especial?
- NO. Los modelos son tontos, solo datos
```

Código:
```java
public class Device {
    private Integer id;
    private String nombre;
    private String numeroSerie;
    private String ubicacion;
    private String tipo;
    private String estate;

    // Constructor por defecto (Spring lo necesita)
    public Device() {
    }

    // Constructor completo (yo lo necesito)
    public Device(Integer id, String nombre, String numeroSerie, 
                  String ubicacion, String tipo, String estate) {
        this.id = id;
        this.nombre = nombre;
        this.numeroSerie = numeroSerie;
        this.ubicacion = ubicacion;
        this.tipo = tipo;
        this.estate = estate;
    }

    // Getters y setters...
}
```

**Archivo: Measurement.java**

Mismo razonamiento:
```java
public class Measurement {
    private Integer id;
    private String fechaHoraRegistro;
    private double valor;
    private String unidad;
    private Integer assetId;  // ← Vinculado a Device

    // Constructores, getters, setters
}
```

**TIEMPO: 10 minutos**
**COMMITS: 1 ("Agregar modelos Device y Measurement")**

---

### PASO 2: Creo los Repositories

**Archivo: DeviceRepository.java**

Pienso:
```
¿Qué necesito?
- Una List<Device> para almacenar en memoria
- Un contador para IDs (currentId)
- Método init() que Spring llamará para llenar datos iniciales
- Métodos CRUD: save, findById, findByNumeroSerie, findAll, delete

¿Por qué estos métodos?
- save() → para guardar dispositivos (usado en Service)
- findById() → para obtener por ID (usado en validaciones)
- findByNumeroSerie() → CRÍTICO: para validar duplicados en Service
- findAll() → para listar todos (usado en Servlet)
- delete() → para eliminar (usado en Service)

¿Qué NO va aquí?
- Validaciones (van en Service)
- Lógica de negocio (va en Service)
- Solo CRUD básico
```

Código:
```java
public class DeviceRepository {
    private List<Device> devices = new ArrayList<>();
    private Integer currentId = 0;

    public void init() {
        // Spring llama automáticamente
        // Cargo 2 dispositivos iniciales
        Device device1 = new Device(++currentId, 
            "Sensor Temperatura", "TEMP-001-5CH", 
            "Planta Norte", "sensor de temperatura", "ACTIVE");
        devices.add(device1);
        
        Device device2 = new Device(++currentId, 
            "Sensor Presión", "PRES-002-4GT", 
            "Reactor 2", "sensor de presión", "ACTIVE");
        devices.add(device2);
    }

    public void save(Device device) {
        if (device.getId() == null) {
            device.setId(++currentId);  // Auto-increment
        }
        devices.removeIf(d -> d.getId().equals(device.getId()));
        devices.add(device);
    }

    public Device findById(Integer id) {
        return devices.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // CRÍTICO para validar duplicados
    public Device findByNumeroSerie(String numeroSerie) {
        return devices.stream()
                .filter(d -> d.getNumeroSerie().equals(numeroSerie))
                .findFirst()
                .orElse(null);
    }

    public List<Device> findAll() {
        return new ArrayList<>(devices);
    }

    public boolean delete(Integer id) {
        return devices.removeIf(d -> d.getId().equals(id));
    }
}
```

**Archivo: MeasurementRepository.java**

Mismo patrón pero:
```java
// CRÍTICO: Método para contar mediciones de un dispositivo
public int countByAssetId(Integer assetId) {
    return (int) measurements.stream()
            .filter(m -> m.getAssetId().equals(assetId))
            .count();
}

// Cargamos 2 mediciones iniciales, vinculadas a los dispositivos
public void init() {
    Measurement m1 = new Measurement(++currentId, 
        "2025-02-24 10:30:00", 23.5, "°C", 1);  // ← assetId = 1
    measurements.add(m1);
    
    Measurement m2 = new Measurement(++currentId, 
        "2025-02-24 10:32:15", 2.8, "bar", 2);  // ← assetId = 2
    measurements.add(m2);
}
```

**TIEMPO: 30 minutos**
**COMMITS: 2 ("Agregar DeviceRepository", "Agregar MeasurementRepository")**

---

### PASO 3: Creo el Service

**Archivo: DeviceService.java**

Pienso:
```
¿Qué pasa aquí?
- TODO lo que el examen pide como "reglas de negocio"
- Las VALIDACIONES
- La LÓGICA

¿Qué necesito?
- Inyección de repositorios (por setters)
- Método createDevice() con 4 validaciones
- Método updateStatus() con validación de estado
- Método deleteDevice() con validación (no si tiene mediciones)
- Método getAll() para listar

¿Dónde van las validaciones?
- AQUÍ, en el Service
- NO en Servlet (Servlet solo pasa parámetros)
- NO en Repository (Repository es tonto)
```

Código:
```java
public class DeviceService {
    
    private DeviceRepository deviceRepository;
    private MeasurementRepository measurementRepository;

    // Setters para inyección
    public void setDeviceRepository(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public void setMeasurementRepository(MeasurementRepository measurementRepository) {
        this.measurementRepository = measurementRepository;
    }

    // MÉTODO CRÍTICO: Crear con validaciones
    public boolean createDevice(String nombre, String numeroSerie, 
                               String ubicacion, String tipo, String estate) {
        
        // VALIDACIÓN 1: Nombre no nulo
        if (nombre == null || nombre.trim().isEmpty()) {
            System.out.println("ERROR: Nombre vacío");
            return false;
        }

        // VALIDACIÓN 2: Serial entre 5-20
        if (numeroSerie == null || numeroSerie.length() < 5 || numeroSerie.length() > 20) {
            System.out.println("ERROR: Serial fuera de rango");
            return false;
        }

        // VALIDACIÓN 3: Serial único
        if (deviceRepository.findByNumeroSerie(numeroSerie) != null) {
            System.out.println("ERROR: Serial duplicado");
            return false;
        }

        // Si pasó todas, guardar
        Device device = new Device();
        device.setNombre(nombre);
        device.setNumeroSerie(numeroSerie);
        device.setUbicacion(ubicacion);
        device.setTipo(tipo);
        device.setEstate(estate);

        deviceRepository.save(device);
        return true;
    }

    // MÉTODO: Actualizar estado
    public boolean updateStatus(Integer deviceId, String newStatus) {
        Device device = deviceRepository.findById(deviceId);
        if (device == null) return false;

        if (!newStatus.equals("ACTIVE") && !newStatus.equals("INACTIVE")) {
            return false;  // Estado inválido
        }

        device.setEstate(newStatus);
        deviceRepository.save(device);
        return true;
    }

    // MÉTODO CRÍTICO: Eliminar con validación
    public boolean deleteDevice(Integer deviceId) {
        Device device = deviceRepository.findById(deviceId);
        if (device == null) return false;

        // VALIDACIÓN 4: No eliminar si tiene mediciones
        int count = measurementRepository.countByAssetId(deviceId);
        if (count > 0) {
            System.out.println("ERROR: Tiene " + count + " mediciones");
            return false;
        }

        deviceRepository.delete(deviceId);
        return true;
    }

    // MÉTODO: Obtener todos
    public List<Device> getAll() {
        return deviceRepository.findAll();
    }
}
```

**TIEMPO: 20 minutos**
**COMMITS: 1 ("Agregar DeviceService con validaciones")**

---

### PASO 4: Creo applicationContext.xml

**Archivo: applicationContext.xml**

Pienso:
```
¿Qué necesito aquí?
- Declarar 3 beans: DeviceRepository, MeasurementRepository, DeviceService
- Configurar inyección: Service recibe los repositorios
- Configurar init-method: Los repos se llenan de datos iniciales

¿Cómo funciona Spring?
1. Lee este XML
2. Crea DeviceRepository (bean id="deviceRepository")
3. Llama a init() → se cargan 2 dispositivos
4. Crea MeasurementRepository (bean id="measurementRepository")
5. Llama a init() → se cargan 2 mediciones
6. Crea DeviceService (bean id="deviceService")
7. Ve: <property name="deviceRepository" ref="deviceRepository"/>
8. Llama automáticamente: deviceService.setDeviceRepository(deviceRepository)
9. Hace lo mismo con MeasurementRepository

¿El resultado?
- Todos los beans están creados e inyectados
- Los datos iniciales están cargados
- Los Servlets pueden usar esto
```

Código:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="...">

    <!-- BEAN 1: DeviceRepository -->
    <bean id="deviceRepository" 
          class="co.icesi.repositories.DeviceRepository" 
          init-method="init">
        <!-- init-method="init" → Spring llama a init() automáticamente -->
        <!-- Resultado: Se cargan 2 dispositivos iniciales -->
    </bean>

    <!-- BEAN 2: MeasurementRepository -->
    <bean id="measurementRepository" 
          class="co.icesi.repositories.MeasurementRepository" 
          init-method="init">
        <!-- Resultado: Se cargan 2 mediciones iniciales -->
    </bean>

    <!-- BEAN 3: DeviceService (con inyección) -->
    <bean id="deviceService" 
          class="co.icesi.services.DeviceService">
        <!-- Inyectar DeviceRepository -->
        <property name="deviceRepository" ref="deviceRepository"/>
        
        <!-- Inyectar MeasurementRepository -->
        <property name="measurementRepository" ref="measurementRepository"/>
    </bean>

</beans>
```

**¿Qué pasa cuando cargamos esto?**

```
Spring lee XML
    ↓
Crea DeviceRepository
    ↓
Llama: deviceRepository.init()
    ↓
Ahora hay 2 dispositivos en memoria:
  Device(1, "Sensor Temperatura", "TEMP-001-5CH", ...)
  Device(2, "Sensor Presión", "PRES-002-4GT", ...)
    ↓
Crea MeasurementRepository
    ↓
Llama: measurementRepository.init()
    ↓
Ahora hay 2 mediciones en memoria:
  Measurement(1, "2025-02-24 10:30:00", 23.5, "°C", 1)
  Measurement(2, "2025-02-24 10:32:15", 2.8, "bar", 2)
    ↓
Crea DeviceService
    ↓
Llama: deviceService.setDeviceRepository(deviceRepository)
    ↓
Llama: deviceService.setMeasurementRepository(measurementRepository)
    ↓
Ahora DeviceService tiene referencias a ambos repos
    ↓
TODO LISTO PARA USAR
```

**TIEMPO: 10 minutos**
**COMMITS: 1 ("Agregar configuración Spring en XML")**

---

### PASO 5: Creo Initializer.java

**Archivo: Initializer.java**

Pienso:
```
¿Por qué existe esto?
- Tomcat no sabe nada de Spring
- Necesito decirle: "Cuando arranques, carga Spring"
- Esta clase implementa WebApplicationInitializer
- Tomcat la descubre automáticamente

¿Qué hace?
1. Crea un contexto Spring
2. Carga applicationContext.xml
3. Registra un listener que mantiene el contexto vivo
4. Los Servlets pueden acceder al contexto

¿Por qué es importante?
- SIN esto, los Servlets no pueden obtener los beans
- CON esto, Spring está disponible en toda la app
```

Código:
```java
public class Initializer implements WebApplicationInitializer {

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        // 1. Crear contexto Spring
        XmlWebApplicationContext context = new XmlWebApplicationContext();
        
        // 2. Cargar configuración XML
        context.setConfigLocation("classpath:applicationContext.xml");
        
        // 3. Registrar listener que mantiene contexto vivo
        servletContext.addListener(new ContextLoaderListener(context));
        
        System.out.println("✓ Spring Context inicializado");
    }
}
```

**¿Cuándo se ejecuta?**
```
1. Tomcat arranca
2. Descubre que existe Initializer (implementa WebApplicationInitializer)
3. Llama a onStartup()
4. Se carga applicationContext.xml
5. Se crean todos los beans
6. Se cargan datos iniciales
7. Ahora Spring está listo
8. Los Servlets pueden usarlo
```

**TIEMPO: 5 minutos**
**COMMITS: 1 ("Agregar Initializer")**

---

### PASO 6: Creo los Servlets

Ahora que TODO existe (Modelos, Repos, Service, XML, Initializer), creo los Servlets.

**Archivo: AddDeviceServlet.java**

Pienso:
```
¿Qué hace este servlet?
- Recibe POST /add-device con JSON
- Extrae parámetros del JSON
- Llama a Service para crear (con validaciones)
- Retorna JSON indicando éxito o error

¿Cómo obtiene el Service?
- En init(): obtiene contexto Spring
- Obtiene el bean DeviceService del contexto
- Lo guarda en una variable para usarlo

¿Flujo?
doPost() → obtener contexto → obtener Service → 
    extraer JSON → llamar Service → retornar JSON
```

Código:
```java
@WebServlet("/add-device")
public class AddDeviceServlet extends HttpServlet {

    private DeviceService deviceService;

    @Override
    public void init() throws ServletException {
        // 1. Obtener contexto Spring
        ApplicationContext context = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());
        
        // 2. Obtener el bean del contexto
        deviceService = context.getBean(DeviceService.class);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // 1. Leer JSON del cuerpo
            BufferedReader reader = req.getReader();
            StringBuilder jsonString = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonString.append(line);
            }

            // 2. Parsear JSON
            JsonObject json = gson.fromJson(jsonString.toString(), JsonObject.class);

            // 3. Extraer parámetros
            String nombre = json.get("nombre").getAsString();
            String numeroSerie = json.get("numeroSerie").getAsString();
            String ubicacion = json.get("ubicacion").getAsString();
            String tipo = json.get("tipo").getAsString();
            String estado = json.get("estado").getAsString();

            // 4. Llamar al Service (aquí ocurren las validaciones)
            boolean success = deviceService.createDevice(
                nombre, numeroSerie, ubicacion, tipo, estado);

            // 5. Preparar respuesta
            JsonObject response = new JsonObject();
            response.addProperty("success", success);
            response.addProperty("message", 
                success ? "Dispositivo creado" : "Error al crear");

            // 6. Enviar respuesta
            resp.getWriter().println(gson.toJson(response));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject error = new JsonObject();
            error.addProperty("success", false);
            error.addProperty("message", "Error: " + e.getMessage());
            resp.getWriter().println(gson.toJson(error));
        }
    }
}
```

**¿Qué NUNCA hace este Servlet?**
```
❌ NUNCA valida (eso lo hace Service)
❌ NUNCA accede a Repository (eso lo hace Service)
❌ NUNCA guarda en la base de datos (eso lo hace Repository)

✅ SOLO:
- Recibe HTTP
- Extrae parámetros
- Llama al Service
- Retorna respuesta
```

**Servlets 2 y 3:** UpdateStatusServlet y ListDevicesServlet son similares (pero ver el código completo)

**TIEMPO: 30 minutos**
**COMMITS: 3 ("Agregar AddDeviceServlet", "Agregar UpdateStatusServlet", "Agregar ListDevicesServlet")**

---

## FASE 4: VERIFICACIÓN (Pruebas)

Una vez que todo está hecho:

### Paso 4.1: Compilo
```bash
mvn clean package
# Esto crea: target/iot-management.war
```

Si hay errores → vuelvo y reviso el código.

### Paso 4.2: Despliego
```bash
cp target/iot-management.war $TOMCAT_HOME/webapps/
$TOMCAT_HOME/bin/shutdown.sh
$TOMCAT_HOME/bin/startup.sh
```

### Paso 4.3: Pruebo los endpoints

**Test 1: Listar dispositivos iniciales**
```bash
curl -X GET "http://localhost:8080/iot-management/list-devices"
# Debería mostrar tabla HTML con 2 dispositivos
```

**Test 2: Agregar dispositivo válido**
```bash
curl -X POST "http://localhost:8080/iot-management/add-device" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Test","numeroSerie":"TEST-0001-ABC","ubicacion":"Lab","tipo":"test","estado":"ACTIVE"}'
# Debería retornar: {"success":true,...}
```

**Test 3: Intentar agregar duplicado**
```bash
curl -X POST "http://localhost:8080/iot-management/add-device" \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Test2","numeroSerie":"TEST-0001-ABC","ubicacion":"Lab","tipo":"test","estado":"ACTIVE"}'
# Debería retornar: {"success":false,...}
```

Si algo falla → reviso logs → corrijo → recompilo.

---

## RESUMEN: ORDEN DE DESARROLLO

```
┌─────────────────────────────────────────────────────┐
│ PRIMERO: MODELOS (Device.java, Measurement.java)   │
│ - 0 dependencias                                    │
│ - Toma 10 minutos                                   │
└─────────────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────────────┐
│ SEGUNDO: REPOSITORIES                              │
│ - Dependen de: Modelos                              │
│ - Toma 30 minutos                                   │
└─────────────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────────────┐
│ TERCERO: SERVICE                                    │
│ - Depende de: Modelos, Repositories                │
│ - Toma 20 minutos                                   │
└─────────────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────────────┐
│ CUARTO: applicationContext.xml                      │
│ - Depende de: Service, Repositories                │
│ - Toma 10 minutos                                   │
└─────────────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────────────┐
│ QUINTO: Initializer.java                            │
│ - Depende de: XML                                   │
│ - Toma 5 minutos                                    │
└─────────────────────────────────────────────────────┘
            ↓
┌─────────────────────────────────────────────────────┐
│ SEXTO: SERVLETS                                     │
│ - Dependen de: TODO lo anterior                    │
│ - Toma 30 minutos                                   │
└─────────────────────────────────────────────────────┘
```

**TOTAL: ~2 horas**

---

## TABLA: ¿DÓNDE VA CADA COSA?

| Concepto | Dónde | Por qué |
|----------|-------|---------|
| **Modelos** | Clases Java (model/) | Base de todo |
| **CRUD básico** | Repository | Acceso a datos |
| **Validaciones** | Service | Lógica de negocio |
| **Inyección** | XML | Configuración Spring |
| **Inicialización** | Initializer | Spring en web |
| **HTTP** | Servlets | Recibir/responder |
| **Respuestas** | Servlets | Retornar JSON/HTML |

---

## CHECKLIST: ¿COMPLETÉ TODO?

```
Orden de desarrollo:
☐ Creé Device.java
☐ Creé Measurement.java
☐ Creé DeviceRepository.java (con init())
☐ Creé MeasurementRepository.java (con init())
☐ Creé DeviceService.java (con TODAS las validaciones)
☐ Creé applicationContext.xml (con 3 beans)
☐ Creé Initializer.java (implementa WebApplicationInitializer)
☐ Creé AddDeviceServlet.java
☐ Creé UpdateStatusServlet.java
☐ Creé ListDevicesServlet.java

Verificaciones:
☐ Compiló sin errores (mvn clean package)
☐ Los 2 dispositivos iniciales se cargan
☐ Las validaciones funcionan
☐ Los servlets responden correctamente
☐ Hice commits frecuentes

Resultados:
☐ GET /list-devices muestra 2 dispositivos
☐ POST /add-device válido → success: true
☐ POST /add-device duplicado → success: false
☐ POST /update-status → funciona
```

---

## ERRORES COMUNES Y CÓMO LOS EVITO

### Error 1: "Bean no se encuentra en el contexto"
```
Causa: Initializer no se ejecutó
Solución: Verificar que Initializer implementa WebApplicationInitializer
          y que el onStartup() carga el XML
```

### Error 2: "Validaciones no funcionan"
```
Causa: Puse validaciones en Servlet o Repository
Solución: TODAS las validaciones van en Service
```

### Error 3: "Datos se pierden entre peticiones"
```
Causa: Variable local en Servlet
Solución: Usar bean de Spring que persiste
```

### Error 4: "Inyección no funciona"
```
Causa: Mezclar @Autowired con XML
Solución: Si uso XML, usar <property>, no anotaciones
```

### Error 5: "Compilación falla"
```
Causa: Falta una dependencia en pom.xml
Solución: Verificar Spring, Jakarta Servlet, Gson están en pom.xml
```

---

## CONCLUSIÓN: MI PENSAMIENTO EN GENERAL

Cuando veo un examen Spring, pienso así:

1. **¿Qué pide?** (5 min)
   - Identifico entidades
   - Identifico relaciones
   - Identifico validaciones

2. **¿Cómo lo hago?** (5 min)
   - Diseño capas
   - Identifico dependencias
   - Decido orden de desarrollo

3. **¿Por dónde empiezo?** (120 min)
   - Modelos → Repos → Service → XML → Initializer → Servlets
   - De menos dependencias a más dependencias

4. **¿Funciona?** (30 min)
   - Compilo
   - Despliego
   - Pruebo endpoints

**La clave es ORDEN. Si sigues este flujo, nunca fallas.**

---

**Recuerda: La arquitectura es más importante que el código.**

Si entiendes DÓNDE va cada cosa, escribir el código es trivial.