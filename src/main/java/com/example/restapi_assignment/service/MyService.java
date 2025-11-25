package com.example.restapi_assignment.service;

import com.example.restapi_assignment.dao.EmployeeDao;
import com.example.restapi_assignment.dto.Employee;
import com.example.restapi_assignment.entity.EmployeeEntity;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MyService {

    private final ModelMapper model;

    private final EmployeeDao repo;

    private final Validator validator;

    public EmployeeEntity insertEmployee(@Valid Employee empDto) {

        //now we first create an entity and then have to copy from dto to entity
        EmployeeEntity empEntity = model.map(empDto, EmployeeEntity.class);

        //now set the creation time
        empEntity.setTimeCreated(LocalDateTime.now());

        //now save it to database
        try {
            EmployeeEntity save = repo.save(empEntity);
            return save;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public EmployeeEntity getEmployee(int empId) {
        Optional<EmployeeEntity> employee = repo.findById(empId);
        if (employee.isPresent())
            return employee.get();
        else
            return null;

    }

    public List<EmployeeEntity> getAllEmployee() {
        return repo.findAll();
    }

    public boolean deleteEmployee(int empId) {
        try {
            repo.deleteById(empId);
            return true;
        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }

    public EmployeeEntity updateEmployee(Employee empDto, int empId) {
        EmployeeEntity employeeEntity = model.map(empDto, EmployeeEntity.class);
        employeeEntity.setId(empId);
        employeeEntity.setTimeCreated(LocalDateTime.now());
        try {
            EmployeeEntity save = repo.save(employeeEntity);
            return save;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<String> validateKeys(Map<String, Object> emp) {

        //first we have to validate the key are correct or not

        Set<Map.Entry<String, Object>> entries = emp.entrySet();
        ArrayList<String> errorList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : entries) {
            String fieldName = entry.getKey();

            //so if the key in the map is in dto class its ok if not it will raise an exception
            try {
                Field declaredField = Employee.class.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                //current field name dont exist
                errorList.add("the field ( " + fieldName + " ) does not  exist");
            }
            //returniing invalid fields.
        }
        return errorList;
    }


    public ArrayList<String> validateValues(Map<String, Object> emp) {

        //first we have to validate the key are correct or not

        Set<Map.Entry<String, Object>> entries = emp.entrySet();
        ArrayList<String> errorList2 = new ArrayList<>();

        //this will only execute only if keys are valid
        //now have to validate the values are valid or not
        for (Map.Entry<String, Object> entry : entries) {
            String fieldName = entry.getKey();
            Object fieldValue = entry.getValue();
            //now check if the field name will have any validation error with that field value
            try{

            Set<ConstraintViolation<Employee>> constraintViolations = validator.validateValue(Employee.class, fieldName, fieldValue);
            //all validation error are in constraintViolations
            for (ConstraintViolation<Employee> violation : constraintViolations) {
                errorList2.add(violation.getMessage());
            }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            //returning validations.
        }
            return errorList2;
    }

    public EmployeeEntity partialUpdate(Map<String, Object> emp,EmployeeEntity oldEmployee) {
        EmployeeEntity updatedEmp=null;
        for(Map.Entry<String,Object> entry:emp.entrySet())
        {
            String fieldName=entry.getKey();
            Object fieldValue=entry.getValue();

            try {
                Field field = EmployeeEntity.class.getDeclaredField(fieldName);
                //to set the values
                field.setAccessible(true);
                field.set(oldEmployee,fieldValue);

            } catch (NoSuchFieldException | IllegalAccessException e) {
                e.printStackTrace();
            }
            try {
                 updatedEmp = repo.save(oldEmployee);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return updatedEmp;
    }
}