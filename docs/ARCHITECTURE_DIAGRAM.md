# Architecture Diagram

```mermaid
flowchart LR
    User["Customer/Admin Browser"] --> Frontend["React Frontend"]
    Frontend --> Gateway["API Gateway :8080"]

    Gateway --> Auth["Auth Service :8081"]
    Gateway --> Books["Book Service :8082"]
    Gateway --> Cart["Cart Service :8083"]
    Gateway --> Orders["Order Service :8084"]
    Gateway --> Wallet["Wallet Service :8085"]
    Gateway --> Reviews["Review Service :8086"]
    Gateway --> Notifications["Notification Service :8087"]
    Gateway --> Wishlist["Wishlist Service :8088"]

    Auth --> AuthDb[("booknest_auth")]
    Books --> BooksDb[("booknest_books")]
    Cart --> CartDb[("booknest_cart")]
    Orders --> OrderDb[("booknest_order")]
    Wallet --> WalletDb[("booknest_wallet")]
    Reviews --> ReviewDb[("booknest_review")]
    Notifications --> NotificationDb[("booknest_notification")]
    Wishlist --> WishlistDb[("booknest_wishlist")]

    Orders --> Notifications
    Reviews --> Books
    Wishlist --> Cart
    Books --> Cloudinary["Cloudinary"]
    Notifications --> Mail["SMTP Mail"]
```
