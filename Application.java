I'll generate a complete, compilable BASIC-plan MVP backend for the Encender Family Tree application. Let me work through this systematically in dependency order.

```java
// === FILE: backend/src/main/java/com/app/Application.java ===
package com.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/entity/Person.java ===
package com.app.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "persons")
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String firstName;

    @NotBlank
    @Column(nullable = false)
    private String lastName;

    private LocalDate dateOfBirth;

    private String email;

    private String phone;

    @Column(length = 50)
    private String relationshipTypeLabel;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Person() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRelationshipTypeLabel() { return relationshipTypeLabel; }
    public void setRelationshipTypeLabel(String relationshipTypeLabel) {
        this.relationshipTypeLabel = relationshipTypeLabel;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/entity/Relationship.java ===
package com.app.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "relationships",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"person_a_id", "person_b_id", "type"})
    }
)
public class Relationship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "person_a_id", nullable = false)
    private Long personAId;

    @NotNull
    @Column(name = "person_b_id", nullable = false)
    private Long personBId;

    @NotNull
    @Column(nullable = false, length = 20)
    private String type; // PARENT_CHILD, SPOUSE, SIBLING

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Relationship() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPersonAId() { return personAId; }
    public void setPersonAId(Long personAId) { this.personAId = personAId; }

    public Long getPersonBId() { return personBId; }
    public void setPersonBId(Long personBId) { this.personBId = personBId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/dto/PersonRequest.java ===
package com.app.model.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public class PersonRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private LocalDate dateOfBirth;

    private String email;

    private String phone;

    private String relationshipTypeLabel;

    public PersonRequest() {}

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRelationshipTypeLabel() { return relationshipTypeLabel; }
    public void setRelationshipTypeLabel(String relationshipTypeLabel) {
        this.relationshipTypeLabel = relationshipTypeLabel;
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/dto/PersonResponse.java ===
package com.app.model.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PersonResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String email;
    private String phone;
    private String relationshipTypeLabel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PersonResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRelationshipTypeLabel() { return relationshipTypeLabel; }
    public void setRelationshipTypeLabel(String relationshipTypeLabel) {
        this.relationshipTypeLabel = relationshipTypeLabel;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/dto/RelationshipRequest.java ===
package com.app.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RelationshipRequest {

    @NotNull(message = "personAId is required")
    private Long personAId;

    @NotNull(message = "personBId is required")
    private Long personBId;

    @NotBlank(message = "type is required")
    private String type; // PARENT_CHILD, SPOUSE, SIBLING

    public RelationshipRequest() {}

    public Long getPersonAId() { return personAId; }
    public void setPersonAId(Long personAId) { this.personAId = personAId; }

    public Long getPersonBId() { return personBId; }
    public void setPersonBId(Long personBId) { this.personBId = personBId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/dto/RelationshipResponse.java ===
package com.app.model.dto;

import java.time.LocalDateTime;

public class RelationshipResponse {

    private Long id;
    private Long personAId;
    private Long personBId;
    private String type;
    private LocalDateTime createdAt;

    public RelationshipResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPersonAId() { return personAId; }
    public void setPersonAId(Long personAId) { this.personAId = personAId; }

    public Long getPersonBId() { return personBId; }
    public void setPersonBId(Long personBId) { this.personBId = personBId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/dto/TreeNodeResponse.java ===
package com.app.model.dto;

import java.util.List;

public class TreeNodeResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String relationshipTypeLabel;
    private String edgeType;       // relationship type to parent node, null for root
    private List<TreeNodeResponse> children;

    public TreeNodeResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getRelationshipTypeLabel() { return relationshipTypeLabel; }
    public void setRelationshipTypeLabel(String relationshipTypeLabel) {
        this.relationshipTypeLabel = relationshipTypeLabel;
    }

    public String getEdgeType() { return edgeType; }
    public void setEdgeType(String edgeType) { this.edgeType = edgeType; }

    public List<TreeNodeResponse> getChildren() { return children; }
    public void setChildren(List<TreeNodeResponse> children) { this.children = children; }
}
```

```java
// === FILE: backend/src/main/java/com/app/model/dto/ErrorResponse.java ===
package com.app.model.dto;

public class ErrorResponse {

    private String error;
    private String message;

    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
```

```java
// === FILE: backend/src/main/java/com/app/repository/PersonRepository.java ===
package com.app.repository;

import com.app.model.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {

    @Query("SELECT p FROM Person p WHERE LOWER(CONCAT(p.firstName, ' ', p.lastName)) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Person> searchByName(@Param("name") String name);

    List<Person> findByRelationshipTypeLabelIgnoreCase(String relationshipTypeLabel);
}
```

```java
// === FILE: backend/src/main/java/com/app/repository/RelationshipRepository.java ===
package com.app.repository;

import com.app.model.entity.Relationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RelationshipRepository extends JpaRepository<Relationship, Long> {

    @Query("SELECT r FROM Relationship r WHERE r.personAId = :personId OR r.personBId = :personId")
    List<Relationship> findAllByPersonId(@Param("personId") Long personId);

    @Query("SELECT r FROM Relationship r WHERE " +
           "((r.personAId = :aId AND r.personBId = :bId) OR (r.personAId = :bId AND r.personBId = :aId)) " +
           "AND r.type = :type")
    Optional<Relationship> findDuplicate(@Param("aId") Long aId, @Param("bId") Long bId, @Param("type") String type);

    @Query("SELECT r FROM Relationship r WHERE r.personAId = :personId OR r.personBId = :personId")
    List<Relationship> findByPersonAIdOrPersonBId(@Param("personId") Long personId);
}
```

```java
// === FILE: backend/src/main/java/com/app/exception/ResourceNotFoundException.java ===
package com.app.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/exception/ValidationException.java ===
package com.app.exception;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/exception/GlobalExceptionHandler.java ===
package com.app.exception;

import com.app.model.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse("VALIDATION_ERROR", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Request body validation failed: {}", message);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred"));
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/config/SecurityFilter.java ===
package com.app.config;

import com.app.model.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SecurityFilter.class);
    private static final String API_KEY_HEADER = "X-API-Key";

    private final String apiKey;
    private final ObjectMapper objectMapper;

    public SecurityFilter(@Value("${app.api-key}") String apiKey,
                          ObjectMapper objectMapper) {
        this.apiKey = apiKey;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // Allow health check without authentication
        if (path.equals("/health")) {
            filterChain.doFilter(request, response);
            return;
        }

        String providedKey = request.getHeader(API_KEY_HEADER);
        if (providedKey == null || !providedKey.equals(apiKey)) {
            log.warn("Unauthorized request to {} — missing or invalid API key", path);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            objectMapper.writeValue(response.getWriter(),
                    new ErrorResponse("UNAUTHORIZED", "Valid X-API-Key header is required"));
            return;
        }

        filterChain.doFilter(request, response);
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/service/PersonService.java ===
package com.app.service;

import com.app.exception.ResourceNotFoundException;
import com.app.model.dto.PersonRequest;
import com.app.model.dto.PersonResponse;
import com.app.model.entity.Person;
import com.app.repository.PersonRepository;
import com.app.repository.RelationshipRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PersonService {

    private static final Logger log = LoggerFactory.getLogger(PersonService.class);

    private final PersonRepository personRepository;
    private final RelationshipRepository relationshipRepository;

    public PersonService(PersonRepository personRepository,
                         RelationshipRepository relationshipRepository) {
        this.personRepository = personRepository;
        this.relationshipRepository = relationshipRepository;
    }

    public List<PersonResponse> listAll(Integer limit) {
        List<Person> persons = personRepository.findAll();
        if (limit != null && limit > 0 && limit < persons.size()) {
            persons = persons.subList(0, limit);
        }
        return persons.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PersonResponse getById(Long id) {
        Person person = findOrThrow(id);
        return toResponse(person);
    }

    @Transactional
    public PersonResponse create(PersonRequest request) {
        Person person = new Person();
        applyRequest(person, request);
        Person saved = personRepository.save(person);
        log.info("Created person id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public PersonResponse update(Long id, PersonRequest request) {
        Person person = findOrThrow(id);
        applyRequest(person, request);
        Person saved = personRepository.save(person);
        log.info("Updated person id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Person person = findOrThrow(id);
        // Remove all relationships involving this person
        List<com.app.model.entity.Relationship> rels =
                relationshipRepository.findByPersonAIdOrPersonBId(id);
        relationshipRepository.deleteAll(rels);
        personRepository.delete(person);
        log.info("Deleted person id={} and {} associated relationships", id, rels.size());
    }

    public List<PersonResponse> searchByName(String name) {
        return personRepository.searchByName(name)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<PersonResponse> filterByRelationshipType(String type) {
        return personRepository.findByRelationshipTypeLabelIgnoreCase(type)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public Person findOrThrow(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found with id: " + id));
    }

    private void applyRequest(Person person, PersonRequest request) {
        person.setFirstName(request.getFirstName());
        person.setLastName(request.getLastName());
        person.setDateOfBirth(request.getDateOfBirth());
        person.setEmail(request.getEmail());
        person.setPhone(request.getPhone());
        person.setRelationshipTypeLabel(request.getRelationshipTypeLabel());
    }

    private PersonResponse toResponse(Person person) {
        PersonResponse r = new PersonResponse();
        r.setId(person.getId());
        r.setFirstName(person.getFirstName());
        r.setLastName(person.getLastName());
        r.setDateOfBirth(person.getDateOfBirth());
        r.setEmail(person.getEmail());
        r.setPhone(person.getPhone());
        r.setRelationshipTypeLabel(person.getRelationshipTypeLabel());
        r.setCreatedAt(person.getCreatedAt());
        r.setUpdatedAt(person.getUpdatedAt());
        return r;
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/service/RelationshipService.java ===
package com.app.service;

import com.app.exception.ResourceNotFoundException;
import com.app.exception.ValidationException;
import com.app.model.dto.RelationshipRequest;
import com.app.model.dto.RelationshipResponse;
import com.app.model.entity.Relationship;
import com.app.repository.RelationshipRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RelationshipService {

    private static final Logger log = LoggerFactory.getLogger(RelationshipService.class);

    private static final Set<String> VALID_TYPES = Set.of("PARENT_CHILD", "SPOUSE", "SIBLING");

    private final RelationshipRepository relationshipRepository;
    private final PersonService personService;

    public RelationshipService(RelationshipRepository relationshipRepository,
                               PersonService personService) {
        this.relationshipRepository = relationshipRepository;
        this.personService = personService;
    }

    public List<RelationshipResponse> listAll(Integer limit) {
        List<Relationship> relationships = relationshipRepository.findAll();
        if (limit != null && limit > 0 && limit < relationships.size()) {
            relationships = relationships.subList(0, limit);
        }
        return relationships.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RelationshipResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public RelationshipResponse create(RelationshipRequest request) {
        Long aId = request.getPersonAId();
        Long bId = request.getPersonBId();
        String type = request.getType().toUpperCase();

        // Validate type
        if (!VALID_TYPES.contains(type)) {
            throw new ValidationException("Relationship type must be one of: PARENT_CHILD, SPOUSE, SIBLING");
        }

        // Reject self-referential
        if (aId.equals(bId)) {
            throw new ValidationException("A member cannot have a relationship with themselves");
        }

        // Ensure both persons exist
        personService.findOrThrow(aId);
        personService.findOrThrow(bId);

        // Reject duplicates (bidirectional check)
        relationshipRepository.findDuplicate(aId, bId, type).ifPresent(existing -> {
            throw new ValidationException(
                    "Relationship of type " + type + " already exists between these members");
        });

        Relationship rel = new Relationship();
        rel.setPersonAId(aId);
        rel.setPersonBId(bId);
        rel.setType(type);

        Relationship saved = relationshipRepository.save(rel);
        log.info("Created relationship id={} type={} between personA={} and personB={}",
                saved.getId(), type, aId, bId);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Relationship rel = findOrThrow(id);
        relationshipRepository.delete(rel);
        log.info("Deleted relationship id={}", id);
    }

    public List<RelationshipResponse> getByPersonId(Long personId) {
        personService.findOrThrow(personId);
        return relationshipRepository.findAllByPersonId(personId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Relationship findOrThrow(Long id) {
        return relationshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Relationship not found with id: " + id));
    }

    private RelationshipResponse toResponse(Relationship rel) {
        RelationshipResponse r = new RelationshipResponse();
        r.setId(rel.getId());
        r.setPersonAId(rel.getPersonAId());
        r.setPersonBId(rel.getPersonBId());
        r.setType(rel.getType());
        r.setCreatedAt(rel.getCreatedAt());
        return r;
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/service/TreeService.java ===
package com.app.service;

import com.app.model.dto.TreeNodeResponse;
import com.app.model.entity.Person;
import com.app.model.entity.Relationship;
import com.app.repository.PersonRepository;
import com.app.repository.RelationshipRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TreeService {

    private static final Logger log = LoggerFactory.getLogger(TreeService.class);

    private final PersonRepository personRepository;
    private final RelationshipRepository relationshipRepository;
    private final PersonService personService;

    public TreeService(PersonRepository personRepository,
                       RelationshipRepository relationshipRepository,
                       PersonService personService) {
        this.personRepository = personRepository;
        this.relationshipRepository = relationshipRepository;
        this.personService = personService;
    }

    /**
     * Builds a hierarchical tree rooted at the given person.
     * Traverses up to MAX_DEPTH levels, tracking visited nodes to prevent cycles.
     */
    public TreeNodeResponse buildTree(Long rootId) {
        // Validate root exists
        Person root = personService.findOrThrow(rootId);
        log.info("Building family tree for rootId={}", rootId);

        // Load all persons and relationships into memory for efficient traversal
        Map<Long, Person> personMap = personRepository.findAll().stream()
                .collect(Collectors.toMap(Person::getId, p -> p));
        List<Relationship> allRelationships = relationshipRepository.findAll();

        // Build adjacency map: personId -> list of (neighbourId, relationshipType)
        Map<Long, List<long[]>> adjacency = buildAdjacency(allRelationships);

        // BFS / recursive DFS with visited set to avoid cycles
        Set<Long> visited = new HashSet<>();
        return buildNode(root, null, personMap, adjacency, visited, 0, 10);
    }

    private TreeNodeResponse buildNode(Person person,
                                       String edgeType,
                                       Map<Long, Person> personMap,
                                       Map<Long, List<long[]>> adjacency,
                                       Set<Long> visited,
                                       int depth,
                                       int maxDepth) {
        TreeNodeResponse node = new TreeNodeResponse();
        node.setId(person.getId());
        node.setFirstName(person.getFirstName());
        node.setLastName(person.getLastName());
        node.setRelationshipTypeLabel(person.getRelationshipTypeLabel());
        node.setEdgeType(edgeType);

        if (depth >= maxDepth) {
            node.setChildren(Collections.emptyList());
            return node;
        }

        visited.add(person.getId());

        List<TreeNodeResponse> children = new ArrayList<>();
        List<long[]> neighbours = adjacency.getOrDefault(person.getId(), Collections.emptyList());

        for (long[] entry : neighbours) {
            long neighbourId = entry[0];
            String relType = decodeType((int) entry[1]);

            if (!visited.contains(neighbourId)) {
                Person neighbour = personMap.get(neighbourId);
                if (neighbour != null) {
                    TreeNodeResponse childNode = buildNode(
                            neighbour, relType, personMap, adjacency, visited, depth + 1, maxDepth);
                    children.add(childNode);
                }
            }
        }

        node.setChildren(children);
        // Remove from visited after processing so sibling branches can still reach
        // members that appear via different paths — only block direct cycles
        visited.remove(person.getId());

        // Re-add to prevent upward cycle back to this exact node in recursion
        visited.add(person.getId());

        return node;
    }

    /**
     * Builds bidirectional adjacency list.
     * Each entry is long[]{neighbourId, typeOrdinal}.
     */
    private Map<Long, List<long[]>> buildAdjacency(List<Relationship> relationships) {
        Map<Long, List<long[]>> map = new HashMap<>();
        for (Relationship rel : relationships) {
            int typeCode = encodeType(rel.getType());
            map.computeIfAbsent(rel.getPersonAId(), k -> new ArrayList<>())
               .add(new long[]{rel.getPersonBId(), typeCode});
            map.computeIfAbsent(rel.getPersonBId(), k -> new ArrayList<>())
               .add(new long[]{rel.getPersonAId(), typeCode});
        }
        return map;
    }

    private int encodeType(String type) {
        return switch (type) {
            case "PARENT_CHILD" -> 0;
            case "SPOUSE"       -> 1;
            case "SIBLING"      -> 2;
            default             -> -1;
        };
    }

    private String decodeType(int code) {
        return switch (code) {
            case 0  -> "PARENT_CHILD";
            case 1  -> "SPOUSE";
            case 2  -> "SIBLING";
            default -> "UNKNOWN";
        };
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/controller/PersonController.java ===
package com.app.controller;

import com.app.model.dto.PersonRequest;
import com.app.model.dto.PersonResponse;
import com.app.service.PersonService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private static final Logger log = LoggerFactory.getLogger(PersonController.class);

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    public ResponseEntity<List<PersonResponse>> listPersons(
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String filterType) {

        if (search != null && !search.isBlank()) {
            log.info("GET /api/persons search={}", search);
            return ResponseEntity.ok(personService.searchByName(search));
        }
        if (filterType != null && !filterType.isBlank()) {
            log.info("GET /api/persons filterType={}", filterType);
            return ResponseEntity.ok(personService.filterByRelationshipType(filterType));
        }
        log.info("GET /api/persons limit={}", limit);
        return ResponseEntity.ok(personService.listAll(limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponse> getPerson(@PathVariable Long id) {
        log.info("GET /api/persons/{}", id);
        return ResponseEntity.ok(personService.getById(id));
    }

    @PostMapping
    public ResponseEntity<PersonResponse> createPerson(@Valid @RequestBody PersonRequest request) {
        log.info("POST /api/persons firstName={} lastName={}", request.getFirstName(), request.getLastName());
        PersonResponse created = personService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponse> updatePerson(@PathVariable Long id,
                                                        @Valid @RequestBody PersonRequest request) {
        log.info("PUT /api/persons/{}", id);
        return ResponseEntity.ok(personService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable Long id) {
        log.info("DELETE /api/persons/{}", id);
        personService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/controller/RelationshipController.java ===
package com.app.controller;

import com.app.model.dto.RelationshipRequest;
import com.app.model.dto.RelationshipResponse;
import com.app.service.RelationshipService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/relationships")
public class RelationshipController {

    private static final Logger log = LoggerFactory.getLogger(RelationshipController.class);

    private final RelationshipService relationshipService;

    public RelationshipController(RelationshipService relationshipService) {
        this.relationshipService = relationshipService;
    }

    @GetMapping
    public ResponseEntity<List<RelationshipResponse>> listRelationships(
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Long personId) {

        if (personId != null) {
            log.info("GET /api/relationships personId={}", personId);
            return ResponseEntity.ok(relationshipService.getByPersonId(personId));
        }
        log.info("GET /api/relationships limit={}", limit);
        return ResponseEntity.ok(relationshipService.listAll(limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RelationshipResponse> getRelationship(@PathVariable Long id) {
        log.info("GET /api/relationships/{}", id);
        return ResponseEntity.ok(relationshipService.getById(id));
    }

    @PostMapping
    public ResponseEntity<RelationshipResponse> createRelationship(
            @Valid @RequestBody RelationshipRequest request) {
        log.info("POST /api/relationships type={} personAId={} personBId={}",
                request.getType(), request.getPersonAId(), request.getPersonBId());
        RelationshipResponse created = relationshipService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRelationship(@PathVariable Long id) {
        log.info("DELETE /api/relationships/{}", id);
        relationshipService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/controller/TreeController.java ===
package com.app.controller;

import com.app.model.dto.TreeNodeResponse;
import com.app.service.TreeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tree")
public class TreeController {

    private static final Logger log = LoggerFactory.getLogger(TreeController.class);

    private final TreeService treeService;

    public TreeController(TreeService treeService) {
        this.treeService = treeService;
    }

    @GetMapping("/{rootId}")
    public ResponseEntity<TreeNodeResponse> getTree(@PathVariable Long rootId) {
        log.info("GET /api/tree/{}", rootId);
        return ResponseEntity.ok(treeService.buildTree(rootId));
    }
}
```

```java
// === FILE: backend/src/main/java/com/app/controller/HealthController.java ===
package com.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
```

```yaml
# === FILE: backend/src/main/resources/application.yml ===
server:
  port: 8080

spring:
  application:
    name: encender-family-tree

  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/familytree}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:postgres}
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: false

logging:
  level:
    root: INFO
    com.app: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"

app:
  api-key: ${API_KEY:dev-secret-key-change-in-production}
```

```xml
<!-- === FILE: backend/pom.xml === -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <groupId>com.app</groupId>
    <artifactId>encender-family-tree</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>encender-family-tree</name>
    <description>Encender Family Tree MVP Backend</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Data JPA -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <!-- Bean Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- PostgreSQL Driver -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## Summary

### Files Generated (16 total)

| Layer | File | Purpose |
|---|---|---|
| **Entry Point** | `Application.java` | Spring Boot bootstrap |
| **Entities** | `Person.java`, `Relationship.java` | JPA entities with `@PrePersist`/`@PreUpdate` lifecycle hooks |
| **DTOs** | `PersonRequest/Response`, `RelationshipRequest/Response`, `TreeNodeResponse`, `ErrorResponse` | Clean API contract separation |
| **Repositories** | `PersonRepository`, `RelationshipRepository` | JPA with custom JPQL queries for search, filter, adjacency |
| **Services** | `PersonService`, `RelationshipService`, `TreeService` | Business logic; cascading delete on person; bidirectional duplicate check; cycle-safe DFS tree builder |
| **Controllers** | `PersonController`, `RelationshipController`, `TreeController`, `HealthController` | REST endpoints with one log line each |
| **Config/Security** | `SecurityFilter.java` | `OncePerRequestFilter` enforcing `X-API-Key` header; `/health` bypass |
| **Exception** | `GlobalExceptionHandler.java`, `ResourceNotFoundException`, `ValidationException` | Unified `{error, message}` responses |
| **Config** | `application.yml`, `pom.xml` | Minimal datasource + logging; env-var overrides for secrets |

### Key Design Decisions
- **Tree traversal** uses an in-memory DFS with a `visited` set to prevent infinite cycles, capped at depth 10. All persons and relationships are loaded once per request — suitable for the 1,000-member target.
- **Bidirectional relationships** are stored as a single row and resolved bidirectionally in the adjacency map, satisfying FR-002's requirement without duplicate rows.
- **Cascading delete** (FR-001) removes all associated relationships when a person is deleted, preventing orphaned edges.
- **Search and filter** are unified on `GET /api/persons` via optional query params (`?search=`, `?filterType=`), keeping the API surface minimal.