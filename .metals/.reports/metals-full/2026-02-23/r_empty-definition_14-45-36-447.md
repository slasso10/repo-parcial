error id: file:///C:/workspace/Semestre%206/Compunet-II/Repo%20Parcial/autowired.java:
file:///C:/workspace/Semestre%206/Compunet-II/Repo%20Parcial/autowired.java
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 1433
uri: file:///C:/workspace/Semestre%206/Compunet-II/Repo%20Parcial/autowired.java
text:
```scala
// ============================================================
// @AUTOWIRED - INYECCIÓN POR TIPO
// En lugar de XML, el desarrollador mueve la config al código
// usando anotaciones. Spring usa BeanPostProcessors + Reflection
// para buscar la anotación y obtener el bean del contexto.
// ============================================================

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// ---- Opción 1: Setter Injection con @Autowired ----
@Component
public class EmployeeServiceImpl implements EmployeeService {

    private EmployeeDao dao;

    @Autowired  // Spring inyecta el bean de tipo EmployeeDao automáticamente
    public void setDao(EmployeeDao dao) {
        this.dao = dao;
    }
}

// ---- Opción 2: Field Injection (más común, sin setter) ----
@Component
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired  // Inyección directa en el campo via reflection
    private EmployeeDao dao;
    // ⚠ Más conciso pero dificulta testing unitario
}

// ---- Opción 3: Constructor Injection (recomendado) ----
@Component
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeDao dao;

    @Autowired  // En clases con 1 solo constructor, @Autowired es opcional en Spring 4.3+
    public EmployeeServiceImpl(EmployeeDao dao) {
        this.dao = d@@ao;
    }
}

// ---- Opción 4: Inyectar en método con múltiples parámetros ----
@Component
public class DepartmentService {

    private EmployeeDao employeeDao;
    private DepartmentDao departmentDao;

    @Autowired  // Todos los args se resuelven automáticamente por tipo
    public void setup(EmployeeDao eDao, DepartmentDao dDao) {
        this.employeeDao = eDao;
        this.departmentDao = dDao;
    }
}

// ---- Opción 5: Inyectar colección (todos los beans del tipo) ----
@Component
public class ReportService {

    @Autowired  // Inyecta TODOS los beans que implementen Validator
    private List<Validator> validators;
}

// ============================================================
// CÓMO FUNCIONA INTERNAMENTE:
// 1. IoC infla el bean (constructor → setter injection)
// 2. BeanPostProcessor registrado escanea el bean con reflection
// 3. Encuentra @Autowired en campos/métodos
// 4. Busca en el ApplicationContext un bean del tipo correcto
// 5. Lo inyecta en el bean siendo procesado
// ============================================================
```


#### Short summary: 

empty definition using pc, found symbol in pc: 