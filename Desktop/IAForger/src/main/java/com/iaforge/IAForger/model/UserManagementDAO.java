package com.iaforge.IAForger.model;

import java.util.List;

public interface UserManagementDAO {
    List<User> getAllUsers();
    User getUserById(Long id);
    User getUserByUsername(String username);
    boolean addUser(User user);
    boolean updateUser(User user);
    boolean deleteUser(Long id);
    boolean updateUserRole(Long id, String newRole);
    boolean resetUserPassword(Long id, String newHashedPassword, String newSalt);
}

