package vn.rikkei.cinemabox.customer;

import java.sql.SQLException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(
            CustomerRepository customerRepository
    ) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {

        // 1. Kiểm tra email đã tồn tại
        if (customerRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(
                    "Email đã tồn tại: " + request.email()
            );
        }

        // 2. Tạo Entity
        Customer customer = new Customer();

        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());

        customer.setMemberLevel(
                request.memberLevel() == null
                        ? "STANDARD"
                        : request.memberLevel()
        );

        // 3. Lưu vào Database
        Customer savedCustomer;

        try {
            savedCustomer =
                    customerRepository.saveAndFlush(customer);
        } catch (DataIntegrityViolationException ex) {

            // H2: SQLState 23505 là lỗi vi phạm UNIQUE
            if (ex.getMostSpecificCause() instanceof SQLException sqlEx
                    && "23505".equals(sqlEx.getSQLState())) {
                throw new DuplicateEmailException(
                        "Email đã tồn tại: " + request.email()
                );
            }

            throw ex;
        }

        // 4. Chuyển Entity sang DTO
        return CustomerResponse.from(savedCustomer);
    }
}