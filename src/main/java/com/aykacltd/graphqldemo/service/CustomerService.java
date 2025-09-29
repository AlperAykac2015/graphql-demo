package com.aykacltd.graphqldemo.service;

import model.AgeRangeFilter;
import model.Customer;
import model.CustomerOrder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class CustomerService {

    private final Flux<Customer> customerFlux = Flux.just(
            new Customer("customer1", 12, "Antalya",
                    List.of(new CustomerOrder(1,"test"), new CustomerOrder(2, "test2"))),
            new Customer("customer1", 11, "Adiyaman",
                    List.of(new CustomerOrder(12,"test11"), new CustomerOrder(12, "test82"))),
            new Customer("customer2", 22, "Adana",
                    List.of(new CustomerOrder(111,"test111"), new CustomerOrder(222, "test222"))),
            new Customer("customer3", 32, "Amasya",
                    List.of(new CustomerOrder(123,"test123"), new CustomerOrder(212, "test212"))),
            new Customer("customer4", 42, "Ankara",
                    List.of(new CustomerOrder(181,"test181"), new CustomerOrder(282, "test282")))
    );

    public Flux<Customer> findAll() {
        return customerFlux;
    }

    public  Flux<Customer> findByName(String name) {
        return customerFlux.filter(customer -> customer.getName().equalsIgnoreCase(name));
    }

    public Mono<Customer> findById(Integer id) {
        return customerFlux
                .filter(customer -> customer.getId().equals(id))
                .next();
    }

    public  Flux<Customer> nameContains(String txt) {
        return customerFlux.filter(customer -> customer.getName().contains(txt));
    }

   public  Flux<Customer> filterbyAgeRange(AgeRangeFilter ageRangeFilter) {
        return customerFlux.filter(
                customer -> customer.getAge()>= (ageRangeFilter.getMinAge())
                && customer.getAge() < ageRangeFilter.getMaxAge());
    }

   public  Flux<Customer> filterOrderId(Integer id) {
        return customerFlux.filter(
                customer -> customer.getOrders()
                        .stream().anyMatch(customerOrder -> customerOrder.getId() == id));
    }
}
