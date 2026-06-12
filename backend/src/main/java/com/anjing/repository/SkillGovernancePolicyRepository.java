package com.anjing.repository;

import com.anjing.entity.SkillGovernancePolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillGovernancePolicyRepository extends JpaRepository<SkillGovernancePolicy, Long> {

    Optional<SkillGovernancePolicy> findBySkillCode(String skillCode);

    List<SkillGovernancePolicy> findBySkillCodeIn(List<String> skillCodes);
}
