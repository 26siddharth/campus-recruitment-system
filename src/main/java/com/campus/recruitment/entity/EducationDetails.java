package com.campus.recruitment.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "education_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private StudentDetails student;

    @Enumerated(EnumType.STRING)
    private EducationLevel level;

    private String instituteName;

    private Double percentage;

    private Integer passingYear;

    @Column(name = "course_name")
    private String courseName;

    @Enumerated(EnumType.STRING)
    @Column(name = "score_type")
    private ScoreType scoreType;

    @Column(name = "score_value")
    private Double scoreValue;

}