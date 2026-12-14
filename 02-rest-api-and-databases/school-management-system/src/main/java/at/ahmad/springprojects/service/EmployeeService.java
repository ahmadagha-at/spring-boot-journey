package at.ahmad.springprojects.service;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.exception.EmailAlreadyExistsException;
import at.ahmad.springprojects.exception.EmployeeNotFoundException;
import at.ahmad.springprojects.exception.InvalidPersonIdException;
import at.ahmad.springprojects.model.Employee;
import at.ahmad.springprojects.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<EmployeeResponseDto> findAll() {
        return employeeRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public EmployeeResponseDto findById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return toResponseDto(employee);
    }

    public EmployeeResponseDto create(CreateEmployeeDto dto) {
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        Employee employee = new Employee();
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(dto.getPosition());

        Employee saved = employeeRepository.save(employee);
        validateEmployeeId(saved.getId());
        return toResponseDto(saved);
    }

    public EmployeeResponseDto update(Long id, UpdateEmployeeDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        if (!employee.getEmail().equals(dto.getEmail()) && employeeRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPosition(dto.getPosition());

        Employee saved = employeeRepository.save(employee);
        return toResponseDto(saved);
    }

    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        employeeRepository.deleteById(id);
    }

    private void validateEmployeeId(Long id) {
        String idStr = String.valueOf(id);
        if (!idStr.startsWith("3")) {
            throw new InvalidPersonIdException("Employee ID must start with 3. Got: " + id);
        }
    }

    private EmployeeResponseDto toResponseDto(Employee employee) {
        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmail(employee.getEmail());
        dto.setPosition(employee.getPosition());
        return dto;
    }
}
