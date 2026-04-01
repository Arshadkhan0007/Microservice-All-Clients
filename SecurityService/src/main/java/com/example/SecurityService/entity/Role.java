package com.example.SecurityService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "MS_ROLE")
public class Role {

    @Id
    @SequenceGenerator(name = "roleSeq", sequenceName = "MS_ROLE_SEQ")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "roleSeq")
    private Integer roleId;
    private String roleName;

}
