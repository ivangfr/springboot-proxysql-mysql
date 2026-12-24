package com.ivanfranchin.customerapi.customer;

import com.ivanfranchin.customerapi.customer.exception.CustomerNotFoundException;
import com.ivanfranchin.customerapi.customer.model.Customer;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CustomerService {

  private final CustomerRepository customerRepository;

  public List<Customer> getAllCustomers() {
    return customerRepository.findAll();
  }

  public Customer validateAndGetCustomer(Long id) {
    return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
  }

  public Customer saveCustomer(Customer customer) {
    return customerRepository.save(customer);
  }

  public void deleteCustomer(Customer customer) {
    customerRepository.delete(customer);
  }
}
