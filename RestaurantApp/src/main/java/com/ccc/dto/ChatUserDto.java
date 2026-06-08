package com.ccc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatUserDto {

    private Integer id;
    private String firstName;
    private String lastName;
    private String username;
    private String avatar;
    private String userRole;
}
