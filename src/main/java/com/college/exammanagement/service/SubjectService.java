package com.college.exammanagement.service;

import com.college.exammanagement.entity.Department;
import com.college.exammanagement.entity.Subject;
import com.college.exammanagement.entity.SubjectType;
import com.college.exammanagement.repository.DepartmentRepository;
import com.college.exammanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final DepartmentRepository departmentRepository;

    public SubjectService(SubjectRepository subjectRepository, DepartmentRepository departmentRepository) {
        this.subjectRepository = subjectRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Subject> findAll() {
        return subjectRepository.findAllWithDepartment();
    }

    @Transactional(readOnly = true)
    public List<Subject> searchAndFilter(Long deptId, Integer semester, String keyword) {
        return subjectRepository.searchAndFilter(deptId, semester, keyword);
    }

    @Transactional(readOnly = true)
    public List<Subject> findByDepartmentAndSemester(Long deptId, Integer semester) {
        return subjectRepository.findByDepartmentIdAndSemester(deptId, semester);
    }

    @Transactional(readOnly = true)
    public Subject findById(Long id) {
        Subject subject = subjectRepository.findByIdWithDepartment(id);
        if (subject == null) {
            throw new IllegalArgumentException("Subject not found with ID: " + id);
        }
        return subject;
    }

    @Transactional
    public Subject save(Long id, String subjectCode, String subjectName, Long departmentId,
                        Integer semester, SubjectType subjectType, Integer credits) {
        String code = subjectCode != null ? subjectCode.trim().toUpperCase() : "";
        String name = subjectName != null ? subjectName.trim() : "";
        if (code.isEmpty() || name.isEmpty() || departmentId == null || semester == null || subjectType == null) {
            throw new IllegalArgumentException("All required subject fields must be provided.");
        }
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("Selected department does not exist."));

        Subject subject;
        if (id == null) {
            if (subjectRepository.existsBySubjectCodeIgnoreCase(code)) {
                throw new IllegalArgumentException("Subject code '" + code + "' already exists.");
            }
            subject = new Subject();
        } else {
            subject = subjectRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Subject not found."));
            if (!subject.getSubjectCode().equalsIgnoreCase(code) && subjectRepository.existsBySubjectCodeIgnoreCase(code)) {
                throw new IllegalArgumentException("Subject code '" + code + "' already exists.");
            }
        }
        subject.setSubjectCode(code);
        subject.setSubjectName(name);
        subject.setDepartment(dept);
        subject.setSemester(semester);
        subject.setSubjectType(subjectType);
        subject.setCredits(credits != null ? credits : 3);
        return subjectRepository.save(subject);
    }

    @Transactional
    public void delete(Long id) {
        subjectRepository.deleteById(id);
    }
}
