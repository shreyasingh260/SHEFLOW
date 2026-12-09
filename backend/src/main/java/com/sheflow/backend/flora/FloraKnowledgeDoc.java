
package com.sheflow.backend.flora;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "flora_knowledge_docs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FloraKnowledgeDoc {

    @Id
    @Column(name = "doc_id", nullable = false, unique = true)
    private String docId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 255)
    private String publisher;

    @Column(name = "medical_review_date")
    private String medicalReviewDate;

    @Column(length = 100)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "citation_url", length = 1000)
    private String citationUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "flora_knowledge_keywords",
        joinColumns = @JoinColumn(name = "doc_id")
    )
    @Column(name = "keyword")
    private List<String> keywords;
}
