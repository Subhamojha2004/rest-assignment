package com.example.restapi_assignment.dao;

import com.example.restapi_assignment.entity.EmployeeEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface EmployeeDao extends CrudRepository<EmployeeEntity,Integer> {

    //derived query
    List<EmployeeEntity> findAll();
}
