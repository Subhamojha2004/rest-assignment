package com.example.restapi_assignment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name="Employee1")
public class EmployeeEntity {
    @Id
    @GeneratedValue(strategy=  GenerationType.IDENTITY)
    private int id;
    private String name;
    private Integer salary;
    private String address;

    //to be generated
    private LocalDateTime timeCreated;
}
