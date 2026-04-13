# HandwovenHub — Setup Instructions

## 1. Download SQLite JDBC Driver

Download the SQLite JDBC jar from:
https://github.com/xerial/sqlite-jdbc/releases

Get: `sqlite-jdbc-3.x.x.jar`

## 2. Add to project

Create a `lib/` folder in the project root and place the jar there:

```
HANDWOVENHUB/
  lib/
    sqlite-jdbc.jar   ← rename to exactly this
  src/
  nbproject/
```

## 3. In NetBeans

Right-click project → Properties → Libraries → Add JAR/Folder → select `lib/sqlite-jdbc.jar`

## 4. Run

The database file `handwovenhub.db` is created automatically on first run.

## Default Credentials

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | admin    | admin123  |

Customers can register via the "Create New Account" link on the login screen.

## Features

### Admin
- Dashboard with stats (products, customers, orders, revenue)
- Full CRUD on products (add/edit/delete + image upload)
- View and manage all orders (mark Completed/Cancelled)
- View all registered customers
- Print receipts for any order

### Customer
- Register new account
- Browse products by category with images
- Add to cart / remove from cart
- Checkout and place orders
- View order history
- Print receipt for any order
