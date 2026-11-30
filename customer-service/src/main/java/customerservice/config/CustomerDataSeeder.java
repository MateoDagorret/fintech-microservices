package customerservice.config;

import customerservice.entity.Customer;
import customerservice.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerDataSeeder implements CommandLineRunner {
    private final CustomerRepository customerRepository;

    public CustomerDataSeeder(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            return;
        }
        customerRepository.saveAll(List.of(
                new Customer("Mariela", "Morales", "30123456", "mariela.morales@mail.com"),
                new Customer("Marcos", "Acuña", "28987654", "marcos.acuna@mail.com"),
                new Customer("Jazmín", "Torres", "35411223", "jazmin.torres@mail.com")
        ));
    }
}
