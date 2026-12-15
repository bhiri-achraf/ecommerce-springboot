package com.shop.ecommerce.customer.address.service;

import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.customer.address.dto.AddressRequest;
import com.shop.ecommerce.customer.address.dto.AddressResponse;
import com.shop.ecommerce.customer.address.entity.Address;
import com.shop.ecommerce.customer.address.repository.AddressRepository;
import com.shop.ecommerce.customer.user.entity.User;
import com.shop.ecommerce.customer.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AddressService {

    private  final AddressRepository addressRepository;
    private  final UserRepository userRepository;
    public AddressService(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }
    public List<AddressResponse> findAll(Integer userId) {
        getUserOrThrow(userId);
        return addressRepository.findByUserIdOrderByDefaultAddressDescIdAsc(userId)
                .stream().map(AddressResponse::from).toList();
    }


    public AddressResponse findById(Integer userId, Integer id) {
        return AddressResponse.from(getOrThrow(userId, id));
    }
    @Transactional
    public AddressResponse create(Integer userId, AddressRequest request) {
        User user = getUserOrThrow(userId);
        Address address = new Address();
        address.setUser(user);
        apply(address, request);
        return AddressResponse.from(addressRepository.save(address));
    }
    @Transactional
    public AddressResponse update(Integer userId, Integer id, AddressRequest request) {
        Address address = getOrThrow(userId, id);
        apply(address, request);
        return AddressResponse.from(address);
    }
    @Transactional
    public void delete(Integer userId, Integer id) {
        addressRepository.delete(getOrThrow(userId, id));
    }

    private Address getOrThrow(Integer userId, Integer id) {
        return addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Address not found: " + id));
    }
    private void apply(Address address, AddressRequest request) {
        boolean wantsDefault = request.defaultAddress() != null && request.defaultAddress();
        if (wantsDefault) {
            removeOldDefault(address.getUser().getId());
        }
        address.setDefaultAddress(wantsDefault);
        address.setLabel(request.label());
        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setLine1(request.line1());
        address.setLine2(request.line2());
        address.setCity(request.city());
        address.setGovernorate(request.governorate());
        address.setZipCode(request.zipCode());
        address.setCountry(request.country() == null ? "TN" : request.country());
    }
    private void removeOldDefault(Integer userId) {
        for (Address old : addressRepository.findByUserIdAndDefaultAddressTrue(userId)) {
            old.setDefaultAddress(false);
        }
    }
    private User getUserOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }

}
