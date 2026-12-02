package com.project.code.Model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Store {

    @Id // to mark it as the primary key.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // to auto-increment it
    private Long id;

    @NotNull
    private String name;
    
    @NotNull
    @NotBlank
    private String address;

    @OneToMany(mappedBy = "store") // to reflect the one-to-many relationship with Inventory
    @JsonManagedReference("inventory-store") // to manage bidirectional relationships and avoid circular references.
    private List<Inventory> inventoryList;

    public Store(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Inventory> getInventoryList() {
        return inventoryList;
    }

    public void setInventoryList(List<Inventory> inventoryList) {
        this.inventoryList = inventoryList;
    }
}
