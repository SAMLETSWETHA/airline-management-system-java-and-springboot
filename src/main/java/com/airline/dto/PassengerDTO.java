package com.airline.dto;

import jakarta.validation.constraints.*;

public class PassengerDTO {

    @NotBlank(message = "Passenger name is required")
    private String name;

    @NotNull(message = "Passenger age is required")
    @Min(value = 0, message = "Age must be a valid number")
    @Max(value = 120, message = "Age must be valid")
    private Integer age;

    @NotBlank(message = "Gender is required")
    private String gender;

    private String passportNumber;

    public PassengerDTO() {
    }

    public PassengerDTO(String name, Integer age, String gender, String passportNumber) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.passportNumber = passportNumber;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }
}
