CREATE TABLE ad_images (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL UNIQUE,
    original_file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    ad_id BIGINT NOT NULL,

    CONSTRAINT fk_ad_images_ad
        FOREIGN KEY (ad_id)
        REFERENCES ads(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_ad_images_file_size
        CHECK (file_size > 0)
);

CREATE INDEX idx_ad_images_ad_id
    ON ad_images(ad_id);