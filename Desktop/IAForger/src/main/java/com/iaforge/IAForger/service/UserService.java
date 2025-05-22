package com.iaforge.IAForger.service;

import com.iaforge.IAForger.DTO.UserRequestDTO;
import com.iaforge.IAForger.DTO.UserResponseDTO;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.repository.PurchaseRepository;
import org.jetbrains.annotations.NotNull;

public class UserService {
    private final PurchaseRepository purchaseRepository;
    private final ProductService productService;
    private final UserService userService;

    public UserService(PurchaseRepository purchaseRepository, ProductService productService, UserService userService) {
        this.purchaseRepository = purchaseRepository;
        this.productService = productService;
        this.userService = userService;
    }

    public UserResponseDTO createUser(User user){

    }
    public Long checkBalance(@NotNull User user){
        return user.getBalance();
    }
    public UserRequestDTO withdrawBalance(@NotNull User user, Long value){
        if(user.getBalance() < value){
            return;
        }
        else if(user.getBalance() == value){
            return "Sure?";
        }
    }
    public User findByID(Long id){
    }

    public User setNewBalance(@NotNull User user, Long amount){
        user.setBalance(amount);
    }


}
