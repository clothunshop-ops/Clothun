package com.example.dispatch;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispatchRepository extends JpaRepository<DispatchRecord, Long> {
    List<DispatchRecord> findByDriverPhoneNumberOrderByIdDesc(String driverPhoneNumber);
}
