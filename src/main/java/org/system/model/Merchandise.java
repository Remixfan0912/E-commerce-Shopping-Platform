package org.system.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "merchandise")
public class Merchandise {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "name")
    private String name;

    @Column(name = "price")
    private float price;

    @Column(name = "stock")
    private int stock;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "category")
    private String category;

}