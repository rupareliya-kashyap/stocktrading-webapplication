package com.pirimid.stocktradingapp.service.Impl;

import com.pirimid.stocktradingapp.dto.UserCreateDTO;
import com.pirimid.stocktradingapp.dto.UserResponseDTO;
import com.pirimid.stocktradingapp.exception.EmailAlreadyRegisteredException;
import com.pirimid.stocktradingapp.exception.UserNotFoundException;
import com.pirimid.stocktradingapp.models.User;
import com.pirimid.stocktradingapp.repository.UserRepository;
import com.pirimid.stocktradingapp.service.UserService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDTO createUser(UserCreateDTO user) {

        Optional<User> userOptional = userRepository.findByEmail(user.getEmail());
        if(userOptional.isEmpty())
        {
            throw  new EmailAlreadyRegisteredException(user.getEmail() + " is already exist.");
        }
        User user1 = UserCreateDTO.ToUser(user);
        user1 = userRepository.save(user1);
        return UserResponseDTO.ToUserResponseDTO(user1);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAllUsers();
    }

    @Override
    public UserResponseDTO addBalance(UUID id, BigDecimal balance) {
        Optional<User> optionalUser = userRepository.findById(id);
        if(optionalUser.isPresent())
        {
            User user = optionalUser.get();
            user.setBalance(user.getBalance().add(balance));
            user = userRepository.save(user);
            return  UserResponseDTO.ToUserResponseDTO(user);
        }
        else
        {
            throw new UserNotFoundException("User not found with this Id: " + id);
        }
    }


}
