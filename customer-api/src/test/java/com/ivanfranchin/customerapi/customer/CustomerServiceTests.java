package com.ivanfranchin.customerapi.customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ivanfranchin.customerapi.customer.exception.CustomerNotFoundException;
import com.ivanfranchin.customerapi.customer.model.Customer;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(CustomerService.class)
class CustomerServiceTests {

  @Autowired private CustomerService customerService;

  @MockitoBean private CustomerRepository customerRepository;

  @Test
  void getAllCustomersShouldReturnList() {
    List<Customer> customers = List.of(new Customer(), new Customer());
    when(customerRepository.findAll()).thenReturn(customers);

    List<Customer> result = customerService.getAllCustomers();

    assertThat(result).isSameAs(customers);
  }

  @Test
  void validateAndGetCustomerWhenFoundShouldReturnCustomer() {
    Customer customer = new Customer();
    customer.setId(1L);
    when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

    Customer result = customerService.validateAndGetCustomer(1L);

    assertThat(result).isSameAs(customer);
  }

  @Test
  void validateAndGetCustomerWhenNotFoundShouldThrow() {
    when(customerRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> customerService.validateAndGetCustomer(1L))
        .isInstanceOf(CustomerNotFoundException.class)
        .hasMessage("Customer with id '1' not found");
  }

  @Test
  void saveCustomerShouldDelegateToRepository() {
    Customer customer = new Customer();
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    when(customerRepository.save(customer)).thenReturn(customer);

    Customer result = customerService.saveCustomer(customer);

    assertThat(result).isSameAs(customer);
    verify(customerRepository).save(customer);
  }

  @Test
  void deleteCustomerShouldDelete() {
    Customer customer = new Customer();
    customerService.deleteCustomer(customer);
    verify(customerRepository).delete(customer);
  }
}
