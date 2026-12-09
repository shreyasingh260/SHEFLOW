
package com.sheflow.backend.flora;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FloraKnowledgeRepository
        extends JpaRepository<FloraKnowledgeDoc, String> {
}
