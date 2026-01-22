package com.example.demo.repository;

import com.example.demo.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // 根据员工编号查询
    Employee findByEmployeeId(String employeeId);

    // 根据工号查询
    Employee findByJobNumber(String jobNumber);

    // 根据手机号查询
    Employee findByPhone(String phone);

    // 模糊查询（姓名、工号、手机号）
    Page<Employee> findByNameContainingOrJobNumberContainingOrPhoneContaining(
            String name, String jobNumber, String phone, Pageable pageable);

    // 根据部门查询
    Page<Employee> findByDepartment(String department, Pageable pageable);

    // 根据状态查询
    Page<Employee> findByStatus(String status, Pageable pageable);

    // 根据部门和状态查询
    Page<Employee> findByDepartmentAndStatus(String department, String status, Pageable pageable);

    // 多条件查询
    @Query("SELECT e FROM Employee e WHERE " +
            "(:keyword IS NULL OR e.name LIKE %:keyword% OR e.jobNumber LIKE %:keyword% OR e.phone LIKE %:keyword%) AND " +
            "(:department IS NULL OR e.department = :department) AND " +
            "(:status IS NULL OR e.status = :status)")
    Page<Employee> findEmployeesByCriteria(
            @Param("keyword") String keyword,
            @Param("department") String department,
            @Param("status") String status,
            Pageable pageable);
}
