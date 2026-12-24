package com.ivanfranchin.customerapi.customer.dto;

import com.ivanfranchin.customerapi.customer.model.Customer;

public record UpdateCustomerRequest(String firstName, String lastName) {

  public void update(Customer customer) {
    if (firstName != null) {
      customer.setFirstName(firstName);
    }
    if (lastName != null) {
      customer.setLastName(lastName);
    }
  }
}
