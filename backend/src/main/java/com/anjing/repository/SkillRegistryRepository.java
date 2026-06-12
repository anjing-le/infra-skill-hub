package com.anjing.repository;

import com.anjing.entity.SkillRegistry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SkillRegistryRepository extends JpaRepository<SkillRegistry, Long>, JpaSpecificationExecutor<SkillRegistry> {

    Optional<SkillRegistry> findBySkillCode(String skillCode);

    List<SkillRegistry> findBySkillCodeIn(List<String> skillCodes);

    boolean existsBySkillCode(String skillCode);

    boolean existsBySkillCodeAndIdNot(String skillCode, Long id);
}
