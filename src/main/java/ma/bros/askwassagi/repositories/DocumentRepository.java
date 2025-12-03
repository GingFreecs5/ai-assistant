package ma.bros.askwassagi.repositories;

import ma.bros.askwassagi.entities.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface  DocumentRepository extends JpaRepository<Document,Long> {
}
