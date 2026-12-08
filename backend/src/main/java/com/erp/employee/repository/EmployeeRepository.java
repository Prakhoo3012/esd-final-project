package com.erp.employee.repository;

import com.erp.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByEmployeeCodeIgnoreCase(String code);
    boolean existsByEmployeeCodeIgnoreCaseAndIdNot(String code, Long id);
    long countByDepartmentId(Long departmentId);
    Optional<Employee> findByEmailIgnoreCase(String email);

    @Query("""
           select e from Employee e
           where (:deptId is null or e.department.id = :deptId)
             and (:q = '' or lower(e.firstName) like lower(concat('%', :q, '%'))
                          or lower(e.lastName)  like lower(concat('%', :q, '%'))
                          or lower(e.email)     like lower(concat('%', :q, '%'))
                          or lower(e.employeeCode) like lower(concat('%', :q, '%')))
           """)
    Page<Employee> search(@Param("q") String q, @Param("deptId") Long deptId, Pageable pageable);

    /** Highest numeric suffix among codes shaped like EMP00012. */
    @Query(value = "select coalesce(max(cast(substring(employee_code, 4) as unsigned)), 0) "
                 + "from employees where employee_code regexp '^EMP[0-9]+$'", nativeQuery = true)
    long maxEmployeeNumber();
}
