package ma.bros.askwassagi.e2e;

import ma.bros.askwassagi.dtos.ChatRequestDto;
import ma.bros.askwassagi.dtos.ChatResponseDto;
import ma.bros.askwassagi.dtos.EvalTestCase;
import ma.bros.askwassagi.entities.Organization;
import ma.bros.askwassagi.repositories.OrganizationRepository;
import ma.bros.askwassagi.services.DocumentIngestionService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RagEvaluationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private DocumentIngestionService ingestionService;

    @Autowired
    private OrganizationRepository organizationRepository;

    // If you use multi-tenant with X-Org-Slug, fix this slug to match an existing org
    private static final String ORG_SLUG = "test-training-center";
    private Long orgId;

    @BeforeAll
    void setUpDataset() {
        Organization org = organizationRepository.findBySlug(ORG_SLUG)
                .orElseGet(() -> organizationRepository.save(
                        Organization.builder()
                                .name("Test Training Center")
                                .slug(ORG_SLUG)
                                .country("MA")
                                .build()
                ));
        orgId = org.getId();
        ingestAllDocuments();
    }

    private void ingestAllDocuments() {
        String doc1 = """
                Our training center offers three main programs:

                1. Full-Stack Web Development
                   - Duration: 6 months
                   - Modules: HTML/CSS, JavaScript, React, Java Spring Boot, Databases  
                   - Level: Beginner to Intermediate  
                   - Format: Hybrid (Online + On-site)  

                2. Data Analytics & Business Intelligence  
                   - Duration: 4 months  
                   - Modules: Excel, SQL, Power BI, Python Fundamentals  
                   - Level: Beginner  
                   - Format: Online  

                3. Cloud & DevOps Engineering  
                   - Duration: 5 months  
                   - Modules: Linux, Docker, Kubernetes, CI/CD, AWS Essentials  
                   - Level: Intermediate  
                   - Format: On-site only

                General Notes:
                - All programs include professional coaching.
                - Certifications are included at no additional cost.
                """;

        ingestionService.ingestRawText("Training Programs Overview", doc1, orgId);

        String doc2 = """
                Our training programs pricing for 2025:

                - Full-Stack Web Development: 9000 MAD  
                - Data Analytics & Business Intelligence: 7500 MAD  
                - Cloud & DevOps Engineering: 11000 MAD  

                Payment Options:
                - Full payment upfront (5% discount)
                - Monthly installments (4 months, no interest)
                - Company sponsorship accepted (requires approval)

                Refund Policy:
                - Full refund if cancellation occurs within 7 days after registration.
                - 50% refund if withdrawal happens before 30% of training is completed.
                - No refund after 30% progress.
                - Refunds take 10-14 business days to process.
                """;

        ingestionService.ingestRawText("Pricing Rules", doc2, orgId);

        String doc3 = """
                Admission Requirements:

                Full-Stack Web Development:
                - Minimum 18 years old.
                - No prior experience required.
                - Basic computer literacy recommended.

                Data Analytics:
                - Minimum 18 years old.
                - Basic Excel knowledge recommended.

                Cloud & DevOps Engineering:
                - Minimum 18 years old.
                - Must have basic programming or IT background.
                - Linux fundamentals are an advantage.

                Registration Steps:
                1. Complete the online application form.
                2. Attend a short orientation call (20 minutes).
                3. Pay enrollment fee (500 MAD, deducted from total).
                4. Receive email confirmation.

                Classes start every 1st Monday of the month.
                """;

        ingestionService.ingestRawText("Admission Rules", doc3, orgId);

        String doc4 = """
                Training Calendar:

                Full-Stack Web Development:
                - Classes: Monday, Wednesday, Friday (18:00 – 20:30)

                Data Analytics:
                - Classes: Tuesday & Thursday (19:00 – 21:00)

                Cloud & DevOps:
                - Classes: Saturday (09:00 – 15:00)

                Attendance Policy:
                - Minimum attendance required: 80%
                - Missing more than 4 consecutive sessions requires administrative review.
                - Students must notify absence at least 24 hours in advance.
                """;

        ingestionService.ingestRawText("Schedule Rules", doc4, orgId);
    }

    @Test
    void evaluateChatQuality() {
        List<EvalTestCase> cases = List.of(
                new EvalTestCase("Duration Full-Stack",
                        "What is the duration of the Full-Stack Web Development program?",
                        List.of("6 months"), List.of()),
                new EvalTestCase("Price Data Analytics",
                        "How much does the Data Analytics program cost?",
                        List.of("7500", "MAD"), List.of()),
                new EvalTestCase("Cloud DevOps schedule",
                        "When do classes for Cloud & DevOps take place?",
                        List.of("Saturday", "09:00", "15:00"), List.of()),
                new EvalTestCase("Modules Full-Stack",
                        "What modules are included in the Full-Stack Web Development program?",
                        List.of("HTML", "JavaScript", "React", "Spring Boot", "Databases"), List.of()),
                new EvalTestCase("Registration steps",
                        "What are the steps to complete registration?",
                        List.of("application form", "orientation", "enrollment fee", "confirmation"), List.of()),
                new EvalTestCase("Refund rules summary",
                        "What are the refund rules if I withdraw late?",
                        List.of("full refund", "7 days", "50%", "30%", "no refund"), List.of())

        );

        double totalPoints = 0.0;

        for (EvalTestCase tc : cases) {
            double score = evaluateSingle(tc);
            totalPoints += score;
            System.out.printf("Test %-35s -> score: %.2f%n", tc.getName(), score);
        }

        double maxPoints = cases.size();
        double accuracy = totalPoints / maxPoints;

        System.out.printf("=== Global RAG accuracy: %.2f (%.0f%%) ===%n", accuracy, accuracy * 100);

        assertThat(accuracy)
                .as("Expected at least 0.7 accuracy for RAG MVP")
                .isGreaterThanOrEqualTo(0.7);
    }

    private double evaluateSingle(EvalTestCase tc) {
        ChatRequestDto request = new ChatRequestDto(tc.getQuestion(), orgId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("X-Org-Slug", ORG_SLUG);

        HttpEntity<ChatRequestDto> entity = new HttpEntity<>(request, headers);

        ResponseEntity<ChatResponseDto> response = restTemplate
                .postForEntity("/api/chat", entity, ChatResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        ChatResponseDto body = response.getBody();
        assertThat(body).isNotNull();

        String answer = body.getAnswer();
        String normalized = answer == null ? "" : answer.toLowerCase(Locale.ROOT);

        boolean allContain = tc.getMustContain().stream()
                .allMatch(k -> normalized.contains(k.toLowerCase(Locale.ROOT)));

        boolean noneForbidden = tc.getMustNotContain().stream()
                .noneMatch(k -> normalized.contains(k.toLowerCase(Locale.ROOT)));

        if (allContain && noneForbidden) {
            return 1.0;
        } else if (!allContain && noneForbidden) {
            return 0.5;
        } else {
            return 0.0;
        }
    }
}
