package com.zosh.controller;
import com.zosh.model.DeliveryBoy;
import com.zosh.repository.DeliveryBoyRepository;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/delivery")
@RequiredArgsConstructor
public class AdminDeliveryController {

    private final DeliveryBoyRepository deliveryBoyRepository;

    @GetMapping
    public List<DeliveryBoy> getAll() {
        return deliveryBoyRepository.findAll();
    }

    @PostMapping
    public DeliveryBoy create(@RequestBody DeliveryBoy boy) {
        return deliveryBoyRepository.save(boy);
    }

    @PutMapping("/{id}/status")
    public DeliveryBoy updateStatus(@PathVariable Long id) {
        DeliveryBoy boy = deliveryBoyRepository.findById(id).orElseThrow();
        boy.setIsActive(!boy.getIsActive());
        return deliveryBoyRepository.save(boy);
    }
}