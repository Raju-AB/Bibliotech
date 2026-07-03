package com.infosys.library_management.dto.payload;

import java.time.LocalDateTime;
import com.infosys.library_management.dto.Role;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private int id;
    private String username;
    private String name;
    private String email;
    private String phone;
    private String address;
    private Role role;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
}
