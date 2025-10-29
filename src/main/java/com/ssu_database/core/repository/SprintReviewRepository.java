package com.ssu_database.core.repository;

import com.ssu_database.core.domain.SprintReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SprintReviewRepository extends JpaRepository<SprintReview, String> {
}
