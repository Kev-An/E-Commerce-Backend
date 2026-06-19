create table users (
    id binary(16) not null,
    email varchar(180) not null,
    password_hash varchar(255) not null,
    full_name varchar(120) not null,
    role enum('CUSTOMER','ADMIN') not null,
    created_at datetime(6) not null,
    primary key (id),
    unique key uk_users_email (email)
);

create table products (
    id binary(16) not null,
    sku varchar(80) not null,
    name varchar(160) not null,
    description varchar(1000),
    price decimal(12,2) not null,
    stock_quantity int not null,
    active bit not null,
    version bigint not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    unique key uk_products_sku (sku)
);

create table carts (
    id binary(16) not null,
    user_id binary(16) not null,
    created_at datetime(6) not null,
    updated_at datetime(6) not null,
    primary key (id),
    unique key uk_carts_user_id (user_id),
    constraint fk_carts_user foreign key (user_id) references users (id)
);

create table cart_items (
    id binary(16) not null,
    cart_id binary(16) not null,
    product_id binary(16) not null,
    quantity int not null,
    primary key (id),
    unique key uk_cart_items_cart_product (cart_id, product_id),
    constraint fk_cart_items_cart foreign key (cart_id) references carts (id),
    constraint fk_cart_items_product foreign key (product_id) references products (id)
);

create table orders (
    id binary(16) not null,
    order_number varchar(40) not null,
    user_id binary(16) not null,
    status enum('PLACED','CANCELLED') not null,
    total_amount decimal(12,2) not null,
    created_at datetime(6) not null,
    primary key (id),
    unique key uk_orders_order_number (order_number),
    constraint fk_orders_user foreign key (user_id) references users (id)
);

create table order_items (
    id binary(16) not null,
    order_id binary(16) not null,
    product_id binary(16) not null,
    product_name varchar(160) not null,
    unit_price decimal(12,2) not null,
    quantity int not null,
    line_total decimal(12,2) not null,
    primary key (id),
    constraint fk_order_items_order foreign key (order_id) references orders (id),
    constraint fk_order_items_product foreign key (product_id) references products (id)
);
