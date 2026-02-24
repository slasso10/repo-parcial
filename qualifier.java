// ============================================================
// @QUALIFIER - RESOLVER AMBIGÜEDAD EN @AUTOWIRED
// Cuando hay MÚLTIPLES beans del mismo tipo, @Autowired
// falla con NoUniqueBeanDefinitionException.
// @Qualifier especifica cuál bean inyectar exactamente.
// ============================================================

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

// Situación problemática: dos implementaciones de EmployeeDao
@Component
public class EmployeeDaoImpl implements EmployeeDao {
    // Implementación real
}

@Component
public class EmployeeDaoNull implements EmployeeDao {
    // Implementación nula / de testing
    @Override
    public Collection<Employee> getEmployeesForDepartment(long department) {
        return null;
    }
}

// ============================================================
// SOLUCIÓN 1: Nombrar el campo igual que el id del bean
// Spring busca primero por tipo, luego por nombre si hay ambigüedad
// ============================================================
@Component(value = "emplService")
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeDao employeeDaoImpl; // Nombre = id del bean → inyecta EmployeeDaoImpl
}

// ============================================================
// SOLUCIÓN 2: @Qualifier con el id del bean
// ============================================================
@Component(value = "emplService")
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    @Qualifier("employeeDaoImpl")  // Especifica el bean por su id
    private EmployeeDao dao;
}

// ============================================================
// SOLUCIÓN 3: @Qualifier en el bean + @Qualifier en la inyección
// Más robusto: no depende del nombre de clase
// ============================================================

// En el bean a inyectar:
@Component
@Qualifier("daoImpl")  // Etiqueta personalizada, independiente del id
public class EmployeeDaoImpl implements EmployeeDao { }

// En el bean que lo usa:
@Component(value = "emplService")
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    @Qualifier("daoImpl")  // Coincide con la etiqueta del bean
    private EmployeeDao dao;
}

// ============================================================
// RESUMEN DE ESTRATEGIAS:
//
// Opción 1: private EmployeeDao employeeDaoImpl;     ← nombre = bean id
// Opción 2: @Qualifier("employeeDaoImpl")            ← id del bean
// Opción 3: @Qualifier("daoImpl") en ambos lados    ← qualifier custom
//
// REGLA: Si solo hay un candidato, @Qualifier no hace falta.
// Si hay múltiples, Spring lanza excepción → necesitas qualificar.
// ============================================================