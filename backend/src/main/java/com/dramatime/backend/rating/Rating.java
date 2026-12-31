package com.dramatime.backend.rating;

import com.dramatime.backend.production.Production;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "ratings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_production_rating_date_category",
                        columnNames = {"production_id", "broadcast_date", "category"}
                )
        }
)
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "production_id", nullable = false)
    private Production production;

    @Column(name = "broadcast_date", nullable = false)
    private LocalDate broadcastDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private RatingCategory category;

    @Column(name = "rating_value", nullable = false, precision = 6, scale = 3)
    private BigDecimal ratingValue;

    @Column(name = "share_value", precision = 6, scale = 3)
    private BigDecimal shareValue;

    @Column(name = "weekly_rank")
    private Integer weeklyRank;

    @Column(length = 150)
    private String source;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected Rating() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }

    public Rating(
            Production production,
            LocalDate broadcastDate,
            RatingCategory category,
            BigDecimal ratingValue,
            BigDecimal shareValue,
            Integer weeklyRank,
            String source
    ) {
        this.production = production;
        this.broadcastDate = broadcastDate;
        this.category = category;
        this.ratingValue = ratingValue;
        this.shareValue = shareValue;
        this.weeklyRank = weeklyRank;
        this.source = source;
    }

    public UUID getId() {
        return id;
    }

    public Production getProduction() {
        return production;
    }

    public void setProduction(Production production) {
        this.production = production;
    }

    public LocalDate getBroadcastDate() {
        return broadcastDate;
    }

    public void setBroadcastDate(LocalDate broadcastDate) {
        this.broadcastDate = broadcastDate;
    }

    public RatingCategory getCategory() {
        return category;
    }

    public void setCategory(RatingCategory category) {
        this.category = category;
    }

    public BigDecimal getRatingValue() {
        return ratingValue;
    }

    public void setRatingValue(BigDecimal ratingValue) {
        this.ratingValue = ratingValue;
    }

    public BigDecimal getShareValue() {
        return shareValue;
    }

    public void setShareValue(BigDecimal shareValue) {
        this.shareValue = shareValue;
    }

    public Integer getWeeklyRank() {
        return weeklyRank;
    }

    public void setWeeklyRank(Integer weeklyRank) {
        this.weeklyRank = weeklyRank;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}