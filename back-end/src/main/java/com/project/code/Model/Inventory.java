package com.project.code.Model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity
public class Inventory {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private long id;

   @ManyToOne
   @JsonBackReference("inventory-product")
   @JoinColumn(name = "project_id")
   private Product product;

   @ManyToOne
   @JsonBackReference("inventory-store")
   @JoinColumn(name = "store_id")
   private Store store;
   
   private Integer stockLevel;

   public Inventory() {}

   public Inventory(Product product, Store store, Integer stockLevel) {
      this.product = product;
      this.store = store;
      this.stockLevel = stockLevel;
   }
}

