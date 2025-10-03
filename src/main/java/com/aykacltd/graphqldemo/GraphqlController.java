package com.aykacltd.graphqldemo;

import com.aykacltd.graphqldemo.service.CustomerService;
import model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Controller
public class GraphqlController {

    @Autowired
    private CustomerService customerService;

    @QueryMapping
    public Mono<String> sayHello() {
        return Mono.just("Hello from GraphQL!");
    }

    @QueryMapping("pets")
    public Mono<List<Pet>> myPets() {
        Pet pet1 = new Pet("Dino", "pink");
        Pet pet2 = new Pet("Mad", "dark");
        List<Pet> pets = List.of(pet1, pet2);
        return Mono.just(pets);
    }

    @QueryMapping(name = "petty")
    public Mono<Pet> petty(@Argument("name") String value) {
        Pet pet = new Pet(value, "pink");
        return Mono.just(pet);
    }

    @QueryMapping
    public Mono<Integer> random() {
        return Mono.just(ThreadLocalRandom.current().nextInt(1, 100));
    }

    @QueryMapping(name = "customers")
    public Mono<List<Customer>> customers() {
        Customer customer1 = new Customer("customer1", 12, "Antalya", List.of());
        Customer customer2 = new Customer("customer2", 22, "Antalya", List.of());
        return Mono.just(List.of(customer1, customer2));
    }


    @QueryMapping(name = "allCust")
    public Flux<Customer> allCust() {
        return customerService.findAll();
    }

    @QueryMapping(name = "customersById")
    public Mono<Customer> customersById(@Argument Integer id) {
        return customerService.findById(id);
    }

    @QueryMapping(name = "customersByName")
    public Flux<Customer> customersByName(@Argument String name) {
        return customerService.findByName(name);
    }

    @QueryMapping(name = "customersNameContains")
    public Flux<Customer> customersNameContains(@Argument String name) {
        return customerService.nameContains(name);
    }

    @QueryMapping(name = "customerByAgeRange")
    public Flux<Customer> customerByAgeRange(@Argument AgeRangeFilter filter) {
        return customerService.filterbyAgeRange(filter);
    }

//    @QueryMapping(name = "customerByOrder")
//    public Flux<Customer> customerByOrder2(@Argument Integer id) {
//        return customerService.filterOrderId(id);
//    }


    @SchemaMapping(typeName = "Customer", field = "name")
    public String name(Customer customer) {
        return customer.getName() +":"+ System.currentTimeMillis();
    }

    @SchemaMapping(typeName = "Query", field = "customerByOrder")
    public Flux<Customer> customerByOrder(@Argument Integer id) {
        return customerService.filterOrderId(id);
    }

    @SchemaMapping(typeName = "Customer", field = "orders")
    public Flux<CustomerOrder> ordermania(Customer customer) {
        System.out.println("---ordermania----");
        return customerService.filterOrderByCustomer(customer);
    }

//        @SchemaMapping(typeName = "Customer", field = "orders")
//    public Flux<List<CustomerOrder>> ordersCustomers(List<Customer> customers) {
//        System.out.println("---ordersCustomers----");
//        return customerService.getOrdersByCustomers(customers);
//    }

    @SchemaMapping(typeName = "Query", field = "fetchOrders")
    public Flux<List<CustomerOrder>> customerOrders(@Argument List<CategoryInput>customers) {
        return customerService.fetchOrders(customers.stream().map(CategoryInput::getName).toList());

    }

    @SchemaMapping(typeName = "Query", field = "fetchCustomers")
    public Flux<Customer> fetchCustomers(@Argument List<CategoryInput>customers) {
        List<String> names = customers.stream().map(CategoryInput::getName).toList();
        return customerService.fetchCustomers(names);
    }

}
