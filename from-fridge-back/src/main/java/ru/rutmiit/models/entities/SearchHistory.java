package ru.rutmiit.models.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "search_history")
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String query;

    @Column(name = "searched_at", nullable = false)
    private java.time.LocalDateTime searchedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public java.time.LocalDateTime getSearchedAt() { return searchedAt; }
    public void setSearchedAt(java.time.LocalDateTime searchedAt) { this.searchedAt = searchedAt; }
}