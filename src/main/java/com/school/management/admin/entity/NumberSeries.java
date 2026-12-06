package com.school.management.admin.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "admin_number_series")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NumberSeries {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String department;

    @Column(nullable = false, length = 20)
    private String prefix;

    @Column(nullable = false)
    private Integer startNumber;

    @Column(nullable = false)
    private Integer endNumber;

    @Column(nullable = false)
    private Integer numberLength;

    @Column(nullable = false)
    private Integer nextNumber;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
