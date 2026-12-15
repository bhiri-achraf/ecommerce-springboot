package com.shop.ecommerce.sales.shipping.service;

import com.shop.ecommerce.common.exception.NotFoundException;
import com.shop.ecommerce.sales.shipping.dto.ShippingMethodRequest;
import com.shop.ecommerce.sales.shipping.dto.ShippingMethodResponse;
import com.shop.ecommerce.sales.shipping.entity.ShippingMethod;
import com.shop.ecommerce.sales.shipping.repository.ShippingMethodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ShippingMethodService {
    private final ShippingMethodRepository shippingMethodRespository;
    public ShippingMethodService(ShippingMethodRepository shippingMethodRespository) {
        this.shippingMethodRespository = shippingMethodRespository;
    }
    public List<ShippingMethodResponse> findAll(){
        return shippingMethodRespository.findAllByOrderByPriceAscIdAsc().stream().map(ShippingMethodResponse::from).toList();
    }
    public List<ShippingMethodResponse> findVisible(){
        return shippingMethodRespository.findByActiveTrueOrderByPriceAscIdAsc().stream().map(ShippingMethodResponse::from).toList();
    }
    public ShippingMethodResponse findById(int id){
        return ShippingMethodResponse.from(getOrThrow(id));
    }
    @Transactional
    public ShippingMethodResponse create(ShippingMethodRequest shippingMethodRequest){
        ShippingMethod shippingMethod = new ShippingMethod();
        apply(shippingMethod,shippingMethodRequest);
        return ShippingMethodResponse.from(shippingMethodRespository.save(shippingMethod));
    }
    @Transactional
    public ShippingMethodResponse update(Integer id,ShippingMethodRequest shippingMethodRequest){
        ShippingMethod shippingMethod = getOrThrow(id);
        apply(shippingMethod,shippingMethodRequest);
        return ShippingMethodResponse.from(shippingMethod);
    }
    @Transactional
    public void delete(Integer id){
        shippingMethodRespository.delete(getOrThrow(id));
    }

    public ShippingMethod getOrThrow(int id){
        return shippingMethodRespository.findById(id).orElseThrow(()->new NotFoundException("Shipping Method with id: "+id+" not found!"));
    }

    private  void apply(ShippingMethod shippingMethod,ShippingMethodRequest shippingMethodRequest){
        shippingMethod.setLabel(shippingMethodRequest.label());
        shippingMethod.setPrice(shippingMethodRequest.price());
        shippingMethod.setActive(shippingMethodRequest.active() == null || shippingMethodRequest.active());
        shippingMethod.setFreeAbove(shippingMethodRequest.freeAbove());
    }

}
