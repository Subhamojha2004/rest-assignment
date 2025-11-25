package com.example.restapi_assignment.controller;

import com.example.restapi_assignment.dto.Employee;
import com.example.restapi_assignment.entity.EmployeeEntity;
import com.example.restapi_assignment.service.MyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MyController {

    //constructor injection field must be final
    private final MyService service;

    @PostMapping("/employee")
    public ResponseEntity<?> insertEmployee(@RequestBody @Valid Employee empDto, BindingResult bg)
    {
        // dto received
        // now if there are any errors then send all the validation errors in the response
        if(bg.hasErrors())
        {
            ArrayList<String> errorList= new ArrayList<>();
            List<ObjectError> allErrors = bg.getAllErrors();
            for(ObjectError error:allErrors)
            {
                errorList.add(error.getDefaultMessage());
            }
            return new ResponseEntity<>(errorList,HttpStatus.BAD_REQUEST);

        }
        // if there are  no errors then move to the service layer and perfrom business logic
        EmployeeEntity employeeEntity = service.insertEmployee(empDto);
        {
            if(employeeEntity==null)
                return new ResponseEntity(employeeEntity,HttpStatus.INTERNAL_SERVER_ERROR);
            else
            {
                Map<Object,Object> response= new HashMap<>();
                response.put("message","success");
                response.put("data",employeeEntity);
                return new ResponseEntity<>(response,HttpStatus.CREATED);
            }

        }
    }

    @GetMapping("/employee/{id}")
    public ResponseEntity<?> getEmployees(@PathVariable("id") int empId)
    {
        EmployeeEntity employee = service.getEmployee(empId);
        if(employee==null)
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        else
        {
            return new ResponseEntity<>(employee,HttpStatus.OK);
        }
    }

    @GetMapping("/employee")
    public ResponseEntity<?> getAllEmployee()
    {
        List<EmployeeEntity> allEmployee = service.getAllEmployee();
        return new ResponseEntity<>(allEmployee,HttpStatus.OK);
    }

    @DeleteMapping("/employee/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable("id") int empId)
    {
        boolean result = service.deleteEmployee(empId);
        if(result)
        {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/employee/{id}")
    public ResponseEntity<?> updateEmployee(@RequestBody @Valid Employee empDto,@PathVariable("id") int empId,BindingResult bg)
    {
        if(bg.hasErrors())
        {
            ArrayList<String> errorList= new ArrayList<>();
            List<ObjectError> allErrors = bg.getAllErrors();
            for(ObjectError error:allErrors)
            {
                errorList.add(error.getDefaultMessage());
            }
            return new ResponseEntity<>(errorList,HttpStatus.BAD_REQUEST);

        }
        else {
            EmployeeEntity employee = service.getEmployee(empId);
            if(employee==null)
            {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            else
            {
                EmployeeEntity employeeEntity = service.updateEmployee(empDto, empId);
                if(employeeEntity==null)
                    return new ResponseEntity(employeeEntity,HttpStatus.INTERNAL_SERVER_ERROR);
                else
                {
                    Map<Object,Object> response= new HashMap<>();
                    response.put("message","updated");
                    response.put("data",employeeEntity);
                    return new ResponseEntity<>(response,HttpStatus.CREATED);
                }
            }
        }
    }

    @PatchMapping("/employee/{id}")
    public ResponseEntity<?> partialUpdate(@PathVariable("id") int empId,@RequestBody Map<String,Object> emp)
    {
        EmployeeEntity oldEmployee = service.getEmployee(empId);
        if(oldEmployee==null)
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        else
        {
            // now the user exists
            ArrayList<String> errorList = service.validateKeys(emp);
            if(errorList.isEmpty())
            {
                //keys are valid
                //go to next validate values
                ArrayList<String> errorList2 = service.validateValues(emp);
                if(errorList2.isEmpty())
                {
                    //values are valid
                    //get the old obj and update it
                    EmployeeEntity updatedEmployee = service.partialUpdate(emp, oldEmployee);
                    if(updatedEmployee==null)
                    {
                        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
                    }
                    else
                    {
                        Map<String,Object> response=new HashMap<>();
                        response.put("message","update sucess");
                        response.put("data",updatedEmployee);
                        return new ResponseEntity<>(response,HttpStatus.INTERNAL_SERVER_ERROR);

                    }
                }
                else {
                return new ResponseEntity<>(errorList2,HttpStatus.BAD_REQUEST);

                }
            }
            else
            {
                //keys are not valid
                return new ResponseEntity<>(errorList,HttpStatus.BAD_REQUEST);
            }
        }
    }
}
