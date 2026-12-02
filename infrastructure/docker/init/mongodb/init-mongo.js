db = db.getSiblingDB("marketstore_products");

db.createUser({
    user: "product_user",
    pwd: process.env.MONGO_PRODUCT_PASSWORD,
    roles: [
        { role: "readWrite", db: "marketstore_products" }
    ]
});


db = db.getSiblingDB("marketstore_auth");

db.createUser({
    user: "auth_user",
    pwd: process.env.MONGO_AUTH_PASSWORD,
    roles: [
        { role: "readWrite", db: "marketstore_auth" }
    ]
});

print("MongoDB databases initialized successfully.");