package com.example.hbenvers.controller;

import com.example.hbenvers.entity.Order;
import com.example.hbenvers.entity.Product;
import com.example.hbenvers.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping("/users/{id}/history")
    public ResponseEntity<List<Map<String, Object>>> getUserAuditHistory(@PathVariable Long id) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        List<Number> revisions = auditReader.getRevisions(User.class, id);
        List<Map<String, Object>> auditHistory = revisions.stream()
                .map(revision -> {
                    User userAtRevision = auditReader.find(User.class, id, revision);
                    return Map.of(
                        "revision", revision,
                        "revisionDate", auditReader.getRevisionDate(revision),
                        "user", userAtRevision
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(auditHistory);
    }

    @GetMapping("/products/{id}/history")
    public ResponseEntity<List<Map<String, Object>>> getProductAuditHistory(@PathVariable Long id) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        List<Number> revisions = auditReader.getRevisions(Product.class, id);
        List<Map<String, Object>> auditHistory = revisions.stream()
                .map(revision -> {
                    Product productAtRevision = auditReader.find(Product.class, id, revision);
                    return Map.of(
                        "revision", revision,
                        "revisionDate", auditReader.getRevisionDate(revision),
                        "product", productAtRevision
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(auditHistory);
    }

    @GetMapping("/orders/{id}/history")
    public ResponseEntity<List<Map<String, Object>>> getOrderAuditHistory(@PathVariable Long id) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        List<Number> revisions = auditReader.getRevisions(Order.class, id);
        List<Map<String, Object>> auditHistory = revisions.stream()
                .map(revision -> {
                    Order orderAtRevision = auditReader.find(Order.class, id, revision);
                    return Map.of(
                        "revision", revision,
                        "revisionDate", auditReader.getRevisionDate(revision),
                        "order", orderAtRevision
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(auditHistory);
    }

    @GetMapping("/users/{id}/revisions")
    public ResponseEntity<List<Number>> getUserRevisions(@PathVariable Long id) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);
        List<Number> revisions = auditReader.getRevisions(User.class, id);
        return ResponseEntity.ok(revisions);
    }

    @GetMapping("/users/{id}/revision/{revision}")
    public ResponseEntity<User> getUserAtRevision(@PathVariable Long id, @PathVariable Number revision) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);
        User userAtRevision = auditReader.find(User.class, id, revision);
        if (userAtRevision != null) {
            return ResponseEntity.ok(userAtRevision);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/products/{id}/revision/{revision}")
    public ResponseEntity<Product> getProductAtRevision(@PathVariable Long id, @PathVariable Number revision) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);
        Product productAtRevision = auditReader.find(Product.class, id, revision);
        if (productAtRevision != null) {
            return ResponseEntity.ok(productAtRevision);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/orders/{id}/revision/{revision}")
    public ResponseEntity<Order> getOrderAtRevision(@PathVariable Long id, @PathVariable Number revision) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);
        Order orderAtRevision = auditReader.find(Order.class, id, revision);
        if (orderAtRevision != null) {
            return ResponseEntity.ok(orderAtRevision);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/users/changed-after/{revision}")
    public ResponseEntity<List<User>> getUsersChangedAfterRevision(@PathVariable Number revision) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        @SuppressWarnings("unchecked")
        List<User> changedUsers = auditReader.createQuery()
                .forEntitiesAtRevision(User.class, revision)
                .add(AuditEntity.revisionNumber().gt(revision))
                .getResultList();

        return ResponseEntity.ok(changedUsers);
    }

    @GetMapping("/all-revisions")
    public ResponseEntity<Map<String, Object>> getAllRevisionsInfo() {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);

        return ResponseEntity.ok(Map.of(
            "info", "Use specific entity endpoints to get revision details",
            "endpoints", Map.of(
                "users", "/api/audit/users/{id}/history",
                "products", "/api/audit/products/{id}/history",
                "orders", "/api/audit/orders/{id}/history"
            )
        ));
    }
}