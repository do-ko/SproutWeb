CREATE TABLE IF NOT EXISTS cart_item
(
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    count   INTEGER,

    CONSTRAINT pk_cart_item
        PRIMARY KEY (user_id, item_id),

    CONSTRAINT fk_cart_item_user
        FOREIGN KEY (user_id) REFERENCES _user (id),

    CONSTRAINT fk_cart_item_item
        FOREIGN KEY (item_id) REFERENCES item (id)
);

CREATE INDEX IF NOT EXISTS idx_cart_item_item_id
    ON cart_item (item_id);