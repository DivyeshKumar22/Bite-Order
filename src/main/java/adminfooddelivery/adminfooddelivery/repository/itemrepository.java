package adminfooddelivery.adminfooddelivery.repository;

import adminfooddelivery.adminfooddelivery.Entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface itemrepository  extends JpaRepository<Item,Long>{

    
}