package adminfooddelivery.adminfooddelivery.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import adminfooddelivery.adminfooddelivery.Entity.User;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnerRepository  extends JpaRepository<User,Long> {

    Optional<User> findByUsername(String username);

    
}
