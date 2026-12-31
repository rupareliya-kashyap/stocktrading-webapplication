package com.pirimid.interns.stocktrading.controller;

import com.pirimid.interns.stocktrading.DTO.payment.AddPaymentProviderRequestDTO;
import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.service.PaymentProviderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users/{userId}/payment-providers")
@RequiredArgsConstructor
public class PaymentProviderController {
    private final PaymentProviderService paymentProviderService;

    @PostMapping
    public ResponseEntity<UserDTO.PaymentProviderSummaryDTO> addPaymentProvider(@PathVariable UUID userId,
                                                                                @RequestBody @Valid AddPaymentProviderRequestDTO request) {
        UserDTO.PaymentProviderSummaryDTO response = paymentProviderService.addPaymentProvider(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UserDTO.PaymentProviderSummaryDTO>> getActivePaymentProviders(@PathVariable UUID userId) {
        return ResponseEntity.ok(paymentProviderService.getActivePaymentProviders(userId));
    }
}
