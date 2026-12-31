package com.planxtour.repository;

import com.planxtour.entity.GroupExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GroupExpenseRepository extends JpaRepository<GroupExpense, Long> {
    List<GroupExpense> findByTripIdOrderByCreatedAtDesc(Long tripId);
}
