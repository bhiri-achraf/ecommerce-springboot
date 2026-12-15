package com.shop.ecommerce.customer.user.controller;

import com.shop.ecommerce.common.web.PageResponse;
import com.shop.ecommerce.customer.user.dto.UserRequest;
import com.shop.ecommerce.customer.user.dto.UserResponse;
import com.shop.ecommerce.customer.user.dto.UserStats;
import com.shop.ecommerce.customer.user.entity.UserRole;
import com.shop.ecommerce.customer.user.entity.UserType;
import com.shop.ecommerce.customer.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class UserController {

    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ---- lists ----

    // /api/admin/users?search=ali&role=CLIENT&active=true&verified=false&page=0&size=10&sort=username,asc
    @GetMapping
    public PageResponse<UserResponse> findAll(@RequestParam(defaultValue = "") String search,
                                              @RequestParam(required = false) UserRole role,
                                              @RequestParam(required = false) Boolean active,
                                              @RequestParam(required = false) Boolean verified,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) String sort){
        return userService.findAdmin(search, role, active, verified, page, size, sort);
    }

    @GetMapping("/stats")
    public UserStats stats(){
        return userService.stats();
    }

    // /find-by-role?role=ADMIN
    @GetMapping("/find-by-role")
    public List<UserResponse> findByUserRole(@RequestParam UserRole role){
        return userService.findByUserRole(role);
    }

    // /find-by-type?type=COMPANY
    @GetMapping("/find-by-type")
    public List<UserResponse> findByUserType(@RequestParam UserType type){
        return userService.findByUserTypeAndActiveTrue(type);
    }

    // /find-by-username?username=ali
    @GetMapping("/find-by-username")
    public List<UserResponse> findByUsername(@RequestParam String username){
        return userService.findByUsernameContainingIgnoreCase(username);
    }

    // /find-by-email?email=ali@example.com
    @GetMapping("/find-by-email")
    public List<UserResponse> findByEmail(@RequestParam String email){
        return userService.findByEmail(email);
    }

    @GetMapping("/find-by-active")
    public List<UserResponse> findByActiveTrue(){
        return userService.findByActiveTrue();
    }

    @GetMapping("/find-not-verified")
    public List<UserResponse> findNotVerified(){
        return userService.findByEmailVerifiedAtIsNull();
    }

    // ---- one user ----

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Integer id){
        return userService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest userRequest){
        return userService.create(userRequest);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Integer id, @Valid @RequestBody UserRequest userRequest){
        return userService.update(id, userRequest);
    }

    @PostMapping("/{id}/verify-email")
    public UserResponse verifyEmail(@PathVariable Integer id){
        return userService.verifyEmail(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Integer id){
        userService.deactivate(id);
    }
}
