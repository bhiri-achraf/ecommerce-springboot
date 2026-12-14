package com.shop.ecommerce.user;

import com.shop.ecommerce.common.ConflictException;
import com.shop.ecommerce.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService  {

    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> findAll(){
        return userRepository.findAllByOrderByUsernameAscIdAsc().stream().map(UserResponse::from).toList();
    }

    public List<UserResponse> findByEmail(String email){
        return userRepository.findByEmail(email).stream().map(UserResponse::from).toList();
    }
    public List<UserResponse> findByUserRole(UserRole role){
        return userRepository.findByUserRole(role).stream().map(UserResponse::from).toList();
    }
    public List<UserResponse> findByActiveTrue(){
        return userRepository.findByActiveTrue().stream().map(UserResponse::from).toList();
    }
    public List<UserResponse> findByUserTypeAndActiveTrue(UserType userType){
        return userRepository.findByUserTypeAndActiveTrue(userType).stream().map(UserResponse::from).toList();
    }
    public List<UserResponse> findByUsernameContainingIgnoreCase(String part){
        return userRepository.findByUsernameContainingIgnoreCase(part).stream().map(UserResponse::from).toList();
    }
    public List<UserResponse> findByEmailVerifiedAtIsNull(){
        return userRepository.findByEmailVerifiedAtIsNull().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse create(UserRequest userRequest){
        if(userRepository.existsByEmail(userRequest.email())){
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        apply(user,userRequest);
        return UserResponse.from(userRepository.save(user));
    }
    @Transactional
    public UserResponse update(Integer id,UserRequest userRequest){
        User user = getOrThrow(id);
        if(userRepository.existsByEmailAndIdNot(userRequest.email(),id)){
            throw new ConflictException("Email already exists");
        }
        if (!user.getEmail().equals(userRequest.email())) {
            user.setEmailVerifiedAt(null);
        }
        apply(user,userRequest);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse deactivate(Integer id){
        getOrThrow(id).setActive(false);
        return UserResponse.from(getOrThrow(id));
    }


    public UserResponse findById(int id){
        return UserResponse.from(getOrThrow(id));
    }

    @Transactional
    public UserResponse verifyEmail(Integer id) {
        User user = getOrThrow(id);
        user.setEmailVerifiedAt(Instant.now());
        return UserResponse.from(user);
    }



    private User getOrThrow(int id){
        return userRepository.findById(id).orElseThrow(()-> new NotFoundException("User not found"));
    }
    private void apply(User user, UserRequest userRequest){
        user.setActive(userRequest.active() == null || userRequest.active());
        user.setEmail(userRequest.email());
        user.setUsername(userRequest.username());
        user.setAvatarUrl(userRequest.avatarUrl());
        user.setUserRole(userRequest.userRole() == null ? UserRole.CLIENT : userRequest.userRole());
        user.setUserType(userRequest.userType() == null ? UserType.PERSON : userRequest.userType());
        user.setCompanyRef(userRequest.companyRef());
        user.setPhoneNumber(userRequest.phoneNumber());

    }
}
