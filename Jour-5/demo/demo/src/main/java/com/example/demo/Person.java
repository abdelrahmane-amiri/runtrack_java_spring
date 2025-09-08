package com.example.demo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String firstName;
    private Integer age;

    // ========== CONSTRUCTEURS ==========
    
    public Person() {}
    
    public Person(String firstName, Integer age) {
        this.firstName = firstName;
        this.age = age;
    }

    // ========== GETTERS ==========
    
    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public Integer getAge() {
        return age;
    }

    // ========== SETTERS ==========
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
    
    @Override
    public String toString() {
        return "Person{id=" + id + ", firstName='" + firstName + "', age=" + age + "}";
    }
}