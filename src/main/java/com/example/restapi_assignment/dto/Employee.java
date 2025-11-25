package com.example.restapi_assignment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class Employee {

    @NotBlank(message="The name of the user cannot be blank")
    @Size(min=5,message = "name is too short")
    @Size(max=50,message=" the name is too long")
    private String name;

    @Min(value = 0,message = "the salary cannot ne negative")
    @NotNull(message="the salary cannot be empty")
    private Integer salary;

    @NotBlank(message="The address cannot be empty")
    @Size(min=5,message="the address is too short")
    @Size(max=50,message="the address is too long")
    private String address;
}
