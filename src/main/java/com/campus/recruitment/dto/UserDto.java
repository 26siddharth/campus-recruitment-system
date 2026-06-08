package com.campus.recruitment.dto;

import com.campus.recruitment.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private Boolean approved;
    private String branch;
private Integer batch;
private String verificationStatus;
}
