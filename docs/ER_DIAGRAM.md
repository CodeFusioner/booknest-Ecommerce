# ER Diagram

```mermaid
erDiagram
    USER ||--o{ SAVED_ADDRESS : has
    CART ||--o{ CART_ITEM : contains
    ORDER ||--o{ ORDER_ITEM : contains
    WALLET ||--o{ STATEMENT : records
    WISHLIST ||--o{ WISHLIST_ITEM : contains
    BOOK ||--o{ REVIEW : receives
    USER ||--o{ REVIEW : writes
    USER ||--o{ NOTIFICATION : receives
    USER ||--o{ ORDER : places

    USER {
      long userId
      string fullName
      string email
      string role
      string provider
      boolean active
    }
    BOOK {
      long bookId
      string title
      string author
      string isbn
      string genre
      double price
      int stock
      double rating
    }
    CART {
      long cartId
      long userId
      double totalPrice
    }
    ORDER {
      long orderId
      long userId
      double amountPaid
      string modeOfPayment
      string orderStatus
    }
    WALLET {
      long walletId
      long userId
      double currentBalance
    }
    REVIEW {
      long reviewId
      long bookId
      long userId
      int rating
      boolean approved
    }
```
