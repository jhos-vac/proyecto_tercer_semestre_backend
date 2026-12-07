package com.example.proyecto_tercer_semestre_backend.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "projects")
class Project(
    @Column(nullable = false, length = 150)
    var title: String,

    var budget: BigDecimal? = null,

    @Column(length = 1000)
    var description: String? = null,

    var deadline: LocalDate? = null,

    var workLevel: String? = null,

    var workType: String? = null,

    @ManyToMany
    @JoinTable(
        name = "project_skill",
        joinColumns = [JoinColumn(name = "project_id")],
        inverseJoinColumns = [JoinColumn(name = "skill_id")],
    )
    var skills: MutableSet<Skill> = mutableSetOf(),

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
)
