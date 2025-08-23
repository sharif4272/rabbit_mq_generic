package rabbit_mq.rabbit_mq_generic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rabbit_mq.rabbit_mq_generic.entity.UserCredential;

@Repository
public interface UserRepository extends JpaRepository<UserCredential, Long> {
}
