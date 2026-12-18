package com.jobiri.activity;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, String> {

    List<Activity> findByOrderByAtDesc(Limit limit);
}
