package ru.mediaportal.cms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "article")
@DiscriminatorValue("ARTICLE")
public class Article extends Content {

    @Column(name = "body", nullable = false)
    private String text;

    @Column(nullable = false)
    private String author;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    protected Article() {
    }

    public Article(String title, String text, String author, Instant publishedAt) {
        super(title);
        this.text = text;
        this.author = author;
        this.publishedAt = publishedAt;
    }

    public void update(String title, String text, String author, Instant publishedAt) {
        setTitle(title);
        this.text = text;
        this.author = author;
        this.publishedAt = publishedAt;
    }

    @Override
    public ContentType getType() {
        return ContentType.ARTICLE;
    }

    public String getText() {
        return text;
    }

    public String getAuthor() {
        return author;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
