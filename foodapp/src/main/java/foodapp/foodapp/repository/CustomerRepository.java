package foodapp.foodapp.repository;

import foodapp.foodapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository  extends JpaRepository<User, String> {
    User findByMobileNumber(String mobileNumber);
    User findByEmailIgnoreCase(String email);
     User findByUsername(String username);
}
