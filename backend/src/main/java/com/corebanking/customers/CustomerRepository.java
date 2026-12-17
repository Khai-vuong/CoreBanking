package com.corebanking.customers;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Query("select customer.location, count(customer) "
            + "from Customer customer group by customer.location")
    List<Object[]> countCustomersGroupedByLocation();
}
