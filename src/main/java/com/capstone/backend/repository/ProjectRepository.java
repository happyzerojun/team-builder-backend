package com.capstone.backend.repository;

import com.capstone.backend.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // 1. 단일 기술 스택 ID 조회 (기존에 있던 것)
    @Query("SELECT DISTINCT p FROM Project p " +
            "JOIN p.projectTechStacks pts " +
            "WHERE pts.techStack.id = :techStackId")
    Page<Project> findByTechStackId(@Param("techStackId") Long techStackId, Pageable pageable);

    // 2. 🔥 추가해야 할 다중 기술 스택 ID 조회 (이게 없어서 에러가 났을 겁니다!)
    @Query("SELECT DISTINCT p FROM Project p " +
            "JOIN p.projectTechStacks pts " +
            "WHERE pts.techStack.id IN :techIds")
    Page<Project> findByTechStackIds(@Param("techIds") List<Long> techIds, Pageable pageable);

    // 3. 🔥 추가해야 할 [기술 스택 + 기간] 동시 조회 (가장 강력한 조건)
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.projectTechStacks pts " +
            "WHERE (:techIds IS NULL OR pts.techStack.id IN :techIds) " +
            "AND (:duration IS NULL OR p.term = :duration)")
    Page<Project> findByConditions(@Param("techIds") List<Long> techIds,
                                   @Param("duration") String duration,
                                   Pageable pageable);
}