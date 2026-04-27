package com.bookmytrip.booking.repository;

import com.bookmytrip.booking.model.Notification;
import com.bookmytrip.booking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserOrderByCreatedAtDesc(User user);

}