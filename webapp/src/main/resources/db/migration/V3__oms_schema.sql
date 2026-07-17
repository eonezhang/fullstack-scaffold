create table oms_orders (
    id bigint not null,
    customer_id bigint not null,
    status varchar(30) not null,
    total_amount numeric(19, 2) not null,
    currency varchar(3) not null,
    version bigint not null default 0,
    created_at timestamptz not null,
    created_by bigint not null,
    updated_at timestamptz not null,
    updated_by bigint not null,
    constraint pk_oms_orders primary key (id)
);

comment on table oms_orders is 'Stores order aggregate headers for the order management module.';
comment on column oms_orders.id is 'Application-assigned order aggregate identifier.';
comment on column oms_orders.customer_id is 'Identifier of the customer that placed the order.';
comment on column oms_orders.status is 'Current lifecycle status of the order aggregate.';
comment on column oms_orders.total_amount is 'Total monetary amount for all order items.';
comment on column oms_orders.currency is 'ISO 4217 currency code for the order total.';
comment on column oms_orders.version is 'Optimistic locking version for concurrent order updates.';
comment on column oms_orders.created_at is 'Timestamp when the order row was created.';
comment on column oms_orders.created_by is 'Actor identifier that created the order row.';
comment on column oms_orders.updated_at is 'Timestamp when the order row was last updated.';
comment on column oms_orders.updated_by is 'Actor identifier that last updated the order row.';

create table oms_order_items (
    id bigint not null,
    order_id bigint not null,
    sku varchar(100) not null,
    item_name varchar(255) not null,
    quantity integer not null,
    unit_price numeric(19, 2) not null,
    line_amount numeric(19, 2) not null,
    version bigint not null default 0,
    created_at timestamptz not null,
    created_by bigint not null,
    updated_at timestamptz not null,
    updated_by bigint not null,
    constraint pk_oms_order_items primary key (id)
);

comment on table oms_order_items is 'Stores order item rows that belong to OMS order aggregates.';
comment on column oms_order_items.id is 'Application-assigned order item identifier.';
comment on column oms_order_items.order_id is 'Identifier of the owning order aggregate.';
comment on column oms_order_items.sku is 'Product SKU captured when the order was placed.';
comment on column oms_order_items.item_name is 'Human-readable product name captured for the order item.';
comment on column oms_order_items.quantity is 'Number of units ordered for the SKU.';
comment on column oms_order_items.unit_price is 'Unit price captured when the order was placed.';
comment on column oms_order_items.line_amount is 'Calculated item amount equal to quantity times unit price.';
comment on column oms_order_items.version is 'Optimistic locking version for concurrent order item updates.';
comment on column oms_order_items.created_at is 'Timestamp when the order item row was created.';
comment on column oms_order_items.created_by is 'Actor identifier that created the order item row.';
comment on column oms_order_items.updated_at is 'Timestamp when the order item row was last updated.';
comment on column oms_order_items.updated_by is 'Actor identifier that last updated the order item row.';

create table oms_payments (
    id bigint not null,
    order_id bigint not null,
    amount numeric(19, 2) not null,
    currency varchar(3) not null,
    method varchar(30) not null,
    status varchar(30) not null,
    transaction_id varchar(100) not null,
    processed_at timestamptz not null,
    version bigint not null default 0,
    created_at timestamptz not null,
    created_by bigint not null,
    updated_at timestamptz not null,
    updated_by bigint not null,
    constraint pk_oms_payments primary key (id),
    constraint uk_oms_payments_transaction_id unique (transaction_id)
);

comment on table oms_payments is 'Stores payment records processed against OMS orders.';
comment on column oms_payments.id is 'Application-assigned payment identifier.';
comment on column oms_payments.order_id is 'Identifier of the order paid by this payment.';
comment on column oms_payments.amount is 'Payment amount captured from the payment processor.';
comment on column oms_payments.currency is 'ISO 4217 currency code for the payment amount.';
comment on column oms_payments.method is 'Payment method used for the transaction.';
comment on column oms_payments.status is 'Current payment processing status.';
comment on column oms_payments.transaction_id is 'External or upstream payment transaction identifier.';
comment on column oms_payments.processed_at is 'Timestamp when the payment was processed.';
comment on column oms_payments.version is 'Optimistic locking version for concurrent payment updates.';
comment on column oms_payments.created_at is 'Timestamp when the payment row was created.';
comment on column oms_payments.created_by is 'Actor identifier that created the payment row.';
comment on column oms_payments.updated_at is 'Timestamp when the payment row was last updated.';
comment on column oms_payments.updated_by is 'Actor identifier that last updated the payment row.';
