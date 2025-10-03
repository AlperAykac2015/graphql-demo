package com.aykacltd.graphqldemo.service;

import model.AgeRangeFilter;
import model.Customer;
import model.CustomerOrder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final Flux<Customer> customerFlux = Flux.just(
            new Customer("customer1", 12, "Antalya",
                    List.of(new CustomerOrder(1, "test"), new CustomerOrder(2, "test2"))),
            new Customer("customer1", 11, "Adiyaman",
                    List.of(new CustomerOrder(12, "test11"), new CustomerOrder(12, "test82"))),
            new Customer("customer2", 22, "Adana",
                    List.of(new CustomerOrder(111, "test111"), new CustomerOrder(222, "test222"))),
            new Customer("customer3", 32, "Amasya",
                    List.of(new CustomerOrder(123, "test123"), new CustomerOrder(212, "test212"))),
            new Customer("customer4", 42, "Ankara",
                    List.of(new CustomerOrder(181, "test181"), new CustomerOrder(282, "test282")))
    );

    private final Map<String, List<Customer>> custMap = Map.of(
            "Cat1", List.of(new Customer("customer1", 12, "Antalya",
                            List.of(new CustomerOrder(1, "test"), new CustomerOrder(2, "test2"))),
                    new Customer("customer2", 11, "Adiyaman",
                            List.of(new CustomerOrder(12, "test11"), new CustomerOrder(12, "test82")))),
            "Cat2", List.of(new Customer("customer3", 22, "Adana",
                            List.of(new CustomerOrder(111, "test111"), new CustomerOrder(222, "test222"))),
                    new Customer("customer4", 32, "Amasya",
                            List.of(new CustomerOrder(123, "test123"), new CustomerOrder(212, "test212"))),
                    new Customer("customer5", 42, "Ankara",
                            List.of(new CustomerOrder(181, "test181"), new CustomerOrder(282, "test282")))),
            "Cat3", List.of(new Customer("customer9", 22, "Adana",List.of()),
                    new Customer("customer10", 32, "Amasya",List.of()))
    );

    private final Map<String, List<CustomerOrder>> map = Map.of(
            "Sam", List.of(
                    new CustomerOrder(1, "test1"),
                    new CustomerOrder(2, "test2")),
            "Mike", List.of(
                    new CustomerOrder(1, "test3"),
                    new CustomerOrder(2, "test4"),
                    new CustomerOrder(2, "test5"),
                    new CustomerOrder(2, "test6"),
                    new CustomerOrder(2, "test7"))
    );

    public Flux<Customer> findAll() {
        return customerFlux;
    }

    public Flux<Customer> findByName(String name) {
        return customerFlux.filter(customer -> customer.getName().equalsIgnoreCase(name));
    }

    public Mono<Customer> findById(Integer id) {
        return customerFlux
                .filter(customer -> customer.getId().equals(id))
                .next();
    }

    public Flux<Customer> nameContains(String txt) {
        return customerFlux.filter(customer -> customer.getName().contains(txt));
    }

    public Flux<Customer> filterbyAgeRange(AgeRangeFilter ageRangeFilter) {
        return customerFlux.filter(
                customer -> customer.getAge() >= (ageRangeFilter.getMinAge())
                        && customer.getAge() < ageRangeFilter.getMaxAge());
    }

    public Flux<Customer> filterOrderId(Integer id) {
        return customerFlux.filter(
                customer -> customer.getOrders()
                        .stream().anyMatch(customerOrder -> customerOrder.getId() == id));
    }

    public Flux<CustomerOrder> filterOrderByCustomer(Customer customer) {
        return customerFlux.filter(
                        cs -> cs.getName().equalsIgnoreCase(customer.getName()))
                .map(Customer::getOrders)
                .flatMap(Flux::fromIterable);
    }

    public Flux<List<CustomerOrder>> getOrdersByCustomers(List<Customer> customers) {
           List<String> names = customers.stream().map(Customer::getName).collect(Collectors.toList());
        return Flux.fromIterable(names)
                .flatMapSequential(n -> fetchOrders(n).defaultIfEmpty(Collections.emptyList()));
                 //.flatMap(Flux::fromIterable);
    }


    public Flux<List<CustomerOrder>> fetchOrders(List<String> names) {
        return Flux.fromIterable(names).flatMap(n -> fetchOrders(n)
                .defaultIfEmpty(Collections.emptyList()));
    }

    private Mono<List<CustomerOrder>> fetchOrders(String name) {
        return Mono.justOrEmpty(map.get(name));
    }

    public Flux<Customer> fetchCustomers(List<String> names) {
        return Flux.fromIterable(names)                   // Flux<String>
                .flatMap(this::fetchCustomersByCat)
                .flatMap(Flux::fromIterable);        // flatten Stream<Flux<Customer>> to Flux<Customer>
    }

    private Mono<List<Customer>> fetchCustomersByCat(String cat) {
        return Mono.justOrEmpty(custMap.get(cat));
    }
}
