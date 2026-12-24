package com.ivanfranchin.customerapi.customer.dto;

import com.ivanfranchin.customerapi.customer.model.Customer;
import jakarta.validation.constraints.NotBlank;

public record CreateCustomerRequest(@NotBlank String firstName, @NotBlank String lastName) {

  public Customer toDomain() {
    Customer customer = new Customer();
    customer.setFirstName(firstName);
    customer.setLastName(lastName);
    return customer;
  }
}
