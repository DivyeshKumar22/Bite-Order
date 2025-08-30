package adminfooddelivery.adminfooddelivery.repository;

import adminfooddelivery.adminfooddelivery.Entity.Orders;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface Orderrepository extends JpaRepository<Orders, Long> {
    List<Orders> findByOwnerId(Long ownerId);
}
