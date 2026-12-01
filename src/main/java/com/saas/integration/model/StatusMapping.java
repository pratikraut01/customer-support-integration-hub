package com.saas.integration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "status_mapping")
@Data
@NoArgsConstructor
public class StatusMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String engineeringStatus;

    @Column(nullable = false)
    private String supportStatus;

    private String description;
    private boolean active = true;
}
