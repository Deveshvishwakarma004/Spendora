package com.devesh.moneymanager.repository;

import com.devesh.moneymanager.entity.ExpenseEntity;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    List<ExpenseEntity> findByProfileIdOrderByDateDesc(Long  profileId);

    List<ExpenseEntity> findTop5ByProfileIdOrderByDateDesc(Long profileId);

    @Query("SELECT SUM(e.amount) FROM ExpenseEntity e WHERE e.profile.id = :profile_id")
    BigDecimal findTotalExpenseByProfileId(@Param("profile_id") Long profileId);

    List<ExpenseEntity> findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
            Long profileId, LocalDate start, LocalDate end, String name, Sort  sort);

    List<ExpenseEntity> findByProfileIdAndDateBetween(Long profileId, LocalDate start, LocalDate end);

    List<ExpenseEntity> findByProfileIdAndDate(Long profileId, LocalDate date);
}
