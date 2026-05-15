# Use Case Diagram

```mermaid
flowchart TB
    Customer["Customer"]
    Admin["Admin"]

    Customer --> Browse["Browse/search books"]
    Customer --> Register["Register/login"]
    Customer --> Cart["Manage cart"]
    Customer --> Wishlist["Manage wishlist"]
    Customer --> Checkout["Place order"]
    Customer --> Wallet["Use wallet"]
    Customer --> Reviews["Write/edit reviews"]
    Customer --> Notifications["View notifications"]

    Admin --> Books["Manage books"]
    Admin --> Inventory["Manage inventory"]
    Admin --> Orders["Manage orders"]
    Admin --> Users["Manage users"]
    Admin --> Moderate["Moderate reviews"]
    Admin --> Analytics["View analytics"]
```
