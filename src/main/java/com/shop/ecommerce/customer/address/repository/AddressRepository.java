package com.shop.ecommerce.customer.address.repository;

import com.shop.ecommerce.customer.address.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Integer> {
    List<Address> findByUserIdOrderByDefaultAddressDescIdAsc(Integer userId);
    Optional<Address> findByIdAndUserId(Integer id, Integer userId);
    List<Address> findByUserIdAndDefaultAddressTrue(Integer userId);
}
