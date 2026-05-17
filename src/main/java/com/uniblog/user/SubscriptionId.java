package com.uniblog.user;

import jakarta.persistence.Column;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SubscriptionId implements Serializable {
    @Column(name = "follower_id")
    private UUID followerId;

    @Column(name = "author_id")
    private UUID authorId;
}
