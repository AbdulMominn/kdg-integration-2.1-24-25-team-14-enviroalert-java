package be.kdg.enviroalert.repository;

import be.kdg.enviroalert.domain.Alert;
import be.kdg.enviroalert.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByUser(User user);

    void deleteByUser(User user);
}