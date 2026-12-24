CREATE TABLE user_favorites (
    user_id BIGINT NOT NULL,
    ad_id BIGINT NOT NULL,

    PRIMARY KEY (user_id, ad_id),

    CONSTRAINT fk_user_favorites_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_favorites_ad
        FOREIGN KEY (ad_id)
        REFERENCES ads(id)
        ON DELETE CASCADE
);