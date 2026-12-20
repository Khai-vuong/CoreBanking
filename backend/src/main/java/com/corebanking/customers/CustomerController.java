package com.corebanking.customers;

import com.corebanking.customers.dtos.CreateCustomerDto;
import com.corebanking.customers.dtos.CustomerResponse;
import com.corebanking.customers.dtos.UpdateCustomerContactDto;
import com.corebanking.customers.dtos.UpdateCustomerDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
@CustomerSwagger.Resource
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @CustomerSwagger.Create
    public CustomerResponse create(@Valid @RequestBody CreateCustomerDto dto) {
        return customerService.create(dto);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @CustomerSwagger.CurrentGet
    public CustomerResponse getCurrentCustomer(Authentication authentication) {
        return customerService.getCurrentCustomer(authentication);
    }

    @PatchMapping("/me/contact")
    @PreAuthorize("isAuthenticated()")
    @CustomerSwagger.CurrentUpdateContact
    public CustomerResponse updateCurrentContact(
            Authentication authentication,
            @Valid @RequestBody UpdateCustomerContactDto dto) {
        return customerService.updateCurrentContact(authentication, dto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @CustomerSwagger.GetById
    public CustomerResponse getById(@PathVariable Long id) {
        return customerService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @CustomerSwagger.ListAll
    public Page<CustomerResponse> getBulk(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return customerService.getBulk(pageable);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @CustomerSwagger.Update
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCustomerDto dto) {
        return customerService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @CustomerSwagger.Delete
    public void delete(@PathVariable Long id) {
        customerService.delete(id);
    }
}
