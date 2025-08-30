package foodapp.foodapp.repository;

import org.springframework.data.repository.CrudRepository;
import foodapp.foodapp.entity.VerifyUser;

public interface VerifyUserRepository extends CrudRepository<VerifyUser, String> {
    public VerifyUser findByEmail(String email);

    public void deleteByEmail(String email);
}
