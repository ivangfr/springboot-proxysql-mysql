package com.ivanfranchin.customerapi.customer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ivanfranchin.customerapi.customer.dto.CreateCustomerRequest;
import com.ivanfranchin.customerapi.customer.dto.UpdateCustomerRequest;
import com.ivanfranchin.customerapi.customer.exception.CustomerNotFoundException;
import com.ivanfranchin.customerapi.customer.model.Customer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(CustomerController.class)
class CustomerControllerTests {

  @Autowired private MockMvc mockMvc;

  @Autowired private JsonMapper jsonMapper;

  @MockitoBean private CustomerService customerService;

  @Test
  void getAllCustomersShouldReturnList() throws Exception {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    when(customerService.getAllCustomers()).thenReturn(List.of(customer));

    mockMvc
        .perform(get("/api/customers"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].firstName").value("Ivan"))
        .andExpect(jsonPath("$[0].lastName").value("Franchin"));
  }

  @Test
  void getCustomerWhenFoundShouldReturnCustomer() throws Exception {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    when(customerService.validateAndGetCustomer(1L)).thenReturn(customer);

    mockMvc
        .perform(get("/api/customers/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.firstName").value("Ivan"))
        .andExpect(jsonPath("$.lastName").value("Franchin"));
  }

  @Test
  void getCustomerWhenNotFoundShouldReturn404() throws Exception {
    when(customerService.validateAndGetCustomer(1L)).thenThrow(new CustomerNotFoundException(1L));

    mockMvc.perform(get("/api/customers/1")).andExpect(status().isNotFound());
  }

  @Test
  void createCustomerShouldReturn201() throws Exception {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    when(customerService.saveCustomer(any())).thenReturn(customer);

    CreateCustomerRequest request = new CreateCustomerRequest("Ivan", "Franchin");

    mockMvc
        .perform(
            post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.firstName").value("Ivan"))
        .andExpect(jsonPath("$.lastName").value("Franchin"));
  }

  @Test
  void createCustomerWhenFirstNameIsBlankShouldReturn400() throws Exception {
    CreateCustomerRequest request = new CreateCustomerRequest(" ", "Franchin");

    mockMvc
        .perform(
            post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void updateCustomerWhenFoundShouldReturnUpdated() throws Exception {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    when(customerService.validateAndGetCustomer(1L)).thenReturn(customer);
    when(customerService.saveCustomer(any())).thenAnswer(invocation -> invocation.getArgument(0));

    UpdateCustomerRequest request = new UpdateCustomerRequest("John", null);

    mockMvc
        .perform(
            put("/api/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.firstName").value("John"))
        .andExpect(jsonPath("$.lastName").value("Franchin"));
  }

  @Test
  void deleteCustomerShouldReturnDeletedCustomer() throws Exception {
    Customer customer = new Customer();
    customer.setId(1L);
    customer.setFirstName("Ivan");
    customer.setLastName("Franchin");
    when(customerService.validateAndGetCustomer(1L)).thenReturn(customer);

    mockMvc
        .perform(delete("/api/customers/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.firstName").value("Ivan"));

    verify(customerService).deleteCustomer(customer);
  }
}
