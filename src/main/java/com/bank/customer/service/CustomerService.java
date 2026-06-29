package com.bank.customer.service;

import com.bank.customer.dto.CustomerDTO;
import com.bank.customer.entity.Customer;
import com.bank.customer.repository.CustomerRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    private CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }

    // Create method
    public CustomerDTO createCustomer(CustomerDTO customerDto){
        Customer customer = new Customer();
        BeanUtils.copyProperties(customerDto, customer, "id");

        Customer saved = customerRepository.save(customer);
        BeanUtils.copyProperties(saved,customerDto);
        return customerDto;
    }

    public List<CustomerDTO> getAllCustomers(){
        return customerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CustomerDTO getCustomerById(Long id){
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id : "+id));
        return convertToDTO(customer);
    }

    private CustomerDTO convertToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setStatus(customer.getStatus());
        return dto;
    }
}
