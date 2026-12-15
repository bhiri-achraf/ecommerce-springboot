package com.shop.ecommerce.customer.user.service;

import com.shop.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.common.web.Paging;
import com.shop.ecommerce.customer.user.dto.UserRequest;
import com.shop.ecommerce.customer.user.dto.UserResponse;
import com.shop.ecommerce.customer.user.dto.UserStats;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.entity.UserRole;
import com.shop.ecommerce.customer.user.entity.UserType;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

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

    // ---- admin table ----

    private static final Map<String, String> ADMIN_SORTS = Map.of(
            "username", "username", "email", "email", "role", "userRole", "createdAt", "createdAt");

    public PageResponse<UserResponse> findAdmin(String search, UserRole role, Boolean active, Boolean verified,
                                                int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, ADMIN_SORTS, Sort.by("username"));
        return PageResponse.from(
                userRepository.adminSearch(search.trim(), role, active, verified, pageable).map(UserResponse::from));
    }

    public UserStats stats() {
        return new UserStats(
                userRepository.count(),
                userRepository.countByUserRole(UserRole.CLIENT),
                userRepository.countByUserRole(UserRole.ADMIN) + userRepository.countByUserRole(UserRole.SUPERADMIN),
                userRepository.countByEmailVerifiedAtIsNull(),
                userRepository.countByActiveFalse());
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
