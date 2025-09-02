package com.yama.backend.dto;

import com.yama.backend.model.User;
import jakarta.validation.constraints.NotNull;

public class UserRoleUpdateRequest {
    
    @NotNull(message = "Role is required")
    private User.Role role;
    
    public UserRoleUpdateRequest() {}
    
    public UserRoleUpdateRequest(User.Role role) {
        this.role = role;
    }
    
    public User.Role getRole() {
        return role;
    }
    
    public void setRole(User.Role role) {
        this.role = role;
    }
}
