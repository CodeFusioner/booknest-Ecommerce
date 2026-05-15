# Checkout Activity Diagram

```mermaid
flowchart TD
    Start([Start]) --> Login{Logged in?}
    Login -- No --> SignIn["Login or register"]
    SignIn --> Cart
    Login -- Yes --> Cart["Review cart"]
    Cart --> Stock["Validate cart items and total"]
    Stock --> Address["Select or enter address"]
    Address --> Payment{Payment mode}
    Payment -- COD --> CreateOrder["Create order as PLACED"]
    Payment -- Wallet --> WalletCheck{Enough balance?}
    WalletCheck -- No --> TopUp["Top up wallet"]
    TopUp --> WalletCheck
    WalletCheck -- Yes --> Debit["Debit wallet"]
    Debit --> CreateOrderConfirmed["Create order as CONFIRMED"]
    Payment -- Razorpay --> Razorpay["Complete Razorpay checkout"]
    Razorpay --> Confirm["Confirm payment"]
    Confirm --> CreateOrderConfirmed
    CreateOrder --> Notify["Send notification/email"]
    CreateOrderConfirmed --> Notify
    Notify --> ClearCart["Clear cart"]
    ClearCart --> End([End])
```
