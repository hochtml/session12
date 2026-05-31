package com.example.session10.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.session10.exception.CustomException;
import com.example.session10.model.dto.request.EmployeeCreateDTO; // 1. Bổ sung import DTO này
import com.example.session10.model.entity.Employee;
import com.example.session10.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private Cloudinary cloudinary;

    public Employee addEmployee(EmployeeCreateDTO employeeCreateDTO) {
        if (employeeCreateDTO.getAvatarFile() == null || employeeCreateDTO.getAvatarFile().isEmpty()) {
            throw new CustomException("File avatar cannot be empty");
        }

        try {
            // Upload ảnh lên Cloudinary
            Map upload = cloudinary.uploader()
                    .upload(employeeCreateDTO.getAvatarFile().getBytes(), ObjectUtils.emptyMap());

            // 2. SỬA TẠI ĐÂY: Thay đổi toàn bộ .getClass() thành các hàm .set() chuẩn
            Employee employee = new Employee();
            employee.setEmail(employeeCreateDTO.getEmail());
            employee.setAvatarUrl(upload.get("secure_url").toString());
            employee.setDepartment(employeeCreateDTO.getDepartment());
            employee.setFullName(employeeCreateDTO.getFullName());

            // Lưu vào database và trả về kết quả
            return employeeRepository.save(employee);

        } catch (Exception e) {
            throw new CustomException(e.getMessage());
        }
    }
}