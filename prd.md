# Product Requirements Document — 5613612e-727e-46d0-b09e-43fa09f4e812
**Version**: 1.0 | **Status**: Draft

---

## 1. Executive Summary

Encender Family Tree is a lightweight web application that gives family organizers a single, reliable place to record family members, define relationships, and visualize multi-generational structure. The v1 MVP delivers the four core capabilities needed to replace scattered notes and memory with a searchable, browsable family tree — nothing more.

---

## 2. Problem Statement

Family organizers aged 35–70 currently track family information across photos, handwritten notes, and memory, making it difficult to recall relationships and contact details accurately as families grow. A simple, centralized web tool with structured person and relationship records directly solves this fragmentation without requiring advanced genealogy software.

---

## 3. User Personas

**Primary — Family Organizer**
A parent or grandparent (35–70) who maintains family records for an extended household. Comfortable with basic web forms; values clarity and reliability over advanced features. Manages one family tree with up to 1,000 members.

---

## 4. User Stories

### Must Have (v1)

- **US-001**: As a family organizer, I want to create a profile for a family member, so that I have a structured record of their name, date of birth, and contact information.
- **US-002**: As a family organizer, I want to edit or delete a family member's profile, so that records stay accurate as information changes.
- **US-003**: As a family organizer, I want to define parent–child, spouse, and sibling relationships between members, so that the family structure is formally captured.
- **US-004**: As a family organizer, I want to view a hierarchical family tree starting from any chosen member as root, so that I can understand multi-generational connections at a glance.
- **US-005**: As a family organizer, I want to search for a family member by name, so that I can locate their profile quickly without scrolling through the full list.
- **US-006**: As a family organizer, I want to filter members by relationship type (e.g., all grandparents, all children), so that I can answer common family questions efficiently.
- **US-007**: As a family organizer, I want to log in with an email and password, so that my family data is protected from unauthorized access.

---

## 5. Functional Requirements

### FR-001: Person Management
**Description**: Users can create, view, update, and delete individual family member records containing name, date of birth, relationship type label, and contact information.
**Acceptance Criteria**:
- [ ] A new member record is saved and immediately visible in the member list after form submission with all required fields present.
- [ ] Deleting a member removes their record and all associated relationships without orphaning linked members.

### FR-002: Relationship Mapping
**Description**: Users can define and store parent–child, spouse, and sibling relationships between any two existing member records.
**Acceptance Criteria**:
- [ ] Creating a relationship between two members is reflected bidirectionally (e.g., adding a parent also marks the child on the parent's record).
- [ ] The system rejects duplicate or self-referential relationships with a clear validation message.

### FR-003: Family Tree Visualization
**Description**: The application renders a hierarchical, text-based or simple graphical tree of all connected members, switchable to any member as the root node.
**Acceptance Criteria**:
- [ ] Selecting any member as root displays at least three generations (ancestors and descendants) where data exists.
- [ ] The tree view loads and renders within one second for trees up to 1,000 members.

### FR-004: Search and Filter
**Description**: Users can search members by name and filter the member list by relationship type category.
**Acceptance Criteria**:
- [ ] A name search returns all partial and exact matches within 500 ms with no minimum character requirement.
- [ ] A relationship-type filter (e.g., "grandparent") returns only members tagged with that type, with a visible empty-state message when no results exist.

---

## 6. Non-Functional Requirements

| Requirement | Metric | Target |
|---|---|---|
| API Latency | p99 response time | < 1 second |
| Availability | Monthly uptime | ≥ 99% |
| Security | Authentication | Email/password with hashed credentials (bcrypt); session-based auth |

---

## 7. Out of Scope (v1)

- Photo or document storage and attachment to member profiles
- Real-time collaboration or multi-device sync without page reload
- Mobile native application or responsive-mobile optimization