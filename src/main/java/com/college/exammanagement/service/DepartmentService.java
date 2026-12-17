package com.college.exammanagement.service;

import com.college.exammanagement.entity.Department;
import com.college.exammanagement.repository.DepartmentRepository;
import com.college.exammanagement.repository.StudentRepository;
import com.college.exammanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             StudentRepository studentRepository,
                             SubjectRepository subjectRepository) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Department findById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + id));
    }

    @Transactional
    public Department save(Department department) {
        String code = department.getCode() != null ? department.getCode().trim().toUpperCase() : "";
        String name = department.getName() != null ? department.getName().trim() : "";
        if (code.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Department code and name are required.");
        }

        if (department.getId() == null) {
            if (departmentRepository.existsByCodeIgnoreCase(code)) {
                throw new IllegalArgumentException("Department code '" + code + "' already exists.");
            }
            if (departmentRepository.existsByNameIgnoreCase(name)) {
                throw new IllegalArgumentException("Department name '" + name + "' already exists.");
            }
            department.setCode(code);
            department.setName(name);
            return departmentRepository.save(department);
        } else {
            Department existing = findById(department.getId());
            departmentRepository.findByCodeIgnoreCase(code).ifPresent(other -> {
                if (!other.getId().equals(existing.getId())) {
                    throw new IllegalArgumentException("Department code '" + code + "' already exists.");
                }
            });
            departmentRepository.findByNameIgnoreCase(name).ifPresent(other -> {
                if (!other.getId().equals(existing.getId())) {
                    throw new IllegalArgumentException("Department name '" + name + "' already exists.");
                }
            });
            existing.setCode(code);
            existing.setName(name);
            existing.setHodName(department.getHodName());
            existing.setDescription(department.getDescription());
            return departmentRepository.save(existing);
        }
    }

    @Transactional
    public void delete(Long id) {
        if (studentRepository.countByDepartmentId(id) > 0) {
            throw new IllegalStateException("Cannot delete department because students are assigned to it.");
        }
        if (subjectRepository.countByDepartmentId(id) > 0) {
            throw new IllegalStateException("Cannot delete department because subjects are assigned to it.");
        }
        departmentRepository.deleteById(id);
    }
}
