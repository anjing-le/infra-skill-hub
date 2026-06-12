package com.anjing.repository;

import com.anjing.entity.SkillInvocationLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SkillInvocationLogRepository extends JpaRepository<SkillInvocationLog, Long>, JpaSpecificationExecutor<SkillInvocationLog> {

    long countBySkillCode(String skillCode);

    long countBySkillCodeAndStatus(String skillCode, String status);

    long countBySkillCodeAndCreateTimeAfter(String skillCode, LocalDateTime createTime);

    long countBySkillCodeAndStatusAndCreateTimeAfter(String skillCode, String status, LocalDateTime createTime);

    long countByCreateTimeAfter(LocalDateTime createTime);

    long countByStatusAndCreateTimeAfter(String status, LocalDateTime createTime);

    Optional<SkillInvocationLog> findFirstBySkillCodeOrderByCreateTimeDesc(String skillCode);

    @Query("select count(distinct l.skillCode) from SkillInvocationLog l where l.createTime >= :startTime")
    long countDistinctSkillCodeSince(@Param("startTime") LocalDateTime startTime);

    @Query("select count(distinct l.callerId) from SkillInvocationLog l where l.createTime >= :startTime and l.callerId is not null and l.callerId <> ''")
    long countDistinctCallerIdSince(@Param("startTime") LocalDateTime startTime);

    @Query("select avg(l.durationMs) from SkillInvocationLog l where l.createTime >= :startTime and l.durationMs is not null")
    Double averageDurationMsSince(@Param("startTime") LocalDateTime startTime);

    @Query("select max(l.createTime) from SkillInvocationLog l where l.createTime >= :startTime")
    LocalDateTime findLastInvokedAtSince(@Param("startTime") LocalDateTime startTime);

    @Query("""
            select l.protocol,
                   count(l),
                   sum(case when l.status = 'SUCCESS' then 1 else 0 end),
                   sum(case when l.status = 'FAILED' then 1 else 0 end),
                   avg(l.durationMs)
              from SkillInvocationLog l
             where l.createTime >= :startTime
             group by l.protocol
             order by count(l) desc
            """)
    List<Object[]> summarizeByProtocolSince(@Param("startTime") LocalDateTime startTime);

    @Query("""
            select l.skillCode,
                   count(l),
                   sum(case when l.status = 'SUCCESS' then 1 else 0 end),
                   sum(case when l.status = 'FAILED' then 1 else 0 end),
                   avg(l.durationMs),
                   max(l.createTime)
              from SkillInvocationLog l
             where l.createTime >= :startTime
             group by l.skillCode
             order by count(l) desc, max(l.createTime) desc
            """)
    List<Object[]> summarizeTopSkillsSince(@Param("startTime") LocalDateTime startTime, Pageable pageable);

    @Query("""
            select l
              from SkillInvocationLog l
             where l.status = :status
               and l.createTime >= :startTime
             order by l.createTime desc, l.id desc
            """)
    List<SkillInvocationLog> findRecentFailures(
            @Param("status") String status,
            @Param("startTime") LocalDateTime startTime,
            Pageable pageable
    );
}
